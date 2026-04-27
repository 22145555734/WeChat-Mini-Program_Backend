package com.yinnnh.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.yinnnh.common.ResultEnum;
import com.yinnnh.exception.BizException;
import com.yinnnh.mapper.AddressMapper;
import com.yinnnh.pojo.entity.Address;
import com.yinnnh.pojo.vo.AddressVO;
import com.yinnnh.service.AddressService;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class AddressServiceImpl implements AddressService {

    @Autowired
    private AddressMapper addressMapper;


    //查询
    @Override
    public List<AddressVO> listByUserId(Long userId) {
        LambdaQueryWrapper<Address> wrapper = Wrappers.lambdaQuery();
        wrapper.eq(Address::getUserId, userId)
                .eq(Address::getDeleted, 0)
                .orderByDesc(Address::getIsDefault)
                .orderByDesc(Address::getCreateTime);

        List<Address> list = addressMapper.selectList(wrapper);

        return list.stream().map(a -> {
            AddressVO vo = new AddressVO();
            BeanUtils.copyProperties(a, vo);
            return vo;
        }).collect(Collectors.toList());
    }


    //新增地址
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void addAddress(Long userId, Address address) {
        address.setUserId(userId);
        if (address.getIsDefault() == null) address.setIsDefault(0);
        if (address.getIsDefault() == 1) addressMapper.updateUserDefaultToZero(userId);
        addressMapper.insert(address); // 直接用 MP 的 insert
    }

    //修改地址
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateAddress(Long userId, Long addressId, Address address) {
        Address dbAddress = addressMapper.selectById(addressId);
        if (dbAddress == null) throw new BizException(ResultEnum.DATA_NOT_EXIST);
        if (!dbAddress.getUserId().equals(userId)) throw new BizException(ResultEnum.FORBIDDEN);

        if (address.getIsDefault() != null && address.getIsDefault() == 1) {
            addressMapper.updateUserDefaultToZero(userId);
        }

        address.setId(addressId);
        address.setUserId(userId);
        if (address.getIsDefault() == null) address.setIsDefault(dbAddress.getIsDefault());
        addressMapper.updateById(address);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteAddress(Long userId, Long addressId) {
        // 1. 校验地址是否存在
        Address dbAddress = addressMapper.selectById(addressId);
        if (dbAddress == null) {
            throw new BizException(ResultEnum.DATA_NOT_EXIST);
        }
        // 2. 越权校验（严格按你规定的格式）
        if (!dbAddress.getUserId().equals(userId)) {
            throw new BizException(ResultEnum.FORBIDDEN);
        }
        // 3. 逻辑删除（MP自带方法，自动更新deleted=1，和你的表结构完全匹配）
        addressMapper.deleteById(addressId);
    }

    @Override
    public void setDefault(Long userId, Long addressId) {
        // 1. 校验地址是否存在
        Address dbAddress = addressMapper.selectById(addressId);
        if (dbAddress == null) {
            throw new BizException(ResultEnum.DATA_NOT_EXIST);
        }
        // 2. 越权校验（严格按你规定的格式）
        if (!dbAddress.getUserId().equals(userId)) {
            throw new BizException(ResultEnum.FORBIDDEN);
        }
        addressMapper.updateUserDefaultToOne(userId);
    }

    @Override
    public AddressVO getDefaultAddress(Long userId) {
        // 1. 查询用户的默认地址（deleted=0 且 is_default=1）
        LambdaQueryWrapper<Address> wrapper = Wrappers.lambdaQuery();
        wrapper.eq(Address::getUserId, userId)
                .eq(Address::getDeleted, 0)
                .eq(Address::getIsDefault, 1)
                .last("LIMIT 1"); // 保证只查一条

        Address address = addressMapper.selectOne(wrapper);

        // 2. 实体转 VO（没有默认地址时返回 null，由前端处理）
        if (address == null) {
            return null;
        }
        AddressVO vo = new AddressVO();
        BeanUtils.copyProperties(address, vo);
        return vo;
    }
}