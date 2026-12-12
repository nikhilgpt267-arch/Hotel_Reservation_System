package model;

public class Room {

    // Data members
    int roomNumber;
    String roomType;
    double price;
    boolean isAvailable;

    // Constructor
    public Room(int roomNumber, String roomType, double price) {

        this.roomNumber = roomNumber;
        this.roomType = roomType;
        this.price = price;
        this.isAvailable = true;

    }

    // Method to display room details
    public void displayRoomDetails() {

        System.out.println("Room Number: " + roomNumber);
        System.out.println("Room Type: " + roomType);
        System.out.println("Price: Rs. " + price);
        System.out.println("Available: " + isAvailable);

    }
    // Method 1
public void bookRoom() {

    if (isAvailable) {

        isAvailable = false;

        System.out.println("Room booked successfully!");

    } else {

        System.out.println("Room is not available!");

    }

}

// Method 2
public void bookRoom(String customerName) {

    if (isAvailable) {

        isAvailable = false;

        System.out.println("Room booked by " + customerName);

    } else {

        System.out.println("Room is not available!");

    }

}
}