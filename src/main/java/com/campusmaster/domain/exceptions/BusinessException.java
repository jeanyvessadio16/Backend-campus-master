package com.campusmaster.domain.exceptions;

/**
 * Exception levée lors de la violation de règles métier
 */
public class BusinessException extends RuntimeException {
    
    public BusinessException(String message) {
        super(message);
    }
}
