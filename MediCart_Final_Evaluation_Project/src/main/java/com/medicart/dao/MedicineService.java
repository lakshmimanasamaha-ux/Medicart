package com.medicart.dao;

import com.medicart.entity.Medicine;
import com.medicart.entity.OverTheCounterMedicine;
import com.medicart.entity.PrescriptionMedicine;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Objects;
import java.util.Optional;


public class MedicineService implements IMedicineService {
    private static final CrudRepository<Medicine> REPOSITORY = new CrudRepository<>(
            "medicine", "medicineid", "name,requiresprescription,price,expirydate,warehouseid", "?,?,?,?,?",
            "name=?,requiresprescription=?,price=?,expirydate=?,warehouseid=?",
            MedicineService::bindMedicine, MedicineService::bindMedicine, MedicineService::mapMedicine) {
        @Override
        protected void setGeneratedId(Medicine value, int id) { value.setMedicineId(id); }
    };

    @Override
    public Optional<Medicine> getMedicineById(int id) { return REPOSITORY.find(id); }
    @Override
    public List<Medicine> getAllMedicines() { return REPOSITORY.findAll(); }
    @Override
    public Medicine addMedicine(Medicine data) { return REPOSITORY.add(Objects.requireNonNull(data)); }
    @Override
    public Medicine updateMedicine(Medicine data) {
        Objects.requireNonNull(data, "Medicine is required");
        return REPOSITORY.update(data, data.getMedicineId());
    }
    @Override
    public void deleteMedicine(int id) { REPOSITORY.delete(id); }

    private static void bindMedicine(PreparedStatement statement, Medicine medicine) throws SQLException {
        statement.setString(1, medicine.getName());
        statement.setBoolean(2, medicine.isRequiresPrescription());
        statement.setBigDecimal(3, medicine.getPrice());
        statement.setDate(4, java.sql.Date.valueOf(medicine.getExpiryDate()));
        statement.setInt(5, medicine.getWarehouseId());
    }

    private static Medicine mapMedicine(ResultSet result) throws SQLException {
        int id = result.getInt("medicineid");
        String name = result.getString("name");
        boolean prescriptionRequired = result.getBoolean("requiresprescription");
        java.math.BigDecimal price = result.getBigDecimal("price");
        java.time.LocalDate expiry = result.getDate("expirydate").toLocalDate();
        int warehouseId = result.getInt("warehouseid");
        return prescriptionRequired
                ? new PrescriptionMedicine(id, name, price, expiry, warehouseId)
                : new OverTheCounterMedicine(id, name, price, expiry, warehouseId);
    }
}
