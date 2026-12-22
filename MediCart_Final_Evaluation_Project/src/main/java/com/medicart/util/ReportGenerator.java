package com.medicart.util;

import com.medicart.entity.Medicine;
import com.medicart.entity.Order;
import com.medicart.entity.OrderItem;
import com.medicart.entity.Prescription;
import com.medicart.entity.Stock;

import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/** Collection-based implementation of the six case-study reports. */
public class ReportGenerator {
    public List<Medicine> getMedicinesNearExpiry(List<Medicine> medicines, int daysThreshold) {
        if (medicines == null || medicines.isEmpty() || daysThreshold < 0) return List.of();
        return medicines.stream().filter(medicine -> medicine.isNearExpiry(daysThreshold)).toList();
    }

    public List<Stock> getLowStockMedicines(List<Stock> stockRecords, int threshold) {
        if (stockRecords == null || stockRecords.isEmpty() || threshold < 0) return List.of();
        return stockRecords.stream()
                .filter(stock -> stock.getQuantityAvailable() < threshold)
                .toList();
    }

    public Map<Integer, Integer> getTopSellingMedicines(List<OrderItem> orderItems, int topN) {
        if (orderItems == null || orderItems.isEmpty() || topN <= 0) return Map.of();
        return orderItems.stream()
                .collect(Collectors.groupingBy(OrderItem::getMedicineId,
                        Collectors.summingInt(OrderItem::getQuantity)))
                .entrySet().stream()
                .sorted(Map.Entry.<Integer, Integer>comparingByValue().reversed())
                .limit(topN)
                .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue,
                        (first, second) -> first, LinkedHashMap::new));
    }

    public List<Prescription> getPendingPrescriptions(List<Prescription> prescriptions) {
        if (prescriptions == null || prescriptions.isEmpty()) return List.of();
        return prescriptions.stream()
                .filter(prescription -> "Pending".equalsIgnoreCase(prescription.getStatus()))
                .sorted(Comparator.comparing(Prescription::getUploadedOn,
                        Comparator.nullsLast(Comparator.naturalOrder())))
                .toList();
    }

    public Map<String, BigDecimal> getMonthlyRevenueByWarehouse(List<Order> orders) {
        if (orders == null || orders.isEmpty()) return Map.of();
        Set<String> revenueStatuses = Set.of("Confirmed", "Shipped", "Completed");
        return orders.stream()
                .filter(order -> revenueStatuses.contains(order.getStatus()))
                .collect(Collectors.groupingBy(
                        order -> order.getWarehouseId() + "-" + YearMonth.from(order.getOrderDate()),
                        Collectors.reducing(BigDecimal.ZERO, Order::getTotalAmount, BigDecimal::add)));
    }

    public Map<Integer, Long> getFrequentCustomers(List<Order> orders, int minOrders) {
        if (orders == null || orders.isEmpty() || minOrders < 0) return Map.of();
        return orders.stream()
                .collect(Collectors.groupingBy(Order::getCustomerId, Collectors.counting()))
                .entrySet().stream()
                .filter(entry -> entry.getValue() > minOrders)
                .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue));
    }
}
