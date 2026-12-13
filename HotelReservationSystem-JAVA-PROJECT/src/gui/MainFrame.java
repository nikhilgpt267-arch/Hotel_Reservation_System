package gui;

import java.awt.*;
import java.sql.*;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import model.DatabaseConnection;

public class MainFrame extends JFrame {

    private final JPanel contentPanel;
    private final CardLayout cardLayout;

    public MainFrame() {

        setTitle("Hotel Reservation Management System");
        setSize(1200, 750);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // SIDEBAR
        JPanel sidebar = new JPanel();
        sidebar.setPreferredSize(new Dimension(230, 700));
        sidebar.setBackground(new Color(30, 41, 59));
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));

        JLabel title = new JLabel("  HOTEL MANAGER");
        title.setForeground(Color.WHITE);
        title.setFont(new Font("Arial", Font.BOLD, 20));
        title.setBorder(
            BorderFactory.createEmptyBorder(30, 10, 35, 10)
        );

        sidebar.add(title);

        addMenuButton(sidebar, "Dashboard", "DASHBOARD");
        addMenuButton(sidebar, "Customers", "CUSTOMERS");
        addMenuButton(sidebar, "Rooms", "ROOMS");
        addMenuButton(sidebar, "Bookings", "BOOKINGS");
        addMenuButton(sidebar, "Payments", "PAYMENTS");

        sidebar.add(Box.createVerticalGlue());

        JButton exitButton = new JButton("Exit Application");
        styleButton(exitButton);
        exitButton.addActionListener(e -> System.exit(0));

        sidebar.add(exitButton);
        sidebar.add(Box.createVerticalStrut(25));

        add(sidebar, BorderLayout.WEST);

        // CONTENT AREA
        cardLayout = new CardLayout();
        contentPanel = new JPanel(cardLayout);

        contentPanel.add(createDashboard(), "DASHBOARD");
        contentPanel.add(createCustomerPage(), "CUSTOMERS");
        contentPanel.add(createRoomPage(), "ROOMS");
        contentPanel.add(createBookingPage(), "BOOKINGS");
        contentPanel.add(createPaymentPage(), "PAYMENTS");

        add(contentPanel, BorderLayout.CENTER);

        cardLayout.show(contentPanel, "DASHBOARD");

        setVisible(true);
    }

    // SIDEBAR BUTTON
    private void addMenuButton(JPanel sidebar, String text, String page) {

        JButton button = new JButton(text);
        styleButton(button);

        button.addActionListener(e -> {
            cardLayout.show(contentPanel, page);
        });

        sidebar.add(button);
    }

    // BUTTON DESIGN
    private void styleButton(JButton button) {

        button.setMaximumSize(new Dimension(210, 45));
        button.setPreferredSize(new Dimension(210, 45));
        button.setBackground(new Color(51, 65, 85));
        button.setForeground(Color.WHITE);
        button.setFont(new Font("Arial", Font.PLAIN, 15));
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setAlignmentX(Component.CENTER_ALIGNMENT);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
    }

    // PAGE HEADING
    private JLabel createHeading(String text) {

        JLabel heading = new JLabel(text);
        heading.setFont(new Font("Arial", Font.BOLD, 28));
        heading.setBorder(
            BorderFactory.createEmptyBorder(25, 25, 20, 10)
        );

        return heading;
    }

    // DASHBOARD
    private JPanel createDashboard() {

        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(new Color(241, 245, 249));

        panel.add(createHeading("Dashboard"), BorderLayout.NORTH);

        JPanel cards = new JPanel(new GridLayout(2, 2, 20, 20));
        cards.setBackground(new Color(241, 245, 249));
        cards.setBorder(
            BorderFactory.createEmptyBorder(30, 30, 30, 30)
        );

        cards.add(createCard("CUSTOMERS", "Manage Customer Details"));
        cards.add(createCard("ROOMS", "Manage Hotel Rooms"));
        cards.add(createCard("BOOKINGS", "Manage Reservations"));
        cards.add(createCard("PAYMENTS", "Manage Payments"));

        panel.add(cards, BorderLayout.CENTER);

        return panel;
    }

    private JPanel createCard(String title, String description) {

        JPanel card = new JPanel(new GridLayout(2, 1));
        card.setBackground(Color.WHITE);

        card.setBorder(
            BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(
                    new Color(203, 213, 225)
                ),
                BorderFactory.createEmptyBorder(20, 20, 20, 20)
            )
        );

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 21));

        JLabel descriptionLabel = new JLabel(description);
        descriptionLabel.setFont(new Font("Arial", Font.PLAIN, 14));

        card.add(titleLabel);
        card.add(descriptionLabel);

        return card;
    }

    // TABLE CREATION
    private JTable createTable(String[] columns) {

        DefaultTableModel model = new DefaultTableModel(columns, 0) {

            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        return new JTable(model);
    }

    private void loadTable(JTable table, String query) {

        DefaultTableModel model =
            (DefaultTableModel) table.getModel();

        model.setRowCount(0);

        try (
            Connection con = DatabaseConnection.getConnection();
            PreparedStatement ps = con.prepareStatement(query);
            ResultSet rs = ps.executeQuery()
        ) {

            ResultSetMetaData meta = rs.getMetaData();
            int columns = meta.getColumnCount();

            while (rs.next()) {

                Object[] row = new Object[columns];

                for (int i = 0; i < columns; i++) {
                    row[i] = rs.getObject(i + 1);
                }

                model.addRow(row);
            }

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(
                this,
                "Database Error: " + e.getMessage()
            );
        }
    }

    // CUSTOMER MANAGEMENT
    // CUSTOMER MANAGEMENT
private JPanel createCustomerPage() {

    JPanel panel = new JPanel(new BorderLayout());
    panel.setBackground(new Color(241, 245, 249));

    panel.add(createHeading("Customer Management"), BorderLayout.NORTH);

    JPanel content = new JPanel(new BorderLayout(10, 10));
    content.setBorder(BorderFactory.createEmptyBorder(10, 25, 25, 25));

    // CUSTOMER TABLE
    JTable table = createTable(new String[]{
        "Customer ID", "Name", "Phone", "Email"
    });

    String query =
        "SELECT customer_id, customer_name, phone, email FROM Customers";

    loadTable(table, query);

    JScrollPane scroll = new JScrollPane(table);

    // INPUT FIELDS
    JTextField name = new JTextField();
    JTextField phone = new JTextField();
    JTextField email = new JTextField();

    // BUTTONS
    JButton add = new JButton("Add Customer");
    JButton update = new JButton("Update");
    JButton delete = new JButton("Delete");
    JButton refresh = new JButton("Refresh");

    // FORM
    JPanel form = new JPanel(new GridLayout(2, 4, 10, 10));

    form.add(new JLabel("Customer Name"));
    form.add(new JLabel("Phone"));
    form.add(new JLabel("Email"));
    form.add(new JLabel("Actions"));

    JPanel actions = new JPanel(new GridLayout(2, 2, 8, 8));

    actions.add(add);
    actions.add(update);
    actions.add(delete);
    actions.add(refresh);

    form.add(name);
    form.add(phone);
    form.add(email);
    form.add(actions);

    // SELECT CUSTOMER AND AUTO-FILL FIELDS
    table.getSelectionModel().addListSelectionListener(e -> {

        if (!e.getValueIsAdjusting()) {

            int row = table.getSelectedRow();

            if (row != -1) {

                int modelRow = table.convertRowIndexToModel(row);

                name.setText(
                    table.getModel().getValueAt(modelRow, 1).toString()
                );

                phone.setText(
                    table.getModel().getValueAt(modelRow, 2).toString()
                );

                Object emailValue =
                    table.getModel().getValueAt(modelRow, 3);

                email.setText(
                    emailValue == null ? "" : emailValue.toString()
                );
            }
        }
    });

    // ADD CUSTOMER
    add.addActionListener(e -> {

        if (name.getText().trim().isEmpty() ||
            phone.getText().trim().isEmpty()) {

            JOptionPane.showMessageDialog(
                this, "Name and phone are required!"
            );
            return;
        }

        String sql =
            "INSERT INTO Customers(customer_name, phone, email) VALUES(?,?,?)";

        try (
            Connection con = DatabaseConnection.getConnection();
            PreparedStatement ps = con.prepareStatement(sql)
        ) {

            ps.setString(1, name.getText().trim());
            ps.setString(2, phone.getText().trim());
            ps.setString(3, email.getText().trim());

            ps.executeUpdate();

            JOptionPane.showMessageDialog(this, "Customer added!");

            loadTable(table, query);

            name.setText("");
            phone.setText("");
            email.setText("");

        } catch (SQLException ex) {

            JOptionPane.showMessageDialog(this, ex.getMessage());
        }
    });

    // UPDATE CUSTOMER
    update.addActionListener(e -> {

        int row = table.getSelectedRow();

        if (row == -1) {
            JOptionPane.showMessageDialog(
                this, "Select a customer first!"
            );
            return;
        }

        int modelRow = table.convertRowIndexToModel(row);
        int id = Integer.parseInt(
            table.getModel().getValueAt(modelRow, 0).toString()
        );

        if (name.getText().trim().isEmpty() ||
            phone.getText().trim().isEmpty()) {

            JOptionPane.showMessageDialog(
                this, "Name and phone are required!"
            );
            return;
        }

        String sql =
            "UPDATE Customers SET customer_name=?, phone=?, email=? WHERE customer_id=?";

        try (
            Connection con = DatabaseConnection.getConnection();
            PreparedStatement ps = con.prepareStatement(sql)
        ) {

            ps.setString(1, name.getText().trim());
            ps.setString(2, phone.getText().trim());
            ps.setString(3, email.getText().trim());
            ps.setInt(4, id);

            ps.executeUpdate();

            JOptionPane.showMessageDialog(this, "Customer updated!");

            loadTable(table, query);

            name.setText("");
            phone.setText("");
            email.setText("");

        } catch (SQLException ex) {

            JOptionPane.showMessageDialog(this, ex.getMessage());
        }
    });

    // DELETE CUSTOMER
    delete.addActionListener(e -> {

        int row = table.getSelectedRow();

        if (row == -1) {
            JOptionPane.showMessageDialog(
                this, "Select a customer first!"
            );
            return;
        }

        int modelRow = table.convertRowIndexToModel(row);
        int id = Integer.parseInt(
            table.getModel().getValueAt(modelRow, 0).toString()
        );

        int confirm = JOptionPane.showConfirmDialog(
            this,
            "Delete selected customer?",
            "Confirm",
            JOptionPane.YES_NO_OPTION
        );

        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        try (
            Connection con = DatabaseConnection.getConnection();
            PreparedStatement ps = con.prepareStatement(
                "DELETE FROM Customers WHERE customer_id=?"
            )
        ) {

            ps.setInt(1, id);
            ps.executeUpdate();

            JOptionPane.showMessageDialog(this, "Customer deleted!");

            loadTable(table, query);

            name.setText("");
            phone.setText("");
            email.setText("");

        } catch (SQLException ex) {

            JOptionPane.showMessageDialog(
                this,
                "Cannot delete customer. Booking records may exist.\n" +
                ex.getMessage()
            );
        }
    });

    // REFRESH
    refresh.addActionListener(e -> {

        loadTable(table, query);

        name.setText("");
        phone.setText("");
        email.setText("");

        table.clearSelection();
    });

    content.add(form, BorderLayout.NORTH);
    content.add(scroll, BorderLayout.CENTER);

    panel.add(content, BorderLayout.CENTER);

    return panel;
}

    // ROOM MANAGEMENT
    private JPanel createRoomPage() {

        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(new Color(241, 245, 249));

        panel.add(createHeading("Room Management"), BorderLayout.NORTH);

        JTable table = createTable(new String[]{
            "Room ID", "Room Number", "Room Type", "Price", "Status"
        });

        loadTable(table,
            "SELECT room_id, room_number, room_type, price, status FROM Rooms");

        JTextField number = new JTextField();
        JTextField type = new JTextField();
        JTextField price = new JTextField();

        JComboBox<String> status = new JComboBox<>(
            new String[]{"Available", "Booked"}
        );

        JButton add = new JButton("Add Room");
        JButton update = new JButton("Update Selected");
        JButton delete = new JButton("Delete Selected");
        JButton refresh = new JButton("Refresh");

        JPanel form = new JPanel(new GridLayout(2, 4, 10, 10));

        form.add(new JLabel("Room Number"));
        form.add(new JLabel("Room Type"));
        form.add(new JLabel("Price"));
        form.add(new JLabel("Status"));

        form.add(number);
        form.add(type);
        form.add(price);
        form.add(status);

        JPanel buttons = new JPanel();

        buttons.add(add);
        buttons.add(update);
        buttons.add(delete);
        buttons.add(refresh);

        JPanel top = new JPanel(new BorderLayout());
        top.add(form, BorderLayout.NORTH);
        top.add(buttons, BorderLayout.SOUTH);

        add.addActionListener(e -> {

            try {

                int roomNumber = Integer.parseInt(number.getText());
                double roomPrice = Double.parseDouble(price.getText());

                if (roomNumber <= 0 || roomPrice <= 0 ||
                    type.getText().trim().isEmpty()) {
                    throw new IllegalArgumentException();
                }

                String sql =
                    "INSERT INTO Rooms(room_number, room_type, price, status) VALUES(?,?,?,?)";

                try (
                    Connection con = DatabaseConnection.getConnection();
                    PreparedStatement ps = con.prepareStatement(sql)
                ) {

                    ps.setInt(1, roomNumber);
                    ps.setString(2, type.getText().trim());
                    ps.setDouble(3, roomPrice);
                    ps.setString(4, (String) status.getSelectedItem());

                    ps.executeUpdate();

                    JOptionPane.showMessageDialog(this, "Room added!");

                    loadTable(table,
                        "SELECT room_id, room_number, room_type, price, status FROM Rooms");
                }

            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Enter valid room number and price!");
            } catch (IllegalArgumentException ex) {
                JOptionPane.showMessageDialog(this, "Enter valid room details!");
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage());
            }
        });

        update.addActionListener(e -> {

            int row = table.getSelectedRow();

            if (row == -1) {
                JOptionPane.showMessageDialog(this, "Select a room first!");
                return;
            }

            try {

                int id = (int) table.getValueAt(row, 0);
                int roomNumber = Integer.parseInt(number.getText());
                double roomPrice = Double.parseDouble(price.getText());

                String sql =
                    "UPDATE Rooms SET room_number=?, room_type=?, price=?, status=? WHERE room_id=?";

                try (
                    Connection con = DatabaseConnection.getConnection();
                    PreparedStatement ps = con.prepareStatement(sql)
                ) {

                    ps.setInt(1, roomNumber);
                    ps.setString(2, type.getText().trim());
                    ps.setDouble(3, roomPrice);
                    ps.setString(4, (String) status.getSelectedItem());
                    ps.setInt(5, id);

                    ps.executeUpdate();

                    JOptionPane.showMessageDialog(this, "Room updated!");

                    loadTable(table,
                        "SELECT room_id, room_number, room_type, price, status FROM Rooms");
                }

            } catch (NumberFormatException | SQLException ex) {
                JOptionPane.showMessageDialog(
                    this,
                    "Update failed: " + ex.getMessage()
                );
            }
        });

        delete.addActionListener(e -> {

            int row = table.getSelectedRow();

            if (row == -1) {
                JOptionPane.showMessageDialog(this, "Select a room first!");
                return;
            }

            int id = (int) table.getValueAt(row, 0);

            int confirm = JOptionPane.showConfirmDialog(
                this, "Delete selected room?",
                "Confirm", JOptionPane.YES_NO_OPTION
            );

            if (confirm != JOptionPane.YES_OPTION) return;

            try (
                Connection con = DatabaseConnection.getConnection();
                PreparedStatement ps = con.prepareStatement(
                    "DELETE FROM Rooms WHERE room_id=?"
                )
            ) {

                ps.setInt(1, id);
                ps.executeUpdate();

                JOptionPane.showMessageDialog(this, "Room deleted!");

                loadTable(table,
                    "SELECT room_id, room_number, room_type, price, status FROM Rooms");

            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(
                    this, "Cannot delete room if booking records exist.\n" +
                    ex.getMessage()
                );
            }
        });

        refresh.addActionListener(e ->
            loadTable(table,
                "SELECT room_id, room_number, room_type, price, status FROM Rooms")
        );

        panel.add(top, BorderLayout.NORTH);
        panel.add(new JScrollPane(table), BorderLayout.CENTER);

        return panel;
    }

    // BOOKING MANAGEMENT
    private JPanel createBookingPage() {
        return new BookingPanel();
    }

    
    // PAYMENT MANAGEMENT
    private JPanel createPaymentPage() {
        return new PaymentPanel();
    }
}