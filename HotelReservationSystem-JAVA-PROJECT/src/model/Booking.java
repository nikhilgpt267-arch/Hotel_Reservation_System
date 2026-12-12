package model;

public class Booking {

    String customerName;
    int nights;
    double pricePerNight;

    public Booking(String customerName, int nights, double pricePerNight) {

        this.customerName = customerName;
        this.nights = nights;
        this.pricePerNight = pricePerNight;

    }

    public void calculateTotalBill() {

        try {

            if (nights <= 0) {
                throw new IllegalArgumentException(
                    "Number of nights must be greater than zero!"
                );
            }

            if (pricePerNight <= 0) {
                throw new IllegalArgumentException(
                    "Room price must be greater than zero!"
                );
            }

            double total = nights * pricePerNight;

            System.out.println("Customer: " + customerName);
            System.out.println("Total Bill: Rs. " + total);

        }

        catch (IllegalArgumentException e) {

            System.out.println("Booking Error: " + e.getMessage());

        }

        finally {

            System.out.println("Booking calculation completed.");

        }

    }

}