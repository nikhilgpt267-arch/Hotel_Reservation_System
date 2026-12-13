package model;

public class DeluxeRoom extends HotelRoom {

    public DeluxeRoom(int roomNumber, double price) {
        super(roomNumber, price);
    }

    @Override
    public void displayRoomType() {
        System.out.println("Room Type: Deluxe Room");
    }
}