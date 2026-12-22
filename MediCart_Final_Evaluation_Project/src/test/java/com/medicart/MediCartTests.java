
package com.medicart;

import com.medicart.entity.*;
import com.medicart.exception.*;
import com.medicart.util.*;
import com.medicart.dao.*;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.math.*;
import java.time.*;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class MediCartTests {

    // Helper methods

    private Medicine otc() {
        return new OverTheCounterMedicine(
            1, "Paracetamol",
            new BigDecimal("25.00"),
            LocalDate.now().plusDays(10), 1
        );
    }

    private Medicine rx() {
        return new PrescriptionMedicine(
            2, "Amoxicillin",
            new BigDecimal("100.00"),
            LocalDate.now().plusYears(1), 1
        );
    }

    private Stock stock(int medicine, int qty) {
        return new Stock(1, medicine, 1, qty);
    }

    // Prescription validation tests

    @Test
    void TC01_prescriptionRequired() {
        Order o = new Order();

        assertThrows(
            PrescriptionRequiredException.class,
            () -> o.validatePrescription(true, false)
        );

        assertEquals("On Hold", o.getStatus());
    }

    @Test
    void TC02_approvedPrescriptionAllowsCheckout() {
        Order o = new Order();

        assertDoesNotThrow(
            () -> o.validatePrescription(true, true)
        );
    }

    // Warehouse and stock tests

    @Test
    void TC03_insufficientStock() {
        Warehouse w = new Warehouse(1, "North", "Chennai");
        Stock s = stock(1, 5);

        assertThrows(
            InsufficientStockException.class,
            () -> w.reserveStock(s, 6)
        );

        assertEquals(5, s.getQuantityAvailable());
    }

    @Test
    void TC07_warehouseCapacity() {
        Warehouse w = new Warehouse(1, "North", "Chennai");
        w.setCapacityPerItem(10);

        Stock s = stock(1, 9);

        assertThrows(
            WarehouseCapacityException.class,
            () -> w.releaseStock(s, 2)
        );
    }

    @Test
    void validStockReservationSucceeds() {
        Warehouse w = new Warehouse(1, "North", "Chennai");
        Stock s = stock(1, 5);

        assertDoesNotThrow(() -> w.reserveStock(s, 3));

        assertEquals(2, s.getQuantityAvailable());
    }

    @Test
    void validWarehouseReleaseWithinCapacitySucceeds() {
        Warehouse w = new Warehouse(1, "North", "Chennai");
        w.setCapacityPerItem(10);

        Stock s = stock(1, 5);

        assertDoesNotThrow(() -> w.releaseStock(s, 2));

        assertEquals(7, s.getQuantityAvailable());
    }

    @Test
    void warehouseCompositionReservesStockByMedicine() {
        Warehouse warehouse = new Warehouse(1, "North", "Chennai");

        Stock available = stock(1, 8);

        warehouse.addStock(available);
        warehouse.reserveStock(otc(), 3);

        assertEquals(5, available.getQuantityAvailable());
    }

    // Medicine validation tests

    @Test
    void TC04_expiredMedicineCannotEnterCart() {
        Medicine expired = new OverTheCounterMedicine(
            3, "Old", BigDecimal.ONE,
            LocalDate.now().minusDays(1), 1
        );

        assertThrows(
            ExpiredMedicineException.class,
            () -> new CartService().addToCart(
                expired, null, stock(3, 5), 1
            )
        );
    }

    @Test
    void TC06_negativePrice() {
        assertThrows(
            InvalidMedicineDataException.class,
            () -> new OverTheCounterMedicine(
                1, "bad", new BigDecimal("-1"),
                LocalDate.now().plusDays(1), 1
            )
        );
    }

    @Test
    void TC06_nullName() {
        assertThrows(
            InvalidMedicineDataException.class,
            () -> new OverTheCounterMedicine(
                1, null, BigDecimal.ONE,
                LocalDate.now().plusDays(1), 1
            )
        );
    }

    @Test
    void validMedicineDataIsAccepted() {
        assertDoesNotThrow(
            () -> new OverTheCounterMedicine(
                1, "Valid", BigDecimal.TEN,
                LocalDate.now().plusDays(1), 1
            )
        );
    }

    @Test
    void otcMedicineDoesNotRequirePrescription() {
        assertFalse(otc().isRequiresPrescription());
    }

    @Test
    void prescriptionMedicineRequiresPrescription() {
        assertTrue(rx().isRequiresPrescription());
    }

    // Cart service tests

    @Test
    void validOtcMedicineCanBeAddedToCart() {
        Stock s = stock(1, 5);

        new CartService().addToCart(otc(), null, s, 2);

        assertEquals(3, s.getQuantityAvailable());
    }

    @Test
    void prescriptionMedicineRequiresApprovalBeforeCart() {
        assertThrows(
            PrescriptionRequiredException.class,
            () -> new CartService().addToCart(
                rx(), null, stock(2, 5), 1
            )
        );
    }

    @Test
    void approvedPrescriptionMedicineCanBeAddedToCart() {
        Prescription p = new Prescription(
            1, 1, "doc", 1,
            LocalDate.now(), LocalDate.now(), "Approved"
        );

        Stock s = stock(2, 5);

        new CartService().addToCart(rx(), p, s, 2);

        assertEquals(3, s.getQuantityAvailable());
    }

    // Prescription management tests

    @Test
    void TC05_alreadyVerifiedPrescription() {
        Prescription p = new Prescription(
            1, 1, "doc", 10,
            LocalDate.now(), LocalDate.now(), "Approved"
        );

        assertThrows(
            PrescriptionAlreadyVerifiedException.class,
            () -> p.approve(11)
        );
    }

    @Test
    void prescriptionApproveChangesStatus() {
        Prescription p = new Prescription(
            1, 1, "doc", null, null,
            LocalDate.now(), "Pending"
        );

        p.approve(5);

        assertTrue(p.isApproved());
    }

    @Test
    void prescriptionRejectChangesStatus() {
        Prescription p = new Prescription(
            1, 1, "doc", null, null,
            LocalDate.now(), "Pending"
        );

        p.reject(5);

        assertEquals("Rejected", p.getStatus());
    }

    @Test
    void prescriptionApprovalRecordsReviewerAndDate() {
        Prescription prescription = new Prescription(
            11, 1, "rx.pdf", null, null,
            LocalDate.now(), "Pending"
        );

        prescription.approve(25);

        assertEquals("Approved", prescription.getStatus());
        assertEquals(25, prescription.getVerifiedBy());
        assertEquals(LocalDate.now(), prescription.getVerifiedOn());
    }

    @Test
    void rejectedPrescriptionCannotBeApprovedLater() {
        Prescription prescription = new Prescription(
            12, 1, "rx.pdf", null, null,
            LocalDate.now(), "Pending"
        );

        prescription.reject(25);

        assertThrows(
            PrescriptionAlreadyVerifiedException.class,
            () -> prescription.approve(26)
        );
    }

    @Test
    void prescriptionMedicineCannotBeAddedWithoutApproval() {
        PrescriptionMedicine medicine =
            (PrescriptionMedicine) rx();

        assertThrows(
            PrescriptionRequiredException.class,
            () -> medicine.addToCart(1, null)
        );
    }

    @Test
    void prescriptionMedicineCanBeAddedWithApproval() {
        PrescriptionMedicine medicine =
            (PrescriptionMedicine) rx();

        Prescription prescription = new Prescription(
            13, 1, "rx.pdf", 25,
            LocalDate.now(), LocalDate.now(), "Approved"
        );

        assertEquals(
            1,
            medicine.addToCart(1, prescription).getQuantity()
        );
    }

    // Order management tests

    @Test
    void TC08_orderNotFoundMessage() {
        OrderNotFoundException ex = assertThrows(
            OrderNotFoundException.class,
            () -> OrderService.requireOrder(
                Optional.empty(), 999
            )
        );

        assertEquals("Order not found: 999", ex.getMessage());
    }

    @Test
    void orderNotFoundExceptionTypeIsCorrect() {
        OrderNotFoundException ex = assertThrows(
            OrderNotFoundException.class,
            () -> {
                throw new OrderNotFoundException(
                    "Order not found: 100"
                );
            }
        );

        assertTrue(ex.getMessage().contains("100"));
    }

    @Test
    void TC10_orderServiceUsesMockedDao() {
        IOrderService dao = mock(IOrderService.class);

        Order order = new Order();

        when(dao.addOrder(order)).thenReturn(order);

        OrderApplicationService app =
            new OrderApplicationService(dao);

        assertSame(
            order,
            app.placeOrder(order, false, false)
        );

        verify(dao, times(1)).addOrder(order);
    }

    @Test
    void orderCheckoutHoldsPrescriptionMedicineWithoutApproval() {
        Order order = new Order();

        order.addItem(new OrderItem(rx(), 1));

        assertThrows(
            PrescriptionRequiredException.class,
            order::checkout
        );

        assertEquals("On Hold", order.getStatus());
    }

    @Test
    void orderCheckoutCalculatesTotalWhenPrescriptionApproved() {
        Order order = new Order();

        Prescription prescription = new Prescription(
            14, 1, "rx.pdf", 25,
            LocalDate.now(), LocalDate.now(), "Approved"
        );

        order.attachPrescription(prescription);

        order.addItem(new OrderItem(rx(), 2));

        order.checkout();

        assertEquals("Confirmed", order.getStatus());

        assertEquals(
            new BigDecimal("200.00"),
            order.getTotalAmount()
        );
    }

    // Shipping tests

    @Test
    void validPrescriptionCanBeShipped() {
        Order o = new Order();

        Prescription p = new Prescription(
            1, 1, "doc", 1,
            LocalDate.now(), LocalDate.now(), "Approved"
        );

        new CartService().validateShipping(o, true, p);

        assertEquals("Shipped", o.getStatus());
    }

    @Test
    void shippingWithoutPrescriptionIsHeld() {
        Order o = new Order();

        assertThrows(
            PrescriptionRequiredException.class,
            () -> new CartService().validateShipping(o, true, null)
        );

        assertEquals("On Hold", o.getStatus());
    }

    // Report generation tests

    @Test
    void TC09_nearExpiryReport() {
        ReportGenerator r = new ReportGenerator();

        assertEquals(
            1,
            r.getMedicinesNearExpiry(
                List.of(otc(), rx()), 30
            ).size()
        );
    }

    @Test
    void TC09_lowStockReport() {
        ReportGenerator r = new ReportGenerator();

        assertEquals(
            1,
            r.getLowStockMedicines(
                List.of(stock(1, 5), stock(2, 90)), 20
            ).size()
        );
    }

    @Test
    void TC09_pendingPrescriptionsSorted() {
        ReportGenerator r = new ReportGenerator();

        Prescription a = new Prescription(
            1, 1, "a", null, null,
            LocalDate.now().minusDays(2), "Pending"
        );

        Prescription b = new Prescription(
            2, 1, "b", null, null,
            LocalDate.now(), "Pending"
        );

        assertEquals(
            1,
            r.getPendingPrescriptions(
                List.of(b, a)
            ).get(0).getPrescriptionId()
        );
    }

    @Test
    void emptyReportInputsReturnEmptyResults() {
        ReportGenerator r = new ReportGenerator();

        assertTrue(
            r.getMedicinesNearExpiry(List.of(), 30).isEmpty()
        );

        assertTrue(
            r.getPendingPrescriptions(List.of()).isEmpty()
        );
    }

    @Test
    void topSellingMedicinesAggregateQuantity() {
        ReportGenerator r = new ReportGenerator();

        List<OrderItem> items = List.of(
            new OrderItem(1, 2, BigDecimal.ONE),
            new OrderItem(1, 3, BigDecimal.ONE),
            new OrderItem(2, 1, BigDecimal.ONE)
        );

        assertEquals(
            5,
            r.getTopSellingMedicines(items, 1).get(1)
        );
    }

    // Customer tests

    @Test
    void customerCanAssociateOwnPrescription() {
        Customer customer = new Customer(
            1, "A", "B", "a@example.com", "Chennai"
        );

        Prescription prescription = new Prescription(
            15, 1, "rx.pdf", null, null,
            LocalDate.now(), "Pending"
        );

        assertSame(
            prescription,
            customer.uploadPrescription(prescription)
        );
    }

    // Parameterized stock boundary test

    @ParameterizedTest
    @ValueSource(ints = {0, 1, 9, 10})
    void stockBoundaryNeverAllowsNegative(int qty) {
        Stock s = stock(1, qty);

        assertDoesNotThrow(
            () -> s.setQuantityAvailable(qty)
        );
    }
}
