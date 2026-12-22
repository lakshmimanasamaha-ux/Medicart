package com.medicart.dao;

import com.medicart.entity.Stock;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

public class StockService implements IStockService {
    private static final CrudRepository<Stock> REPOSITORY = new CrudRepository<>(
            "stock", "stockid", "medicineid,warehouseid,quantityavailable", "?,?,?",
            "medicineid=?,warehouseid=?,quantityavailable=?",
            StockService::bindStock, StockService::bindStock, StockService::mapStock) {
        @Override
        protected void setGeneratedId(Stock value, int id) { value.setStockId(id); }
    };

    @Override
    public Optional<Stock> getStockById(int id) { return REPOSITORY.find(id); }
    @Override
    public List<Stock> getAllStocks() { return REPOSITORY.findAll(); }
    @Override
    public Stock addStock(Stock data) { return REPOSITORY.add(Objects.requireNonNull(data)); }
    @Override
    public Stock updateStock(Stock data) {
        Objects.requireNonNull(data, "Stock is required");
        return REPOSITORY.update(data, data.getStockId());
    }
    @Override
    public void deleteStock(int id) { REPOSITORY.delete(id); }

    private static void bindStock(PreparedStatement statement, Stock stock) throws SQLException {
        statement.setInt(1, stock.getMedicineId());
        statement.setInt(2, stock.getWarehouseId());
        statement.setInt(3, stock.getQuantityAvailable());
    }

    private static Stock mapStock(ResultSet result) throws SQLException {
        return new Stock(result.getInt("stockid"), result.getInt("medicineid"),
                result.getInt("warehouseid"), result.getInt("quantityavailable"));
    }
}
