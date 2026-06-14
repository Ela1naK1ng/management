package com.example.homestay.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.homestay.entity.Facility;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface FacilityMapper extends BaseMapper<Facility> {
    
    @Select("SELECT * FROM facility WHERE category = #{category}")
    List<Facility> findByCategory(Integer category);
    
    @Select("SELECT * FROM facility WHERE id IN (#{ids})")
    List<Facility> findByIds(List<Long> ids);
}