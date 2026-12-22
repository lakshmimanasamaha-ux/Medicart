package com.medicart.dao;

import com.medicart.entity.Medicine;
import com.medicart.entity.Order;
import com.medicart.entity.Prescription;
import com.medicart.entity.Stock;
import com.medicart.exception.ExpiredMedicineException;
import com.medicart.exception.InsufficientStockException;
import com.medicart.exception.PrescriptionRequiredException;
import java.util.Objects;


public class CartService {
    public void addToCart(Medicine medicine, Prescription prescription, Stock stock, int quantity) {
        Objects.requireNonNull(medicine, "Medicine is required");
        if (medicine.isExpired()) {
            throw new ExpiredMedicineException("Expired medicine cannot be added: " + medicine.getName());
        }
        if (quantity <= 0) throw new IllegalArgumentException("Quantity must be positive.");
        if (medicine.isRequiresPrescription() && (prescription == null || !prescription.isApproved())) {
            throw new PrescriptionRequiredException("Approved prescription required for " + medicine.getName());
        }
        if (stock == null || stock.getMedicineId() != medicine.getMedicineId()
                || stock.getQuantityAvailable() < quantity) {
            throw new InsufficientStockException("Insufficient stock for " + medicine.getName());
        }
        // This domain demo reserves the requested quantity after all validations pass.
        stock.setQuantityAvailable(stock.getQuantityAvailable() - quantity);
    }

    public void validateShipping(Order order, boolean containsPrescriptionMedicine, Prescription prescription) {
        Objects.requireNonNull(order, "Order is required");
        if (containsPrescriptionMedicine && (prescription == null || !prescription.isApproved())) {
            order.holdForVerification();
            throw new PrescriptionRequiredException("Prescription verification hold: order cannot ship.");
        }
        order.setStatus("Shipped");
    }
}
