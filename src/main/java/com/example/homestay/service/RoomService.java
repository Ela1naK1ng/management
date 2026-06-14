package com.example.homestay.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.homestay.dto.RoomDTO;
import com.example.homestay.entity.Hotel;
import com.example.homestay.entity.Room;
import com.example.homestay.exception.BusinessException;
import com.example.homestay.mapper.HotelMapper;
import com.example.homestay.mapper.RoomMapper;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class RoomService {
    
    @Autowired
    private RoomMapper roomMapper;
    
    @Autowired
    private HotelMapper hotelMapper;
    
    @Autowired
    private ObjectMapper objectMapper;
    
    public Room createRoom(RoomDTO dto, Long ownerId) {
        System.out.println("=== 创建房间 ===");
        System.out.println("dto: " + dto);
        System.out.println("ownerId: " + ownerId);
        
        Hotel hotel = hotelMapper.selectById(dto.getHotelId());
        System.out.println("hotel: " + hotel);
        
        if (hotel == null) {
            throw BusinessException.of(404, "民宿不存在");
        }
        
        if (!hotel.getOwnerId().equals(ownerId)) {
            throw BusinessException.of(403, "无权在该民宿下创建房间");
        }
        
        Room room = new Room();
        room.setHotelId(dto.getHotelId());
        room.setRoomNo(dto.getRoomNo());
        room.setType(dto.getType());
        room.setDescription(dto.getDescription());
        room.setCapacity(dto.getCapacity());
        room.setPrice(dto.getPrice());
        
        try {
            room.setImages(objectMapper.writeValueAsString(dto.getImages()));
        } catch (JsonProcessingException e) {
            throw BusinessException.of("数据序列化失败");
        }
        
        room.setStatus(1);
        room.setCreateTime(LocalDateTime.now());
        room.setUpdateTime(LocalDateTime.now());
        
        System.out.println("插入前的room: " + room);
        
        try {
            roomMapper.insert(room);
            System.out.println("插入后的room: " + room);
            System.out.println("插入后的room id: " + room.getId());
        } catch (Exception e) {
            System.out.println("插入异常: " + e.getMessage());
            e.printStackTrace();
            throw e;
        }
        
        return room;
    }
    
    public Room updateRoom(Long roomId, RoomDTO dto, Long ownerId) {
        Room room = roomMapper.selectById(roomId);
        if (room == null) {
            throw BusinessException.of(404, "房间不存在");
        }
        
        Hotel hotel = hotelMapper.selectById(room.getHotelId());
        if (!hotel.getOwnerId().equals(ownerId)) {
            throw BusinessException.of(403, "无权修改该房间");
        }
        
        room.setRoomNo(dto.getRoomNo());
        room.setType(dto.getType());
        room.setDescription(dto.getDescription());
        room.setCapacity(dto.getCapacity());
        room.setPrice(dto.getPrice());
        
        try {
            if (dto.getImages() != null) {
                room.setImages(objectMapper.writeValueAsString(dto.getImages()));
            }
        } catch (JsonProcessingException e) {
            throw BusinessException.of("数据序列化失败");
        }
        
        room.setUpdateTime(LocalDateTime.now());
        roomMapper.updateById(room);
        return room;
    }
    
    public void updateStatus(Long roomId, Integer status, Long ownerId) {
        Room room = roomMapper.selectById(roomId);
        if (room == null) {
            throw BusinessException.of(404, "房间不存在");
        }
        
        Hotel hotel = hotelMapper.selectById(room.getHotelId());
        if (!hotel.getOwnerId().equals(ownerId)) {
            throw BusinessException.of(403, "无权操作该房间");
        }
        
        room.setStatus(status);
        room.setUpdateTime(LocalDateTime.now());
        roomMapper.updateById(room);
    }
    
    public void batchUpdatePrice(Long hotelId, BigDecimal price, Long ownerId) {
        Hotel hotel = hotelMapper.selectById(hotelId);
        if (hotel == null) {
            throw BusinessException.of(404, "民宿不存在");
        }
        
        if (!hotel.getOwnerId().equals(ownerId)) {
            throw BusinessException.of(403, "无权操作该民宿");
        }
        
        List<Room> rooms = roomMapper.findByHotelId(hotelId);
        for (Room room : rooms) {
            room.setPrice(price);
            room.setUpdateTime(LocalDateTime.now());
            roomMapper.updateById(room);
        }
    }
    
    public Room getRoomById(Long roomId) {
        return roomMapper.selectById(roomId);
    }
    
    public List<Room> getRoomsByHotel(Long hotelId) {
        return roomMapper.findByHotelId(hotelId);
    }
    
    public List<Room> getAvailableRooms(Long hotelId, LocalDateTime checkInTime, LocalDateTime checkOutTime) {
        return roomMapper.findAvailableRooms(hotelId, checkInTime, checkOutTime);
    }
    
    public void deleteRoom(Long roomId, Long ownerId) {
        Room room = roomMapper.selectById(roomId);
        if (room == null) {
            throw BusinessException.of(404, "房间不存在");
        }
        
        Hotel hotel = hotelMapper.selectById(room.getHotelId());
        if (!hotel.getOwnerId().equals(ownerId)) {
            throw BusinessException.of(403, "无权删除该房间");
        }
        
        roomMapper.deleteById(roomId);
    }
}