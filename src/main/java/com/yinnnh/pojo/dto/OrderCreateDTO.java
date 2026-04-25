package com.yinnnh.pojo.dto;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;

@Data
public class OrderCreateDTO {
    @NotEmpty(message = "商品明细不能为空")
    private List<OrderItemDTO> items;
    @NotNull(message = "收货地址ID不能为空")
    private Long addressId;
    private String remark;
    @Data
    public static class OrderItemDTO {
        @NotNull(message = "商品ID不能为空")
        private Long bookId;
        @NotNull(message = "购买数量不能为空")
        private Integer quantity;
    }
}