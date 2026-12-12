package model;

public class GuestDetails {

    Integer guestAge;
    Double advancePayment;
    Boolean isVerified;

    public GuestDetails(Integer guestAge,
                        Double advancePayment,
                        Boolean isVerified) {

        this.guestAge = guestAge;
        this.advancePayment = advancePayment;
        this.isVerified = isVerified;
    }

    public void displayGuestDetails() {

        System.out.println("Guest Age: " + guestAge);
        System.out.println("Advance Payment: Rs. " + advancePayment);
        System.out.println("Verified: " + isVerified);

    }
}