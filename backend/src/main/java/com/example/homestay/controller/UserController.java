package com.example.homestay.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.example.homestay.dto.ApiResponse;
import com.example.homestay.entity.User;
import com.example.homestay.service.UserService;
import javax.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin")
public class UserController {
    
    @Autowired
    private UserService userService;
    
    @GetMapping("/tenants")
    public ApiResponse<IPage<User>> getTenants(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        IPage<User> tenants = userService.getTenants(pageNum, pageSize);
        return ApiResponse.success(tenants);
    }
    
    @GetMapping("/owners")
    public ApiResponse<IPage<User>> getOwners(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        IPage<User> owners = userService.getOwners(pageNum, pageSize);
        return ApiResponse.success(owners);
    }
    
    @GetMapping("/users/{userId}")
    public ApiResponse<User> getUserById(@PathVariable Long userId) {
        User user = userService.getUserById(userId);
        return ApiResponse.success(user);
    }
    
    @PutMapping("/users/{userId}/disable")
    public ApiResponse<Void> disableUser(@PathVariable Long userId) {
        userService.disableUser(userId);
        return ApiResponse.success("用户已禁用");
    }
    
    @PutMapping("/users/{userId}/enable")
    public ApiResponse<Void> enableUser(@PathVariable Long userId) {
        userService.enableUser(userId);
        return ApiResponse.success("用户已启用");
    }
    
    @PutMapping("/users/{userId}/reset-password")
    public ApiResponse<Void> resetPassword(@PathVariable Long userId, @RequestBody Map<String, String> body) {
        userService.resetPassword(userId, body.get("newPassword"));
        return ApiResponse.success("密码已重置");
    }
    
    @PutMapping("/owners/{userId}")
    public ApiResponse<Void> updateOwnerInfo(@PathVariable Long userId, @RequestBody Map<String, String> body) {
        userService.updateOwnerInfo(userId, body.get("realName"), body.get("idCard"), body.get("bankInfo"));
        return ApiResponse.success("信息已更新");
    }
    
    @GetMapping("/users/search")
    public ApiResponse<List<User>> searchUsers(
            @RequestParam String keyword,
            @RequestParam(required = false) Integer roleId) {
        List<User> users = userService.searchUsers(keyword, roleId);
        return ApiResponse.success(users);
    }
}