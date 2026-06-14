package com.example.homestay.dto;

import lombok.Data;

@Data
public class AdminStatsDTO {
    
    private Long totalUsers;
    
    private Long tenantCount;
    
    private Long ownerCount;
    
    private Long hotelCount;
    
    private Long orderCount;
    
    private Double revenue;
}