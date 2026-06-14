package com.example.homestay.controller;

import com.example.homestay.dto.AdminStatsDTO;
import com.example.homestay.dto.ApiResponse;
import com.example.homestay.service.StatsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin")
public class StatsController {
    
    @Autowired
    private StatsService statsService;
    
    @GetMapping("/stats")
    public ApiResponse<AdminStatsDTO> getAdminStats() {
        AdminStatsDTO stats = statsService.getAdminStats();
        return ApiResponse.success(stats);
    }
}