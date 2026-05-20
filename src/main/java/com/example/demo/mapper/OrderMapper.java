package com.example.demo.mapper;

import com.example.demo.entity.Order;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface OrderMapper {

    int insert(Order order);

    int batchInsert(@Param("list") List<Order> orders);

    Order selectById(@Param("orderId") Long orderId);

    List<Order> selectByUserId(@Param("userId") Long userId);

    List<Order> selectAll();

    int deleteById(@Param("orderId") Long orderId);
}