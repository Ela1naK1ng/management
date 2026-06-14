package com.example.homestay.dto;

import com.example.homestay.entity.Hotel;
import com.example.homestay.entity.Order;
import com.example.homestay.entity.Room;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Data
public class OrderResponseDTO {
    
    private Long id;
    private String orderNo;
    private Long hotelId;
    private Long roomId;
    private String checkInDate;
    private String checkOutDate;
    private Integer nights;
    private String roomName;
    private String roomImage;
    private String hotelName;
    private String hotelImage;
    private BigDecimal roomPrice;
    private BigDecimal totalAmount;
    private BigDecimal deposit;
    private String guestName;
    private String guestPhone;
    private String guestIdCard;
    private Integer status;
    private String statusText;
    private String createdAt;
    private Boolean reviewed;

    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    private static final DateTimeFormatter DATETIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    public static OrderResponseDTO fromEntity(Order order, Room room, Hotel hotel) {
        OrderResponseDTO dto = new OrderResponseDTO();
        dto.setId(order.getId());
        dto.setOrderNo(order.getOrderNo());
        dto.setHotelId(order.getHotelId());
        dto.setRoomId(order.getRoomId());
        dto.setCheckInDate(order.getCheckInTime().format(DATE_FORMATTER));
        dto.setCheckOutDate(order.getCheckOutTime().format(DATE_FORMATTER));
        dto.setNights((int) java.time.temporal.ChronoUnit.DAYS.between(order.getCheckInTime().toLocalDate(), order.getCheckOutTime().toLocalDate()));
        dto.setTotalAmount(order.getTotalPrice());
        dto.setDeposit(order.getDeposit());
        dto.setGuestName(order.getGuestName());
        dto.setGuestPhone(order.getGuestPhone());
        dto.setGuestIdCard(order.getGuestIdCard());
        dto.setStatus(order.getStatus());
        dto.setStatusText(getStatusText(order.getStatus()));
        dto.setCreatedAt(order.getCreateTime().format(DATETIME_FORMATTER));
        dto.setReviewed(false);

        if (room != null) {
            dto.setRoomName(room.getType());
            dto.setRoomPrice(room.getPrice());
            dto.setRoomImage(getFirstImage(room.getImages()));
        }

        if (hotel != null) {
            dto.setHotelName(hotel.getName());
            dto.setHotelImage(getFirstImage(hotel.getImages()));
        }

        return dto;
    }

    private static String getFirstImage(String images) {
        if (images == null || images.isEmpty()) {
            return "";
        }
        try {
            ObjectMapper objectMapper = new ObjectMapper();
            JsonNode rootNode = objectMapper.readTree(images);
            if (rootNode.isArray() && rootNode.size() > 0) {
                return rootNode.get(0).asText();
            }
        } catch (JsonProcessingException e) {
            // 如果不是JSON格式，尝试按逗号分割
            String[] imageArray = images.split(",");
            if (imageArray.length > 0) {
                String firstImage = imageArray[0].trim();
                // 移除可能的引号
                return firstImage.replace("\"", "").replace("[", "").replace("]", "");
            }
        }
        return "";
    }

    private static String getStatusText(Integer status) {
        switch (status) {
            case 1:
                return "待付款";
            case 2:
                return "已预订";
            case 3:
                return "已入住";
            case 4:
                return "已完成";
            case 5:
                return "已取消";
            default:
                return "未知";
        }
    }
}