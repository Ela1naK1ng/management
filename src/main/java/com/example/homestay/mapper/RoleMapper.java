package com.example.homestay.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.homestay.entity.Role;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface RoleMapper extends BaseMapper<Role> {
    
    @Select("SELECT * FROM role WHERE name = #{name}")
    Role findByName(String name);
    
    @Select("SELECT * FROM role WHERE id = #{id}")
    Role findById(Long id);
}