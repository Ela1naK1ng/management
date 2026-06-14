package com.example.homestay.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.homestay.entity.Review;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface ReviewMapper extends BaseMapper<Review> {
    
    @Select("SELECT * FROM review WHERE hotel_id = #{hotelId} ORDER BY create_time DESC")
    List<Review> findByHotelId(Long hotelId);
    
    @Select("SELECT * FROM review WHERE user_id = #{userId} ORDER BY create_time DESC")
    List<Review> findByUserId(Long userId);
    
    @Select("SELECT * FROM review WHERE order_id = #{orderId}")
    Review findByOrderId(Long orderId);
    
    @Select("SELECT * FROM review WHERE status = #{status} ORDER BY create_time DESC")
    List<Review> findByStatus(Integer status);
    
    @Select("SELECT AVG(rating) FROM review WHERE hotel_id = #{hotelId} AND status = 1")
    Double getAverageRating(Long hotelId);
    
    @Select("SELECT COUNT(*) FROM review WHERE hotel_id = #{hotelId} AND status = 1")
    Integer getReviewCount(Long hotelId);
}