package com.example.homestay.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.homestay.entity.Room;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.time.LocalDateTime;
import java.util.List;

@Mapper
public interface RoomMapper extends BaseMapper<Room> {
    
    @Select("SELECT * FROM room WHERE hotel_id = #{hotelId}")
    List<Room> findByHotelId(Long hotelId);
    
    @Select("SELECT * FROM room WHERE hotel_id = #{hotelId} AND status = #{status}")
    List<Room> findByHotelIdAndStatus(Long hotelId, Integer status);
    
    @Select("SELECT r.* FROM room r WHERE r.hotel_id = #{hotelId} AND r.status = 1 AND r.id NOT IN " +
            "(SELECT o.room_id FROM orders o WHERE o.status IN (1, 2, 3) AND " +
            "(o.check_in_time < #{checkOutTime} AND o.check_out_time > #{checkInTime}))")
    List<Room> findAvailableRooms(Long hotelId, LocalDateTime checkInTime, LocalDateTime checkOutTime);
}