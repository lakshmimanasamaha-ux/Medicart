
package com.medicart.dao;

import com.medicart.entity.Order;

public class OrderApplicationService {

    private final IOrderService orderDao;

    public OrderApplicationService(IOrderService orderDao) {
        this.orderDao = orderDao;
    }

    public Order placeOrder(
            Order order,
            boolean containsPrescriptionMedicine,
            boolean approvedPrescription) {

        order.validatePrescription(
            containsPrescriptionMedicine,
            approvedPrescription
        );

        order.setStatus("Confirmed");

        // Save order
        return orderDao.addOrder(order);
    }
}
