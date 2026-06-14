package com.example.homestay.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.homestay.dto.OrderDTO;
import com.example.homestay.dto.OrderResponseDTO;
import com.example.homestay.entity.Hotel;
import com.example.homestay.entity.Order;
import com.example.homestay.entity.Room;
import com.example.homestay.exception.BusinessException;
import com.example.homestay.mapper.HotelMapper;
import com.example.homestay.mapper.OrderMapper;
import com.example.homestay.mapper.RoomMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.temporal.ChronoUnit;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;

@Service
public class OrderService {
    
    @Autowired
    private OrderMapper orderMapper;
    
    @Autowired
    private RoomMapper roomMapper;
    
    @Autowired
    private HotelMapper hotelMapper;
    
    @Transactional
    public Order createOrder(OrderDTO dto, Long userId) {
        Room room = roomMapper.selectById(dto.getRoomId());
        if (room == null) {
            throw BusinessException.of(404, "房间不存在");
        }
        
        if (room.getStatus() != 1) {
            throw BusinessException.of(400, "房间不可用");
        }
        
        LocalDateTime checkInTime = parseDate(dto.getCheckInDate());
        LocalDateTime checkOutTime = parseDate(dto.getCheckOutDate());
        
        int conflicting = orderMapper.countConflictingOrders(dto.getRoomId(), checkInTime, checkOutTime);
        if (conflicting > 0) {
            throw BusinessException.of(400, "该房间在所选日期已被预订");
        }
        
        long days = ChronoUnit.DAYS.between(checkInTime, checkOutTime);
        if (days <= 0) {
            throw BusinessException.of(400, "入住时间必须早于退房时间");
        }
        
        BigDecimal totalPrice = dto.getTotalPrice() != null ? dto.getTotalPrice() : room.getPrice().multiply(BigDecimal.valueOf(days));
        
        Order order = new Order();
        order.setOrderNo(generateOrderNo());
        order.setTenantId(userId);
        order.setHotelId(room.getHotelId());
        order.setRoomId(dto.getRoomId());
        order.setCheckInTime(checkInTime);
        order.setCheckOutTime(checkOutTime);
        order.setGuestCount(dto.getGuestCount() != null ? dto.getGuestCount() : 1);
        order.setTotalPrice(totalPrice);
        order.setDeposit(dto.getDeposit() != null ? dto.getDeposit() : BigDecimal.ZERO);
        order.setGuestName(dto.getGuestName());
        order.setGuestPhone(dto.getGuestPhone());
        order.setGuestIdCard(dto.getGuestIdCard());
        order.setStatus(1);
        order.setNotes(dto.getNotes());
        order.setCreateTime(LocalDateTime.now());
        order.setUpdateTime(LocalDateTime.now());
        
        orderMapper.insert(order);
        return order;
    }
    
    public void cancelOrder(Long orderId, Long userId) {
        Order order = orderMapper.selectById(orderId);
        if (order == null) {
            throw BusinessException.of(404, "订单不存在");
        }
        
        if (!order.getTenantId().equals(userId)) {
            throw BusinessException.of(403, "无权取消该订单");
        }
        
        if (order.getStatus() != 1) {
            throw BusinessException.of(400, "订单状态不允许取消");
        }
        
        order.setStatus(5);
        order.setUpdateTime(LocalDateTime.now());
        orderMapper.updateById(order);
    }
    
    public void confirmOrder(Long orderId, Long ownerId) {
        Order order = orderMapper.selectById(orderId);
        if (order == null) {
            throw BusinessException.of(404, "订单不存在");
        }
        
        Room room = roomMapper.selectById(order.getRoomId());
        Hotel hotel = hotelMapper.selectById(room.getHotelId());
        
        if (!hotel.getOwnerId().equals(ownerId)) {
            throw BusinessException.of(403, "无权确认该订单");
        }
        
        if (order.getStatus() != 1) {
            throw BusinessException.of(400, "订单状态不允许确认");
        }
        
        order.setStatus(2);
        order.setUpdateTime(LocalDateTime.now());
        orderMapper.updateById(order);
    }
    
    public void checkIn(Long orderId, Long ownerId) {
        Order order = orderMapper.selectById(orderId);
        if (order == null) {
            throw BusinessException.of(404, "订单不存在");
        }
        
        Room room = roomMapper.selectById(order.getRoomId());
        Hotel hotel = hotelMapper.selectById(room.getHotelId());
        
        if (!hotel.getOwnerId().equals(ownerId)) {
            throw BusinessException.of(403, "无权办理入住");
        }
        
        if (order.getStatus() != 2) {
            throw BusinessException.of(400, "订单状态不允许办理入住");
        }
        
        order.setStatus(3);
        order.setUpdateTime(LocalDateTime.now());
        orderMapper.updateById(order);
    }
    
    public void checkOut(Long orderId, Long ownerId) {
        Order order = orderMapper.selectById(orderId);
        if (order == null) {
            throw BusinessException.of(404, "订单不存在");
        }
        
        Room room = roomMapper.selectById(order.getRoomId());
        Hotel hotel = hotelMapper.selectById(room.getHotelId());
        
        if (!hotel.getOwnerId().equals(ownerId)) {
            throw BusinessException.of(403, "无权办理退房");
        }
        
        if (order.getStatus() != 3) {
            throw BusinessException.of(400, "订单状态不允许办理退房");
        }
        
        order.setStatus(4);
        order.setUpdateTime(LocalDateTime.now());
        orderMapper.updateById(order);
    }
    
    public OrderResponseDTO getOrderById(Long orderId) {
        Order order = orderMapper.selectById(orderId);
        if (order == null) {
            return null;
        }
        Room room = roomMapper.selectById(order.getRoomId());
        Hotel hotel = hotelMapper.selectById(order.getHotelId());
        return OrderResponseDTO.fromEntity(order, room, hotel);
    }
    
    public Order getOrderByNo(String orderNo) {
        return orderMapper.findByOrderNo(orderNo);
    }
    
    public IPage<OrderResponseDTO> getOrdersByUser(Long userId, Integer pageNum, Integer pageSize, String status) {
        Page<Order> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<Order> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Order::getTenantId, userId);
        
        if (status != null && !status.isEmpty()) {
            Integer statusCode = getStatusCode(status);
            if (statusCode != null) {
                wrapper.eq(Order::getStatus, statusCode);
            }
        }
        
        wrapper.orderByDesc(Order::getCreateTime);
        IPage<Order> orderPage = orderMapper.selectPage(page, wrapper);
        
        return orderPage.convert(order -> {
            Room room = roomMapper.selectById(order.getRoomId());
            Hotel hotel = hotelMapper.selectById(order.getHotelId());
            return OrderResponseDTO.fromEntity(order, room, hotel);
        });
    }
    
    private Integer getStatusCode(String status) {
        switch (status) {
            case "待付款":
                return 1;
            case "已预订":
                return 2;
            case "已入住":
                return 3;
            case "已完成":
                return 4;
            case "已取消":
                return 5;
            default:
                return null;
        }
    }
    
    public List<Order> getOrdersByHotel(Long hotelId) {
        return orderMapper.findByHotelId(hotelId);
    }
    
    public IPage<Order> getAllOrders(Integer pageNum, Integer pageSize) {
        Page<Order> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<Order> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByDesc(Order::getCreateTime);
        return orderMapper.selectPage(page, wrapper);
    }
    
    private String generateOrderNo() {
        return "HS" + System.currentTimeMillis() + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }
    
    private LocalDateTime parseDate(String dateStr) {
        if (dateStr == null || dateStr.trim().isEmpty()) {
            throw BusinessException.of(400, "日期不能为空");
        }
        
        List<DateTimeFormatter> formatters = Arrays.asList(
            DateTimeFormatter.ofPattern("yyyy-MM-dd"),
            DateTimeFormatter.ofPattern("yyyy/MM/dd"),
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"),
            DateTimeFormatter.ISO_LOCAL_DATE_TIME,
            DateTimeFormatter.ISO_LOCAL_DATE
        );
        
        for (DateTimeFormatter formatter : formatters) {
            try {
                return LocalDateTime.parse(dateStr, formatter);
            } catch (DateTimeParseException e) {
                // 继续尝试下一个格式
            }
        }
        
        try {
            long timestamp = Long.parseLong(dateStr);
            return LocalDateTime.ofInstant(
                java.time.Instant.ofEpochMilli(timestamp),
                java.time.ZoneId.systemDefault()
            );
        } catch (NumberFormatException e) {
            // 不是时间戳，继续
        }
        
        try {
            return parseJavaScriptDate(dateStr);
        } catch (Exception e) {
            // 无法解析
        }
        
        throw BusinessException.of(400, "无法解析日期格式: " + dateStr);
    }
    
    private LocalDateTime parseJavaScriptDate(String dateStr) {
        String pattern = "^(\\w{3})\\s+(\\w{3})\\s+(\\d{1,2})\\s+(\\d{4})\\s+(\\d{2}):(\\d{2}):(\\d{2})\\s+GMT([+-]\\d{4})";
        java.util.regex.Pattern r = java.util.regex.Pattern.compile(pattern);
        java.util.regex.Matcher m = r.matcher(dateStr);
        
        if (m.find()) {
            String month = m.group(2);
            int day = Integer.parseInt(m.group(3));
            int year = Integer.parseInt(m.group(4));
            int hour = Integer.parseInt(m.group(5));
            int minute = Integer.parseInt(m.group(6));
            int second = Integer.parseInt(m.group(7));
            
            int monthNum = getMonthNumber(month);
            return LocalDateTime.of(year, monthNum, day, hour, minute, second);
        }
        
        throw new RuntimeException("无法解析日期格式");
    }
    
    private int getMonthNumber(String month) {
        switch (month) {
            case "Jan": return 1;
            case "Feb": return 2;
            case "Mar": return 3;
            case "Apr": return 4;
            case "May": return 5;
            case "Jun": return 6;
            case "Jul": return 7;
            case "Aug": return 8;
            case "Sep": return 9;
            case "Oct": return 10;
            case "Nov": return 11;
            case "Dec": return 12;
            default: throw new RuntimeException("无效的月份: " + month);
        }
    }
}