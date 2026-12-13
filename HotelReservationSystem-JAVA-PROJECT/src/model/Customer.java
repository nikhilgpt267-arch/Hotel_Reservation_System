package model;

public class Customer {

    // Data members
    int customerId;
    String customerName;
    String phone;
    String email;

    // Constructor 1: Name and phone
    public Customer(String customerName, String phone) {

        this.customerId = 0;
        this.customerName = customerName;
        this.phone = phone;
        this.email = null;
    }

    // Constructor 2: Name, phone and email
    public Customer(String customerName, String phone, String email) {

        this.customerId = 0;
        this.customerName = customerName;
        this.phone = phone;
        this.email = email;
    }

    // Constructor 3: All customer details
    public Customer(int customerId, String customerName,
                    String phone, String email) {

        this.customerId = customerId;
        this.customerName = customerName;
        this.phone = phone;
        this.email = email;
    }

    // Getter methods
    public int getCustomerId() {
        return customerId;
    }

    public String getName() {
        return customerName;
    }

    public String getPhone() {
        return phone;
    }

    public String getEmail() {
        return email;
    }

    // Display customer details
    public void displayCustomerDetails() {

        System.out.println("Customer ID: " + customerId);
        System.out.println("Customer Name: " + customerName);
        System.out.println("Phone: " + phone);
        System.out.println("Email: " + email);
    }
}