package model;

public abstract class HotelRoom implements Billable {

    // Static variable
    public static String hotelName = "Grand Palace Hotel";

    // Final variable
    final int totalFloors = 5;

    int roomNumber;
    double price;

    // Constructor
    public HotelRoom(int roomNumber, double price) {
        this.roomNumber = roomNumber;
        this.price = price;
    }

    // Abstract method
    public abstract void displayRoomType();

    // Normal method
    public void displayDetails() {
        System.out.println("Room Number: " + roomNumber);
        System.out.println("Price: Rs. " + price);
    }

    // Interface method implementation
    @Override
    public double calculateBill(int nights) {

        return price * nights;

    }

    public void displayHotelInformation() {

    System.out.println("Hotel Name: " + hotelName);
    System.out.println("Total Floors: " + totalFloors);

}
}