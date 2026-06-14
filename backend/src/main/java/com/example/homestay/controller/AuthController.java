package com.example.homestay.controller;

import com.example.homestay.dto.ApiResponse;
import com.example.homestay.dto.LoginDTO;
import com.example.homestay.dto.RegisterDTO;
import com.example.homestay.dto.TokenDTO;
import com.example.homestay.entity.User;
import com.example.homestay.service.AuthService;
import javax.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    
    @Autowired
    private AuthService authService;
    
    @PostMapping("/login")
    public ApiResponse<TokenDTO> login(@Valid @RequestBody LoginDTO loginDTO) {
        TokenDTO token = authService.login(loginDTO);
        return ApiResponse.success(token);
    }
    
    @PostMapping("/register")
    public ApiResponse<User> register(@Valid @RequestBody RegisterDTO registerDTO) {
        User user = authService.register(registerDTO);
        return ApiResponse.success("注册成功", user);
    }
    
    @PostMapping("/send-sms")
    public ApiResponse<Void> sendSms(@RequestParam String phone) {
        return ApiResponse.success("验证码已发送");
    }
    
    @PostMapping("/reset-password")
    public ApiResponse<Void> resetPassword(@RequestParam String phone, @RequestParam String newPassword) {
        return ApiResponse.success("密码重置成功");
    }
}