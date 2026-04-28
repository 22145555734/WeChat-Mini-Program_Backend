package com.yinnnh.service.impl;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.yinnnh.mapper.BannerMapper;
import com.yinnnh.pojo.entity.Banner;
import com.yinnnh.service.BannerService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class BannerServiceImpl implements BannerService {
    @Autowired
    private BannerMapper BannerMapper;
    @Override
    public List<Banner> list() {
        return BannerMapper.list();
    }
}
