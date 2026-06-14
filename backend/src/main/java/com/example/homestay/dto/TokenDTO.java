package com.example.homestay.dto;

import lombok.Data;

@Data
public class TokenDTO {
    
    private String accessToken;
    
    private String refreshToken;
    
    private Long expiresIn;
    
    private Integer roleId;
    
    private String roleName;
    
    private Long userId;
    
    private String username;
}