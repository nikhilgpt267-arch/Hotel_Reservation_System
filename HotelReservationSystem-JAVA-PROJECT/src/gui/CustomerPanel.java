package gui;

import model.DatabaseConnection;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class CustomerPanel extends JPanel {

    private JTextField idField, nameField, phoneField, emailField, searchField;
    private JTable customerTable;
    private DefaultTableModel tableModel;

    public CustomerPanel() {

        setLayout(new BorderLayout(15, 15));
        setBackground(new Color(241, 245, 249));

        // HEADING
        JLabel heading = new JLabel("Customer Management");

        heading.setFont(new Font("Arial", Font.BOLD, 28));
        heading.setBorder(
            BorderFactory.createEmptyBorder(20, 20, 10, 20)
        );

        add(heading, BorderLayout.NORTH);

        // MAIN PANEL
        JPanel mainPanel = new JPanel(new BorderLayout(15, 15));
        mainPanel.setBackground(new Color(241, 245, 249));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(10, 20, 20, 20));

        // FORM
        JPanel formPanel = new JPanel(new GridLayout(5, 2, 10, 10));
        formPanel.setBackground(Color.WHITE);
        formPanel.setBorder(
            BorderFactory.createTitledBorder("Customer Details")
        );

        idField = new JTextField();
        nameField = new JTextField();
        phoneField = new JTextField();
        emailField = new JTextField();
        searchField = new JTextField();

        idField.setEditable(false);

        formPanel.add(new JLabel("Customer ID:"));
        formPanel.add(idField);

        formPanel.add(new JLabel("Customer Name:"));
        formPanel.add(nameField);

        formPanel.add(new JLabel("Phone Number:"));
        formPanel.add(phoneField);

        formPanel.add(new JLabel("Email:"));
        formPanel.add(emailField);

        formPanel.add(new JLabel("Search:"));
        formPanel.add(searchField);

        mainPanel.add(formPanel, BorderLayout.NORTH);

        // TABLE
        tableModel = new DefaultTableModel(
            new String[]{"ID", "Name", "Phone", "Email"}, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        customerTable = new JTable(tableModel);

        customerTable.setRowHeight(28);
        customerTable.setSelectionMode(
            ListSelectionModel.SINGLE_SELECTION
        );

        JScrollPane scrollPane = new JScrollPane(customerTable);

        mainPanel.add(scrollPane, BorderLayout.CENTER);

        // BUTTONS
        JPanel buttonPanel = new JPanel(
            new FlowLayout(FlowLayout.CENTER, 12, 10)
        );

        buttonPanel.setBackground(new Color(241, 245, 249));

        JButton addButton = new JButton("Add Customer");
        JButton updateButton = new JButton("Update Customer");
        JButton deleteButton = new JButton("Delete Customer");
        JButton searchButton = new JButton("Search");
        JButton refreshButton = new JButton("Refresh");
        JButton clearButton = new JButton("Clear");

        buttonPanel.add(addButton);
        buttonPanel.add(updateButton);
        buttonPanel.add(deleteButton);
        buttonPanel.add(searchButton);
        buttonPanel.add(refreshButton);
        buttonPanel.add(clearButton);

        mainPanel.add(buttonPanel, BorderLayout.SOUTH);

        add(mainPanel, BorderLayout.CENTER);

        // BUTTON ACTIONS
        addButton.addActionListener(e -> addCustomer());

        updateButton.addActionListener(e -> updateCustomer());

        deleteButton.addActionListener(e -> deleteCustomer());

        searchButton.addActionListener(e -> searchCustomer());

        refreshButton.addActionListener(e -> loadCustomers());

        clearButton.addActionListener(e -> clearFields());

        // SELECT TABLE ROW
        customerTable.getSelectionModel().addListSelectionListener(e -> {

            if (!e.getValueIsAdjusting()) {

                int row = customerTable.getSelectedRow();

                if (row >= 0) {

                    idField.setText(
                        tableModel.getValueAt(row, 0).toString()
                    );

                    nameField.setText(
                        tableModel.getValueAt(row, 1).toString()
                    );

                    phoneField.setText(
                        tableModel.getValueAt(row, 2).toString()
                    );

                    Object email = tableModel.getValueAt(row, 3);

                    emailField.setText(
                        email == null ? "" : email.toString()
                    );
                }
            }
        });

        loadCustomers();
    }

    // LOAD CUSTOMERS
    private void loadCustomers() {

        tableModel.setRowCount(0);

        String query = "SELECT * FROM Customers";

        try (
            Connection con = DatabaseConnection.getConnection();
            PreparedStatement ps = con.prepareStatement(query);
            ResultSet rs = ps.executeQuery()
        ) {

            while (rs.next()) {

                tableModel.addRow(new Object[]{
                    rs.getInt("customer_id"),
                    rs.getString("customer_name"),
                    rs.getString("phone"),
                    rs.getString("email")
                });
            }

        } catch (SQLException e) {

            showError(e);
        }
    }

    // ADD CUSTOMER
    private void addCustomer() {

        String name = nameField.getText().trim();
        String phone = phoneField.getText().trim();
        String email = emailField.getText().trim();

        if (name.isEmpty() || phone.isEmpty()) {

            JOptionPane.showMessageDialog(
                this,
                "Name and phone number are required!"
            );

            return;
        }

        String query =
            "INSERT INTO Customers (customer_name, phone, email) "
            + "VALUES (?, ?, ?)";

        try (
            Connection con = DatabaseConnection.getConnection();
            PreparedStatement ps = con.prepareStatement(query)
        ) {

            ps.setString(1, name);
            ps.setString(2, phone);

            if (email.isEmpty()) {
                ps.setNull(3, java.sql.Types.VARCHAR);
            } else {
                ps.setString(3, email);
            }

            ps.executeUpdate();

            JOptionPane.showMessageDialog(
                this,
                "Customer added successfully!"
            );

            clearFields();
            loadCustomers();

        } catch (SQLException e) {

            showError(e);
        }
    }

    // UPDATE CUSTOMER
    private void updateCustomer() {

        if (idField.getText().isEmpty()) {

            JOptionPane.showMessageDialog(
                this,
                "Please select a customer from the table!"
            );

            return;
        }

        String query =
            "UPDATE Customers SET customer_name=?, phone=?, email=? "
            + "WHERE customer_id=?";

        try (
            Connection con = DatabaseConnection.getConnection();
            PreparedStatement ps = con.prepareStatement(query)
        ) {

            ps.setString(1, nameField.getText().trim());
            ps.setString(2, phoneField.getText().trim());

            String email = emailField.getText().trim();

            if (email.isEmpty()) {
                ps.setNull(3, java.sql.Types.VARCHAR);
            } else {
                ps.setString(3, email);
            }

            ps.setInt(4, Integer.parseInt(idField.getText()));

            int rows = ps.executeUpdate();

            if (rows > 0) {

                JOptionPane.showMessageDialog(
                    this,
                    "Customer updated successfully!"
                );

                clearFields();
                loadCustomers();

            }

        } catch (SQLException | NumberFormatException e) {

            showError(e);
        }
    }

    // DELETE CUSTOMER
    private void deleteCustomer() {

        if (idField.getText().isEmpty()) {

            JOptionPane.showMessageDialog(
                this,
                "Please select a customer!"
            );

            return;
        }

        int confirm = JOptionPane.showConfirmDialog(
            this,
            "Are you sure you want to delete this customer?",
            "Confirm Delete",
            JOptionPane.YES_NO_OPTION
        );

        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        String query =
            "DELETE FROM Customers WHERE customer_id=?";

        try (
            Connection con = DatabaseConnection.getConnection();
            PreparedStatement ps = con.prepareStatement(query)
        ) {

            ps.setInt(1, Integer.parseInt(idField.getText()));

            ps.executeUpdate();

            JOptionPane.showMessageDialog(
                this,
                "Customer deleted successfully!"
            );

            clearFields();
            loadCustomers();

        } catch (SQLException e) {

            showError(e);
        }
    }

    // SEARCH CUSTOMER
    private void searchCustomer() {

        tableModel.setRowCount(0);

        String keyword = searchField.getText().trim();

        String query =
            "SELECT * FROM Customers "
            + "WHERE customer_name LIKE ? "
            + "OR phone LIKE ? "
            + "OR email LIKE ?";

        try (
            Connection con = DatabaseConnection.getConnection();
            PreparedStatement ps = con.prepareStatement(query)
        ) {

            ps.setString(1, "%" + keyword + "%");
            ps.setString(2, "%" + keyword + "%");
            ps.setString(3, "%" + keyword + "%");

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    tableModel.addRow(new Object[]{
                        rs.getInt("customer_id"),
                        rs.getString("customer_name"),
                        rs.getString("phone"),
                        rs.getString("email")
                    });
                }
            }

        } catch (SQLException e) {

            showError(e);
        }
    }

    // CLEAR FIELDS
    private void clearFields() {

        idField.setText("");
        nameField.setText("");
        phoneField.setText("");
        emailField.setText("");
        searchField.setText("");

        customerTable.clearSelection();
    }

    // ERROR MESSAGE
    private void showError(Exception e) {

        JOptionPane.showMessageDialog(
            this,
            e.getMessage(),
            "Database Error",
            JOptionPane.ERROR_MESSAGE
        );
    }
}