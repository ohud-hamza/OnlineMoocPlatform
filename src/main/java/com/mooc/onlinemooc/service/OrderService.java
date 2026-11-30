package com.mooc.onlinemooc.service;

import com.mooc.onlinemooc.entity.Order;
import com.mooc.onlinemooc.entity.OrderStatus;

import java.util.List;

public interface OrderService {

    Order getOrderById(Long id);

    List<Order> getAllOrders();

    List<Order> getOrdersByStudent(Long studentId);

    List<Order> getOrdersByStatus(OrderStatus status);

    Order createOrder(Order order);

    Order updateOrder(
            Long id,
            Order updatedOrder);

    void deleteOrder(Long id);
}
