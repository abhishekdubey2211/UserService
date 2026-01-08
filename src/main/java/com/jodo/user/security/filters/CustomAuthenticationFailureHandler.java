package com.jodo.user.security.filters;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.*;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.authentication.AuthenticationFailureHandler;
import org.springframework.stereotype.Component;

import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.MalformedJwtException;
import io.jsonwebtoken.UnsupportedJwtException;
import io.jsonwebtoken.security.SignatureException;

import java.io.IOException;

@Component
public class CustomAuthenticationFailureHandler implements AuthenticationFailureHandler {

    @Override
    public void onAuthenticationFailure(
            HttpServletRequest request,
            HttpServletResponse response,
            AuthenticationException exception
    ) throws IOException, ServletException {

        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");

        int status;
        String message;

        Throwable cause = exception.getCause();

        /* ===============================
           JWT EXCEPTION HANDLING
           =============================== */

        if (exception instanceof InsufficientAuthenticationException
                && cause instanceof ExpiredJwtException) {

            status = HttpServletResponse.SC_UNAUTHORIZED;
            message = "JWT token has expired";

        } else if (cause instanceof MalformedJwtException) {

            status = HttpServletResponse.SC_UNAUTHORIZED;
            message = "Invalid JWT token format";

        } else if (cause instanceof SignatureException) {

            status = HttpServletResponse.SC_UNAUTHORIZED;
            message = "Invalid JWT token signature";

        } else if (cause instanceof UnsupportedJwtException) {

            status = HttpServletResponse.SC_UNAUTHORIZED;
            message = "Unsupported JWT token";

        } else if (exception instanceof InsufficientAuthenticationException) {

            status = HttpServletResponse.SC_UNAUTHORIZED;
            message = "JWT token is missing or invalid";

        }

        /* ===============================
           STANDARD AUTHENTICATION ERRORS
           =============================== */

        else if (exception instanceof LockedException) {

            status = HttpServletResponse.SC_UNAUTHORIZED; // 423
            message = "Account is locked";

        } else if (exception instanceof DisabledException) {

            status = HttpServletResponse.SC_FORBIDDEN; // 403
            message = "Account is disabled";

        } else if (exception instanceof AccountExpiredException) {

            status = HttpServletResponse.SC_FORBIDDEN;
            message = "Account has expired";

        } else if (exception instanceof CredentialsExpiredException) {

            status = HttpServletResponse.SC_FORBIDDEN;
            message = "Credentials have expired";

        } else if (exception instanceof BadCredentialsException) {

            status = HttpServletResponse.SC_UNAUTHORIZED; // 401
            message = "Invalid username or password";

        } else {

            status = HttpServletResponse.SC_UNAUTHORIZED;
            message = "Authentication failed";
        }

        response.setStatus(status);
        response.getWriter().write("""
                {
                  "success": false,
                  "error": "%s"
                }
                """.formatted(message));
    }
}
