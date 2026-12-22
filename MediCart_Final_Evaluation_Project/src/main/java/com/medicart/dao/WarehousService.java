package com.medicart.dao;

import com.medicart.entity.Warehouse;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

public class WarehousService implements IWarehousService {
    private static final CrudRepository<Warehouse> REPOSITORY = new CrudRepository<>(
            "warehous", "warehouseid", "warehousename,city", "?,?", "warehousename=?,city=?",
            WarehousService::bindWarehouse, WarehousService::bindWarehouse, WarehousService::mapWarehouse) {
        @Override
        protected void setGeneratedId(Warehouse value, int id) { value.setWarehouseId(id); }
    };

    @Override
    public Optional<Warehouse> getWarehousById(int id) { return REPOSITORY.find(id); }
    @Override
    public List<Warehouse> getAllWarehouses() { return REPOSITORY.findAll(); }
    @Override
    public Warehouse addWarehous(Warehouse data) { return REPOSITORY.add(Objects.requireNonNull(data)); }
    @Override
    public Warehouse updateWarehous(Warehouse data) {
        Objects.requireNonNull(data, "Warehouse is required");
        return REPOSITORY.update(data, data.getWarehouseId());
    }
    @Override
    public void deleteWarehous(int id) { REPOSITORY.delete(id); }

    private static void bindWarehouse(PreparedStatement statement, Warehouse warehouse) throws SQLException {
        statement.setString(1, warehouse.getWarehouseName());
        statement.setString(2, warehouse.getCity());
    }

    private static Warehouse mapWarehouse(ResultSet result) throws SQLException {
        return new Warehouse(result.getInt("warehouseid"),
                result.getString("warehousename"), result.getString("city"));
    }
}
