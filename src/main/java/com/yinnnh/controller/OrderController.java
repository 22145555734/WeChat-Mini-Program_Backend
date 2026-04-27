package com.yinnnh.controller;


import com.yinnnh.common.PageResult;
import com.yinnnh.common.Result;
import com.yinnnh.pojo.dto.OrderCreateDTO;
import com.yinnnh.pojo.dto.PayOrderDTO;
import com.yinnnh.pojo.vo.OrderVO;
import com.yinnnh.service.OrderService;
import com.yinnnh.utils.UserContext;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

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

    /**
     * 获取用户订单列表
     * GET /api/orders
     */
    @GetMapping
    public Result<PageResult<OrderVO>> getOrderList(
            @RequestParam(required = false) Integer status,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer limit
    ) {
        Long userId = UserContext.getUserId();
        PageResult<OrderVO> pageResult = orderService.getUserOrderList(userId, status, page, limit);
        return Result.success(pageResult);
    }


    // 获取用户订单详情
    @GetMapping("/{id}")
    public Result<OrderVO> getOrderDetail(@PathVariable Long id) {
        Long userId = UserContext.getUserId();
        OrderVO orderDetail = orderService.getOrderDetail(userId, id);
        return Result.success(orderDetail);
    }



    // 取消订单
    @PutMapping("/{id}/cancel")
    public Result<Void> cancelOrder(@PathVariable Long id) {
        Long userId = UserContext.getUserId();
        orderService.cancelOrder(userId, id);
        return Result.success();
    }


    /**
     * 支付订单
     * POST /api/orders/{id}/pay
     * @param id 订单主键id
     * @param dto 支付请求参数（含支付方式）
     */
    @PostMapping("/{id}/pay")
    public Result<Void> payOrder(
            @PathVariable Long id,
            @RequestBody @Valid PayOrderDTO dto
    ) {
        Long userId = UserContext.getUserId();
        orderService.payOrder(userId, id, dto.getPayMethod());
        return Result.success();
    }
}
