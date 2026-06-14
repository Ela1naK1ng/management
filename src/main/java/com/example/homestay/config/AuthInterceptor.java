package com.example.homestay.config;

import com.example.homestay.exception.ForbiddenException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

@Component
public class AuthInterceptor implements HandlerInterceptor {
    
    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        // 允许OPTIONS预检请求通过
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            return true;
        }
        
        Integer roleId = (Integer) request.getAttribute("roleId");
        Long userId = (Long) request.getAttribute("userId");
        
        System.out.println("=== AuthInterceptor ===");
        System.out.println("uri: " + request.getRequestURI());
        System.out.println("method: " + request.getMethod());
        System.out.println("userId: " + userId);
        System.out.println("roleId: " + roleId);
        
        if (roleId == null) {
            throw new ForbiddenException("权限不足");
        }
        
        String requestUri = request.getRequestURI();
        
        if (requestUri.startsWith("/api/admin/")) {
            if (!roleId.equals(1)) {
                throw new ForbiddenException("管理员权限不足");
            }
        } else if (requestUri.startsWith("/api/owner/")) {
            if (!roleId.equals(3)) {
                throw new ForbiddenException("房东权限不足");
            }
        }
        
        return true;
    }
}