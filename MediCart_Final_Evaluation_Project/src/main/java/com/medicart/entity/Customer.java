package com.medicart.entity;

import java.util.ArrayList;
import java.util.List;

/** Customer entity with in-memory order composition. */
public class Customer {
    private int customerId;
    private String firstName;
    private String lastName;
    private String email;
    private String address;
    private final List<Order> orders = new ArrayList<>();

    public Customer() { this(0, "", "", "", ""); }

    public Customer(int id, String firstName, String lastName, String email, String address) {
        this.customerId = id;
        this.firstName = firstName;
        this.lastName = lastName;
        this.email = email;
        this.address = address;
    }

    public int getCustomerId() { return customerId; }
    public void setCustomerId(int id) { customerId = id; }
    public String getFirstName() { return firstName; }
    public void setFirstName(String value) { firstName = value; }
    public String getLastName() { return lastName; }
    public void setLastName(String value) { lastName = value; }
    public String getEmail() { return email; }
    public void setEmail(String value) { email = value; }
    public String getAddress() { return address; }
    public void setAddress(String value) { address = value; }
    public List<Order> getOrders() { return List.copyOf(orders); }

    public void addOrder(Order order) {
        if (order == null) throw new IllegalArgumentException("Order is required.");
        if (order.getCustomerId() != customerId) throw new IllegalArgumentException("Order belongs to another customer.");
        order.setCustomer(this);
        orders.add(order);
    }

    /** Associates a customer-owned prescription with the customer. */
    public Prescription uploadPrescription(Prescription prescription) {
        if (prescription == null || prescription.getCustomerId() != customerId) {
            throw new IllegalArgumentException("Prescription must belong to this customer.");
        }
        prescription.setCustomer(this);
        return prescription;
    }

    @Override
    public String toString() { return customerId + " - " + firstName + " " + lastName; }
}
