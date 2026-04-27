package com.yinnnh.common;

import lombok.Getter;

@Getter
public enum ResultEnum {

    // 成功
    SUCCESS(2000721, "操作成功"),

    // 客户端错误 4xx
    PARAM_ERROR(4000721, "参数错误"),
    USER_NOT_EXIST(4000721, "账号不存在"),
    PASSWORD_ERROR(4000721, "密码错误"),
    UNAUTHORIZED(4010721, "未登录或登录失效,请先登录！"),
    FORBIDDEN(4030721, "无权限访问"),

    USER_EXIST(4000721, "账号已存在"),
    USER_NOT_LOGIN(4000721, "用户未登录"),
    NAME_OR_PASSWORD_NULL(4000721, "用户名或密码为空"),

    // 服务端错误 5xx
    SERVER_ERROR(5000721, "0d000721服务器异常"),

    DATA_NOT_EXIST(4010721, "数据不存在"),

    STOCK_NOT_ENOUGH(4040721, "库存不足"),
    ORDER_STATUS_ERROR(4040721, "订单状态错误");

    private final Integer code;
    private final String msg;

    ResultEnum(Integer code, String msg) {
        this.code = code;
        this.msg = msg;
    }
}