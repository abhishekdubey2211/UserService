package com.jodo.user.security.provider;
import com.jodo.user.model.entity.Password;
import com.jodo.user.security.util.AuthUtil;
import com.jodo.user.security.filters.JwtAuthenticationToken;
import org.springframework.security.authentication.*;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

@Component
public class JWTAuthenticationProvider implements AuthenticationProvider {

    private final AuthUtil authUtil;
    private final UserDetailsService userDetailsService;

    public JWTAuthenticationProvider(AuthUtil authUtil,
                                     UserDetailsService userDetailsService) {
        this.authUtil = authUtil;
        this.userDetailsService = userDetailsService;
    }

    @Override
    public Authentication authenticate(Authentication authentication)
            throws AuthenticationException {

        if (!(authentication instanceof JwtAuthenticationToken jwtAuth)) {
            return null;
        }

        String token = jwtAuth.getToken();
        if (!StringUtils.hasText(token)) {
            throw new BadCredentialsException("Invalid JWT token");
        }

        // 1. Validate structure + signature + expiration
        if (!authUtil.isTokenvalid(token)) {
            throw new BadCredentialsException("Invalid JWT token");
        }

        // 2. Extract subject
        String username = authUtil.getUsernameFromToken(token);
        if (!StringUtils.hasText(username)) {
            throw new BadCredentialsException("Invalid JWT token");
        }

        // 3. Load user safely
        UserDetails userDetails;
        try {
            userDetails = userDetailsService.loadUserByUsername(username);
        } catch (UsernameNotFoundException ex) {
            throw new BadCredentialsException("Invalid JWT token");
        }

        // 4. Enforce account state
        if (!userDetails.isEnabled()) {
            throw new DisabledException("User account is disabled");
        }
        if (!userDetails.isAccountNonLocked()) {
            throw new LockedException("User account is locked");
        }
        if (!userDetails.isAccountNonExpired()) {
            throw new AccountExpiredException("User account has expired");
        }

        // 5. Bind token to user state (VERY IMPORTANT)
//        if (!authUtil.isTokenValidForUser(token, userDetails)) {
//            throw new BadCredentialsException("Invalid JWT token");
//        }

        // 6. Success
        return new JwtAuthenticationToken(
                userDetails,
                token,
                userDetails.getAuthorities()
        );
    }

    @Override
    public boolean supports(Class<?> authentication) {
        return JwtAuthenticationToken.class.isAssignableFrom(authentication);
    }
}
