
package com.medicart.entity;

import java.math.BigDecimal;
import java.time.LocalDate;

import com.medicart.exception.InvalidMedicineDataException;

public abstract class Medicine {

    private int medicineId;
    private String name;
    private boolean requiresPrescription;
    private BigDecimal price;
    private LocalDate expiryDate;
    private int warehouseId;

    // Default constructor
    public Medicine() {
        this(0, "Medicine", false, BigDecimal.ZERO,
             LocalDate.now().plusYears(1), 1);
    }

    // Parameterized constructor
    public Medicine(int id, String name, boolean rx,
                    BigDecimal price, LocalDate expiry,
                    int warehouseId) {

        setMedicineId(id);
        setName(name);
        setRequiresPrescription(rx);
        setPrice(price);
        setExpiryDate(expiry);
        setWarehouseId(warehouseId);
    }

    public int getMedicineId() {
        return medicineId;
    }

    public void setMedicineId(int v) {
        medicineId = v;
    }

    public String getName() {
        return name;
    }

    public void setName(String v) {
        if (v == null || v.isBlank()) {
            throw new InvalidMedicineDataException(
                "Medicine name cannot be null or blank"
            );
        }
        name = v;
    }

    public boolean isRequiresPrescription() {
        return requiresPrescription;
    }

    public void setRequiresPrescription(boolean v) {
        requiresPrescription = v;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public void setPrice(BigDecimal v) {
        if (v == null || v.signum() < 0) {
            throw new InvalidMedicineDataException(
                "Medicine price must be non-negative"
            );
        }
        price = v;
    }

    public LocalDate getExpiryDate() {
        return expiryDate;
    }

    public void setExpiryDate(LocalDate v) {
        if (v == null) {
            throw new InvalidMedicineDataException(
                "Expiry date is required"
            );
        }
        expiryDate = v;
    }

    public int getWarehouseId() {
        return warehouseId;
    }

    public void setWarehouseId(int v) {
        warehouseId = v;
    }

    // Check whether medicine is expired
    public boolean isExpired() {
        return expiryDate.isBefore(LocalDate.now());
    }

    // Check whether medicine is near expiry
    public boolean isNearExpiry(int days) {
        return !isExpired() &&
               !expiryDate.isAfter(
                   LocalDate.now().plusDays(Math.max(0, days))
               );
    }

    // Abstract method
    public abstract String getMedicineType();

    // Display medicine details
    @Override
    public String toString() {
        return medicineId + " - " + name + " (₹" + price + ")";
    }
}
