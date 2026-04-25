package com.yinnnh.pojo.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class CartCheckDTO {
    @NotNull(message = "勾选状态不能为空")
    @Min(value = 0, message = "勾选状态只能是0或1")
    @Max(value = 1, message = "勾选状态只能是0或1")
    private Integer checked;
}
