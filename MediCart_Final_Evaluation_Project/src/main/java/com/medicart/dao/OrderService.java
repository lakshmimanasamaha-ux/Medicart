package com.medicart.dao;

import com.medicart.entity.Order;
import com.medicart.exception.PrescriptionRequiredException;
import com.medicart.exception.OrderNotFoundException;
import java.sql.Connection;
import java.sql.Timestamp;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.List;
import java.util.Optional;
import java.util.Objects;

public class OrderService implements IOrderService {
    private static final CrudRepository<Order> REPOSITORY = new CrudRepository<>(
            "`order`", "orderid",
            "customerid,orderdate,prescriptionid,status,totalamount",
            "?,?,?,?,?",
            "customerid=?,orderdate=?,prescriptionid=?,status=?,totalamount=?",
            OrderService::bindOrder,
            OrderService::bindOrder,
            OrderService::mapOrder) {
        @Override
        protected void setGeneratedId(Order value, int id) { value.setOrderId(id); }
    };

    @Override
    public Order getOrderById(int id) {
        return REPOSITORY.find(id).orElseThrow(
                () -> new com.medicart.exception.OrderNotFoundException("Order not found: " + id));
    }

    public static Order requireOrder(Optional<Order> result, int id) {
        return result.orElseThrow(
                () -> new com.medicart.exception.OrderNotFoundException("Order not found: " + id));
    }

    @Override
    public List<Order> getAllOrders() { return REPOSITORY.findAll(); }

    @Override
    public Order addOrder(Order data) { return REPOSITORY.add(Objects.requireNonNull(data)); }

    @Override
    public Order updateOrder(Order data) {
        Objects.requireNonNull(data, "Order is required");
        return REPOSITORY.update(data, data.getOrderId());
    }

    @Override
    public void deleteOrder(int id) { REPOSITORY.delete(id); }

    @Override
    public Order shipOrder(int id) {
        ShipmentResult result;
        try {
            result = new com.medicart.util.DatabaseContext().inTransaction(connection -> {
                Order order = findOrderForUpdate(connection, id);
                if (order == null) return new ShipmentResult(null, "NOT_FOUND", null);

                String nextStatus = "Shipped";
                String prescriptionStatus = null;
                if (order.getPrescriptionId() > 0) {
                    prescriptionStatus = findPrescriptionStatus(connection, order.getPrescriptionId());
                    if (!"Approved".equalsIgnoreCase(prescriptionStatus)) {
                        nextStatus = "On Hold";
                    }
                }

                try (PreparedStatement update = connection.prepareStatement(
                        "UPDATE `order` SET status=? WHERE orderid=?")) {
                    update.setString(1, nextStatus);
                    update.setInt(2, id);
                    update.executeUpdate();
                }
                order.setStatus(nextStatus);
                return new ShipmentResult(order,
                        "On Hold".equals(nextStatus) ? "BLOCKED" : "SHIPPED", prescriptionStatus);
            });
        } catch (SQLException exception) {
            throw new IllegalStateException("Unable to process shipment for order " + id, exception);
        }

        if ("NOT_FOUND".equals(result.outcome())) {
            throw new OrderNotFoundException("Order not found: " + id);
        }
        if ("BLOCKED".equals(result.outcome())) {
            throw new PrescriptionRequiredException(
                    "Order placed On Hold: linked prescription status is " + result.prescriptionStatus());
        }
        return result.order();
    }

    private Order findOrderForUpdate(Connection connection, int id) throws SQLException {
        String sql = "SELECT orderid, customerid, orderdate, prescriptionid, status, totalamount "
                + "FROM `order` WHERE orderid=? FOR UPDATE";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, id);
            try (ResultSet result = statement.executeQuery()) {
                if (!result.next()) return null;
                int prescriptionId = result.getInt("prescriptionid");
                if (result.wasNull()) prescriptionId = 0;
                Timestamp orderDate = result.getTimestamp("orderdate");
                return new Order(result.getInt("orderid"), result.getInt("customerid"),
                        prescriptionId, 0, orderDate.toLocalDateTime(),
                        result.getString("status"), result.getBigDecimal("totalamount"));
            }
        }
    }

    private String findPrescriptionStatus(Connection connection, int prescriptionId) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(
                "SELECT status FROM prescription WHERE prescriptionid=? FOR UPDATE")) {
            statement.setInt(1, prescriptionId);
            try (ResultSet result = statement.executeQuery()) {
                return result.next() ? result.getString("status") : null;
            }
        }
    }

    private record ShipmentResult(Order order, String outcome, String prescriptionStatus) { }

    private static void bindOrder(PreparedStatement statement, Order value) throws SQLException {
        statement.setInt(1, value.getCustomerId());
        statement.setTimestamp(2, java.sql.Timestamp.valueOf(value.getOrderDate()));
        if (value.getPrescriptionId() == 0) statement.setNull(3, Types.INTEGER);
        else statement.setInt(3, value.getPrescriptionId());
        statement.setString(4, value.getStatus());
        statement.setBigDecimal(5, value.getTotalAmount());
    }

    private static Order mapOrder(ResultSet result) throws SQLException {
        java.sql.Timestamp orderDate = result.getTimestamp("orderdate");
        int prescriptionId = result.getInt("prescriptionid");
        if (result.wasNull()) prescriptionId = 0;
        return new Order(result.getInt("orderid"), result.getInt("customerid"),
                prescriptionId, 0, orderDate.toLocalDateTime(),
                result.getString("status"), result.getBigDecimal("totalamount"));
    }
}
