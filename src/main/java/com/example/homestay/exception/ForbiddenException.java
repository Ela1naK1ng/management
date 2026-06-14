package com.example.homestay.exception;

public class ForbiddenException extends BusinessException {
    
    public ForbiddenException(String message) {
        super(403, message);
    }
    
    public static ForbiddenException of(String message) {
        return new ForbiddenException(message);
    }
}