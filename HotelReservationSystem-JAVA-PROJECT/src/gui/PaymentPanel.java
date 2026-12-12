package gui;

import java.awt.*;
import java.sql.*;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;

import model.DatabaseConnection;

public class PaymentPanel extends JPanel {

    private final JComboBox<Integer> bookingCombo;
    private final JComboBox<String> methodCombo;

    private final JLabel customerLabel;
    private final JLabel amountLabel;

    private final JTable paymentTable;
    private final DefaultTableModel tableModel;

    private final JButton payButton;

    public PaymentPanel() {

        setLayout(new BorderLayout());
        setBackground(new Color(241, 245, 249));

        // HEADING
        JLabel heading = new JLabel("Payment Management");
        heading.setFont(new Font("Arial", Font.BOLD, 28));
        heading.setBorder(
            BorderFactory.createEmptyBorder(25, 25, 20, 10)
        );

        add(heading, BorderLayout.NORTH);

        // MAIN CONTENT
        JPanel content = new JPanel(new BorderLayout(10, 15));
        content.setBackground(new Color(241, 245, 249));
        content.setBorder(
            BorderFactory.createEmptyBorder(10, 25, 25, 25)
        );

        // PAYMENT FORM
        JPanel form = new JPanel(new GridLayout(2, 4, 12, 12));
        form.setBorder(
            BorderFactory.createTitledBorder("Make Payment")
        );
        form.setBackground(Color.WHITE);

        bookingCombo = new JComboBox<>();

        customerLabel = new JLabel("Select Booking");
        amountLabel = new JLabel("₹ 0.00");

        methodCombo = new JComboBox<>(
            new String[]{"Cash", "Card", "UPI"}
        );

        form.add(new JLabel("Booking ID"));
        form.add(new JLabel("Customer"));
        form.add(new JLabel("Amount"));
        form.add(new JLabel("Payment Method"));

        form.add(bookingCombo);
        form.add(customerLabel);
        form.add(amountLabel);
        form.add(methodCombo);

        // BUTTONS
        payButton = new JButton("Make Payment");

        JButton refreshButton =
            new JButton("Refresh Payments");

        JPanel buttons = new JPanel(
            new FlowLayout(FlowLayout.RIGHT)
        );

        buttons.setBackground(Color.WHITE);

        buttons.add(payButton);
        buttons.add(refreshButton);

        JPanel top = new JPanel(new BorderLayout(5, 10));
        top.add(form, BorderLayout.CENTER);
        top.add(buttons, BorderLayout.SOUTH);

        top.setBackground(new Color(241, 245, 249));

        // PAYMENT TABLE
        String[] columns = {
            "Payment ID",
            "Booking ID",
            "Customer",
            "Amount",
            "Payment Method",
            "Payment Status",
            "Payment Date"
        };

        tableModel = new DefaultTableModel(columns, 0) {

            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        paymentTable = new JTable(tableModel);

        paymentTable.setRowHeight(28);

        paymentTable.getTableHeader().setFont(
            new Font("Arial", Font.BOLD, 14)
        );

        JScrollPane scroll =
            new JScrollPane(paymentTable);

        JPanel tablePanel = new JPanel(new BorderLayout());

        tablePanel.setBorder(
            BorderFactory.createTitledBorder("Payment Records")
        );

        tablePanel.add(scroll, BorderLayout.CENTER);

        // ADD COMPONENTS
        content.add(top, BorderLayout.NORTH);
        content.add(tablePanel, BorderLayout.CENTER);

        add(content, BorderLayout.CENTER);

        // EVENT HANDLERS

        bookingCombo.addActionListener(e ->
            loadBookingDetails()
        );

        payButton.addActionListener(e ->
            makePayment()
        );

        refreshButton.addActionListener(e -> {
            loadBookings();
            loadPayments();
        });

        // INITIAL LOAD
        loadBookings();
        loadPayments();
    }

    // LOAD ACTIVE BOOKINGS
    private void loadBookings() {

        bookingCombo.removeAllItems();

        payButton.setEnabled(false);

        String sql =
            "SELECT booking_id FROM Bookings " +
            "WHERE booking_status <> 'Cancelled' " +
            "ORDER BY booking_id";

        try (
            Connection con = DatabaseConnection.getConnection();
            PreparedStatement ps = con.prepareStatement(sql);
            ResultSet rs = ps.executeQuery()
        ) {

            while (rs.next()) {

                bookingCombo.addItem(
                    rs.getInt("booking_id")
                );
            }

            if (bookingCombo.getItemCount() == 0) {

                customerLabel.setText("No active bookings");
                amountLabel.setText("₹ 0.00");

                payButton.setEnabled(false);

            } else {

                bookingCombo.setSelectedIndex(0);
                loadBookingDetails();
            }

        } catch (SQLException e) {

            showError(
                "Unable to load bookings: " + e.getMessage()
            );
        }
    }

    // LOAD CUSTOMER AND AMOUNT
    private void loadBookingDetails() {

        Integer bookingId =
            (Integer) bookingCombo.getSelectedItem();

        if (bookingId == null) {

            customerLabel.setText("Select Booking");
            amountLabel.setText("₹ 0.00");

            payButton.setEnabled(false);

            return;
        }

        String sql =
            "SELECT c.customer_name, b.total_amount, " +
            "b.booking_status, p.payment_status " +
            "FROM Bookings b " +
            "JOIN Customers c ON b.customer_id = c.customer_id " +
            "LEFT JOIN Payments p ON b.booking_id = p.booking_id " +
            "WHERE b.booking_id = ?";

        try (
            Connection con = DatabaseConnection.getConnection();
            PreparedStatement ps = con.prepareStatement(sql)
        ) {

            ps.setInt(1, bookingId);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {

                    customerLabel.setText(
                        rs.getString("customer_name")
                    );

                    amountLabel.setText(
                        "₹ " + String.format(
                            "%.2f",
                            rs.getDouble("total_amount")
                        )
                    );

                    String bookingStatus =
                        rs.getString("booking_status");

                    String paymentStatus =
                        rs.getString("payment_status");

                    if ("Cancelled".equalsIgnoreCase(bookingStatus)) {

                        payButton.setEnabled(false);

                    } else if ("Paid".equalsIgnoreCase(paymentStatus)) {

                        payButton.setEnabled(false);

                    } else {

                        payButton.setEnabled(true);
                    }

                } else {

                    customerLabel.setText("Booking not found");
                    amountLabel.setText("₹ 0.00");

                    payButton.setEnabled(false);
                }
            }

        } catch (SQLException e) {

            payButton.setEnabled(false);

            showError(
                "Unable to load booking details: " + e.getMessage()
            );
        }
    }

    // MAKE PAYMENT
    private void makePayment() {

        Integer bookingId =
            (Integer) bookingCombo.getSelectedItem();

        if (bookingId == null) {

            showError("Please select a booking!");
            return;
        }

        String method =
            (String) methodCombo.getSelectedItem();

        if (method == null || method.trim().isEmpty()) {

            showError("Please select a payment method!");
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(
            this,
            "Confirm payment for Booking ID: " + bookingId +
            "\nAmount: " + amountLabel.getText() +
            "\nPayment Method: " + method,
            "Confirm Payment",
            JOptionPane.YES_NO_OPTION
        );

        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        String checkSql =
            "SELECT b.total_amount, b.booking_status, " +
            "p.payment_status " +
            "FROM Bookings b " +
            "LEFT JOIN Payments p ON b.booking_id = p.booking_id " +
            "WHERE b.booking_id = ?";

        String insertSql =
            "INSERT INTO Payments " +
            "(booking_id, amount, payment_method, payment_status) " +
            "VALUES (?, ?, ?, 'Paid')";

        try (Connection con = DatabaseConnection.getConnection()) {

            con.setAutoCommit(false);

            try {

                double amount;

                // CHECK BOOKING AND PAYMENT STATUS
                try (
                    PreparedStatement ps =
                        con.prepareStatement(checkSql)
                ) {

                    ps.setInt(1, bookingId);

                    try (ResultSet rs = ps.executeQuery()) {

                        if (!rs.next()) {

                            throw new SQLException(
                                "Booking not found!"
                            );
                        }

                        if ("Cancelled".equalsIgnoreCase(
                                rs.getString("booking_status"))) {

                            throw new SQLException(
                                "Cannot pay for a cancelled booking!"
                            );
                        }

                        if ("Paid".equalsIgnoreCase(
                                rs.getString("payment_status"))) {

                            throw new SQLException(
                                "Payment already completed!"
                            );
                        }

                        amount = rs.getDouble("total_amount");
                    }
                }

                // INSERT PAYMENT
                try (
                    PreparedStatement ps =
                        con.prepareStatement(insertSql)
                ) {

                    ps.setInt(1, bookingId);
                    ps.setDouble(2, amount);
                    ps.setString(3, method);

                    ps.executeUpdate();
                }

                // COMMIT TRANSACTION
                con.commit();

                JOptionPane.showMessageDialog(
                    this,
                    """
                    Payment Successful!

                    Booking ID: %d
                    Amount Paid: ₹ %.2f
                    Payment Method: %s
                    Status: Paid
                    """.formatted(bookingId, amount, method),
                    "Payment Confirmation",
                    JOptionPane.INFORMATION_MESSAGE
                );

                // REFRESH DATA
                loadBookings();
                loadPayments();

            } catch (SQLException e) {

                con.rollback();

                throw e;

            } finally {

                con.setAutoCommit(true);
            }

        } catch (SQLException e) {

            showError(
                "Payment failed: " + e.getMessage()
            );
        }
    }

    // LOAD PAYMENT HISTORY
    private void loadPayments() {

        tableModel.setRowCount(0);

        String sql =
            "SELECT p.payment_id, p.booking_id, c.customer_name, " +
            "p.amount, p.payment_method, p.payment_status, " +
            "p.payment_date " +
            "FROM Payments p " +
            "JOIN Bookings b ON p.booking_id = b.booking_id " +
            "JOIN Customers c ON b.customer_id = c.customer_id " +
            "ORDER BY p.payment_id DESC";

        try (
            Connection con = DatabaseConnection.getConnection();
            PreparedStatement ps = con.prepareStatement(sql);
            ResultSet rs = ps.executeQuery()
        ) {

            while (rs.next()) {

                tableModel.addRow(new Object[]{

                    rs.getInt("payment_id"),

                    rs.getInt("booking_id"),

                    rs.getString("customer_name"),

                    rs.getDouble("amount"),

                    rs.getString("payment_method"),

                    rs.getString("payment_status"),

                    rs.getTimestamp("payment_date")
                });
            }

        } catch (SQLException e) {

            showError(
                "Unable to load payments: " + e.getMessage()
            );
        }
    }

    // ERROR MESSAGE
    private void showError(String message) {

        JOptionPane.showMessageDialog(
            this,
            message,
            "Payment Error",
            JOptionPane.ERROR_MESSAGE
        );
    }
}