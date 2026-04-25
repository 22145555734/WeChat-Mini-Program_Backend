package com.yinnnh.controller;


import com.yinnnh.common.Result;
import com.yinnnh.pojo.dto.OrderCreateDTO;
import com.yinnnh.service.OrderService;
import com.yinnnh.utils.UserContext;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    @Autowired
    private OrderService orderService;

    @PostMapping
    public Result<Long> createOrder(@RequestBody OrderCreateDTO dto) {
        Long userId = UserContext.getUserId();
        Long orderId = orderService.createOrder(userId, dto);
        return Result.success(orderId);
    }
}
