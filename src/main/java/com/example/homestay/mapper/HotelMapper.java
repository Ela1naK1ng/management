package com.example.homestay.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.homestay.entity.Hotel;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface HotelMapper extends BaseMapper<Hotel> {
    
    @Select("SELECT * FROM hotel WHERE owner_id = #{ownerId}")
    List<Hotel> findByOwnerId(Long ownerId);
    
    @Select("SELECT * FROM hotel WHERE status = #{status}")
    List<Hotel> findByStatus(Integer status);
    
    @Select("SELECT * FROM hotel WHERE audit_status = #{auditStatus}")
    List<Hotel> findByAuditStatus(Integer auditStatus);
    
    @Select("SELECT h.* FROM hotel h JOIN room r ON h.id = r.hotel_id WHERE h.status = 1 GROUP BY h.id ORDER BY COUNT(r.id) DESC LIMIT #{limit}")
    List<Hotel> findPopularHotels(Integer limit);
    
    @Select("SELECT * FROM hotel WHERE city = #{city} AND status = 1")
    List<Hotel> findByCity(String city);
    
    @Select("SELECT * FROM hotel WHERE id IN (SELECT hotel_id FROM room WHERE type = #{roomType}) AND status = 1")
    List<Hotel> findByRoomType(String roomType);
    
    @Select("SELECT COUNT(*) FROM hotel WHERE owner_id = #{ownerId}")
    Long countByOwnerId(Long ownerId);
}