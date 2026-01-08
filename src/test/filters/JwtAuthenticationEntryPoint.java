package com.jodo.user.security.filters;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import lombok.extern.slf4j.XSlf4j;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.stereotype.Component;
import java.io.IOException;

@Component
@Slf4j
public class JwtAuthenticationEntryPoint implements AuthenticationEntryPoint {

    @Override
    public void commence(
            HttpServletRequest request,
            HttpServletResponse response,
            AuthenticationException authException
    ) throws IOException {
        Throwable root = authException;
        while (root.getCause() != null) {
            root = root.getCause();
        }
    log.info("occured error "+root.getClass().getSimpleName());
        String message = switch (root.getClass().getSimpleName()) {
            case "MalformedJwtException" -> "Malformed JWT token";
            case "ExpiredJwtException" -> "JWT token expired";
            case "UnsupportedJwtException" -> "Unsupported JWT token";
            case "SignatureException" -> "Invalid JWT signature";
            default -> "Authentication failed";
        };

        response.reset(); // 🔥 IMPORTANT
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        response.setContentType("application/json");

        response.getWriter().write("""
            {
              "status": 401,
              "error": "UNAUTHORIZED",
              "message": "%s"
            }
        """.formatted(message));

        response.getWriter().flush(); // 🔥 stop further writing
    }

}
