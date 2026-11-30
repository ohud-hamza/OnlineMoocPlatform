package com.mooc.onlinemooc.controller;

import com.mooc.onlinemooc.entity.Order;
import com.mooc.onlinemooc.entity.OrderStatus;
import com.mooc.onlinemooc.service.OrderService;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/orders")
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    // Get all orders
    @GetMapping
    public ResponseEntity<List<Order>> getAllOrders() {
        return ResponseEntity.ok(
                orderService.getAllOrders());
    }

    // Get order by ID
    @GetMapping("/{id}")
    public ResponseEntity<Order> getOrderById(
            @PathVariable Long id) {
        return ResponseEntity.ok(
                orderService.getOrderById(id));
    }

    // Get all orders of a student
    @GetMapping("/student/{studentId}")
    public ResponseEntity<List<Order>> getOrdersByStudent(
            @PathVariable Long studentId) {
        return ResponseEntity.ok(
                orderService.getOrdersByStudent(studentId));
    }

    // Get all orders with a status
    @GetMapping("/status/{status}")
    public ResponseEntity<List<Order>> getOrdersByStatus(
            @PathVariable OrderStatus status) {
        return ResponseEntity.ok(
                orderService.getOrdersByStatus(status));
    }

    // Create an order
    @PostMapping
    public ResponseEntity<Order> createOrder(
            @RequestBody Order order) {
        Order createdOrder =
                orderService.createOrder(order);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(createdOrder);
    }

    // Update an order
    @PutMapping("/{id}")
    public ResponseEntity<Order> updateOrder(
            @PathVariable Long id,
            @RequestBody Order order) {
        return ResponseEntity.ok(
                orderService.updateOrder(id, order));
    }

    // Delete an order
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteOrder(
            @PathVariable Long id) {
        orderService.deleteOrder(id);
        return ResponseEntity.noContent().build();
    }
}
