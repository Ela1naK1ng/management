package com.example.homestay.controller;

import com.example.homestay.dto.ApiResponse;
import com.example.homestay.dto.OwnerStatsDTO;
import com.example.homestay.service.StatsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletRequest;

@RestController
@RequestMapping("/api/owner")
public class OwnerStatsController {
    
    @Autowired
    private StatsService statsService;
    
    @GetMapping("/stats")
    public ApiResponse<OwnerStatsDTO> getOwnerStats(HttpServletRequest request) {
        Long ownerId = (Long) request.getAttribute("userId");
        OwnerStatsDTO stats = statsService.getOwnerStats(ownerId);
        return ApiResponse.success(stats);
    }
}