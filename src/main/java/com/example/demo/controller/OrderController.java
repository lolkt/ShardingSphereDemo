package com.example.demo.controller;

import com.example.demo.entity.Order;
import com.example.demo.entity.OrderItem;
import com.example.demo.service.OrderService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @PostMapping
    public ResponseEntity<Order> createOrder(@RequestBody Order order) {
        Order created = orderService.createOrder(order);
        return ResponseEntity.ok(created);
    }

    @PostMapping("/with-items")
    public ResponseEntity<Order> createOrderWithItems(@RequestBody Map<String, Object> request) {
        Order order = new Order();
        order.setOrderNo((String) request.get("orderNo"));
        order.setUserId(Long.valueOf(request.get("userId").toString()));
        order.setAmount(new java.math.BigDecimal(request.get("amount").toString()));
        order.setStatus(0);

        @SuppressWarnings("unchecked")
        List<Map<String, Object>> itemsMap = (List<Map<String, Object>>) request.get("items");
        List<OrderItem> items = itemsMap.stream().map(m -> {
            OrderItem item = new OrderItem();
            item.setProductName((String) m.get("productName"));
            item.setQuantity(Integer.valueOf(m.get("quantity").toString()));
            item.setPrice(new java.math.BigDecimal(m.get("price").toString()));
            return item;
        }).toList();

        Order created = orderService.createOrderWithItems(order, items);
        return ResponseEntity.ok(created);
    }

    @GetMapping("/{orderId}")
    public ResponseEntity<Order> getOrder(@PathVariable Long orderId) {
        Order order = orderService.getOrderById(orderId);
        return order != null ? ResponseEntity.ok(order) : ResponseEntity.notFound().build();
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<List<Order>> getOrdersByUser(@PathVariable Long userId) {
        return ResponseEntity.ok(orderService.getOrdersByUserId(userId));
    }

    @GetMapping
    public ResponseEntity<List<Order>> getAllOrders() {
        return ResponseEntity.ok(orderService.getAllOrders());
    }

    @DeleteMapping("/{orderId}")
    public ResponseEntity<Void> deleteOrder(@PathVariable Long orderId) {
        boolean deleted = orderService.deleteOrder(orderId);
        return deleted ? ResponseEntity.noContent().build() : ResponseEntity.notFound().build();
    }
}