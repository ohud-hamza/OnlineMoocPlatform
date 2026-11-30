package com.mooc.onlinemooc.service.Impl;

import com.mooc.onlinemooc.entity.OrderItem;
import com.mooc.onlinemooc.exception.NotFoundException;
import com.mooc.onlinemooc.repository.OrderItemRepository;
import com.mooc.onlinemooc.service.OrderItemService;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class OrderItemServiceImpl implements OrderItemService {

    private final OrderItemRepository orderItemRepository;

    public OrderItemServiceImpl(
            OrderItemRepository orderItemRepository) {
        this.orderItemRepository = orderItemRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public OrderItem getOrderItemById(Long id) {
        return orderItemRepository.findById(id)
                .orElseThrow(() ->
                        new NotFoundException(
                                "Order item not found: " + id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<OrderItem> getAllOrderItems() {
        return orderItemRepository.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public List<OrderItem> getOrderItemsByOrder(Long orderId) {
        return orderItemRepository.findByOrderId(orderId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<OrderItem> getOrderItemsByCourse(Long courseId) {
        return orderItemRepository.findByCourseId(courseId);
    }

    @Override
    public OrderItem createOrderItem(OrderItem orderItem) {
        return orderItemRepository.save(orderItem);
    }

    @Override
    public OrderItem updateOrderItem(
            Long id,
            OrderItem updatedOrderItem) {
        OrderItem existingOrderItem = getOrderItemById(id);

        if (updatedOrderItem.getPrice() != null) {
            existingOrderItem.setPrice(
                    updatedOrderItem.getPrice());
        }

        return orderItemRepository.save(existingOrderItem);
    }

    @Override
    public void deleteOrderItem(Long id) {
        OrderItem orderItem = getOrderItemById(id);
        orderItemRepository.delete(orderItem);
    }
}
