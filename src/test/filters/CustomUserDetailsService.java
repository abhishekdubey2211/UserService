package com.jodo.user.security.filters;

import com.jodo.user.model.entity.EndUser;
import com.jodo.user.repository.EndUserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Service
public class CustomUserDetailsService implements UserDetailsService {
    @Autowired
    private EndUserRepository endUserRepository;

    @Override
    @Transactional(readOnly = true)
    public UserDetails loadUserByUsername(String usernameOrEmail) throws UsernameNotFoundException {

        if (!StringUtils.hasText(usernameOrEmail)) {
            throw new UsernameNotFoundException("Username or email must not be empty");
        }
        EndUser user = endUserRepository.findByEmailIdOrUserName(usernameOrEmail, usernameOrEmail)
                .orElseThrow(() -> new UsernameNotFoundException("User not found with email or username: " + usernameOrEmail));
        return new CustomUserDetails(user);
    }
}