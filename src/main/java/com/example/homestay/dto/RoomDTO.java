package com.example.homestay.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Data
public class RoomDTO {
    
    private Long id;
    
    private Long hotelId;
    
    private String roomNo;
    
    private String type;
    
    private String description;
    
    private Integer capacity;
    
    private BigDecimal price;
    
    private List<String> images;
    
    private Integer status;
}