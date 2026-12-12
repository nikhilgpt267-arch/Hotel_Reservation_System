package model;

import java.io.Serializable;

public class BookingRecord implements Serializable {

    private static final long serialVersionUID = 1L;

    int bookingId;
    String customerName;
    int roomNumber;
    int nights;
    double totalBill;

    public BookingRecord(int bookingId, String customerName,
                         int roomNumber, int nights, double totalBill) {

        this.bookingId = bookingId;
        this.customerName = customerName;
        this.roomNumber = roomNumber;
        this.nights = nights;
        this.totalBill = totalBill;

    }

    public void displayBooking() {

        System.out.println("Booking ID: " + bookingId);
        System.out.println("Customer Name: " + customerName);
        System.out.println("Room Number: " + roomNumber);
        System.out.println("Number of Nights: " + nights);
        System.out.println("Total Bill: Rs. " + totalBill);

    }

}