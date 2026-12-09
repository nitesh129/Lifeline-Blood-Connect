package com.lifeline.bloodconnect.security;

import com.lifeline.bloodconnect.entity.User;
import com.lifeline.bloodconnect.entity.enums.Role;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.List;

public class UserDetailsImpl implements UserDetails {

    private final Long id;
    private final String phone;
    private final String passwordHash;
    private final Role role;
    private final boolean enabled;
    private final boolean phoneVerified;

    public UserDetailsImpl(User user) {
        this.id = user.getId();
        this.phone = user.getPhone();
        this.passwordHash = user.getPasswordHash();
        this.role = user.getRole();
        this.enabled = user.isActive();
        this.phoneVerified = user.isPhoneVerified();
    }

    public Long getId() { return id; }
    public Role getRole() { return role; }
    public boolean isPhoneVerified() { return phoneVerified; }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        // "ROLE_" prefix is what makes hasRole('DONOR') work
        return List.of(new SimpleGrantedAuthority("ROLE_" + role.name()));
    }

    @Override public String getPassword() { return passwordHash; }
    @Override public String getUsername() { return phone; }
    @Override public boolean isEnabled() { return enabled; }
    // isAccountNonExpired / isAccountNonLocked / isCredentialsNonExpired default to true
}