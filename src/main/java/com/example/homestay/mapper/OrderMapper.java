package com.example.homestay.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.homestay.entity.Order;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.time.LocalDateTime;
import java.util.List;

@Mapper
public interface OrderMapper extends BaseMapper<Order> {
    
    @Select("SELECT * FROM orders WHERE tenant_id = #{userId} ORDER BY create_time DESC")
    List<Order> findByUserId(Long userId);
    
    @Select("SELECT * FROM orders WHERE room_id = #{roomId} ORDER BY create_time DESC")
    List<Order> findByRoomId(Long roomId);
    
    @Select("SELECT * FROM orders WHERE status = #{status} ORDER BY create_time DESC")
    List<Order> findByStatus(Integer status);
    
    @Select("SELECT o.* FROM orders o JOIN room r ON o.room_id = r.id WHERE r.hotel_id = #{hotelId} ORDER BY o.create_time DESC")
    List<Order> findByHotelId(Long hotelId);
    
    @Select("SELECT COUNT(*) FROM orders WHERE room_id = #{roomId} AND status IN (1, 2, 3) AND " +
            "(check_in_time < #{checkOutTime} AND check_out_time > #{checkInTime})")
    int countConflictingOrders(Long roomId, LocalDateTime checkInTime, LocalDateTime checkOutTime);
    
    @Select("SELECT * FROM orders WHERE order_no = #{orderNo}")
    Order findByOrderNo(String orderNo);
    
    @Select("SELECT * FROM orders WHERE tenant_id = #{userId} AND room_id = #{roomId} AND status = 1")
    Order findPendingOrder(Long userId, Long roomId);
    
    @Select("SELECT COALESCE(SUM(total_price), 0) FROM orders")
    Double sumAllAmount();
    
    @Select("SELECT COUNT(*) FROM orders o JOIN room r ON o.room_id = r.id JOIN hotel h ON r.hotel_id = h.id WHERE h.owner_id = #{ownerId} AND o.status = 1")
    Long countPendingOrdersByOwnerId(Long ownerId);
    
    @Select("SELECT COUNT(*) FROM orders o JOIN room r ON o.room_id = r.id JOIN hotel h ON r.hotel_id = h.id WHERE h.owner_id = #{ownerId} AND o.create_time >= #{startTime} AND o.create_time <= #{endTime}")
    Long countTodayOrdersByOwnerId(Long ownerId, LocalDateTime startTime, LocalDateTime endTime);
    
    @Select("SELECT COALESCE(SUM(o.total_price), 0) FROM orders o JOIN room r ON o.room_id = r.id JOIN hotel h ON r.hotel_id = h.id WHERE h.owner_id = #{ownerId}")
    Double sumAmountByOwnerId(Long ownerId);
}