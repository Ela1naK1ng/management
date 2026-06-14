package com.example.homestay.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.example.homestay.dto.ApiResponse;
import com.example.homestay.dto.HotelDTO;
import com.example.homestay.dto.HotelQueryDTO;
import com.example.homestay.entity.Facility;
import com.example.homestay.entity.Hotel;
import com.example.homestay.service.HotelService;
import javax.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
public class HotelController {
    
    @Autowired
    private HotelService hotelService;
    
    @GetMapping("/hotels")
    public ApiResponse<IPage<Hotel>> searchHotels(HotelQueryDTO query) {
        if (query.getPageNum() == null) query.setPageNum(1);
        if (query.getPageSize() == null) query.setPageSize(10);
        IPage<Hotel> hotels = hotelService.searchHotels(query);
        return ApiResponse.success(hotels);
    }
    
    @GetMapping("/hotels/popular")
    public ApiResponse<List<Hotel>> getPopularHotels(@RequestParam(defaultValue = "10") Integer limit) {
        List<Hotel> hotels = hotelService.getPopularHotels(limit);
        return ApiResponse.success(hotels);
    }
    
    @GetMapping("/hotels/{hotelId}")
    public ApiResponse<Hotel> getHotelById(@PathVariable Long hotelId) {
        Hotel hotel = hotelService.getHotelById(hotelId);
        return ApiResponse.success(hotel);
    }
    
    @GetMapping("/hotels/facilities")
    public ApiResponse<List<Facility>> getAllFacilities() {
        List<Facility> facilities = hotelService.getAllFacilities();
        return ApiResponse.success(facilities);
    }
    
    @PostMapping("/owner/hotels")
    public ApiResponse<Hotel> createHotel(@RequestBody HotelDTO dto, HttpServletRequest request) {
        Long ownerId = (Long) request.getAttribute("userId");
        Hotel hotel = hotelService.createHotel(dto, ownerId);
        return ApiResponse.success("民宿创建成功", hotel);
    }
    
    @PutMapping("/owner/hotels/{hotelId}")
    public ApiResponse<Hotel> updateHotel(@PathVariable Long hotelId, @RequestBody HotelDTO dto, HttpServletRequest request) {
        Long ownerId = (Long) request.getAttribute("userId");
        Hotel hotel = hotelService.updateHotel(hotelId, dto, ownerId);
        return ApiResponse.success("民宿更新成功", hotel);
    }
    
    @PutMapping("/owner/hotels/{hotelId}/status")
    public ApiResponse<Void> updateStatus(@PathVariable Long hotelId, @RequestParam Integer status, HttpServletRequest request) {
        Long ownerId = (Long) request.getAttribute("userId");
        hotelService.updateStatus(hotelId, status, ownerId);
        return ApiResponse.success("状态已更新");
    }
    
    @GetMapping("/owner/hotels")
    public ApiResponse<IPage<Hotel>> getHotelsByOwner(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) Integer status,
            HttpServletRequest request) {
        Long ownerId = (Long) request.getAttribute("userId");
        IPage<Hotel> hotels = hotelService.getHotelsByOwner(ownerId, pageNum, pageSize, status);
        return ApiResponse.success(hotels);
    }
    
    @GetMapping("/admin/hotels/pending")
    public ApiResponse<List<Hotel>> getPendingAuditHotels() {
        List<Hotel> hotels = hotelService.getPendingAuditHotels();
        return ApiResponse.success(hotels);
    }
    
    @GetMapping("/admin/hotels")
    public ApiResponse<List<Hotel>> getAllHotelsForAdmin() {
        List<Hotel> hotels = hotelService.getAllHotels();
        return ApiResponse.success(hotels);
    }
    
    @PutMapping("/admin/hotels/{hotelId}/audit")
    public ApiResponse<Void> auditHotel(@PathVariable Long hotelId, @RequestParam Integer auditStatus) {
        hotelService.auditHotel(hotelId, auditStatus);
        String message = auditStatus == 1 ? "审核通过" : "审核拒绝";
        return ApiResponse.success(message);
    }
}