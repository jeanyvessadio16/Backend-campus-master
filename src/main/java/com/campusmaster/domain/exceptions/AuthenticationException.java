package com.campusmaster.domain.exceptions;

/**
 * Exception levée lors d'erreurs d'authentification
 */
public class AuthenticationException extends RuntimeException {
    
    public AuthenticationException(String message) {
        super(message);
    }
}
