package com.yinnnh.controller;


import com.yinnnh.common.Result;
import com.yinnnh.pojo.dto.CartAddDTO;
import com.yinnnh.pojo.dto.CartCheckDTO;
import com.yinnnh.pojo.dto.CartUpdateDTO;
import com.yinnnh.pojo.entity.Cart;
import com.yinnnh.pojo.vo.CartVO;
import com.yinnnh.service.CartService;
import com.yinnnh.utils.UserContext;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/cart")
public class CartController {
    @Autowired
    private CartService cartService;

    //获取购物车列表
    @GetMapping
    public Result<List<CartVO>> getCartList() {
        // 1. 从登录上下文获取当前用户ID，前端不用传参
        Long userId = UserContext.getUserId();
        // 2. 调用Service查询
        List<CartVO> cartList = cartService.getCartList(userId);
        return Result.success(cartList);
    }


    //购物车添加商品
    @PostMapping
    public Result<String> addCart(@RequestBody CartAddDTO dto) {
        Long userId = UserContext.getUserId();
        // 前端传的 count → 传给 Service 的 quantity
        cartService.addCart(userId, dto.getBookId(), dto.getCount());
        return Result.success("添加到购物车成功");
    }


    //更新购物车商品数量
    @PutMapping("/{id}")
    public Result<String> updateCartQuantity(
            @PathVariable Long id,
            @RequestBody CartUpdateDTO dto) {
        Long userId = UserContext.getUserId();
        cartService.updateCartQuantity(userId, id, dto.getCount());
        return Result.success("更新数量成功");
    }

    //删除该cart中的某一个商品，不论数量
    @DeleteMapping("/{id}")
    public Result<String> deleteCartItem(@PathVariable Long id) {
        Long userId = UserContext.getUserId();
        cartService.deleteCartItem(userId, id);
        return Result.success("删除成功");
    }

    /**
     * 购物车商品勾选/取消勾选
     */
    @PutMapping("/{id}/check")
    public Result<String> checkCartItem(
            @PathVariable Long id,
            @RequestBody CartCheckDTO dto) {
        Long userId = UserContext.getUserId();
        cartService.checkCartItem(userId, id, dto.getChecked());
        return Result.success("更新勾选状态成功");
    }


    //全选全不选
    @PutMapping("/check-all")
    public Result<String> checkAllCartItems(@RequestBody CartCheckDTO dto) {
        Long userId = UserContext.getUserId();
        cartService.checkAllCartItems(userId, dto);
        return Result.success("操作成功");
    }
}
