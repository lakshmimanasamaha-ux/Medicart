package com.medicart.entity;
public class Stock {
 private int stockId,medicineId,warehouseId,quantityAvailable;
 public Stock(){this(0,0,0,0);} public Stock(int id,int m,int w,int q){stockId=id;medicineId=m;warehouseId=w;setQuantityAvailable(q);}
 public int getStockId(){return stockId;} public void setStockId(int v){stockId=v;}
 public int getMedicineId(){return medicineId;} public void setMedicineId(int v){medicineId=v;}
 public int getWarehouseId(){return warehouseId;} public void setWarehouseId(int v){warehouseId=v;}
 public int getQuantityAvailable(){return quantityAvailable;} public void setQuantityAvailable(int v){if(v<0)throw new IllegalArgumentException("Stock quantity cannot be negative");quantityAvailable=v;}
 public String toString(){return "Stock "+stockId+" medicine="+medicineId+" warehouse="+warehouseId+" quantity="+quantityAvailable;}
}
