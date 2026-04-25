package com.yinnnh.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.yinnnh.common.OrderStatusEnum;
import com.yinnnh.common.ResultEnum;
import com.yinnnh.mapper.OrderMapper;
import com.yinnnh.pojo.dto.OrderCreateDTO;
import com.yinnnh.pojo.entity.Cart;
import com.yinnnh.pojo.entity.Order;
import com.yinnnh.service.OrderService;
import com.yinnnh.service.CartService;
import com.yinnnh.utils.OrderNoGeneratorUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class OrderServiceImpl implements OrderService {

    @Autowired
    private OrderMapper orderMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createOrder(Long userId, OrderCreateDTO dto) {
        // 1. 生成订单号（用你自己的工具类）
        String orderNo = OrderNoGeneratorUtil.generate();

        // 2. 计算订单金额（简化版，实际项目需要查询商品价格）
        BigDecimal totalAmount = BigDecimal.ZERO;
        for (OrderCreateDTO.OrderItemDTO item : dto.getItems()) {
            // 这里简化为单价100元，实际项目需从商品表查询
            BigDecimal price = new BigDecimal("100");
            BigDecimal itemAmount = price.multiply(new BigDecimal(item.getQuantity()));
            totalAmount = totalAmount.add(itemAmount);
        }

        // 3. 构建订单主记录
        Order order = new Order();
        order.setOrderNo(orderNo);
        order.setUserId(userId);
        order.setAddressId(dto.getAddressId());
        order.setTotalAmount(totalAmount);
        order.setPayAmount(totalAmount); // 暂不考虑优惠
        order.setStatus(OrderStatusEnum.WAIT_PAY.getCode()); // 待付款
        order.setCreateTime(LocalDateTime.now());
        order.setUpdateTime(LocalDateTime.now());

        // 4. 插入订单
        orderMapper.insert(order);

        // 5. （可选）如果是从购物车下单，删除对应购物车商品
        // List<Long> bookIds = dto.getItems().stream()
        //         .map(OrderCreateDTO.OrderItemDTO::getBookId)
        //         .collect(Collectors.toList());
        // cartService.removeByUserIdAndBookIds(userId, bookIds);

        return order.getId();
    }
}