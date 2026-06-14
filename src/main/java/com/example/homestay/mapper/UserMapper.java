package com.example.homestay.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.homestay.entity.User;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface UserMapper extends BaseMapper<User> {
    
    @Select("SELECT * FROM user WHERE username = #{username}")
    User findByUsername(String username);
    
    @Select("SELECT * FROM user WHERE phone = #{phone}")
    User findByPhone(String phone);
    
    @Select("SELECT * FROM user WHERE role_id = #{roleId}")
    List<User> findByRoleId(Integer roleId);
    
    @Select("SELECT COUNT(*) FROM user WHERE role_id = #{roleId}")
    Long countByRoleId(Long roleId);
    
    @Select("SELECT * FROM user WHERE role_id = 2 AND status = #{status}")
    List<User> findTenantsByStatus(Integer status);
    
    @Select("SELECT * FROM user WHERE role_id = 3 AND status = #{status}")
    List<User> findOwnersByStatus(Integer status);
}