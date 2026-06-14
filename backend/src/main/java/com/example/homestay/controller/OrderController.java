package com.example.homestay.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.example.homestay.dto.ApiResponse;
import com.example.homestay.dto.OrderDTO;
import com.example.homestay.dto.OrderResponseDTO;
import com.example.homestay.entity.Order;
import com.example.homestay.service.OrderService;
import javax.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
public class OrderController {
    
    @Autowired
    private OrderService orderService;
    
    @PostMapping("/orders")
    public ApiResponse<Order> createOrder(@RequestBody OrderDTO dto, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        Order order = orderService.createOrder(dto, userId);
        return ApiResponse.success("订单创建成功", order);
    }
    
    @GetMapping("/orders/{orderId}")
    public ApiResponse<OrderResponseDTO> getOrderById(@PathVariable Long orderId) {
        OrderResponseDTO order = orderService.getOrderById(orderId);
        return ApiResponse.success(order);
    }
    
    @GetMapping("/orders")
    public ApiResponse<IPage<OrderResponseDTO>> getOrdersByUser(
            HttpServletRequest request,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String status) {
        Long userId = (Long) request.getAttribute("userId");
        IPage<OrderResponseDTO> orders = orderService.getOrdersByUser(userId, page, size, status);
        return ApiResponse.success(orders);
    }
    
    @PutMapping("/orders/{orderId}/cancel")
    public ApiResponse<Void> cancelOrder(@PathVariable Long orderId, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        orderService.cancelOrder(orderId, userId);
        return ApiResponse.success("订单已取消");
    }
    
    @GetMapping("/owner/orders")
    public ApiResponse<List<Order>> getOrdersByHotel(@RequestParam Long hotelId) {
        List<Order> orders = orderService.getOrdersByHotel(hotelId);
        return ApiResponse.success(orders);
    }
    
    @PutMapping("/owner/orders/{orderId}/confirm")
    public ApiResponse<Void> confirmOrder(@PathVariable Long orderId, HttpServletRequest request) {
        Long ownerId = (Long) request.getAttribute("userId");
        orderService.confirmOrder(orderId, ownerId);
        return ApiResponse.success("订单已确认");
    }
    
    @PutMapping("/owner/orders/{orderId}/check-in")
    public ApiResponse<Void> checkIn(@PathVariable Long orderId, HttpServletRequest request) {
        Long ownerId = (Long) request.getAttribute("userId");
        orderService.checkIn(orderId, ownerId);
        return ApiResponse.success("入住成功");
    }
    
    @PutMapping("/owner/orders/{orderId}/check-out")
    public ApiResponse<Void> checkOut(@PathVariable Long orderId, HttpServletRequest request) {
        Long ownerId = (Long) request.getAttribute("userId");
        orderService.checkOut(orderId, ownerId);
        return ApiResponse.success("退房成功");
    }
    
    @GetMapping("/admin/orders")
    public ApiResponse<IPage<Order>> getAllOrders(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        IPage<Order> orders = orderService.getAllOrders(pageNum, pageSize);
        return ApiResponse.success(orders);
    }
}