package com.yinnnh.service;

import com.yinnnh.pojo.entity.Address;
import com.yinnnh.pojo.vo.AddressVO;
import java.util.List;

public interface AddressService {
    List<AddressVO> listByUserId(Long userId);
    void addAddress(Long userId, Address address);
    void updateAddress(Long userId, Long addressId, Address address);

    void deleteAddress(Long userId, Long id);

    void setDefault(Long userId, Long id);

    AddressVO getDefaultAddress(Long userId);
}