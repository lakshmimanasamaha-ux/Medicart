package com.medicart.entity;

import java.math.BigDecimal;
import java.time.LocalDate;

/** Medicine that does not require a prescription. */
public class OverTheCounterMedicine extends Medicine {
    public OverTheCounterMedicine() { super(); }

    public OverTheCounterMedicine(int id, String name, BigDecimal price, LocalDate expiry, int warehouseId) {
        super(id, name, false, price, expiry, warehouseId);
    }

    @Override
    public String getMedicineType() { return "OTC"; }

    public OrderItem addToCart(int quantity) {
        if (isExpired()) throw new com.medicart.exception.ExpiredMedicineException(
                "Expired medicine cannot be added: " + getName());
        return new OrderItem(this, quantity);
    }
}
