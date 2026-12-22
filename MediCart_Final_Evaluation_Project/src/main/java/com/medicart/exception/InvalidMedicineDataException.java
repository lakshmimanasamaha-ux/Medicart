package com.medicart.exception;
public class InvalidMedicineDataException extends RuntimeException {
    private static final long serialVersionUID = 1L;
  public InvalidMedicineDataException(String message){super(message);}
  public InvalidMedicineDataException(String message,Throwable cause){super(message,cause);}
}
