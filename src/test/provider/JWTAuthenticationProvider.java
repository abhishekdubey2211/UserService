package com.jodo.user.security.provider;

import com.jodo.user.security.util.AuthUtil;
import com.jodo.user.security.authtoken.JwtAuthenticationToken;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.InternalAuthenticationServiceException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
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
            throw new BadCredentialsException("Missing JWT token");
        }

//        try {
            // 1. Validate token structure & expiration
            if (!authUtil.isTokenvalid(token)) {
                throw new BadCredentialsException("Invalid or expired JWT token");
            }

            // 2. Extract username
            String username = authUtil.getUsernameFromToken(token);
            if (!StringUtils.hasText(username)) {
                throw new BadCredentialsException("JWT does not contain a valid username");
            }

            // 3. Load user
            UserDetails userDetails = userDetailsService.loadUserByUsername(username);

            // 4. Validate token against user state
            if (!authUtil.isTokenValidForUser(token, userDetails)) {
                throw new BadCredentialsException("JWT does not match authenticated user");
            }

            // 5. Success → authenticated token
            return new JwtAuthenticationToken(
                    userDetails,
                    token,
                    userDetails.getAuthorities()
            );
//        } catch (Exception ex) {
//            throw ex;
//        }
    }

    @Override
    public boolean supports(Class<?> authentication) {
        return JwtAuthenticationToken.class.isAssignableFrom(authentication);
    }
}

