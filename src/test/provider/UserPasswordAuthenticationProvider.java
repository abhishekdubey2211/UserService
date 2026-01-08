package com.jodo.user.security.provider;

import org.springframework.security.authentication.*;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

@Component
public class UserPasswordAuthenticationProvider implements AuthenticationProvider {

    private final UserDetailsService userDetailsService;
    private final PasswordEncoder passwordEncoder;

    public UserPasswordAuthenticationProvider(
            UserDetailsService userDetailsService,
            PasswordEncoder passwordEncoder
    ) {
        this.userDetailsService = userDetailsService;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public Authentication authenticate(Authentication authentication)
            throws AuthenticationException {

        if (!(authentication instanceof UsernamePasswordAuthenticationToken)) {
            return null;
        }

        String username = authentication.getName();
        Object credentials = authentication.getCredentials();

        if (!StringUtils.hasText(username) || credentials == null) {
            throw new BadCredentialsException("Invalid username or password");
        }

        String rawPassword = credentials.toString();

        UserDetails userDetails;
        try {
            userDetails = userDetailsService.loadUserByUsername(username);
        } catch (Exception ex) {
            throw new BadCredentialsException("Invalid username or password", ex);
        }

        // Account state checks FIRST (Spring standard)
        if (!userDetails.isAccountNonLocked()) {
            throw new LockedException("User account is locked");
        }

        if (!userDetails.isEnabled()) {
            throw new DisabledException("User account is disabled");
        }

        if (!userDetails.isAccountNonExpired()) {
            throw new AccountExpiredException("User account has expired");
        }

        if (!userDetails.isCredentialsNonExpired()) {
            throw new CredentialsExpiredException("User credentials have expired");
        }

        // Password validation LAST
        if (!passwordEncoder.matches(rawPassword, userDetails.getPassword())) {
            throw new BadCredentialsException("Invalid username or password");
        }

        UsernamePasswordAuthenticationToken result =
                new UsernamePasswordAuthenticationToken(
                        userDetails,
                        null, // credentials are never exposed
                        userDetails.getAuthorities()
                );

        result.setDetails(authentication.getDetails());
        return result;
    }

    @Override
    public boolean supports(Class<?> authentication) {
        return UsernamePasswordAuthenticationToken.class.isAssignableFrom(authentication);
    }
}
