package model;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class PaymentDAO {

    // CREATE: Record payment for a booking
    public void makePayment(int bookingId, String paymentMethod) {

        String bookingQuery =
            "SELECT total_amount, booking_status FROM Bookings " +
            "WHERE booking_id = ?";

        String checkQuery =
            "SELECT payment_id FROM Payments " +
            "WHERE booking_id = ? AND payment_status = 'Paid'";

        String insertQuery =
            "INSERT INTO Payments " +
            "(booking_id, amount, payment_method, payment_status) " +
            "VALUES (?, ?, ?, 'Paid')";

        try (Connection connection = DatabaseConnection.getConnection()) {

            double amount;

            // CHECK BOOKING
            try (PreparedStatement statement =
                     connection.prepareStatement(bookingQuery)) {

                statement.setInt(1, bookingId);

                ResultSet result = statement.executeQuery();

                if (!result.next()) {
                    System.out.println("Booking not found!");
                    return;
                }

                if (result.getString("booking_status").equals("Cancelled")) {
                    System.out.println("Cannot pay for a cancelled booking!");
                    return;
                }

                amount = result.getDouble("total_amount");
            }

            // CHECK DUPLICATE PAYMENT
            try (PreparedStatement statement =
                     connection.prepareStatement(checkQuery)) {

                statement.setInt(1, bookingId);

                ResultSet result = statement.executeQuery();

                if (result.next()) {
                    System.out.println("Payment already completed!");
                    return;
                }
            }

            // INSERT PAYMENT
            try (PreparedStatement statement =
                     connection.prepareStatement(insertQuery)) {

                statement.setInt(1, bookingId);
                statement.setDouble(2, amount);
                statement.setString(3, paymentMethod);

                statement.executeUpdate();

                System.out.println("\nPayment successful!");
                System.out.println("Booking ID: " + bookingId);
                System.out.println("Amount Paid: Rs. " + amount);
                System.out.println("Payment Method: " + paymentMethod);
            }

        } catch (SQLException e) {

            System.out.println("Payment error: " + e.getMessage());
        }
    }

    // READ: Display all payments
    public void displayAllPayments() {

        String query =
            "SELECT p.payment_id, p.booking_id, c.customer_name, " +
            "p.amount, p.payment_method, p.payment_status, p.payment_date " +
            "FROM Payments p " +
            "JOIN Bookings b ON p.booking_id = b.booking_id " +
            "JOIN Customers c ON b.customer_id = c.customer_id";

        try (
            Connection connection = DatabaseConnection.getConnection();
            PreparedStatement statement = connection.prepareStatement(query);
            ResultSet result = statement.executeQuery()
        ) {

            System.out.println("\n--- ALL PAYMENT RECORDS ---");

            while (result.next()) {

                System.out.println("Payment ID: " +
                    result.getInt("payment_id"));

                System.out.println("Booking ID: " +
                    result.getInt("booking_id"));

                System.out.println("Customer: " +
                    result.getString("customer_name"));

                System.out.println("Amount: Rs. " +
                    result.getDouble("amount"));

                System.out.println("Payment Method: " +
                    result.getString("payment_method"));

                System.out.println("Payment Status: " +
                    result.getString("payment_status"));

                System.out.println("Payment Date: " +
                    result.getTimestamp("payment_date"));

                System.out.println("-----------------------------");
            }

        } catch (SQLException e) {

            System.out.println("Error displaying payments: " +
                e.getMessage());
        }
    }
}