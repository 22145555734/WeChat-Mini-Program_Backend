package com.yinnnh.controller;

import com.yinnnh.common.Result;
import com.yinnnh.pojo.entity.Address;
import com.yinnnh.pojo.vo.AddressVO;
import com.yinnnh.service.AddressService;
import com.yinnnh.utils.UserContext;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/addresses")
public class AddressController {

    @Autowired
    private AddressService addressService;

    /**
     * 获取当前用户地址列表
     * GET /api/addresses
     */
    @GetMapping
    public Result<List<AddressVO>> getAddressList() {
        Long userId = UserContext.getUserId();
        List<AddressVO> list = addressService.listByUserId(userId);
        return Result.success(list);
    }

    /**
     * 新增地址
     * POST /api/addresses
     */
    @PostMapping
    public Result<String> addAddress(@RequestBody Address address) {
        Long userId = UserContext.getUserId();
        addressService.addAddress(userId, address);
        return Result.success("新增成功");
    }


    //改地址
    @PutMapping("/{id}")
    public Result<String> updateAddress(
            @PathVariable Long id,
            @RequestBody Address address) {
        Long userId = UserContext.getUserId();
        addressService.updateAddress(userId, id, address);
        return Result.success("修改成功");
    }


    //删除收货地址

    @DeleteMapping("/{id}")
    public Result<String> deleteAddress(@PathVariable Long id) {
        Long userId = UserContext.getUserId();
        addressService.deleteAddress(userId, id);
        return Result.success("删除成功");
    }


    //设为默认
    @PutMapping("/{id}/default")
    public Result<String> setDefault(@PathVariable Long id) {
        Long userId = UserContext.getUserId();
        addressService.setDefault(userId, id);
        return Result.success("成功设置为默认地址");
    }


    /**
     * 获取默认收货地址
     * GET /api/addresses/default
     */
    @GetMapping("/default")
    public Result<AddressVO> getDefaultAddress() {
        Long userId = UserContext.getUserId();
        AddressVO vo = addressService.getDefaultAddress(userId);
        return Result.success(vo);
    }
}