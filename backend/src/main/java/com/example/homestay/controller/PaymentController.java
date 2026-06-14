package com.example.homestay.controller;

import com.example.homestay.dto.ApiResponse;
import com.example.homestay.service.PaymentService;
import javax.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/payment")
public class PaymentController {
    
    @Autowired
    private PaymentService paymentService;
    
    @PostMapping("/create/{orderId}")
    public ApiResponse<Map<String, Object>> createPayment(@PathVariable Long orderId) {
        Map<String, Object> payment = paymentService.createPayment(orderId);
        return ApiResponse.success(payment);
    }
    
    @PostMapping("/simulate/{orderId}")
    public ApiResponse<Map<String, Object>> simulatePayment(@PathVariable Long orderId) {
        Map<String, Object> result = paymentService.simulatePayment(orderId);
        return ApiResponse.success(result);
    }
    
    @PostMapping("/refund/{orderId}")
    public ApiResponse<Map<String, Object>> refund(@PathVariable Long orderId) {
        Map<String, Object> result = paymentService.refund(orderId);
        return ApiResponse.success(result);
    }
    
    @PostMapping("/callback/alipay")
    public String alipayCallback(@RequestBody Map<String, String> params) {
        return "success";
    }
    
    @PostMapping("/callback/wechat")
    public String wechatCallback(@RequestBody Map<String, String> params) {
        return "<xml><return_code><![CDATA[SUCCESS]]></return_code><return_msg><![CDATA[OK]]></return_msg></xml>";
    }
}