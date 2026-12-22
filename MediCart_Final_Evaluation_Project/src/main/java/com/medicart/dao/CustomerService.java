package com.medicart.dao;

import com.medicart.entity.Customer;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/** JDBC service for customer CRUD operations. */
public class CustomerService implements ICustomerService {
    private static final CrudRepository<Customer> REPOSITORY = new CrudRepository<>(
            "customer", "customerid", "firstname,lastname,email,address", "?,?,?,?",
            "firstname=?,lastname=?,email=?,address=?",
            CustomerService::bindCustomer, CustomerService::bindCustomer, CustomerService::mapCustomer) {
        @Override
        protected void setGeneratedId(Customer value, int id) { value.setCustomerId(id); }
    };

    @Override
    public Optional<Customer> getCustomerById(int id) { return REPOSITORY.find(id); }
    @Override
    public List<Customer> getAllCustomers() { return REPOSITORY.findAll(); }
    @Override
    public Customer addCustomer(Customer data) { return REPOSITORY.add(Objects.requireNonNull(data)); }
    @Override
    public Customer updateCustomer(Customer data) {
        Objects.requireNonNull(data, "Customer is required");
        return REPOSITORY.update(data, data.getCustomerId());
    }
    @Override
    public void deleteCustomer(int id) { REPOSITORY.delete(id); }

    private static void bindCustomer(PreparedStatement statement, Customer customer) throws SQLException {
        statement.setString(1, customer.getFirstName());
        statement.setString(2, customer.getLastName());
        statement.setString(3, customer.getEmail());
        statement.setString(4, customer.getAddress());
    }

    private static Customer mapCustomer(ResultSet result) throws SQLException {
        return new Customer(result.getInt("customerid"), result.getString("firstname"),
                result.getString("lastname"), result.getString("email"), result.getString("address"));
    }
}
