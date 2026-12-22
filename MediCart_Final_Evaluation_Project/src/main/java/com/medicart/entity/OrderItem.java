package com.medicart.entity;

import java.math.BigDecimal;

/** In-memory order line. The supplied Sprint 1 schema has no OrderItem table. */
public class OrderItem {
    private int medicineId;
    private int quantity;
    private BigDecimal unitPrice;
    private Medicine medicine;

    public OrderItem() {
        this(0, 1, BigDecimal.ZERO);
    }

    public OrderItem(int medicineId, int quantity, BigDecimal unitPrice) {
        if (quantity <= 0) throw new IllegalArgumentException("Quantity must be positive.");
        if (unitPrice == null || unitPrice.signum() < 0) {
            throw new IllegalArgumentException("Unit price must be non-negative.");
        }
        this.medicineId = medicineId;
        this.quantity = quantity;
        this.unitPrice = unitPrice;
    }

    public OrderItem(Medicine medicine, int quantity) {
        this(medicine.getMedicineId(), quantity, medicine.getPrice());
        this.medicine = medicine;
    }

    public int getMedicineId() { return medicineId; }
    public void setMedicineId(int medicineId) { this.medicineId = medicineId; }
    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) {
        if (quantity <= 0) throw new IllegalArgumentException("Quantity must be positive.");
        this.quantity = quantity;
    }
    public BigDecimal getUnitPrice() { return unitPrice; }
    public void setUnitPrice(BigDecimal unitPrice) {
        if (unitPrice == null || unitPrice.signum() < 0) throw new IllegalArgumentException("Invalid unit price.");
        this.unitPrice = unitPrice;
    }
    public Medicine getMedicine() { return medicine; }
    public BigDecimal getLineTotal() { return unitPrice.multiply(BigDecimal.valueOf(quantity)); }
}
