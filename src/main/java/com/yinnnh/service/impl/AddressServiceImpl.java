package com.yinnnh.service.impl;

import com.yinnnh.mapper.AddressMapper;
import com.yinnnh.service.AddressService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class AddressServiceImpl implements AddressService {

    @Autowired
    private AddressMapper addressMapper;
}
