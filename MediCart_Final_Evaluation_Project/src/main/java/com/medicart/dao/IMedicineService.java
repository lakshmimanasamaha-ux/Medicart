package com.medicart.dao;
import com.medicart.entity.Medicine; import java.util.*;
public interface IMedicineService {
  Optional<Medicine> getMedicineById(int medicineId);
  List<Medicine> getAllMedicines();
  Medicine addMedicine(Medicine data);
  Medicine updateMedicine(Medicine data);
  void deleteMedicine(int medicineId);
}
