package com.example.demo.service;

import com.example.demo.entity.Order;
import com.example.demo.entity.OrderItem;

import java.util.List;

public interface OrderService {

    Order createOrder(Order order);

    Order createOrderWithItems(Order order, List<OrderItem> items);

    Order getOrderById(Long orderId);

    List<Order> getOrdersByUserId(Long userId);

    List<Order> getAllOrders();

    boolean deleteOrder(Long orderId);
}