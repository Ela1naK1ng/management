package com.example.homestay.exception;

public class UnauthorizedException extends BusinessException {
    
    public UnauthorizedException(String message) {
        super(401, message);
    }
    
    public static UnauthorizedException of(String message) {
        return new UnauthorizedException(message);
    }
}