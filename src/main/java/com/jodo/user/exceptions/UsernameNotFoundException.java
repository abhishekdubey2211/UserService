package com.jodo.user.exceptions;

import org.springframework.http.HttpStatus;

public class UsernameNotFoundException extends BaseException {
    public UsernameNotFoundException(String resourceName, String fieldName, Object fieldValue) {
        super(HttpStatus.NOT_FOUND,"RESOURCE_NOT_FOUND",String.format("%s not found with %s: '%s'", resourceName, fieldName, fieldValue));
    }
}
