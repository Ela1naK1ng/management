package com.example.homestay.dto;

import lombok.Data;

@Data
public class OwnerStatsDTO {
    
    private Long pendingOrders;
    
    private Long todayOrders;
    
    private Double totalRevenue;
    
    private Long hotelCount;
}