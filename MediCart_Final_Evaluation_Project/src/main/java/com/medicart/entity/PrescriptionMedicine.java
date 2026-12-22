package com.medicart.entity;

import java.math.BigDecimal;
import java.time.LocalDate;
import com.medicart.exception.ExpiredMedicineException;
import com.medicart.exception.PrescriptionRequiredException;

/** Medicine that can be added only when an approved prescription is attached. */
public class PrescriptionMedicine extends Medicine {
    public PrescriptionMedicine() {
        super(0, "Prescription medicine", true, BigDecimal.ZERO, LocalDate.now().plusYears(1), 1);
    }

    public PrescriptionMedicine(int id, String name, BigDecimal price, LocalDate expiry, int warehouseId) {
        super(id, name, true, price, expiry, warehouseId);
    }

    @Override
    public String getMedicineType() { return "PRESCRIPTION"; }

    public void verifyPrescription(Prescription prescription) {
        if (prescription == null || !prescription.isApproved()) {
            throw new PrescriptionRequiredException("Approved prescription required for " + getName());
        }
    }

    public OrderItem addToCart(int quantity, Prescription prescription) {
        if (isExpired()) throw new ExpiredMedicineException("Expired medicine cannot be added: " + getName());
        verifyPrescription(prescription);
        return new OrderItem(this, quantity);
    }
}
