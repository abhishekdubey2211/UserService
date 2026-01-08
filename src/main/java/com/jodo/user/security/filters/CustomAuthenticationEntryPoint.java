package com.jodo.user.security.filters;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.*;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.stereotype.Component;

import java.io.IOException;

@Component
public class CustomAuthenticationEntryPoint implements AuthenticationEntryPoint {

    @Override
    public void commence(
            HttpServletRequest request,
            HttpServletResponse response,
            AuthenticationException exception
    ) throws IOException {

        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");

        String message = resolveErrorMessage(exception);

        response.getWriter().write("""
            {
              "success": false,
              "error": "%s"
            }
        """.formatted(message));
    }

    private String resolveErrorMessage(AuthenticationException ex) {

        // -------- Authentication-related exceptions --------
        if (ex instanceof BadCredentialsException) {
            return ex.getMessage();
        }

        if (ex instanceof UsernameNotFoundException) {
            return ex.getMessage();
        }

        if (ex instanceof DisabledException) {
            return "User account is disabled";
        }

        if (ex instanceof LockedException) {
            return "User account is locked";
        }

        if (ex instanceof CredentialsExpiredException) {
            return "User credentials have expired";
        }

        // -------- JWT-related exceptions (wrapped inside AuthenticationException) --------
        Throwable cause = ex.getCause();

        if (cause instanceof io.jsonwebtoken.ExpiredJwtException) {
            return "JWT token has expired";
        }

        if (cause instanceof io.jsonwebtoken.MalformedJwtException) {
            return "Invalid JWT token";
        }

        if (cause instanceof io.jsonwebtoken.SignatureException) {
            return "Invalid JWT signature";
        }

        // Fallback
        return "Authentication failed";
    }
}
