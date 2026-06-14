package com.example.homestay.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.homestay.dto.HotelDTO;
import com.example.homestay.dto.HotelQueryDTO;
import com.example.homestay.entity.Facility;
import com.example.homestay.entity.Hotel;
import com.example.homestay.entity.Room;
import com.example.homestay.exception.BusinessException;
import com.example.homestay.mapper.FacilityMapper;
import com.example.homestay.mapper.HotelMapper;
import com.example.homestay.mapper.RoomMapper;
import com.example.homestay.mapper.UserMapper;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class HotelService {
    
    @Autowired
    private HotelMapper hotelMapper;
    
    @Autowired
    private RoomMapper roomMapper;
    
    @Autowired
    private UserMapper userMapper;
    
    @Autowired
    private FacilityMapper facilityMapper;
    
    @Autowired
    private ObjectMapper objectMapper;
    
    public Hotel createHotel(HotelDTO dto, Long ownerId) {
        Hotel hotel = new Hotel();
        hotel.setName(dto.getName());
        hotel.setAddress(dto.getAddress());
        hotel.setCity(dto.getCity());
        hotel.setDistrict(dto.getDistrict());
        hotel.setDescription(dto.getDescription());
        
        try {
            hotel.setImages(objectMapper.writeValueAsString(dto.getImages()));
            if (dto.getFacilityIds() != null) {
                hotel.setFacilities(objectMapper.writeValueAsString(dto.getFacilityIds()));
            }
        } catch (JsonProcessingException e) {
            throw BusinessException.of("数据序列化失败");
        }
        
        hotel.setMinPrice(dto.getMinPrice());
        hotel.setRoomCount(dto.getRoomCount());
        hotel.setMaxGuests(dto.getMaxGuests());
        hotel.setStatus(0);
        hotel.setOwnerId(ownerId);
        hotel.setAuditStatus(0);
        hotel.setCreateTime(LocalDateTime.now());
        hotel.setUpdateTime(LocalDateTime.now());
        
        hotelMapper.insert(hotel);
        return hotel;
    }
    
    public Hotel updateHotel(Long hotelId, HotelDTO dto, Long ownerId) {
        Hotel hotel = hotelMapper.selectById(hotelId);
        if (hotel == null) {
            throw BusinessException.of(404, "民宿不存在");
        }
        
        if (!hotel.getOwnerId().equals(ownerId)) {
            throw BusinessException.of(403, "无权修改该民宿");
        }
        
        hotel.setName(dto.getName());
        hotel.setAddress(dto.getAddress());
        hotel.setCity(dto.getCity());
        hotel.setDistrict(dto.getDistrict());
        hotel.setDescription(dto.getDescription());
        
        try {
            if (dto.getImages() != null) {
                hotel.setImages(objectMapper.writeValueAsString(dto.getImages()));
            }
            if (dto.getFacilityIds() != null) {
                hotel.setFacilities(objectMapper.writeValueAsString(dto.getFacilityIds()));
            }
        } catch (JsonProcessingException e) {
            throw BusinessException.of("数据序列化失败");
        }
        
        if (dto.getMinPrice() != null) {
            hotel.setMinPrice(dto.getMinPrice());
        }
        if (dto.getRoomCount() != null) {
            hotel.setRoomCount(dto.getRoomCount());
        }
        if (dto.getMaxGuests() != null) {
            hotel.setMaxGuests(dto.getMaxGuests());
        }
        hotel.setUpdateTime(LocalDateTime.now());
        
        hotelMapper.updateById(hotel);
        return hotel;
    }
    
    public void auditHotel(Long hotelId, Integer auditStatus) {
        Hotel hotel = hotelMapper.selectById(hotelId);
        if (hotel == null) {
            throw BusinessException.of(404, "民宿不存在");
        }
        
        hotel.setAuditStatus(auditStatus);
        if (auditStatus == 1) {
            hotel.setStatus(1);
        }
        hotel.setUpdateTime(LocalDateTime.now());
        
        hotelMapper.updateById(hotel);
    }
    
    public void updateStatus(Long hotelId, Integer status, Long ownerId) {
        Hotel hotel = hotelMapper.selectById(hotelId);
        if (hotel == null) {
            throw BusinessException.of(404, "民宿不存在");
        }
        
        if (!hotel.getOwnerId().equals(ownerId)) {
            throw BusinessException.of(403, "无权操作该民宿");
        }
        
        hotel.setStatus(status);
        hotel.setUpdateTime(LocalDateTime.now());
        hotelMapper.updateById(hotel);
    }
    
    public Hotel getHotelById(Long hotelId) {
        Hotel hotel = hotelMapper.selectById(hotelId);
        if (hotel != null) {
            List<Room> rooms = roomMapper.findByHotelId(hotelId);
            hotel.setRooms(rooms);
        }
        return hotel;
    }
    
    public IPage<Hotel> getHotelsByOwner(Long ownerId, Integer pageNum, Integer pageSize, Integer status) {
        Page<Hotel> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<Hotel> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Hotel::getOwnerId, ownerId);
        if (status != null) {
            wrapper.eq(Hotel::getStatus, status);
        }
        wrapper.orderByDesc(Hotel::getCreateTime);
        return hotelMapper.selectPage(page, wrapper);
    }
    
    public IPage<Hotel> searchHotels(HotelQueryDTO query) {
        Page<Hotel> page = new Page<>(query.getPageNum(), query.getPageSize());
        LambdaQueryWrapper<Hotel> wrapper = new LambdaQueryWrapper<>();
        
        wrapper.eq(Hotel::getStatus, 1);
        wrapper.eq(Hotel::getAuditStatus, 1);
        
        if (query.getCity() != null) {
            wrapper.eq(Hotel::getCity, query.getCity());
        }
        if (query.getDistrict() != null) {
            wrapper.eq(Hotel::getDistrict, query.getDistrict());
        }
        if (query.getMinPrice() != null) {
            wrapper.ge(Hotel::getMinPrice, query.getMinPrice());
        }
        if (query.getMaxPrice() != null) {
            wrapper.le(Hotel::getMinPrice, query.getMaxPrice());
        }
        if (query.getMinGuests() != null) {
            wrapper.ge(Hotel::getMaxGuests, query.getMinGuests());
        }
        if (query.getMaxGuests() != null) {
            wrapper.le(Hotel::getMaxGuests, query.getMaxGuests());
        }
        
        return hotelMapper.selectPage(page, wrapper);
    }
    
    public List<Hotel> getPopularHotels(Integer limit) {
        return hotelMapper.findPopularHotels(limit);
    }
    
    public List<Hotel> getPendingAuditHotels() {
        return hotelMapper.findByAuditStatus(0);
    }
    
    public List<Hotel> getAllHotels() {
        return hotelMapper.selectList(null);
    }
    
    public List<Facility> getAllFacilities() {
        return facilityMapper.selectList(null);
    }
    
    public List<Facility> getFacilitiesByIds(List<Long> ids) {
        return facilityMapper.findByIds(ids);
    }
}