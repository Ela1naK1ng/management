package com.example.homestay.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
@TableName("hotel")
public class Hotel {
    
    @TableId(type = IdType.AUTO)
    private Long id;
    
    private String name;
    
    private String address;
    
    private String city;
    
    private String district;
    
    private String description;
    
    private String images;
    
    private BigDecimal minPrice;
    
    private Integer roomCount;
    
    private Integer maxGuests;
    
    private String facilities;
    
    private Integer status;
    
    private Long ownerId;
    
    private Integer auditStatus;
    
    private LocalDateTime createTime;
    
    private LocalDateTime updateTime;
    
    private transient List<Room> rooms;
}