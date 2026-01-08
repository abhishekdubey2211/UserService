package com.jodo.user.security.filters;

import lombok.Data;
import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;

@Data
public class JwtAuthenticationToken extends AbstractAuthenticationToken {

    private final UserDetails principal;
    private final String token;

    // BEFORE authentication
    public JwtAuthenticationToken(String token) {
        super(null);
        this.token = token;
        this.principal = null;
        super.setAuthenticated(false);
    }

    // AFTER authentication
    public JwtAuthenticationToken(
            UserDetails principal,
            String token,
            Collection<? extends GrantedAuthority> authorities
    ) {
        super(authorities);
        this.principal = principal;
        this.token = token;
        super.setAuthenticated(true);
    }

    @Override
    public Object getCredentials() {
        return token;
    }

    @Override
    public UserDetails getPrincipal() {
        return principal;
    }

    /**
     * Prevents misuse of setAuthenticated(true)
     */
    @Override
    public void setAuthenticated(boolean isAuthenticated) {
        if (isAuthenticated) {
            throw new IllegalArgumentException(
                    "Cannot set this token to trusted - use authenticated constructor"
            );
        }
        super.setAuthenticated(false);
    }

    /**
     * Optional: remove JWT from memory after authentication
     */
    @Override
    public void eraseCredentials() {
        super.eraseCredentials();
        // token remains final, but reference can be nulled if not final
    }
}
