package model;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import javax.swing.table.DefaultTableModel;

public class RoomDAO {

    // CREATE: Add a new room
    public void addRoom(int roomNumber, String roomType, double price) {

        if (roomNumber <= 0 || price <= 0 ||
            roomType == null || roomType.trim().isEmpty()) {

            System.out.println("Invalid room details!");
            return;
        }

        String query = "INSERT INTO Rooms "
                     + "(room_number, room_type, price, status) "
                     + "VALUES (?, ?, ?, 'Available')";

        try (
            Connection connection = DatabaseConnection.getConnection();
            PreparedStatement statement = connection.prepareStatement(query)
        ) {

            statement.setInt(1, roomNumber);
            statement.setString(2, roomType.trim());
            statement.setDouble(3, price);

            int rows = statement.executeUpdate();

            if (rows > 0) {
                System.out.println("Room added successfully!");
            }

        } catch (SQLException e) {
            System.out.println("Error adding room: " + e.getMessage());
        }
    }


    // READ: Display all rooms in console
    public void displayAllRooms() {

        String query = "SELECT * FROM Rooms";

        try (
            Connection connection = DatabaseConnection.getConnection();
            PreparedStatement statement = connection.prepareStatement(query);
            ResultSet result = statement.executeQuery()
        ) {

            System.out.println("\n--- ALL HOTEL ROOMS ---");

            boolean found = false;

            while (result.next()) {
                found = true;
                displayRoom(result);
            }

            if (!found) {
                System.out.println("No rooms found!");
            }

        } catch (SQLException e) {
            System.out.println("Error retrieving rooms: " + e.getMessage());
        }
    }


    // SEARCH: Search room by room number
    public void searchRoom(int roomNumber) {

        String query = "SELECT * FROM Rooms WHERE room_number = ?";

        try (
            Connection connection = DatabaseConnection.getConnection();
            PreparedStatement statement = connection.prepareStatement(query)
        ) {

            statement.setInt(1, roomNumber);

            try (ResultSet result = statement.executeQuery()) {

                System.out.println("\n--- ROOM SEARCH RESULTS ---");

                if (result.next()) {
                    displayRoom(result);
                } else {
                    System.out.println("Room not found!");
                }
            }

        } catch (SQLException e) {
            System.out.println("Error searching room: " + e.getMessage());
        }
    }


    // SEARCH: Search rooms by room type
    public void searchRoomByType(String roomType) {

        String query = "SELECT * FROM Rooms WHERE room_type LIKE ?";

        try (
            Connection connection = DatabaseConnection.getConnection();
            PreparedStatement statement = connection.prepareStatement(query)
        ) {

            statement.setString(1, "%" + roomType + "%");

            try (ResultSet result = statement.executeQuery()) {

                System.out.println("\n--- ROOM SEARCH RESULTS ---");

                boolean found = false;

                while (result.next()) {
                    found = true;
                    displayRoom(result);
                }

                if (!found) {
                    System.out.println("No rooms found for this type!");
                }
            }

        } catch (SQLException e) {
            System.out.println("Error searching rooms: " + e.getMessage());
        }
    }


    // SEARCH: Search by room number, type or status
    public void searchRooms(String keyword) {

        if (keyword == null || keyword.trim().isEmpty()) {
            System.out.println("Please enter a search keyword!");
            return;
        }

        String query =
            "SELECT * FROM Rooms " +
            "WHERE CAST(room_number AS CHAR) LIKE ? " +
            "OR room_type LIKE ? " +
            "OR status LIKE ?";

        try (
            Connection connection = DatabaseConnection.getConnection();
            PreparedStatement statement = connection.prepareStatement(query)
        ) {

            String searchValue = "%" + keyword.trim() + "%";

            statement.setString(1, searchValue);
            statement.setString(2, searchValue);
            statement.setString(3, searchValue);

            try (ResultSet result = statement.executeQuery()) {

                System.out.println("\n--- ROOM SEARCH RESULTS ---");

                boolean found = false;

                while (result.next()) {
                    found = true;
                    displayRoom(result);
                }

                if (!found) {
                    System.out.println("No matching rooms found!");
                }
            }

        } catch (SQLException e) {
            System.out.println("Error searching rooms: " + e.getMessage());
        }
    }


    // UPDATE: Update room details
    public void updateRoom(
        int roomId,
        int roomNumber,
        String roomType,
        double price,
        String status
    ) {

        if (roomId <= 0 || roomNumber <= 0 || price <= 0 ||
            roomType == null || roomType.trim().isEmpty() ||
            status == null || status.trim().isEmpty()) {

            System.out.println("Invalid room details!");
            return;
        }

        String query = "UPDATE Rooms SET room_number = ?, "
                     + "room_type = ?, price = ?, status = ? "
                     + "WHERE room_id = ?";

        try (
            Connection connection = DatabaseConnection.getConnection();
            PreparedStatement statement = connection.prepareStatement(query)
        ) {

            statement.setInt(1, roomNumber);
            statement.setString(2, roomType.trim());
            statement.setDouble(3, price);
            statement.setString(4, status);
            statement.setInt(5, roomId);

            int rows = statement.executeUpdate();

            if (rows > 0) {
                System.out.println("Room updated successfully!");
            } else {
                System.out.println("Room ID not found.");
            }

        } catch (SQLException e) {
            System.out.println("Error updating room: " + e.getMessage());
        }
    }


    // DELETE: Delete a room only if it has no bookings
    public void deleteRoom(int roomId) {

        if (roomId <= 0) {
            System.out.println("Invalid room ID!");
            return;
        }

        String checkQuery =
            "SELECT COUNT(*) FROM Bookings WHERE room_id = ?";

        String deleteQuery =
            "DELETE FROM Rooms WHERE room_id = ?";

        try (
            Connection connection = DatabaseConnection.getConnection()
        ) {

            // CHECK WHETHER ROOM EXISTS
            String roomCheck =
                "SELECT room_id FROM Rooms WHERE room_id = ?";

            try (PreparedStatement check =
                     connection.prepareStatement(roomCheck)) {

                check.setInt(1, roomId);

                try (ResultSet result = check.executeQuery()) {

                    if (!result.next()) {
                        System.out.println("Room ID not found!");
                        return;
                    }
                }
            }

            // CHECK WHETHER ROOM HAS BOOKINGS
            try (PreparedStatement check =
                     connection.prepareStatement(checkQuery)) {

                check.setInt(1, roomId);

                try (ResultSet result = check.executeQuery()) {

                    result.next();

                    if (result.getInt(1) > 0) {
                        System.out.println(
                            "Cannot delete room! Booking records exist for this room."
                        );
                        return;
                    }
                }
            }

            // DELETE ROOM
            try (PreparedStatement statement =
                     connection.prepareStatement(deleteQuery)) {

                statement.setInt(1, roomId);

                int rows = statement.executeUpdate();

                if (rows > 0) {
                    System.out.println("Room deleted successfully!");
                }
            }

        } catch (SQLException e) {
            System.out.println("Error deleting room: " + e.getMessage());
        }
    }


    // SWING GUI: GET ALL ROOMS FOR JTable
    public DefaultTableModel getRoomsTableModel() {

        String[] columns = {
            "Room ID",
            "Room Number",
            "Room Type",
            "Price",
            "Status"
        };

        DefaultTableModel model = new DefaultTableModel(columns, 0) {

            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        String query = "SELECT * FROM Rooms";

        try (
            Connection connection = DatabaseConnection.getConnection();
            PreparedStatement statement = connection.prepareStatement(query);
            ResultSet result = statement.executeQuery()
        ) {

            while (result.next()) {

                Object[] row = {
                    result.getInt("room_id"),
                    result.getInt("room_number"),
                    result.getString("room_type"),
                    result.getDouble("price"),
                    result.getString("status")
                };

                model.addRow(row);
            }

        } catch (SQLException e) {
            System.out.println("Error loading rooms into GUI: " + e.getMessage());
        }

        return model;
    }


    // SWING GUI: SEARCH ROOMS FOR JTable
    public DefaultTableModel searchRoomsTableModel(String keyword) {

        String[] columns = {
            "Room ID",
            "Room Number",
            "Room Type",
            "Price",
            "Status"
        };

        DefaultTableModel model = new DefaultTableModel(columns, 0) {

            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        String query =
            "SELECT * FROM Rooms " +
            "WHERE CAST(room_number AS CHAR) LIKE ? " +
            "OR room_type LIKE ? " +
            "OR status LIKE ?";

        try (
            Connection connection = DatabaseConnection.getConnection();
            PreparedStatement statement = connection.prepareStatement(query)
        ) {

            String searchValue = "%" + keyword.trim() + "%";

            statement.setString(1, searchValue);
            statement.setString(2, searchValue);
            statement.setString(3, searchValue);

            try (ResultSet result = statement.executeQuery()) {

                while (result.next()) {

                    Object[] row = {
                        result.getInt("room_id"),
                        result.getInt("room_number"),
                        result.getString("room_type"),
                        result.getDouble("price"),
                        result.getString("status")
                    };

                    model.addRow(row);
                }
            }

        } catch (SQLException e) {
            System.out.println("Error searching rooms in GUI: " + e.getMessage());
        }

        return model;
    }


    // HELPER: Display room details in console
    private void displayRoom(ResultSet result) throws SQLException {

        System.out.println("Room ID: " + result.getInt("room_id"));
        System.out.println("Room Number: " + result.getInt("room_number"));
        System.out.println("Room Type: " + result.getString("room_type"));
        System.out.println("Price: Rs. " + result.getDouble("price"));
        System.out.println("Status: " + result.getString("status"));

        System.out.println("-----------------------------");
    }
}