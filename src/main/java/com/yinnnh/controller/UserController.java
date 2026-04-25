package com.yinnnh.controller;

import com.yinnnh.common.Result;
import com.yinnnh.pojo.dto.UserLoginDTO;
import com.yinnnh.pojo.dto.UserRegisterDTO;
import com.yinnnh.pojo.entity.User;
import com.yinnnh.service.UserService;
import com.yinnnh.utils.JwtUtil;
import com.yinnnh.utils.UserContext;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping
public class UserController {

    @Autowired
    private UserService userService;
    @Autowired
    private JwtUtil jwtUtil;

    //注册接口
    @PostMapping("/api/auth/register")
    public Result register(@RequestBody UserRegisterDTO userRegisterDTO){
        return userService.register(userRegisterDTO);
    }

    // 登录接口
    @PostMapping("/api/auth/login")
    public Result login(@RequestBody UserLoginDTO loginDTO) {
        return userService.login(loginDTO);
    }

    //退出登录
    @PostMapping("/api/auth/logout")
    public Result<String> logout() {
        // 从拦截器存入的 UserContext 里，直接拿到当前登出的用户ID
        Long userId = UserContext.getUserId();
        // 调用 Service，记录登出行为（可选）
        userService.logout(userId);
        return Result.success("退出成功");
    }

    // 显示用户信息
    @GetMapping("/api/auth/profile")
    public Result<User> getUserInfo(){
        Long userId = UserContext.getUserId();
        return userService.getUserInfo(userId);
    }

    // 更新用户信息
    @PutMapping("/api/user/profile")
    public Result<String> updateProfile(@RequestBody User user) {
        Long userId = UserContext.getUserId();
        user.setId(userId);
        return userService.updateProfile(user);
    }
}
