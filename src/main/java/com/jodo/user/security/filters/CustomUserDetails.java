package com.jodo.user.security.filters;

import java.util.*;

import com.jodo.user.model.entity.AccessRightSettings;
import com.jodo.user.model.entity.AccessRights;
import com.jodo.user.model.entity.EndUser;
import com.jodo.user.model.entity.Group;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

public class CustomUserDetails implements UserDetails {

    private static final long serialVersionUID = 4607790872766109583L;
    private final String id;
    private final String email;
    private final String password;
    private final String fullName;
    private final EndUser endUser;
//    private final Collection<? extends GrantedAuthority> authorities;

    public CustomUserDetails(EndUser user) {
        this.id = user.getId();
        this.email = user.getEmailId();
        this.password = user.getPassword().getHashedPassword();
        this.fullName = user.getFirstName() + " " + (user.getMiddleName() != null ? user.getMiddleName() + " " : "") +user.getLastName();
        this.endUser = user;
//        this.authorities = getUserAuthorities();
    }

    public Collection<? extends GrantedAuthority> getUserAuthorities() {
        Set<GrantedAuthority> authorities = new HashSet<>();
        if (endUser.getGroups() == null || endUser.getGroups().isEmpty()) {
            return authorities;
        }
        for (Group group : endUser.getGroups()) {
            if (group.getAccessRights() == null || group.getAccessRights().isEmpty()) continue;
            for (AccessRights accessRights : group.getAccessRights()) {
                String roleName = "ROLE_" + accessRights.getName().toUpperCase();
                authorities.add(new SimpleGrantedAuthority(roleName));
                if (accessRights.getAccessRightSettings() == null) continue;
                for (AccessRightSettings settings : accessRights.getAccessRightSettings()) {
                    String module = settings.getModule().getModuleName().toUpperCase();
                    addPermission(authorities, settings.isCanAdd(), module + "_ADD");
                    addPermission(authorities, settings.isCanEdit(), module + "_EDIT");
                    addPermission(authorities, settings.isCanView(), module + "_VIEW");
                    addPermission(authorities, settings.isCanDelete(), module + "_DELETE");
                }
            }
        }
        return authorities;
    }

    private void addPermission(Set<GrantedAuthority> authorities, boolean condition, String permission) {
        if (condition) {
            authorities.add(new SimpleGrantedAuthority(permission));
        }
    }

    public String getUserId() {
        return id;
    }

    public String getFullName() {
        return fullName;
    }

    public EndUser getEndUser() {
        return endUser;
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return  Collections.singletonList(new SimpleGrantedAuthority("ROLE_ADMIN"));
    }

    @Override
    public String getUsername() {
        return email;
    }

    @Override
    public String getPassword() {
        return password;
    }

    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    @Override
    public boolean isAccountNonLocked() {
        return endUser.getIsBlocked() != 1;
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    @Override
    public boolean isEnabled() {
        return endUser.getIsBlocked() != 1;
    }
}