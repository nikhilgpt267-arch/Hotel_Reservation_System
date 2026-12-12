package gui;

import model.DatabaseConnection;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

public class RoomPanel extends JPanel {

    private JTextField roomNumberField;
    private JTextField roomTypeField;
    private JTextField priceField;
    private JTextField searchField;

    private JComboBox<String> statusBox;

    private JTable roomTable;
    private DefaultTableModel tableModel;

    private int selectedRoomId = -1;

    public RoomPanel() {

        setLayout(new BorderLayout(15, 15));
        setBackground(new Color(241, 245, 249));

        // HEADING
        JLabel heading = new JLabel("Room Management");

        heading.setFont(new Font("Arial", Font.BOLD, 30));
        heading.setBorder(
            BorderFactory.createEmptyBorder(25, 25, 15, 10)
        );

        add(heading, BorderLayout.NORTH);

        // MAIN PANEL
        JPanel mainPanel = new JPanel(new BorderLayout(10, 15));
        mainPanel.setBackground(new Color(241, 245, 249));
        mainPanel.setBorder(
            BorderFactory.createEmptyBorder(10, 25, 25, 25)
        );

        // FORM PANEL
        JPanel formPanel = new JPanel(new GridLayout(2, 4, 12, 8));
        formPanel.setBackground(new Color(241, 245, 249));

        roomNumberField = new JTextField();
        roomTypeField = new JTextField();
        priceField = new JTextField();

        statusBox = new JComboBox<>(
            new String[]{"Available", "Booked"}
        );

        formPanel.add(createField("Room Number", roomNumberField));
        formPanel.add(createField("Room Type", roomTypeField));
        formPanel.add(createField("Price Per Night", priceField));
        formPanel.add(createField("Room Status", statusBox));

        // BUTTON PANEL
        JPanel buttonPanel = new JPanel(
            new FlowLayout(FlowLayout.LEFT, 10, 10)
        );

        buttonPanel.setBackground(new Color(241, 245, 249));

        JButton addButton = createButton("Add Room");
        JButton updateButton = createButton("Update Selected");
        JButton deleteButton = createButton("Delete Selected");
        JButton refreshButton = createButton("Refresh");

        buttonPanel.add(addButton);
        buttonPanel.add(updateButton);
        buttonPanel.add(deleteButton);
        buttonPanel.add(refreshButton);

        // SEARCH PANEL
        JPanel searchPanel = new JPanel(
            new FlowLayout(FlowLayout.LEFT, 10, 10)
        );

        searchPanel.setBackground(new Color(241, 245, 249));

        searchField = new JTextField(22);

        JButton searchButton = createButton("Search");
        JButton showAllButton = createButton("Show All");

        searchPanel.add(new JLabel("Search Room:"));
        searchPanel.add(searchField);
        searchPanel.add(searchButton);
        searchPanel.add(showAllButton);

        // TOP SECTION
        JPanel topPanel = new JPanel(new BorderLayout());

        topPanel.setBackground(new Color(241, 245, 249));
        topPanel.add(formPanel, BorderLayout.NORTH);
        topPanel.add(buttonPanel, BorderLayout.CENTER);
        topPanel.add(searchPanel, BorderLayout.SOUTH);

        mainPanel.add(topPanel, BorderLayout.NORTH);

        // TABLE
        tableModel = new DefaultTableModel(
            new String[]{
                "Room ID",
                "Room Number",
                "Room Type",
                "Price",
                "Status"
            }, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        roomTable = new JTable(tableModel);

        roomTable.setRowHeight(28);
        roomTable.setFont(new Font("Arial", Font.PLAIN, 14));

        roomTable.getTableHeader().setFont(
            new Font("Arial", Font.BOLD, 14)
        );

        JScrollPane scrollPane = new JScrollPane(roomTable);

        mainPanel.add(scrollPane, BorderLayout.CENTER);

        add(mainPanel, BorderLayout.CENTER);

        // BUTTON ACTIONS

        addButton.addActionListener(e -> addRoom());

        updateButton.addActionListener(e -> updateRoom());

        deleteButton.addActionListener(e -> deleteRoom());

        refreshButton.addActionListener(e -> loadRooms(""));

        searchButton.addActionListener(e ->
            loadRooms(searchField.getText().trim())
        );

        showAllButton.addActionListener(e -> {
            searchField.setText("");
            loadRooms("");
        });

        // SELECT TABLE ROW
        roomTable.getSelectionModel().addListSelectionListener(e -> {

            if (!e.getValueIsAdjusting()) {

                int row = roomTable.getSelectedRow();

                if (row >= 0) {

                    selectedRoomId = Integer.parseInt(
                        tableModel.getValueAt(row, 0).toString()
                    );

                    roomNumberField.setText(
                        tableModel.getValueAt(row, 1).toString()
                    );

                    roomTypeField.setText(
                        tableModel.getValueAt(row, 2).toString()
                    );

                    priceField.setText(
                        tableModel.getValueAt(row, 3).toString()
                    );

                    statusBox.setSelectedItem(
                        tableModel.getValueAt(row, 4).toString()
                    );
                }
            }
        });

        // LOAD ROOMS WHEN PAGE OPENS
        loadRooms("");
    }


    // CREATE FORM FIELD
    private JPanel createField(String label, JComponent component) {

        JPanel panel = new JPanel(new BorderLayout(5, 5));

        panel.setBackground(new Color(241, 245, 249));

        JLabel fieldLabel = new JLabel(label);

        fieldLabel.setFont(
            new Font("Arial", Font.BOLD, 13)
        );

        panel.add(fieldLabel, BorderLayout.NORTH);
        panel.add(component, BorderLayout.CENTER);

        return panel;
    }


    // CREATE BUTTON
    private JButton createButton(String text) {

        JButton button = new JButton(text);

        button.setBackground(new Color(51, 65, 85));
        button.setForeground(Color.WHITE);

        button.setFocusPainted(false);

        button.setFont(
            new Font("Arial", Font.BOLD, 13)
        );

        button.setCursor(
            new Cursor(Cursor.HAND_CURSOR)
        );

        return button;
    }


    // ADD ROOM
    private void addRoom() {

        try {

            int roomNumber = Integer.parseInt(
                roomNumberField.getText().trim()
            );

            String roomType = roomTypeField.getText().trim();

            double price = Double.parseDouble(
                priceField.getText().trim()
            );

            if (roomNumber <= 0 || roomType.isEmpty() || price <= 0) {

                JOptionPane.showMessageDialog(
                    this,
                    "Enter valid room details!"
                );

                return;
            }

            String query =
                "INSERT INTO Rooms " +
                "(room_number, room_type, price, status) " +
                "VALUES (?, ?, ?, ?)";

            try (
                Connection connection = DatabaseConnection.getConnection();
                PreparedStatement statement =
                    connection.prepareStatement(query)
            ) {

                statement.setInt(1, roomNumber);
                statement.setString(2, roomType);
                statement.setDouble(3, price);
                statement.setString(4, "Available");

                statement.executeUpdate();

                JOptionPane.showMessageDialog(
                    this,
                    "Room added successfully!"
                );

                clearFields();
                loadRooms("");
            }

        } catch (NumberFormatException e) {

            JOptionPane.showMessageDialog(
                this,
                "Room number and price must be valid numbers!"
            );

        } catch (SQLException e) {

            JOptionPane.showMessageDialog(
                this,
                "Error adding room: " + e.getMessage()
            );
        }
    }


    // LOAD AND SEARCH ROOMS
    private void loadRooms(String keyword) {

        tableModel.setRowCount(0);

        String query =
            "SELECT * FROM Rooms " +
            "WHERE CAST(room_number AS CHAR) LIKE ? " +
            "OR room_type LIKE ? " +
            "OR status LIKE ? " +
            "ORDER BY room_id";

        try (
            Connection connection = DatabaseConnection.getConnection();
            PreparedStatement statement =
                connection.prepareStatement(query)
        ) {

            String value = "%" + keyword + "%";

            statement.setString(1, value);
            statement.setString(2, value);
            statement.setString(3, value);

            try (ResultSet result = statement.executeQuery()) {

                while (result.next()) {

                    tableModel.addRow(new Object[]{

                        result.getInt("room_id"),
                        result.getInt("room_number"),
                        result.getString("room_type"),
                        result.getDouble("price"),
                        result.getString("status")

                    });
                }
            }

        } catch (SQLException e) {

            JOptionPane.showMessageDialog(
                this,
                "Error loading rooms: " + e.getMessage()
            );
        }

        selectedRoomId = -1;
    }


    // UPDATE ROOM
    private void updateRoom() {

        if (selectedRoomId == -1) {

            JOptionPane.showMessageDialog(
                this,
                "Please select a room from the table first!"
            );

            return;
        }

        try {

            int roomNumber = Integer.parseInt(
                roomNumberField.getText().trim()
            );

            String roomType = roomTypeField.getText().trim();

            double price = Double.parseDouble(
                priceField.getText().trim()
            );

            String status = statusBox.getSelectedItem().toString();

            if (roomNumber <= 0 || roomType.isEmpty() || price <= 0) {

                JOptionPane.showMessageDialog(
                    this,
                    "Enter valid room details!"
                );

                return;
            }

            String query =
                "UPDATE Rooms SET room_number = ?, " +
                "room_type = ?, price = ?, status = ? " +
                "WHERE room_id = ?";

            try (
                Connection connection = DatabaseConnection.getConnection();
                PreparedStatement statement =
                    connection.prepareStatement(query)
            ) {

                statement.setInt(1, roomNumber);
                statement.setString(2, roomType);
                statement.setDouble(3, price);
                statement.setString(4, status);
                statement.setInt(5, selectedRoomId);

                int rows = statement.executeUpdate();

                if (rows > 0) {

                    JOptionPane.showMessageDialog(
                        this,
                        "Room updated successfully!"
                    );

                    clearFields();
                    loadRooms("");
                }
            }

        } catch (NumberFormatException e) {

            JOptionPane.showMessageDialog(
                this,
                "Enter valid numeric values!"
            );

        } catch (SQLException e) {

            JOptionPane.showMessageDialog(
                this,
                "Error updating room: " + e.getMessage()
            );
        }
    }


    // DELETE ROOM
    private void deleteRoom() {

        if (selectedRoomId == -1) {

            JOptionPane.showMessageDialog(
                this,
                "Please select a room from the table first!"
            );

            return;
        }

        int confirmation = JOptionPane.showConfirmDialog(
            this,
            "Are you sure you want to delete this room?",
            "Confirm Deletion",
            JOptionPane.YES_NO_OPTION
        );

        if (confirmation != JOptionPane.YES_OPTION) {
            return;
        }

        String checkQuery =
            "SELECT COUNT(*) FROM Bookings WHERE room_id = ?";

        String deleteQuery =
            "DELETE FROM Rooms WHERE room_id = ?";

        try (
            Connection connection = DatabaseConnection.getConnection()
        ) {

            try (
                PreparedStatement check =
                    connection.prepareStatement(checkQuery)
            ) {

                check.setInt(1, selectedRoomId);

                try (ResultSet result = check.executeQuery()) {

                    result.next();

                    if (result.getInt(1) > 0) {

                        JOptionPane.showMessageDialog(
                            this,
                            "Cannot delete room! Booking records exist."
                        );

                        return;
                    }
                }
            }

            try (
                PreparedStatement statement =
                    connection.prepareStatement(deleteQuery)
            ) {

                statement.setInt(1, selectedRoomId);

                statement.executeUpdate();

                JOptionPane.showMessageDialog(
                    this,
                    "Room deleted successfully!"
                );

                clearFields();
                loadRooms("");
            }

        } catch (SQLException e) {

            JOptionPane.showMessageDialog(
                this,
                "Error deleting room: " + e.getMessage()
            );
        }
    }


    // CLEAR INPUT FIELDS
    private void clearFields() {

        roomNumberField.setText("");
        roomTypeField.setText("");
        priceField.setText("");

        statusBox.setSelectedIndex(0);

        roomTable.clearSelection();

        selectedRoomId = -1;
    }
}