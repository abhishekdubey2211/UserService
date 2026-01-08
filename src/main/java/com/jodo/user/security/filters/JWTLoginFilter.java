package com.jodo.user.security.filters;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.jodo.user.exceptions.UsernameNotFoundException;
import com.jodo.user.repository.EndUserRepository;
import com.jodo.user.security.util.AuthUtil;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.web.servlet.HandlerExceptionResolver;

import java.io.IOException;
import java.util.Map;

@Component
public class JWTLoginFilter extends OncePerRequestFilter {

    private static final String LOGIN_URL = "/api/auth/login";

    private final AuthenticationManager authenticationManager;
    private final AuthUtil jwtUtil;
    private final EndUserRepository endUserRepository;
    private final HandlerExceptionResolver exceptionResolver;

    public JWTLoginFilter(
            AuthenticationManager authenticationManager,
            AuthUtil jwtUtil,
            EndUserRepository endUserRepository,
            @Qualifier("handlerExceptionResolver") HandlerExceptionResolver exceptionResolver
    ) {
        this.authenticationManager = authenticationManager;
        this.jwtUtil = jwtUtil;
        this.endUserRepository = endUserRepository;
        this.exceptionResolver = exceptionResolver;
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain
    ) throws IOException, ServletException {

        try {
            if (!LOGIN_URL.equals(request.getServletPath())
                    || !"POST".equalsIgnoreCase(request.getMethod())) {
                filterChain.doFilter(request, response);
                return;
            }

            LoginRequest loginRequest =
                    new ObjectMapper().readValue(request.getInputStream(), LoginRequest.class);

            Authentication authentication =
                    authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(loginRequest.getEmail(),
                                    loginRequest.getPassword() ) );

            String accessToken = jwtUtil.generateToken(
                    Map.of("type", "ACCESS"),
                    authentication.getName(),
                    15 * 60 * 1000
            );

            String refreshToken = jwtUtil.generateToken(
                    Map.of("type", "REFRESH"),
                    authentication.getName(),
                    7 * 24 * 60 * 60 * 1000
            );

            response.setContentType("application/json");
            response.getWriter().write(
                    new ObjectMapper().writeValueAsString(
                            Map.of(
                                    "accessToken", accessToken,
                                    "refreshToken", refreshToken
                            )
                    )
            );

        } catch (Exception ex) {
            // ⭐ Forward to GlobalExceptionHandler
            exceptionResolver.resolveException(request, response, null, ex);
        }
    }
}
