package com.yinnnh.service;

import com.yinnnh.pojo.entity.Banner;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public interface BannerService {
    List<Banner> list();
}
