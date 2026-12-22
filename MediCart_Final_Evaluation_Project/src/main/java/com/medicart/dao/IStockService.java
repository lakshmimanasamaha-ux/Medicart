package com.medicart.dao;
import com.medicart.entity.Stock; import java.util.*;
public interface IStockService {
  Optional<Stock> getStockById(int stockId);
  List<Stock> getAllStocks();
  Stock addStock(Stock data);
  Stock updateStock(Stock data);
  void deleteStock(int stockId);
}
