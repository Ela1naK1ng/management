package com.example.homestay.controller;

import com.example.homestay.dto.ApiResponse;
import com.example.homestay.dto.RoomDTO;
import com.example.homestay.entity.Room;
import com.example.homestay.service.RoomService;
import javax.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api")
public class RoomController {
    
    @Autowired
    private RoomService roomService;
    
    @GetMapping("/rooms/{roomId}")
    public ApiResponse<Room> getRoomById(@PathVariable Long roomId) {
        Room room = roomService.getRoomById(roomId);
        return ApiResponse.success(room);
    }
    
    @GetMapping("/hotels/{hotelId}/rooms")
    public ApiResponse<List<Room>> getRoomsByHotel(@PathVariable Long hotelId) {
        List<Room> rooms = roomService.getRoomsByHotel(hotelId);
        return ApiResponse.success(rooms);
    }
    
    @GetMapping("/hotels/{hotelId}/rooms/available")
    public ApiResponse<List<Room>> getAvailableRooms(
            @PathVariable Long hotelId,
            @RequestParam LocalDateTime checkInTime,
            @RequestParam LocalDateTime checkOutTime) {
        List<Room> rooms = roomService.getAvailableRooms(hotelId, checkInTime, checkOutTime);
        return ApiResponse.success(rooms);
    }
    
    @PostMapping("/owner/rooms")
    public ApiResponse<Room> createRoom(@RequestBody RoomDTO dto, HttpServletRequest request) {
        System.out.println("=== RoomController.createRoom ===");
        System.out.println("dto: " + dto);
        System.out.println("hotelId: " + dto.getHotelId());
        System.out.println("roomNo: " + dto.getRoomNo());
        
        Long ownerId = (Long) request.getAttribute("userId");
        System.out.println("ownerId from request: " + ownerId);
        
        Room room = roomService.createRoom(dto, ownerId);
        return ApiResponse.success("房间创建成功", room);
    }
    
    @PutMapping("/owner/rooms/{roomId}")
    public ApiResponse<Room> updateRoom(@PathVariable Long roomId, @RequestBody RoomDTO dto, HttpServletRequest request) {
        Long ownerId = (Long) request.getAttribute("userId");
        Room room = roomService.updateRoom(roomId, dto, ownerId);
        return ApiResponse.success("房间更新成功", room);
    }
    
    @PutMapping("/owner/rooms/{roomId}/status")
    public ApiResponse<Void> updateStatus(@PathVariable Long roomId, @RequestParam Integer status, HttpServletRequest request) {
        Long ownerId = (Long) request.getAttribute("userId");
        roomService.updateStatus(roomId, status, ownerId);
        return ApiResponse.success("状态已更新");
    }
    
    @PutMapping("/owner/hotels/{hotelId}/rooms/batch-price")
    public ApiResponse<Void> batchUpdatePrice(@PathVariable Long hotelId, @RequestParam BigDecimal price, HttpServletRequest request) {
        Long ownerId = (Long) request.getAttribute("userId");
        roomService.batchUpdatePrice(hotelId, price, ownerId);
        return ApiResponse.success("价格已批量更新");
    }
    
    @DeleteMapping("/owner/rooms/{roomId}")
    public ApiResponse<Void> deleteRoom(@PathVariable Long roomId, HttpServletRequest request) {
        Long ownerId = (Long) request.getAttribute("userId");
        roomService.deleteRoom(roomId, ownerId);
        return ApiResponse.success("房间已删除");
    }
}