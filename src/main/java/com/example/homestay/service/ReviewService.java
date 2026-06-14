package com.example.homestay.service;

import com.example.homestay.dto.ReviewDTO;
import com.example.homestay.entity.Order;
import com.example.homestay.entity.Review;
import com.example.homestay.exception.BusinessException;
import com.example.homestay.mapper.OrderMapper;
import com.example.homestay.mapper.ReviewMapper;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class ReviewService {
    
    @Autowired
    private ReviewMapper reviewMapper;
    
    @Autowired
    private OrderMapper orderMapper;
    
    @Autowired
    private ObjectMapper objectMapper;
    
    public Review createReview(ReviewDTO dto, Long userId) {
        Order order = orderMapper.selectById(dto.getOrderId());
        if (order == null) {
            throw BusinessException.of(404, "订单不存在");
        }
        
        if (!order.getTenantId().equals(userId)) {
            throw BusinessException.of(403, "无权评价该订单");
        }
        
        if (order.getStatus() != 4) {
            throw BusinessException.of(400, "订单未完成，无法评价");
        }
        
        if (reviewMapper.findByOrderId(dto.getOrderId()) != null) {
            throw BusinessException.of(400, "该订单已评价");
        }
        
        Review review = new Review();
        review.setOrderId(dto.getOrderId());
        review.setUserId(userId);
        review.setHotelId(order.getRoomId());
        review.setRating(dto.getRating());
        review.setContent(dto.getContent());
        
        try {
            if (dto.getImages() != null) {
                review.setImages(objectMapper.writeValueAsString(dto.getImages()));
            }
        } catch (JsonProcessingException e) {
            throw BusinessException.of("数据序列化失败");
        }
        
        review.setStatus(1);
        review.setCreateTime(LocalDateTime.now());
        review.setUpdateTime(LocalDateTime.now());
        
        reviewMapper.insert(review);
        return review;
    }
    
    public Review replyReview(Long reviewId, String reply, Long ownerId) {
        Review review = reviewMapper.selectById(reviewId);
        if (review == null) {
            throw BusinessException.of(404, "评价不存在");
        }
        
        review.setReply(reply);
        review.setUpdateTime(LocalDateTime.now());
        reviewMapper.updateById(review);
        
        return review;
    }
    
    public void deleteReview(Long reviewId) {
        Review review = reviewMapper.selectById(reviewId);
        if (review == null) {
            throw BusinessException.of(404, "评价不存在");
        }
        
        review.setStatus(0);
        review.setUpdateTime(LocalDateTime.now());
        reviewMapper.updateById(review);
    }
    
    public List<Review> getReviewsByHotel(Long hotelId) {
        return reviewMapper.findByHotelId(hotelId);
    }
    
    public List<Review> getReviewsByUser(Long userId) {
        return reviewMapper.findByUserId(userId);
    }
    
    public List<Review> getAllReviews() {
        return reviewMapper.findByStatus(1);
    }
    
    public Double getAverageRating(Long hotelId) {
        return reviewMapper.getAverageRating(hotelId);
    }
    
    public Integer getReviewCount(Long hotelId) {
        return reviewMapper.getReviewCount(hotelId);
    }
}