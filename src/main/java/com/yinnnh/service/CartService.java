package com.yinnnh.service;

import com.yinnnh.pojo.dto.CartCheckDTO;
import com.yinnnh.pojo.vo.CartVO;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public interface CartService {
    List<CartVO> getCartList(Long userId);

    void addCart(Long userId, Long bookId, Integer count);

    void updateCartQuantity(Long userId, Long id, Integer count);

    void deleteCartItem(Long userId, Long id);

    void checkCartItem(Long userId, Long id, Integer checked);


    void checkAllCartItems(Long userId, CartCheckDTO dto);
}
