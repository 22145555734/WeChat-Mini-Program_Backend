package com.yinnnh.service;

import com.yinnnh.common.PageResult;
import com.yinnnh.pojo.dto.OrderCreateDTO;
import com.yinnnh.pojo.vo.OrderVO;
import org.springframework.stereotype.Service;

@Service
public interface OrderService {
    Long createOrder(Long userId, OrderCreateDTO dto);

    PageResult<OrderVO> getUserOrderList(Long userId, Integer status, Integer page, Integer limit);
}
