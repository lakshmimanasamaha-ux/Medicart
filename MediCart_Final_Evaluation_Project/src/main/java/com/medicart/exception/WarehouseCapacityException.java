package com.medicart.exception;
public class WarehouseCapacityException extends RuntimeException {
    private static final long serialVersionUID = 1L;
  public WarehouseCapacityException(String message){super(message);}
  public WarehouseCapacityException(String message,Throwable cause){super(message,cause);}
}
