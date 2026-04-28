package com.yinnnh.controller;


import com.yinnnh.common.Result;
import com.yinnnh.pojo.entity.Banner;
import com.yinnnh.service.BannerService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/banners")
public class BannerController {
    @Autowired
    private BannerService bannerService;

    /**
     * 获取轮播图列表
     * 前端接口：GET /api/banners
     */
    @GetMapping
    public Result<List<Banner>> getBanners() {
        List<Banner> list = bannerService.list();
        return Result.success(list);
    }
}
