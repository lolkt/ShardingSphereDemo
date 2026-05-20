package com.example.demo.mapper;

import com.example.demo.entity.OrderItem;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface OrderItemMapper {

    int insert(OrderItem orderItem);

    int batchInsert(@Param("list") List<OrderItem> items);

    List<OrderItem> selectByOrderId(@Param("orderId") Long orderId);

    List<OrderItem> selectAll();

    int deleteByOrderId(@Param("orderId") Long orderId);
}