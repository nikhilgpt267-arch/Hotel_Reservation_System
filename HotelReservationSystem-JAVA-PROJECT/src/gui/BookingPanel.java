package gui;

import java.awt.*;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import model.BookingDAO;

public class BookingPanel extends JPanel {

    private JTextField customerIdField;
    private JTextField roomIdField;
    private JTextField checkInField;
    private JTextField checkOutField;
    private JTextField searchField;

    private final JTable bookingTable;
    private final DefaultTableModel tableModel;

    private BookingDAO bookingDAO;

    public BookingPanel() {

        bookingDAO = new BookingDAO();

        setLayout(new BorderLayout(10, 10));
        setBackground(new Color(241, 245, 249));

        // ================= HEADING =================

        JLabel heading = new JLabel("Booking Management");

        heading.setFont(new Font("Arial", Font.BOLD, 28));

        heading.setBorder(
            BorderFactory.createEmptyBorder(15, 20, 10, 10)
        );

        add(heading, BorderLayout.NORTH);

        // ================= MAIN PANEL =================

        JPanel mainPanel = new JPanel(new BorderLayout(10, 12));

        mainPanel.setBackground(new Color(241, 245, 249));

        mainPanel.setBorder(
            BorderFactory.createEmptyBorder(5, 20, 15, 20)
        );

        // ================= BOOKING FORM =================

        JPanel formPanel = new JPanel(new GridLayout(1, 4, 12, 5));

        formPanel.setBackground(Color.WHITE);

        formPanel.setBorder(
            BorderFactory.createTitledBorder("Create New Booking")
        );

        customerIdField = new JTextField();
        roomIdField = new JTextField();
        checkInField = new JTextField();
        checkOutField = new JTextField();

        formPanel.add(
            createFieldPanel("Customer ID", customerIdField)
        );

        formPanel.add(
            createFieldPanel("Room ID", roomIdField)
        );

        formPanel.add(
            createFieldPanel("Check-in (YYYY-MM-DD)", checkInField)
        );

        formPanel.add(
            createFieldPanel("Check-out (YYYY-MM-DD)", checkOutField)
        );

        // Form buttons

        JButton createButton = new JButton("Create Booking");
        JButton clearButton = new JButton("Clear Form");

        JPanel formButtonPanel = new JPanel(
            new FlowLayout(FlowLayout.RIGHT)
        );

        formButtonPanel.setBackground(Color.WHITE);

        formButtonPanel.add(createButton);
        formButtonPanel.add(clearButton);

        JPanel topPanel = new JPanel(new BorderLayout(5, 5));

        topPanel.setBackground(new Color(241, 245, 249));

        topPanel.add(formPanel, BorderLayout.CENTER);
        topPanel.add(formButtonPanel, BorderLayout.SOUTH);

        mainPanel.add(topPanel, BorderLayout.NORTH);

        // ================= BOOKING TABLE =================

        String[] columns = {
            "Booking ID",
            "Customer",
            "Room Number",
            "Check In",
            "Check Out",
            "Amount",
            "Status"
        };

        tableModel = new DefaultTableModel(columns, 0) {

            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        bookingTable = new JTable(tableModel);

        bookingTable.setRowHeight(28);

        bookingTable.setFont(
            new Font("Arial", Font.PLAIN, 13)
        );

        bookingTable.getTableHeader().setFont(
            new Font("Arial", Font.BOLD, 13)
        );

        bookingTable.setSelectionMode(
            ListSelectionModel.SINGLE_SELECTION
        );

        JScrollPane scrollPane = new JScrollPane(bookingTable);

        scrollPane.setBorder(
            BorderFactory.createTitledBorder("Booking Records")
        );

        mainPanel.add(scrollPane, BorderLayout.CENTER);

        // ================= SEARCH PANEL =================

        JPanel searchPanel = new JPanel(
            new FlowLayout(FlowLayout.LEFT, 10, 8)
        );

        searchPanel.setBackground(Color.WHITE);

        searchPanel.setBorder(
            BorderFactory.createTitledBorder("Search Bookings")
        );

        searchField = new JTextField(18);

        JButton searchButton = new JButton("Search");
        JButton showAllButton = new JButton("Show All");

        searchPanel.add(new JLabel("Booking ID / Customer Name:"));
        searchPanel.add(searchField);
        searchPanel.add(searchButton);
        searchPanel.add(showAllButton);

        // ================= BOTTOM BUTTON PANEL =================

        JButton refreshButton = new JButton("Refresh Bookings");

        JButton cancelButton = new JButton("Cancel Selected Booking");

        JPanel actionPanel = new JPanel(
            new FlowLayout(FlowLayout.RIGHT, 10, 8)
        );

        actionPanel.setBackground(new Color(241, 245, 249));

        actionPanel.add(refreshButton);
        actionPanel.add(cancelButton);

        JPanel bottomPanel = new JPanel(new BorderLayout());

        bottomPanel.setBackground(new Color(241, 245, 249));

        bottomPanel.add(searchPanel, BorderLayout.CENTER);
        bottomPanel.add(actionPanel, BorderLayout.SOUTH);

        mainPanel.add(bottomPanel, BorderLayout.SOUTH);

        add(mainPanel, BorderLayout.CENTER);

        // ================= BUTTON ACTIONS =================

        createButton.addActionListener(e -> createBooking());

        clearButton.addActionListener(e -> clearFields());

        searchButton.addActionListener(e -> searchBookings());

        showAllButton.addActionListener(e -> {
            searchField.setText("");
            loadBookings();
        });

        refreshButton.addActionListener(e -> loadBookings());

        cancelButton.addActionListener(e -> cancelBooking());

        searchField.addActionListener(e -> searchBookings());

        // Load bookings when panel opens

        loadBookings();
    }

    // ================= FIELD PANEL =================

    private JPanel createFieldPanel(String label, JTextField field) {

        JPanel panel = new JPanel(new BorderLayout(5, 5));

        panel.setBackground(Color.WHITE);

        JLabel title = new JLabel(label);

        title.setFont(
            new Font("Arial", Font.BOLD, 12)
        );

        panel.add(title, BorderLayout.NORTH);
        panel.add(field, BorderLayout.CENTER);

        return panel;
    }

    // ================= CREATE BOOKING =================

    private void createBooking() {

        try {

            int customerId = Integer.parseInt(
                customerIdField.getText().trim()
            );

            int roomId = Integer.parseInt(
                roomIdField.getText().trim()
            );

            LocalDate checkIn = LocalDate.parse(
                checkInField.getText().trim()
            );

            LocalDate checkOut = LocalDate.parse(
                checkOutField.getText().trim()
            );

            int bookingId = bookingDAO.createBooking(
                customerId,
                roomId,
                checkIn,
                checkOut
            );

            JOptionPane.showMessageDialog(
                this,
                "Booking created successfully!\nBooking ID: " + bookingId,
                "Success",
                JOptionPane.INFORMATION_MESSAGE
            );

            clearFields();

            loadBookings();

        } catch (NumberFormatException e) {

            showError("Customer ID and Room ID must be valid numbers!");

        } catch (DateTimeParseException e) {

            showError("Enter dates in YYYY-MM-DD format!");

        } catch (IllegalArgumentException e) {

            showError(e.getMessage());

        } catch (SQLException e) {

            showError("Booking failed: " + e.getMessage());
        }
    }

    // ================= LOAD ALL BOOKINGS =================

    private void loadBookings() {

        try {

            List<Object[]> bookings = bookingDAO.getAllBookings();

            tableModel.setRowCount(0);

            for (Object[] booking : bookings) {
                tableModel.addRow(booking);
            }

        } catch (SQLException e) {

            showError("Error loading bookings: " + e.getMessage());
        }
    }

    // ================= SEARCH BOOKINGS =================

    private void searchBookings() {

        String keyword = searchField.getText().trim();

        if (keyword.isEmpty()) {

            JOptionPane.showMessageDialog(
                this,
                "Please enter a Booking ID or Customer Name!"
            );

            return;
        }

        try {

            List<Object[]> bookings =
                bookingDAO.searchBookings(keyword);

            tableModel.setRowCount(0);

            for (Object[] booking : bookings) {
                tableModel.addRow(booking);
            }

            if (bookings.isEmpty()) {

                JOptionPane.showMessageDialog(
                    this,
                    "No matching bookings found!"
                );
            }

        } catch (SQLException e) {

            showError("Search error: " + e.getMessage());
        }
    }

    // ================= CANCEL BOOKING =================

    private void cancelBooking() {

        int selectedRow = bookingTable.getSelectedRow();

        if (selectedRow == -1) {

            JOptionPane.showMessageDialog(
                this,
                "Please select a booking to cancel!"
            );

            return;
        }

        int modelRow = bookingTable.convertRowIndexToModel(selectedRow);

        int bookingId = Integer.parseInt(
            tableModel.getValueAt(modelRow, 0).toString()
        );

        int confirm = JOptionPane.showConfirmDialog(
            this,
            "Are you sure you want to cancel Booking ID " + bookingId + "?",
            "Confirm Cancellation",
            JOptionPane.YES_NO_OPTION
        );

        if (confirm == JOptionPane.YES_OPTION) {

            try {

                boolean cancelled = bookingDAO.cancelBooking(bookingId);

                if (cancelled) {

                    JOptionPane.showMessageDialog(
                        this,
                        "Booking cancelled successfully!"
                    );

                } else {

                    JOptionPane.showMessageDialog(
                        this,
                        "Booking not found or already cancelled!"
                    );
                }

                loadBookings();

            } catch (SQLException e) {

                showError(
                    "Error cancelling booking: " + e.getMessage()
                );
            }
        }
    }

    // ================= CLEAR FORM =================

    private void clearFields() {

        customerIdField.setText("");
        roomIdField.setText("");
        checkInField.setText("");
        checkOutField.setText("");

        customerIdField.requestFocus();
    }

    // ================= ERROR MESSAGE =================

    private void showError(String message) {

        JOptionPane.showMessageDialog(
            this,
            message,
            "Error",
            JOptionPane.ERROR_MESSAGE
        );
    }
}