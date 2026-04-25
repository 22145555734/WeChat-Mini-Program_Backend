package com.yinnnh.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.yinnnh.common.ResultEnum;
import com.yinnnh.exception.BizException;
import com.yinnnh.mapper.BookMapper;
import com.yinnnh.mapper.CartMapper;
import com.yinnnh.pojo.dto.CartCheckDTO;
import com.yinnnh.pojo.entity.Book;
import com.yinnnh.pojo.entity.Cart;
import com.yinnnh.pojo.vo.CartVO;
import com.yinnnh.service.CartService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CartServiceImpl implements CartService {
    @Autowired
    private CartMapper cartMapper;
    @Autowired
    private BookMapper bookMapper;
    @Override
    public List<CartVO> getCartList(Long userId) {
        // 1. 校验用户登录态（兜底，拦截器已经做过，这里双重保险）
        if (userId == null) {
            throw new BizException(ResultEnum.UNAUTHORIZED);
        }
        // 2. 联表查询购物车+图书信息
        List<CartVO> cartList = cartMapper.selectCartList(userId);
        return cartList;
    }


    //购物车添加商品
    @Override
    public void addCart(Long userId, Long bookId, Integer quantity) {
        // 1. 基础校验
        if (quantity == null || quantity < 1) {
            throw new BizException(ResultEnum.PARAM_ERROR);
        }

        // 2. 校验图书
        Book book = bookMapper.selectById(bookId);
        if (book == null) {
            throw new BizException(ResultEnum.DATA_NOT_EXIST);
        }

        // 3. 查询购物车
        LambdaQueryWrapper<Cart> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Cart::getUserId, userId)
                .eq(Cart::getBookId, bookId);
        Cart existCart = cartMapper.selectOne(wrapper);

        if (existCart != null) {
            // 累加数据库的 quantity
            existCart.setQuantity(existCart.getQuantity() + quantity);
            cartMapper.updateById(existCart);
        } else {
            // 新增，存入数据库的 quantity
            Cart cart = new Cart();
            cart.setUserId(userId);
            cart.setBookId(bookId);
            cart.setQuantity(quantity);
            cartMapper.insert(cart);
        }
    }


    //更新购物车
    @Override
    public void updateCartQuantity(Long userId, Long cartId, Integer quantity) {
        // 1. 校验参数
        if (quantity == null || quantity < 1) {
            throw new BizException(ResultEnum.PARAM_ERROR);
        }
        // 2. 查询购物车记录
        Cart cart = cartMapper.selectById(cartId);
        if (cart == null) {
            throw new BizException(ResultEnum.DATA_NOT_EXIST);
        }
        // 3. 防越权：只能修改自己的购物车
        if (!cart.getUserId().equals(userId)) {
            throw new BizException(403, "无权限修改该购物车记录");
        }
        // 4. 更新数量（数据库字段是quantity）
        cart.setQuantity(quantity);
        cartMapper.updateById(cart);
    }


    //删除购物车物品
    @Override
    public void deleteCartItem(Long userId, Long cartId) {
        // 1. 查询购物车记录
        Cart cart = cartMapper.selectById(cartId);
        if (cart == null) {
            throw new BizException(ResultEnum.DATA_NOT_EXIST);
        }
        // 2. 防越权：只能删除自己的购物车
        if (!cart.getUserId().equals(userId)) {
            throw new BizException(ResultEnum.FORBIDDEN);
        }
        // 3. 物理删除（作业用完全没问题）
        cartMapper.deleteById(cartId);
    }

    @Override
    public void checkCartItem(Long userId, Long cartId, Integer checked) {
        // 1. 查询购物车记录（MP自动过滤已删除的商品）
        Cart cart = cartMapper.selectById(cartId);
        if (cart == null) {
            throw new BizException(ResultEnum.DATA_NOT_EXIST);
        }
        // 2. 越权校验：只能修改自己的购物车
        if (!cart.getUserId().equals(userId)) {
            throw new BizException(ResultEnum.FORBIDDEN);
        }
        // 3. 更新勾选状态（前端checked 对应 数据库selected字段）
        cart.setSelected(checked);
        cartMapper.updateById(cart);
    }

    @Override
    public void checkAllCartItems(Long userId, CartCheckDTO dto) {
        // 1. 参数校验（只能是 0 或 1）
        Integer checked = dto.getChecked();
        if (checked == null || (checked != 0 && checked != 1)) {
            throw new BizException(ResultEnum.PARAM_ERROR);
        }
        cartMapper.checkAllCartItems(userId, dto.getChecked());
    }


}
