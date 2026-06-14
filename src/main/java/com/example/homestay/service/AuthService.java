package com.example.homestay.service;

import com.example.homestay.dto.LoginDTO;
import com.example.homestay.dto.RegisterDTO;
import com.example.homestay.dto.TokenDTO;
import com.example.homestay.entity.Role;
import com.example.homestay.entity.User;
import com.example.homestay.exception.BusinessException;
import com.example.homestay.mapper.RoleMapper;
import com.example.homestay.mapper.UserMapper;
import com.example.homestay.util.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
public class AuthService {
    
    @Autowired
    private UserMapper userMapper;
    
    @Autowired
    private RoleMapper roleMapper;
    
    @Autowired
    private JwtUtil jwtUtil;
    
    public TokenDTO login(LoginDTO loginDTO) {
        User user = userMapper.findByUsername(loginDTO.getUsername());
        
        if (user == null) {
            user = userMapper.findByPhone(loginDTO.getUsername());
        }
        
        if (user == null) {
            throw BusinessException.of(401, "账号或密码错误");
        }
        
        if (user.getStatus() != 1) {
            throw BusinessException.of(401, "账号已被禁用");
        }
        
        if (!loginDTO.getPassword().equals(user.getPassword())) {
            throw BusinessException.of(401, "账号或密码错误");
        }
        
        Role role = roleMapper.findById(user.getRoleId().longValue());
        
        if (role == null) {
            role = new Role();
            role.setId(user.getRoleId().longValue());
            if (user.getRoleId() == 1) {
                role.setName("admin");
            } else if (user.getRoleId() == 2) {
                role.setName("tenant");
            } else if (user.getRoleId() == 3) {
                role.setName("owner");
            } else {
                role.setName("user");
            }
            roleMapper.insert(role);
        }
        
        TokenDTO tokenDTO = new TokenDTO();
        tokenDTO.setAccessToken(jwtUtil.generateToken(user.getId(), user.getUsername(), user.getRoleId()));
        tokenDTO.setRefreshToken(jwtUtil.generateRefreshToken(user.getId(), user.getUsername()));
        tokenDTO.setExpiresIn(86400000L);
        tokenDTO.setRoleId(user.getRoleId());
        tokenDTO.setRoleName(role != null ? role.getName() : "");
        tokenDTO.setUserId(user.getId());
        tokenDTO.setUsername(user.getUsername());
        
        return tokenDTO;
    }
    
    public User register(RegisterDTO registerDTO) {
        if (userMapper.findByUsername(registerDTO.getUsername()) != null) {
            throw BusinessException.of(400, "用户名已存在");
        }
        
        if (userMapper.findByPhone(registerDTO.getPhone()) != null) {
            throw BusinessException.of(400, "手机号已被注册");
        }
        
        User user = new User();
        user.setUsername(registerDTO.getUsername());
        user.setPassword(registerDTO.getPassword());
        user.setPhone(registerDTO.getPhone());
        user.setNickname(registerDTO.getNickname());
        user.setEmail(registerDTO.getEmail());
        Integer roleId = "owner".equals(registerDTO.getRole()) ? 3 : 2;
        user.setRoleId(roleId);
        user.setStatus(roleId == 3 ? 2 : 1);
        user.setCreateTime(LocalDateTime.now());
        user.setUpdateTime(LocalDateTime.now());
        
        userMapper.insert(user);
        return user;
    }
    
    public void resetPassword(Long userId, String newPassword) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw BusinessException.of(404, "用户不存在");
        }
        
        user.setPassword(newPassword);
        user.setUpdateTime(LocalDateTime.now());
        userMapper.updateById(user);
    }
    
    public void updateStatus(Long userId, Integer status) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw BusinessException.of(404, "用户不存在");
        }
        
        user.setStatus(status);
        user.setUpdateTime(LocalDateTime.now());
        userMapper.updateById(user);
    }
}