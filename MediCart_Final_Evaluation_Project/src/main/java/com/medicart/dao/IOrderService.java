package com.medicart.dao;

import com.medicart.entity.Order;
import java.util.List;

public interface IOrderService {
    Order getOrderById(int orderId);
    List<Order> getAllOrders();
    Order addOrder(Order data);
    Order updateOrder(Order data);
    void deleteOrder(int orderId);

    /** Ships an order only when its linked prescription is approved. */
    Order shipOrder(int orderId);

    default Order checkout(Order order) {
        order.checkout();
        return addOrder(order);
    }
}
