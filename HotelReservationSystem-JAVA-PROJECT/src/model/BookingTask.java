package model;

public class BookingTask extends Thread {

    String customerName;

    public BookingTask(String customerName) {
        this.customerName = customerName;
    }

    @Override
    public void run() {

        System.out.println(
            "Booking started for: " + customerName
        );

        try {

            Thread.sleep(2000);

        } catch (InterruptedException e) {

            System.out.println("Booking interrupted!");

            Thread.currentThread().interrupt();
            return;
        }

        System.out.println(
            "Booking completed for: " + customerName
        );

    }

}