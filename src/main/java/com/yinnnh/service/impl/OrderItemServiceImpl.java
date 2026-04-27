package com.yinnnh.service.impl;

import com.yinnnh.mapper.OrderItemMapper;
import com.yinnnh.service.OrderItemService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class OrderItemServiceImpl implements OrderItemService {
    @Autowired
    private OrderItemMapper orderItemMapper;
}
