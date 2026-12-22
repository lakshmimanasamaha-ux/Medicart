package com.medicart.exception;
public class PrescriptionRequiredException extends RuntimeException {
    private static final long serialVersionUID = 1L;
  public PrescriptionRequiredException(String message){super(message);}
  public PrescriptionRequiredException(String message,Throwable cause){super(message,cause);}
}
