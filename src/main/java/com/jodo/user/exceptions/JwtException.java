package com.jodo.user.exceptions;

import org.springframework.http.HttpStatus;

public class JwtException extends BaseException {

    public JwtException(String message) {
        super(
            HttpStatus.UNAUTHORIZED,
            "JWT_AUTHENTICATION_FAILED",
            message
        );
    }

    public JwtException(String message, Throwable cause) {
        super(
            HttpStatus.UNAUTHORIZED,
            "JWT_AUTHENTICATION_FAILED",
            message,
            cause
        );
    }
}
