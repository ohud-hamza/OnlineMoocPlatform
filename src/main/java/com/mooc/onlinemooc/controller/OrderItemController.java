package com.mooc.onlinemooc.controller;

import com.mooc.onlinemooc.entity.OrderItem;
import com.mooc.onlinemooc.service.OrderItemService;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/order-items")
public class OrderItemController {

    private final OrderItemService orderItemService;

    public OrderItemController(
            OrderItemService orderItemService) {
        this.orderItemService = orderItemService;
    }

    // Get all order items
    @GetMapping
    public ResponseEntity<List<OrderItem>> getAllOrderItems() {
        return ResponseEntity.ok(
                orderItemService.getAllOrderItems());
    }

    // Get order item by ID
    @GetMapping("/{id}")
    public ResponseEntity<OrderItem> getOrderItemById(
            @PathVariable Long id) {
        return ResponseEntity.ok(
                orderItemService.getOrderItemById(id));
    }

    // Get all items of an order
    @GetMapping("/order/{orderId}")
    public ResponseEntity<List<OrderItem>> getOrderItemsByOrder(
            @PathVariable Long orderId) {
        return ResponseEntity.ok(
                orderItemService.getOrderItemsByOrder(orderId));
    }

    // Get all order items of a course
    @GetMapping("/course/{courseId}")
    public ResponseEntity<List<OrderItem>> getOrderItemsByCourse(
            @PathVariable Long courseId) {
        return ResponseEntity.ok(
                orderItemService.getOrderItemsByCourse(courseId));
    }

    // Create an order item
    @PostMapping
    public ResponseEntity<OrderItem> createOrderItem(
            @RequestBody OrderItem orderItem) {
        OrderItem createdOrderItem =
                orderItemService.createOrderItem(orderItem);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(createdOrderItem);
    }

    // Update an order item
    @PutMapping("/{id}")
    public ResponseEntity<OrderItem> updateOrderItem(
            @PathVariable Long id,
            @RequestBody OrderItem orderItem) {
        return ResponseEntity.ok(
                orderItemService.updateOrderItem(id, orderItem));
    }

    // Delete an order item
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteOrderItem(
            @PathVariable Long id) {
        orderItemService.deleteOrderItem(id);
        return ResponseEntity.noContent().build();
    }
}
