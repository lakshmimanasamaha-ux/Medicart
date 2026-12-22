
package com.medicart.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import com.medicart.exception.PrescriptionRequiredException;

/**
 * Order entity with in-memory OrderItem composition.
 */
public class Order {

    private int orderId;
    private int customerId;
    private Customer customer;
    private int prescriptionId;
    private int warehouseId;

    private LocalDateTime orderDate;
    private String status;
    private BigDecimal totalAmount;

    private Prescription prescription;

    private final List<OrderItem> items = new ArrayList<>();

    // Default constructor
    public Order() {
        this(0, 0, 0, 0, LocalDateTime.now(),
             "Placed", BigDecimal.ZERO);
    }

    // Parameterized constructor
    public Order(int id, int customerId, int prescriptionId,
                 int warehouseId, LocalDateTime orderDate,
                 String status, BigDecimal totalAmount) {

        this.orderId = id;
        this.customerId = customerId;
        this.prescriptionId = prescriptionId;
        this.warehouseId = warehouseId;

        this.orderDate = orderDate == null
                ? LocalDateTime.now() : orderDate;

        this.status = status == null ? "Placed" : status;

        this.totalAmount = totalAmount == null
                ? BigDecimal.ZERO : totalAmount;
    }

    // Getters and Setters

    public int getOrderId() {
        return orderId;
    }

    public void setOrderId(int value) {
        orderId = value;
    }

    public int getCustomerId() {
        return customerId;
    }

    public void setCustomerId(int value) {
        customerId = value;
    }

    public Customer getCustomer() {
        return customer;
    }

    public void setCustomer(Customer value) {
        if (value != null && value.getCustomerId() != customerId) {
            throw new IllegalArgumentException(
                "Order customer reference does not match customerId."
            );
        }
        customer = value;
    }

    public int getPrescriptionId() {
        return prescriptionId;
    }

    public void setPrescriptionId(int value) {
        prescriptionId = value;
    }

    public int getWarehouseId() {
        return warehouseId;
    }

    public void setWarehouseId(int value) {
        warehouseId = value;
    }

    public LocalDateTime getOrderDate() {
        return orderDate;
    }

    public void setOrderDate(LocalDateTime value) {
        orderDate = value;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String value) {
        status = value;
    }

    public BigDecimal getTotalAmount() {
        return totalAmount;
    }

    public void setTotalAmount(BigDecimal value) {
        totalAmount = value;
    }

    public List<OrderItem> getItems() {
        return List.copyOf(items);
    }

    // Attach prescription
    public void attachPrescription(Prescription value) {
        prescription = value;

        prescriptionId = value == null
                ? 0 : value.getPrescriptionId();
    }

    // Add order item
    public void addItem(OrderItem item) {
        if (item == null) {
            throw new IllegalArgumentException(
                "Order item is required."
            );
        }

        items.add(item);
        recalculateTotal();
    }

    // Calculate total amount
    public void recalculateTotal() {
        totalAmount = items.stream()
                .map(OrderItem::getLineTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    // Hold order for verification
    public void holdForVerification() {
        status = "On Hold";
    }

    // Checkout process
    public void checkout() {

        boolean containsPrescriptionMedicine = items.stream()
                .map(OrderItem::getMedicine)
                .anyMatch(medicine ->
                    medicine != null &&
                    medicine.isRequiresPrescription()
                );

        if (containsPrescriptionMedicine &&
                (prescription == null || !prescription.isApproved())) {

            holdForVerification();

            throw new PrescriptionRequiredException(
                "Order placed On Hold: approved prescription required."
            );
        }

        if (items.stream()
                .map(OrderItem::getMedicine)
                .anyMatch(medicine ->
                    medicine != null && medicine.isExpired()
                )) {

            throw new com.medicart.exception.ExpiredMedicineException(
                "Expired medicine cannot be checked out."
            );
        }

        recalculateTotal();
        status = "Confirmed";
    }

    // Validate prescription
    public void validatePrescription(
            boolean containsPrescriptionMedicine,
            boolean approved) {

        if (containsPrescriptionMedicine && !approved) {
            holdForVerification();

            throw new PrescriptionRequiredException(
                "Order held: approved prescription required."
            );
        }
    }

    // Ship order
    public void ship() {

        boolean containsPrescriptionMedicine = items.stream()
                .map(OrderItem::getMedicine)
                .anyMatch(medicine ->
                    medicine != null &&
                    medicine.isRequiresPrescription()
                );

        if (containsPrescriptionMedicine &&
                (prescription == null || !prescription.isApproved())) {

            holdForVerification();

            throw new PrescriptionRequiredException(
                "Prescription verification hold: order cannot ship."
            );
        }

        status = "Shipped";
    }

    // Display order details
    @Override
    public String toString() {
        return "Order " + orderId +
                " customer=" + customerId +
                " status=" + status +
                " total=" + totalAmount;
    }
}
