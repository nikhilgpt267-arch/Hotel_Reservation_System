package model;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class CustomerDAO {

    // CREATE: Register a new customer
    public void addCustomer(Customer customer) {

        String query = "INSERT INTO Customers "
                     + "(customer_name, phone, email) "
                     + "VALUES (?, ?, ?)";

        try (
            Connection connection = DatabaseConnection.getConnection();
            PreparedStatement statement = connection.prepareStatement(query)
        ) {

            statement.setString(1, customer.getName());
            statement.setString(2, customer.getPhone());

            if (customer.getEmail() == null ||
                customer.getEmail().trim().isEmpty() ||
                customer.getEmail().equalsIgnoreCase("Not Provided")) {

                statement.setNull(3, java.sql.Types.VARCHAR);

            } else {
                statement.setString(3, customer.getEmail());
            }

            int rows = statement.executeUpdate();

            if (rows > 0) {
                System.out.println("Customer registered successfully!");
            }

        } catch (SQLException e) {
            System.out.println("Error registering customer: " + e.getMessage());
        }
    }


    // READ: Display all customers
    public void displayAllCustomers() {

        String query = "SELECT * FROM Customers";

        try (
            Connection connection = DatabaseConnection.getConnection();
            PreparedStatement statement = connection.prepareStatement(query);
            ResultSet result = statement.executeQuery()
        ) {

            System.out.println("\n--- ALL REGISTERED CUSTOMERS ---");

            boolean found = false;

            while (result.next()) {

                found = true;
                displayCustomer(result);
            }

            if (!found) {
                System.out.println("No customers found!");
            }

        } catch (SQLException e) {
            System.out.println("Error retrieving customers: " + e.getMessage());
        }
    }


    // SEARCH: Search customer by ID, name or phone
    public void searchCustomer(String keyword) {

        String query =
            "SELECT * FROM Customers WHERE "
            + "CAST(customer_id AS CHAR) LIKE ? "
            + "OR customer_name LIKE ? "
            + "OR phone LIKE ?";

        try (
            Connection connection = DatabaseConnection.getConnection();
            PreparedStatement statement = connection.prepareStatement(query)
        ) {

            String searchValue = "%" + keyword.trim() + "%";

            statement.setString(1, searchValue);
            statement.setString(2, searchValue);
            statement.setString(3, searchValue);

            try (ResultSet result = statement.executeQuery()) {

                System.out.println("\n--- CUSTOMER SEARCH RESULTS ---");

                boolean found = false;

                while (result.next()) {

                    found = true;
                    displayCustomer(result);
                }

                if (!found) {
                    System.out.println("No matching customer found!");
                }
            }

        } catch (SQLException e) {
            System.out.println("Error searching customer: " + e.getMessage());
        }
    }


    // UPDATE: Update existing customer details
    public void updateCustomer(int customerId, String name,
                               String phone, String email) {

        String query = "UPDATE Customers SET customer_name = ?, "
                     + "phone = ?, email = ? WHERE customer_id = ?";

        try (
            Connection connection = DatabaseConnection.getConnection();
            PreparedStatement statement = connection.prepareStatement(query)
        ) {

            statement.setString(1, name);
            statement.setString(2, phone);

            if (email == null ||
                email.trim().isEmpty() ||
                email.equalsIgnoreCase("Not Provided")) {

                statement.setNull(3, java.sql.Types.VARCHAR);

            } else {
                statement.setString(3, email);
            }

            statement.setInt(4, customerId);

            int rows = statement.executeUpdate();

            if (rows > 0) {
                System.out.println("Customer updated successfully!");
            } else {
                System.out.println("Customer ID not found!");
            }

        } catch (SQLException e) {
            System.out.println("Error updating customer: " + e.getMessage());
        }
    }


    // DELETE: Delete customer using customer ID
    public void deleteCustomer(int customerId) {

        String checkQuery =
            "SELECT COUNT(*) FROM Bookings WHERE customer_id = ?";

        String deleteQuery =
            "DELETE FROM Customers WHERE customer_id = ?";

        try (
            Connection connection = DatabaseConnection.getConnection()
        ) {

            // Check whether customer exists
            String customerCheck =
                "SELECT customer_id FROM Customers WHERE customer_id = ?";

            try (PreparedStatement checkCustomer =
                     connection.prepareStatement(customerCheck)) {

                checkCustomer.setInt(1, customerId);

                try (ResultSet customerResult = checkCustomer.executeQuery()) {

                    if (!customerResult.next()) {
                        System.out.println("Customer ID not found!");
                        return;
                    }
                }
            }

            // Check whether customer has bookings
            try (PreparedStatement checkBooking =
                     connection.prepareStatement(checkQuery)) {

                checkBooking.setInt(1, customerId);

                try (ResultSet result = checkBooking.executeQuery()) {

                    result.next();

                    if (result.getInt(1) > 0) {

                        System.out.println(
                            "Cannot delete customer! This customer has booking records."
                        );

                        System.out.println(
                            "Customer booking history must be retained."
                        );

                        return;
                    }
                }
            }

            // Delete customer
            try (PreparedStatement deleteStatement =
                     connection.prepareStatement(deleteQuery)) {

                deleteStatement.setInt(1, customerId);

                int rows = deleteStatement.executeUpdate();

                if (rows > 0) {
                    System.out.println("Customer deleted successfully!");
                } else {
                    System.out.println("Customer deletion failed!");
                }
            }

        } catch (SQLException e) {
            System.out.println("Error deleting customer: " + e.getMessage());
        }
    }


    // HELPER: Display customer details
    private void displayCustomer(ResultSet result) throws SQLException {

        System.out.println("Customer ID: " + result.getInt("customer_id"));
        System.out.println("Name: " + result.getString("customer_name"));
        System.out.println("Phone: " + result.getString("phone"));
        System.out.println("Email: " + result.getString("email"));

        System.out.println("-----------------------------");
    }
}