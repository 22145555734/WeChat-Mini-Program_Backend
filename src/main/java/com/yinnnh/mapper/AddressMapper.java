package com.yinnnh.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.yinnnh.pojo.entity.Address;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Update;

@Mapper
public interface AddressMapper extends BaseMapper<Address> {

    @Update("UPDATE address SET is_default = 0, update_time = NOW() " +
            "WHERE user_id = #{userId} AND deleted = 0")
    int updateUserDefaultToZero(@Param("userId") Long userId);

    @Update("UPDATE address SET is_default = 1, update_time = NOW() " +
            "WHERE user_id = #{userId} AND deleted = 0")
    void updateUserDefaultToOne(Long userId);
}