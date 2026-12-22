package com.medicart.dao;
import com.medicart.entity.Customer; import com.medicart.entity.Prescription; import java.util.*;
public interface ICustomerService {
  Optional<Customer> getCustomerById(int customerId);
  List<Customer> getAllCustomers();
  Customer addCustomer(Customer data);
  Customer updateCustomer(Customer data);
  void deleteCustomer(int customerId);

  default Prescription uploadPrescription(Customer customer, Prescription prescription) {
    if (customer == null) throw new IllegalArgumentException("Customer is required.");
    return customer.uploadPrescription(prescription);
  }
}
