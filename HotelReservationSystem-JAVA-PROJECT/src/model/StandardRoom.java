package model;

public class StandardRoom extends HotelRoom {

    public StandardRoom(int roomNumber, double price) {
        super(roomNumber, price);
    }

    @Override
    public void displayRoomType() {
        System.out.println("Room Type: Standard Room");
    }
}