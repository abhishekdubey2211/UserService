package com.jodo.user.security.filters;

import com.jodo.user.security.authtoken.JwtAuthenticationToken;
import com.jodo.user.security.util.AuthUtil;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.HttpHeaders;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.web.servlet.HandlerExceptionResolver;

import java.io.IOException;
@Component
public class JWTAuthenticationFilter extends OncePerRequestFilter {

    private static final Logger logger = LoggerFactory.getLogger(JWTAuthenticationFilter.class);
    private static final String LOGIN_URL = "/api/auth/login";

    private final AuthUtil authUtil;
    private final AuthenticationManager authenticationManager;
    private final HandlerExceptionResolver exceptionResolver;

    public JWTAuthenticationFilter(
            AuthUtil authUtil,
            AuthenticationManager authenticationManager,
            @Qualifier("handlerExceptionResolver") HandlerExceptionResolver exceptionResolver) {
        this.authUtil = authUtil;
        this.authenticationManager = authenticationManager;
        this.exceptionResolver = exceptionResolver;
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain
    ) throws ServletException, IOException {

        try {
            String path = request.getServletPath();

            // Skip login endpoint
            if (LOGIN_URL.equals(path)) {
                filterChain.doFilter(request, response);
                return;
            }

            String authHeader = request.getHeader(HttpHeaders.AUTHORIZATION);

            if (authHeader == null || !authHeader.startsWith("Bearer ")) {
                filterChain.doFilter(request, response);
                return;
            }

            String token = authUtil.extractTokenFromHeader(authHeader);

            Authentication authentication =
                    authenticationManager.authenticate(new JwtAuthenticationToken(token));

            SecurityContextHolder.getContext().setAuthentication(authentication);

            filterChain.doFilter(request, response);

        } catch (Exception ex) {
            logger.error("JWT authentication failure", ex);
//            exceptionResolver.resolveException(request, response, null, ex);
        }
    }
}
