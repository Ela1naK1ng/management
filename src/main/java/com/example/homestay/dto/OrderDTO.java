package com.example.homestay.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class OrderDTO {
    
    private Long hotelId;
    
    private Long roomId;
    
    private String checkInDate;
    
    private String checkOutDate;
    
    private BigDecimal totalPrice;
    
    private BigDecimal deposit;
    
    private String guestName;
    
    private String guestPhone;
    
    private String guestIdCard;
    
    private Integer guestCount;
    
    private String notes;
}