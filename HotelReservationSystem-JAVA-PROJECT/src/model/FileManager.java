package model;

import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;

public class FileManager {

    // Serialization: Save booking object
    public void saveBooking(BookingRecord booking) {

        try (
            ObjectOutputStream output = new ObjectOutputStream(
                new FileOutputStream("booking.dat")
            )
        ) {

            output.writeObject(booking);

            System.out.println("Booking saved successfully!");

        } catch (IOException e) {

            System.out.println("Error saving booking: " + e.getMessage());
        }
    }

    // Deserialization: Read booking object
    public void readBooking() {

        try (
            ObjectInputStream input = new ObjectInputStream(
                new FileInputStream("booking.dat")
            )
        ) {

            BookingRecord booking = (BookingRecord) input.readObject();

            System.out.println("\n--- SAVED BOOKING DETAILS ---");

            booking.displayBooking();

        } catch (FileNotFoundException e) {

            System.out.println("Booking file not found!");

        } catch (IOException | ClassNotFoundException e) {

            System.out.println("Error reading booking: " + e.getMessage());
        }
    }
}