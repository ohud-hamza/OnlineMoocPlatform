package com.mooc.onlinemooc.service.Impl;

import com.mooc.onlinemooc.entity.Order;
import com.mooc.onlinemooc.entity.OrderStatus;
import com.mooc.onlinemooc.exception.NotFoundException;
import com.mooc.onlinemooc.repository.OrderRepository;
import com.mooc.onlinemooc.service.AuditLogService;
import com.mooc.onlinemooc.service.OrderService;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class OrderServiceImpl implements OrderService {

    private final OrderRepository orderRepository;
    private final AuditLogService auditLogService;

    public OrderServiceImpl(
            OrderRepository orderRepository,
            AuditLogService auditLogService) {
        this.orderRepository = orderRepository;
        this.auditLogService = auditLogService;
    }

    @Override
    @Transactional(readOnly = true)
    public Order getOrderById(Long id) {
        return orderRepository.findById(id)
                .orElseThrow(() ->
                        new NotFoundException(
                                "Order not found: " + id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<Order> getAllOrders() {
        return orderRepository.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public List<Order> getOrdersByStudent(Long studentId) {
        return orderRepository.findByStudentId(studentId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Order> getOrdersByStatus(OrderStatus status) {
        return orderRepository.findByStatus(status);
    }

    @Override
    public Order createOrder(Order order) {
        Order savedOrder = orderRepository.save(order);

        auditLogService.record(
                "ORDER_CREATED",
                "Order",
                savedOrder.getId(),
                "student=" + savedOrder.getStudent().getId()
                        + ", total=" + savedOrder.getTotalAmount()
                        + " " + savedOrder.getCurrency()
                        + ", status=" + savedOrder.getStatus());

        return savedOrder;
    }

    @Override
    public Order updateOrder(
            Long id,
            Order updatedOrder) {
        Order existingOrder = getOrderById(id);

        OrderStatus previousStatus = existingOrder.getStatus();

        if (updatedOrder.getTotalAmount() != null) {
            existingOrder.setTotalAmount(
                    updatedOrder.getTotalAmount());
        }

        if (updatedOrder.getCurrency() != null) {
            existingOrder.setCurrency(updatedOrder.getCurrency());
        }

        if (updatedOrder.getStatus() != null) {
            existingOrder.setStatus(updatedOrder.getStatus());
        }

        Order savedOrder = orderRepository.save(existingOrder);

        auditLogService.record(
                "ORDER_UPDATED",
                "Order",
                savedOrder.getId(),
                "total=" + savedOrder.getTotalAmount()
                        + " " + savedOrder.getCurrency()
                        + ", status " + previousStatus + " -> "
                        + savedOrder.getStatus());

        return savedOrder;
    }

    @Override
    public void deleteOrder(Long id) {
        Order order = getOrderById(id);
        orderRepository.delete(order);
    }
}
