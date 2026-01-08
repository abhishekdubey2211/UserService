package com.jodo.user.security;

import com.jodo.user.repository.EndUserRepository;
import com.jodo.user.security.filters.CustomAuthenticationEntryPoint;
import com.jodo.user.security.filters.CustomUserDetailsService;
import com.jodo.user.security.filters.JWTAuthenticationFilter;
import com.jodo.user.security.filters.JWTLoginFilter;
import com.jodo.user.security.provider.JWTAuthenticationProvider;
import com.jodo.user.security.provider.UserPasswordAuthenticationProvider;
import com.jodo.user.security.util.AuthUtil;
import lombok.RequiredArgsConstructor;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.*;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.*;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.argon2.Argon2PasswordEncoder;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.*;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.*;

import java.util.List;
@Configuration
@EnableWebSecurity
@EnableMethodSecurity
@RequiredArgsConstructor
public class SecurityConfiguration {

    private final CustomUserDetailsService userDetailsService;
    private final AuthUtil jwtUtil;
    private final EndUserRepository endUserRepository;

    // ============================
    // Security Filter Chain
    // ============================
    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http,
            AuthenticationManager authenticationManager,
            JWTAuthenticationFilter jwtAuthenticationFilter,
            CustomAuthenticationEntryPoint entryPoint,
            JWTLoginFilter jwtLoginFilter
    ) throws Exception {

        http
                .csrf(csrf -> csrf.disable())
                .cors(cors -> cors.configurationSource(corsConfigurationSource()))
                .sessionManagement(session ->
                        session.sessionCreationPolicy(SessionCreationPolicy.STATELESS)
                )
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(
                                "/api/auth/**",
                                "/swagger-ui/**",
                                "/v3/api-docs/**"
                        ).permitAll()
                        .anyRequest().authenticated()
                )
                .exceptionHandling(ex ->
                        ex.authenticationEntryPoint(entryPoint)
                )

                .authenticationManager(authenticationManager)
                .addFilterBefore(jwtLoginFilter, UsernamePasswordAuthenticationFilter.class)
                .addFilterAfter(jwtAuthenticationFilter, JWTLoginFilter.class);
        return http.build();
    }

    // ============================
    // Authentication Manager
    // ============================
    @Bean
    public AuthenticationManager authenticationManager(
            UserPasswordAuthenticationProvider userPasswordProvider,
            JWTAuthenticationProvider jwtAuthenticationProvider
    ) {
        return new ProviderManager(List.of(
                userPasswordProvider,
                jwtAuthenticationProvider
        ));
    }

    // ============================
    // Authentication Providers
    // ============================
    @Bean
    public UserPasswordAuthenticationProvider userPasswordAuthenticationProvider(
            PasswordEncoder passwordEncoder
    ) {
        return new UserPasswordAuthenticationProvider(userDetailsService, passwordEncoder);
    }

    @Bean
    public JWTAuthenticationProvider jwtAuthenticationProvider() {
        return new JWTAuthenticationProvider(jwtUtil, userDetailsService);
    }

    // ============================
    // Password Encoder
    // ============================
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    // ============================
    // CORS
    // ============================
    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration config = new CorsConfiguration();
        config.setAllowedOrigins(List.of("http://localhost:5173"));
        config.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "OPTIONS"));
        config.setAllowedHeaders(List.of("Authorization", "Content-Type"));
        config.setAllowCredentials(true);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", config);
        return source;
    }

    @Bean
    public PasswordEncoder Argon2PasswordEncoder() {
        int saltLength = 16;
        int hashLength = 32;
        int parallelism = 1;
        int memory = 131072;
        int iterations = 5;
        return new Argon2PasswordEncoder(saltLength, hashLength, parallelism, memory, iterations);
    }
}