package com.example.homestay.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class HotelQueryDTO {
    
    private String city;
    
    private String district;
    
    private BigDecimal minPrice;
    
    private BigDecimal maxPrice;
    
    private Integer minGuests;
    
    private Integer maxGuests;
    
    private LocalDateTime checkInTime;
    
    private LocalDateTime checkOutTime;
    
    private String roomType;
    
    private String[] facilities;
    
    private Integer pageNum;
    
    private Integer pageSize;
}