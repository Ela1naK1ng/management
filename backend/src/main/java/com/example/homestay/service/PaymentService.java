package com.example.homestay.service;

import com.example.homestay.entity.Order;
import com.example.homestay.exception.BusinessException;
import com.example.homestay.mapper.OrderMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@Service
public class PaymentService {
    
    @Autowired
    private OrderMapper orderMapper;
    
    public Map<String, Object> createPayment(Long orderId) {
        Order order = orderMapper.selectById(orderId);
        if (order == null) {
            throw BusinessException.of(404, "订单不存在");
        }
        
        if (order.getStatus() != 1) {
            throw BusinessException.of(400, "订单状态不允许支付");
        }
        
        Map<String, Object> payment = new HashMap<>();
        payment.put("orderId", orderId);
        payment.put("orderNo", order.getOrderNo());
        payment.put("amount", order.getTotalPrice().add(order.getDeposit()));
        payment.put("payUrl", "/api/payment/simulate/" + orderId);
        
        return payment;
    }
    
    @Transactional
    public Map<String, Object> simulatePayment(Long orderId) {
        Order order = orderMapper.selectById(orderId);
        if (order == null) {
            throw BusinessException.of(404, "订单不存在");
        }
        
        if (order.getStatus() != 1) {
            throw BusinessException.of(400, "订单状态不允许支付");
        }
        
        order.setStatus(2);
        order.setUpdateTime(LocalDateTime.now());
        orderMapper.updateById(order);
        
        Map<String, Object> result = new HashMap<>();
        result.put("success", true);
        result.put("orderNo", order.getOrderNo());
        result.put("message", "支付成功");
        
        return result;
    }
    
    @Transactional
    public Map<String, Object> refund(Long orderId) {
        Order order = orderMapper.selectById(orderId);
        if (order == null) {
            throw BusinessException.of(404, "订单不存在");
        }
        
        if (order.getStatus() != 2 && order.getStatus() != 3) {
            throw BusinessException.of(400, "订单状态不允许退款");
        }
        
        order.setStatus(5);
        order.setUpdateTime(LocalDateTime.now());
        orderMapper.updateById(order);
        
        Map<String, Object> result = new HashMap<>();
        result.put("success", true);
        result.put("orderNo", order.getOrderNo());
        result.put("refundAmount", order.getTotalPrice().add(order.getDeposit()));
        result.put("message", "退款成功");
        
        return result;
    }
}