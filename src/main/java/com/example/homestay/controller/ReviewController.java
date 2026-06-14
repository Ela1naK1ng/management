package com.example.homestay.controller;

import com.example.homestay.dto.ApiResponse;
import com.example.homestay.dto.ReviewDTO;
import com.example.homestay.entity.Review;
import com.example.homestay.service.ReviewService;
import javax.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class ReviewController {
    
    @Autowired
    private ReviewService reviewService;
    
    @GetMapping("/hotels/{hotelId}/reviews")
    public ApiResponse<List<Review>> getReviewsByHotel(@PathVariable Long hotelId) {
        List<Review> reviews = reviewService.getReviewsByHotel(hotelId);
        return ApiResponse.success(reviews);
    }
    
    @GetMapping("/hotels/{hotelId}/reviews/statistics")
    public ApiResponse<Map<String, Object>> getReviewStatistics(@PathVariable Long hotelId) {
        Map<String, Object> stats = new java.util.HashMap<>();
        stats.put("averageRating", reviewService.getAverageRating(hotelId));
        stats.put("reviewCount", reviewService.getReviewCount(hotelId));
        return ApiResponse.success(stats);
    }
    
    @PostMapping("/reviews")
    public ApiResponse<Review> createReview(@RequestBody ReviewDTO dto, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        Review review = reviewService.createReview(dto, userId);
        return ApiResponse.success("评价成功", review);
    }
    
    @GetMapping("/reviews")
    public ApiResponse<List<Review>> getReviewsByUser(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        List<Review> reviews = reviewService.getReviewsByUser(userId);
        return ApiResponse.success(reviews);
    }
    
    @PutMapping("/owner/reviews/{reviewId}/reply")
    public ApiResponse<Review> replyReview(@PathVariable Long reviewId, @RequestBody Map<String, String> body, HttpServletRequest request) {
        Long ownerId = (Long) request.getAttribute("userId");
        Review review = reviewService.replyReview(reviewId, body.get("reply"), ownerId);
        return ApiResponse.success("回复成功", review);
    }
    
    @GetMapping("/admin/reviews")
    public ApiResponse<List<Review>> getAllReviews() {
        List<Review> reviews = reviewService.getAllReviews();
        return ApiResponse.success(reviews);
    }
    
    @DeleteMapping("/admin/reviews/{reviewId}")
    public ApiResponse<Void> deleteReview(@PathVariable Long reviewId) {
        reviewService.deleteReview(reviewId);
        return ApiResponse.success("评价已删除");
    }
}