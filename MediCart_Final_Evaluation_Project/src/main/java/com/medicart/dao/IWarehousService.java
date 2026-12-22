package com.medicart.dao;
import com.medicart.entity.Warehouse; import com.medicart.entity.Stock; import java.util.*;
public interface IWarehousService {
  Optional<Warehouse> getWarehousById(int warehousId);
  List<Warehouse> getAllWarehouses();
  Warehouse addWarehous(Warehouse data);
  Warehouse updateWarehous(Warehouse data);
  void deleteWarehous(int warehousId);

  default void reserveStock(Warehouse warehouse, Stock stock, int quantity) {
    warehouse.reserveStock(stock, quantity);
  }

  default void releaseStock(Warehouse warehouse, Stock stock, int quantity) {
    warehouse.releaseStock(stock, quantity);
  }
}
