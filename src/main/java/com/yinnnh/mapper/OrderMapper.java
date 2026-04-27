package com.yinnnh.mapper;


import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.yinnnh.pojo.entity.Order;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface OrderMapper extends BaseMapper<Order> {

    //0待付款，1已付款，2，取消
}
