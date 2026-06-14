package com.example.homestay.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Data
public class HotelDTO {
    
    private Long id;
    
    private String name;
    
    private String address;
    
    private String city;
    
    private String district;
    
    private String description;
    
    private List<String> images;
    
    private BigDecimal minPrice;
    
    private Integer roomCount;
    
    private Integer maxGuests;
    
    private List<Long> facilityIds;
    
    private Integer status;
}