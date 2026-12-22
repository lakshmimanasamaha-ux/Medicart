package com.medicart.entity;

import com.medicart.exception.InsufficientStockException;
import com.medicart.exception.WarehouseCapacityException;
import java.util.ArrayList;
import java.util.List;

/** Warehouse entity. Stock records are composed in memory for domain demonstrations. */
public class Warehouse {
    private int warehouseId;
    private String warehouseName;
    private String city;
    private int capacityPerItem = 10_000;
    private final List<Stock> stocks = new ArrayList<>();

    public Warehouse() { this(0, "", ""); }
    public Warehouse(int id, String name, String city) {
        this.warehouseId = id;
        this.warehouseName = name;
        this.city = city;
    }

    public int getWarehouseId() { return warehouseId; }
    public void setWarehouseId(int value) { warehouseId = value; }
    public String getWarehouseName() { return warehouseName; }
    public void setWarehouseName(String value) { warehouseName = value; }
    public String getCity() { return city; }
    public void setCity(String value) { city = value; }
    public int getCapacityPerItem() { return capacityPerItem; }
    public void setCapacityPerItem(int value) {
        if (value < 0) throw new IllegalArgumentException("Capacity cannot be negative.");
        capacityPerItem = value;
    }
    public List<Stock> getStocks() { return List.copyOf(stocks); }

    public void addStock(Stock stock) {
        if (stock == null || stock.getWarehouseId() != warehouseId) {
            throw new IllegalArgumentException("Stock must belong to this warehouse.");
        }
        stocks.add(stock);
    }

    public void reserveStock(Stock stock, int quantity) {
        if (quantity <= 0 || stock == null || stock.getQuantityAvailable() < quantity) {
            throw new InsufficientStockException("Insufficient stock at " + warehouseName);
        }
        stock.setQuantityAvailable(stock.getQuantityAvailable() - quantity);
    }

    public void reserveStock(Medicine medicine, int quantity) {
        Stock stock = stocks.stream()
                .filter(item -> item.getMedicineId() == medicine.getMedicineId())
                .findFirst()
                .orElseThrow(() -> new InsufficientStockException("Medicine is not stocked at " + warehouseName));
        reserveStock(stock, quantity);
    }

    public void releaseStock(Stock stock, int quantity) {
        if (stock == null || quantity <= 0) throw new IllegalArgumentException("Valid stock and quantity are required.");
        if (stock.getQuantityAvailable() + quantity > capacityPerItem) {
            throw new WarehouseCapacityException("Warehouse capacity exceeded at " + warehouseName);
        }
        stock.setQuantityAvailable(stock.getQuantityAvailable() + quantity);
    }

    public void releaseStock(Medicine medicine, int quantity) {
        Stock stock = stocks.stream()
                .filter(item -> item.getMedicineId() == medicine.getMedicineId())
                .findFirst()
                .orElseThrow(() -> new InsufficientStockException("Stock record not found at " + warehouseName));
        releaseStock(stock, quantity);
    }

    @Override
    public String toString() { return warehouseId + " - " + warehouseName + " (" + city + ")"; }
}
