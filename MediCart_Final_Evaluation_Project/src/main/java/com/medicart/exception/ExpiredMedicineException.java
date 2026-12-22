package com.medicart.exception;
public class ExpiredMedicineException extends RuntimeException {
    private static final long serialVersionUID = 1L;
  public ExpiredMedicineException(String message){super(message);}
  public ExpiredMedicineException(String message,Throwable cause){super(message,cause);}
}
