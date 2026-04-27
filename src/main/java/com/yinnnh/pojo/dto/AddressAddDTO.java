package com.yinnnh.pojo.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class AddressAddDTO {
    // 对应接口文档的 name
    @NotBlank(message = "收货人姓名不能为空")
    private String name;

    // 对应接口文档的 phone
    @NotBlank(message = "收货人手机号不能为空")
    private String phone;

    @NotBlank(message = "省份不能为空")
    private String province;

    @NotBlank(message = "城市不能为空")
    private String city;

    @NotBlank(message = "区县不能为空")
    private String district;

    @NotBlank(message = "详细地址不能为空")
    private String detail;

    // 可选：是否默认地址（1=是，0=否，不传默认0）
    private Integer isDefault;
}