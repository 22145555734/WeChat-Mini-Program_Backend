package com.yinnnh.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import com.yinnnh.common.OrderStatusEnum;
import com.yinnnh.common.PageResult;
import com.yinnnh.common.ResultEnum;
import com.yinnnh.exception.BizException;
import com.yinnnh.mapper.AddressMapper;
import com.yinnnh.mapper.BookMapper;
import com.yinnnh.mapper.OrderItemMapper;
import com.yinnnh.mapper.OrderMapper;
import com.yinnnh.pojo.dto.OrderCreateDTO;
import com.yinnnh.pojo.entity.Address;
import com.yinnnh.pojo.entity.Book;
import com.yinnnh.pojo.entity.Order;
import com.yinnnh.pojo.entity.OrderItem;
import com.yinnnh.pojo.vo.OrderItemVO;
import com.yinnnh.pojo.vo.OrderVO;
import com.yinnnh.service.OrderService;
import com.yinnnh.utils.OrderNoGeneratorUtil;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class OrderServiceImpl implements OrderService {

    @Autowired
    private OrderMapper orderMapper;
    @Autowired
    private OrderItemMapper orderItemMapper;
    @Autowired
    private AddressMapper addressMapper;
    @Autowired
    private BookMapper bookMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createOrder(Long userId, OrderCreateDTO dto) {
        // ===================== 1. 用你自己的工具类生成订单号 =====================
        String orderNo = OrderNoGeneratorUtil.generate();

        // ===================== 2. 收货地址越权校验（必须有） =====================
        Address address = addressMapper.selectById(dto.getAddressId());
        if (address == null) {
            throw new BizException(ResultEnum.DATA_NOT_EXIST);
        }
        if (!address.getUserId().equals(userId)) {
            throw new BizException(ResultEnum.FORBIDDEN); // 严格按你规定的格式
        }

        // ===================== 3. 商品校验&库存扣减&金额计算&订单项构建 =====================
        List<OrderItem> orderItemList = new ArrayList<>();
        BigDecimal totalAmount = BigDecimal.ZERO;

        for (OrderCreateDTO.OrderItemDTO itemDTO : dto.getItems()) {
            // 3.1 校验商品是否存在
            Book book = bookMapper.selectById(itemDTO.getBookId());
            if (book == null) {
                throw new BizException(ResultEnum.DATA_NOT_EXIST);
            }
            // 3.2 校验购买数量
            if (itemDTO.getQuantity() <= 0) {
                throw new BizException(ResultEnum.PARAM_ERROR);
            }
            // 3.3 校验库存
            if (book.getStock() < itemDTO.getQuantity()) {
                throw new BizException(ResultEnum.STOCK_NOT_ENOUGH);
            }

            // 3.4 扣减库存（乐观锁，防止超卖）
            int update = bookMapper.decreaseStock(book.getId(), itemDTO.getQuantity());
            if (update == 0) {
                throw new BizException(ResultEnum.STOCK_NOT_ENOUGH);
            }

            // 3.5 计算金额（以数据库价格为准，防止前端篡改）
            BigDecimal itemTotal = book.getPrice().multiply(BigDecimal.valueOf(itemDTO.getQuantity()));
            totalAmount = totalAmount.add(itemTotal);

            // 3.6 构建订单项
            OrderItem orderItem = new OrderItem();
            orderItem.setOrderNo(orderNo);
            orderItem.setProductId(book.getId());
            orderItem.setProductName(book.getTitle());
            orderItem.setProductImage(book.getCover());
            orderItem.setProductPrice(book.getPrice());
            orderItem.setQuantity(itemDTO.getQuantity());
            orderItem.setTotalPrice(itemTotal);
            orderItem.setCreateTime(LocalDateTime.now());
            orderItemList.add(orderItem);
        }

        // ===================== 4. 构建订单主记录（用你自己的枚举） =====================
        Order order = new Order();
        order.setOrderNo(orderNo);
        order.setUserId(userId);
        order.setAddressId(dto.getAddressId());
        order.setTotalAmount(totalAmount);
        order.setPayAmount(totalAmount);
        order.setFreight(BigDecimal.ZERO);
        order.setDiscountAmount(BigDecimal.ZERO);
        order.setStatus(OrderStatusEnum.WAIT_PAY.getCode()); // 用你自己的枚举
        order.setCreateTime(LocalDateTime.now());
        order.setUpdateTime(LocalDateTime.now());
        order.setDeleted(0);

        // 5. 插入订单
        orderMapper.insert(order);

        // 6. 批量插入订单项（回填订单ID）
        for (OrderItem item : orderItemList) {
            item.setOrderId(order.getId());
            orderItemMapper.insert(item);
        }

        return order.getId();
    }

    @Override
    public PageResult<OrderVO> getUserOrderList(Long userId, Integer status, Integer page, Integer limit) {
        // 1. 开启分页 (PageHelper 会自动拦截紧随其后的第一个查询)
        PageHelper.startPage(page, limit);

        // 2. 执行查询订单主表
        var wrapper = Wrappers.lambdaQuery(Order.class);
        wrapper.eq(Order::getUserId, userId)
                .eq(Order::getDeleted, 0)
                .eq(status != null, Order::getStatus, status)
                .orderByDesc(Order::getCreateTime);
        List<Order> orderList = orderMapper.selectList(wrapper);

        // 3. 强转为 Page 对象以获取总记录数
        Page<Order> p = (Page<Order>) orderList;

        // 4. 组装VO，关联查询订单商品明细
        List<OrderVO> voList = p.getResult().stream().map(order -> {
            OrderVO vo = new OrderVO();
            BeanUtils.copyProperties(order, vo);

            // 查询该订单的所有商品
            var itemWrapper = Wrappers.lambdaQuery(OrderItem.class);
            itemWrapper.eq(OrderItem::getOrderId, order.getId());
            List<OrderItem> itemList = orderItemMapper.selectList(itemWrapper);

            // 订单项转VO
            List<OrderItemVO> itemVOList = itemList.stream().map(item -> {
                OrderItemVO itemVO = new OrderItemVO();
                BeanUtils.copyProperties(item, itemVO);
                return itemVO;
            }).collect(Collectors.toList());

            vo.setItems(itemVOList);
            return vo;
        }).collect(Collectors.toList());

        // 5. 封装结果（完全对齐你的 BookServiceImpl 写法）
        PageResult<OrderVO> pageResult = new PageResult<>();
        pageResult.setRecords(voList);
        pageResult.setTotal(p.getTotal());
        pageResult.setSize(limit);
        return pageResult;
    }

    @Override
    public OrderVO getOrderDetail(Long userId, Long orderId) {
        // 1. 查询订单主表，过滤已逻辑删除的订单
        Order order = orderMapper.selectOne(
                Wrappers.lambdaQuery(Order.class)
                        .eq(Order::getId, orderId)
                        .eq(Order::getDeleted, 0)
        );

        // 2. 校验订单是否存在
        if (order == null) {
            throw new BizException(ResultEnum.DATA_NOT_EXIST);
        }

        // 3. 越权校验：只能查询当前登录用户自己的订单
        if (!order.getUserId().equals(userId)) {
            throw new BizException(ResultEnum.FORBIDDEN);
        }

        // 4. 查询该订单的商品明细
        List<OrderItem> itemList = orderItemMapper.selectList(
                Wrappers.lambdaQuery(OrderItem.class)
                        .eq(OrderItem::getOrderId, orderId)
        );

        // 5. 组装返回VO
        OrderVO vo = new OrderVO();
        BeanUtils.copyProperties(order, vo);

        // 订单项转VO
        List<OrderItemVO> itemVOList = itemList.stream().map(item -> {
            OrderItemVO itemVO = new OrderItemVO();
            BeanUtils.copyProperties(item, itemVO);
            return itemVO;
        }).collect(Collectors.toList());

        vo.setItems(itemVOList);
        return vo;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void cancelOrder(Long userId, Long orderId) {
        // 1. 查询订单主表
        Order order = orderMapper.selectOne(
                Wrappers.lambdaQuery(Order.class)
                        .eq(Order::getId, orderId)
                        .eq(Order::getDeleted, 0)
        );

        // 2. 订单不存在校验
        if (order == null) {
            throw new BizException(ResultEnum.DATA_NOT_EXIST);
        }

        // 3. 越权校验：只能取消自己的订单
        if (!order.getUserId().equals(userId)) {
            throw new BizException(ResultEnum.FORBIDDEN);
        }

        // 4. 订单状态校验：只能取消【待付款】的订单
        if (order.getStatus() != 0) {
            throw new BizException(ResultEnum.ORDER_STATUS_ERROR);
        }

        // 5. 更新订单状态为已取消（状态2）
        order.setStatus(2);
        orderMapper.updateById(order);

        // 6. 查询订单商品明细，回滚库存
        List<OrderItem> itemList = orderItemMapper.selectList(
                Wrappers.lambdaQuery(OrderItem.class)
                        .eq(OrderItem::getOrderId, orderId)
        );

        // 循环回滚每个商品的库存
        for (OrderItem item : itemList) {
            // 库存+数量（订单取消，把扣掉的库存加回去）
            bookMapper.updateStock(item.getProductId(), item.getQuantity());
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void payOrder(Long userId, Long orderId, Integer payMethod) {
        // 1. 查询订单主表，过滤已删除订单
        Order order = orderMapper.selectOne(
                Wrappers.lambdaQuery(Order.class)
                        .eq(Order::getId, orderId)
                        .eq(Order::getDeleted, 0)
        );

        // 2. 订单不存在校验
        if (order == null) {
            throw new BizException(ResultEnum.DATA_NOT_EXIST);
        }

        // 3. 越权校验：只能支付自己的订单
        if (!order.getUserId().equals(userId)) {
            throw new BizException(ResultEnum.FORBIDDEN);
        }

        // 4. 订单状态校验：只能支付【待付款】的订单
        if (order.getStatus() != 0) {
            throw new BizException(ResultEnum.ORDER_STATUS_ERROR);
        }

        // 5. 更新订单状态、支付方式、支付时间
        order.setStatus(1);          // 1=已支付
        order.setPayType(payMethod); // 设置支付方式
        order.setPayTime(LocalDateTime.now()); // 记录支付时间
        orderMapper.updateById(order);
    }
}