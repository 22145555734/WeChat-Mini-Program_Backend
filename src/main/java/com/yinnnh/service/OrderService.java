package com.yinnnh.service;

import com.yinnnh.pojo.dto.OrderCreateDTO;
import org.springframework.stereotype.Service;

@Service
public interface OrderService {
    Long createOrder(Long userId, OrderCreateDTO dto);
}
