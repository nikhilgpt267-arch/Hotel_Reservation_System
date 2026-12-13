package model;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

public class BookingDAO {

    // CREATE: Book a room
    public int createBooking(
            int customerId,
            int roomId,
            LocalDate checkIn,
            LocalDate checkOut) throws SQLException {

        if (customerId <= 0 || roomId <= 0) {
            throw new IllegalArgumentException(
                "Invalid customer ID or room ID!"
            );
        }

        if (checkIn == null || checkOut == null) {
            throw new IllegalArgumentException(
                "Booking dates cannot be empty!"
            );
        }

        if (checkIn.isBefore(LocalDate.now())) {
            throw new IllegalArgumentException(
                "Check-in date cannot be in the past!"
            );
        }

        if (!checkOut.isAfter(checkIn)) {
            throw new IllegalArgumentException(
                "Check-out must be after check-in!"
            );
        }

        String roomQuery =
            "SELECT price FROM Rooms WHERE room_id = ? FOR UPDATE";

        String customerQuery =
            "SELECT customer_id FROM Customers WHERE customer_id = ?";

        String availabilityQuery =
            "SELECT COUNT(*) FROM Bookings " +
            "WHERE room_id = ? " +
            "AND booking_status <> 'Cancelled' " +
            "AND check_in < ? AND check_out > ?";

        String insertQuery =
            "INSERT INTO Bookings " +
            "(customer_id, room_id, check_in, check_out, " +
            "total_amount, booking_status) " +
            "VALUES (?, ?, ?, ?, ?, 'Confirmed')";

        try (Connection connection =
                 DatabaseConnection.getConnection()) {

            connection.setAutoCommit(false);

            try {

                // CHECK CUSTOMER
                try (PreparedStatement statement =
                         connection.prepareStatement(customerQuery)) {

                    statement.setInt(1, customerId);

                    try (ResultSet result = statement.executeQuery()) {

                        if (!result.next()) {
                            throw new SQLException(
                                "Customer ID not found!"
                            );
                        }
                    }
                }

                // CHECK ROOM AND GET PRICE
                double price;

                try (PreparedStatement statement =
                         connection.prepareStatement(roomQuery)) {

                    statement.setInt(1, roomId);

                    try (ResultSet result = statement.executeQuery()) {

                        if (!result.next()) {
                            throw new SQLException(
                                "Room ID not found!"
                            );
                        }

                        price = result.getDouble("price");
                    }
                }

                // CHECK ROOM AVAILABILITY
                try (PreparedStatement statement =
                         connection.prepareStatement(availabilityQuery)) {

                    statement.setInt(1, roomId);
                    statement.setDate(2, Date.valueOf(checkOut));
                    statement.setDate(3, Date.valueOf(checkIn));

                    try (ResultSet result = statement.executeQuery()) {

                        result.next();

                        if (result.getInt(1) > 0) {
                            throw new SQLException(
                                "Room is already booked for these dates!"
                            );
                        }
                    }
                }

                // CALCULATE TOTAL BILL
                long nights = ChronoUnit.DAYS.between(
                    checkIn, checkOut
                );

                double totalAmount = nights * price;

                // INSERT BOOKING
                try (PreparedStatement statement =
                         connection.prepareStatement(
                             insertQuery,
                             PreparedStatement.RETURN_GENERATED_KEYS
                         )) {

                    statement.setInt(1, customerId);
                    statement.setInt(2, roomId);
                    statement.setDate(3, Date.valueOf(checkIn));
                    statement.setDate(4, Date.valueOf(checkOut));
                    statement.setDouble(5, totalAmount);

                    statement.executeUpdate();

                    try (ResultSet keys = statement.getGeneratedKeys()) {

                        if (keys.next()) {

                            int bookingId = keys.getInt(1);

                            connection.commit();

                            return bookingId;
                        }
                    }
                }

                throw new SQLException(
                    "Booking could not be created!"
                );

            } catch (SQLException | RuntimeException e) {

                connection.rollback();
                throw e;
            }

        }
    }


    // READ: Get all bookings for JTable
    public List<Object[]> getAllBookings() throws SQLException {

        List<Object[]> bookings = new ArrayList<>();

        String query =
            "SELECT b.booking_id, c.customer_name, " +
            "r.room_number, b.check_in, b.check_out, " +
            "b.total_amount, b.booking_status " +
            "FROM Bookings b " +
            "JOIN Customers c ON b.customer_id = c.customer_id " +
            "JOIN Rooms r ON b.room_id = r.room_id " +
            "ORDER BY b.booking_id DESC";

        try (
            Connection connection = DatabaseConnection.getConnection();
            PreparedStatement statement = connection.prepareStatement(query);
            ResultSet result = statement.executeQuery()
        ) {

            while (result.next()) {

                Object[] row = {
                    result.getInt("booking_id"),
                    result.getString("customer_name"),
                    result.getInt("room_number"),
                    result.getDate("check_in"),
                    result.getDate("check_out"),
                    result.getDouble("total_amount"),
                    result.getString("booking_status")
                };

                bookings.add(row);
            }
        }

        return bookings;
    }


    // SEARCH: Search bookings by customer name or booking ID
    public List<Object[]> searchBookings(String keyword)
            throws SQLException {

        List<Object[]> bookings = new ArrayList<>();

        String query =
            "SELECT b.booking_id, c.customer_name, " +
            "r.room_number, b.check_in, b.check_out, " +
            "b.total_amount, b.booking_status " +
            "FROM Bookings b " +
            "JOIN Customers c ON b.customer_id = c.customer_id " +
            "JOIN Rooms r ON b.room_id = r.room_id " +
            "WHERE c.customer_name LIKE ? " +
            "OR CAST(b.booking_id AS CHAR) LIKE ? " +
            "ORDER BY b.booking_id DESC";

        try (
            Connection connection = DatabaseConnection.getConnection();
            PreparedStatement statement = connection.prepareStatement(query)
        ) {

            String searchValue = "%" + keyword.trim() + "%";

            statement.setString(1, searchValue);
            statement.setString(2, searchValue);

            try (ResultSet result = statement.executeQuery()) {

                while (result.next()) {

                    Object[] row = {
                        result.getInt("booking_id"),
                        result.getString("customer_name"),
                        result.getInt("room_number"),
                        result.getDate("check_in"),
                        result.getDate("check_out"),
                        result.getDouble("total_amount"),
                        result.getString("booking_status")
                    };

                    bookings.add(row);
                }
            }
        }

        return bookings;
    }


    // CANCEL: Cancel a booking
    public boolean cancelBooking(int bookingId) throws SQLException {

        if (bookingId <= 0) {
            throw new IllegalArgumentException(
                "Invalid booking ID!"
            );
        }

        String query =
            "UPDATE Bookings SET booking_status = 'Cancelled' " +
            "WHERE booking_id = ? " +
            "AND booking_status = 'Confirmed'";

        try (
            Connection connection = DatabaseConnection.getConnection();
            PreparedStatement statement = connection.prepareStatement(query)
        ) {

            statement.setInt(1, bookingId);

            return statement.executeUpdate() > 0;
        }
    }
}