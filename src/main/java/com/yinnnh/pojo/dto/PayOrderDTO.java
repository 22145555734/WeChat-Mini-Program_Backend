package com.yinnnh.pojo.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class PayOrderDTO {
    @NotNull(message = "支付方式不能为空")
    private Integer payMethod; // 对应数据库的 pay_type 字段
}