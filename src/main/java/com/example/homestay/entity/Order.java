package com.example.homestay.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("orders")
public class Order {
    
    @TableId(type = IdType.AUTO)
    private Long id;
    
    private String orderNo;
    
    private Long tenantId;
    
    private Long hotelId;
    
    private Long roomId;
    
    private LocalDateTime checkInTime;
    
    private LocalDateTime checkOutTime;
    
    private Integer guestCount;
    
    private BigDecimal totalPrice;
    
    private BigDecimal deposit;
    
    private String guestName;
    
    private String guestPhone;
    
    private String guestIdCard;
    
    private Integer status;
    
    private String notes;
    
    private LocalDateTime createTime;
    
    private LocalDateTime updateTime;
}