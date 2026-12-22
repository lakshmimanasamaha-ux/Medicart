package com.medicart.exception;
public class PrescriptionAlreadyVerifiedException extends RuntimeException {
    private static final long serialVersionUID = 1L;
  public PrescriptionAlreadyVerifiedException(String message){super(message);}
  public PrescriptionAlreadyVerifiedException(String message,Throwable cause){super(message,cause);}
}
