package com.example.homestay.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.homestay.entity.User;
import com.example.homestay.exception.BusinessException;
import com.example.homestay.mapper.UserMapper;
import com.example.homestay.util.PasswordUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class UserService {
    
    @Autowired
    private UserMapper userMapper;
    
    @Autowired
    private PasswordUtil passwordUtil;
    
    public IPage<User> getTenants(Integer pageNum, Integer pageSize) {
        Page<User> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(User::getRoleId, 2).orderByDesc(User::getCreateTime);
        return userMapper.selectPage(page, wrapper);
    }
    
    public IPage<User> getOwners(Integer pageNum, Integer pageSize) {
        Page<User> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(User::getRoleId, 3).orderByDesc(User::getCreateTime);
        return userMapper.selectPage(page, wrapper);
    }
    
    public User getUserById(Long userId) {
        return userMapper.selectById(userId);
    }
    
    public void disableUser(Long userId) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw BusinessException.of(404, "用户不存在");
        }
        user.setStatus(0);
        user.setUpdateTime(LocalDateTime.now());
        userMapper.updateById(user);
    }
    
    public void enableUser(Long userId) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw BusinessException.of(404, "用户不存在");
        }
        user.setStatus(1);
        user.setUpdateTime(LocalDateTime.now());
        userMapper.updateById(user);
    }
    
    public void resetPassword(Long userId, String newPassword) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw BusinessException.of(404, "用户不存在");
        }
        user.setPassword(passwordUtil.encode(newPassword));
        user.setUpdateTime(LocalDateTime.now());
        userMapper.updateById(user);
    }
    
    public void updateOwnerInfo(Long userId, String realName, String idCard, String bankInfo) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw BusinessException.of(404, "用户不存在");
        }
        if (user.getRoleId() != 3) {
            throw BusinessException.of(403, "非房东账号无法更新");
        }
        user.setNickname(realName);
        user.setIdCard(idCard);
        user.setBankInfo(bankInfo);
        user.setUpdateTime(LocalDateTime.now());
        userMapper.updateById(user);
    }
    
    public List<User> searchUsers(String keyword, Integer roleId) {
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        if (roleId != null) {
            wrapper.eq(User::getRoleId, roleId);
        }
        wrapper.and(w -> w.like(User::getUsername, keyword).or().like(User::getPhone, keyword).or().like(User::getNickname, keyword));
        return userMapper.selectList(wrapper);
    }
}