package com.mooc.onlinemooc.service;

import com.mooc.onlinemooc.entity.OrderItem;

import java.util.List;

public interface OrderItemService {

    OrderItem getOrderItemById(Long id);

    List<OrderItem> getAllOrderItems();

    List<OrderItem> getOrderItemsByOrder(Long orderId);

    List<OrderItem> getOrderItemsByCourse(Long courseId);

    OrderItem createOrderItem(OrderItem orderItem);

    OrderItem updateOrderItem(
            Long id,
            OrderItem updatedOrderItem);

    void deleteOrderItem(Long id);
}
