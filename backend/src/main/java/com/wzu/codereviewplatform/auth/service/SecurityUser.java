package com.wzu.codereviewplatform.auth.service;

import com.wzu.codereviewplatform.auth.entity.UserEntity;
import lombok.Getter;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.List;

@Getter
public class SecurityUser implements UserDetails {

    private final Long id;
    private final String username;
    private final String password;
    private final String displayName;
    private final String role;

    public SecurityUser(UserEntity entity) {
        this.id = entity.getId();
        this.username = entity.getUsername();
        this.password = entity.getPasswordHash();
        this.displayName = entity.getDisplayName();
        this.role = entity.getRole();
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of(new SimpleGrantedAuthority("ROLE_" + role));
    }

    @Override
    public String getPassword() {
        return password;
    }

    @Override
    public String getUsername() {
        return username;
    }
}
