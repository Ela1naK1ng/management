package com.example.homestay.service;

import com.example.homestay.dto.AdminStatsDTO;
import com.example.homestay.dto.OwnerStatsDTO;
import com.example.homestay.entity.Order;
import com.example.homestay.mapper.HotelMapper;
import com.example.homestay.mapper.OrderMapper;
import com.example.homestay.mapper.UserMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

@Service
public class StatsService {
    
    @Autowired
    private UserMapper userMapper;
    
    @Autowired
    private HotelMapper hotelMapper;
    
    @Autowired
    private OrderMapper orderMapper;
    
    public AdminStatsDTO getAdminStats() {
        AdminStatsDTO stats = new AdminStatsDTO();
        
        // 总用户数
        stats.setTotalUsers(userMapper.selectCount(null));
        
        // 租客数（role_id = 2）
        stats.setTenantCount(userMapper.countByRoleId(2L));
        
        // 房东数（role_id = 3）
        stats.setOwnerCount(userMapper.countByRoleId(3L));
        
        // 民宿总数
        stats.setHotelCount(hotelMapper.selectCount(null));
        
        // 订单总数
        stats.setOrderCount(orderMapper.selectCount(null));
        
        // 营收数据（计算所有订单的总金额）
        Double revenue = orderMapper.sumAllAmount();
        stats.setRevenue(revenue != null ? revenue : 0.0);
        
        return stats;
    }
    
    public OwnerStatsDTO getOwnerStats(Long ownerId) {
        OwnerStatsDTO stats = new OwnerStatsDTO();
        
        // 待处理订单数（状态为待确认的订单）
        stats.setPendingOrders(orderMapper.countPendingOrdersByOwnerId(ownerId));
        
        // 今日订单数
        LocalDateTime todayStart = LocalDate.now().atStartOfDay();
        LocalDateTime todayEnd = LocalDate.now().atTime(LocalTime.MAX);
        stats.setTodayOrders(orderMapper.countTodayOrdersByOwnerId(ownerId, todayStart, todayEnd));
        
        // 总收入
        Double revenue = orderMapper.sumAmountByOwnerId(ownerId);
        stats.setTotalRevenue(revenue != null ? revenue : 0.0);
        
        // 民宿数量
        stats.setHotelCount(hotelMapper.countByOwnerId(ownerId));
        
        return stats;
    }
}