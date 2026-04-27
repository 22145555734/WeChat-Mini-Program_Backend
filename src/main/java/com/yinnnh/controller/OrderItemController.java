package com.yinnnh.controller;

import com.yinnnh.service.OrderItemService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping
public class OrderItemController {

    @Autowired
    private OrderItemService orderItemService;
}
