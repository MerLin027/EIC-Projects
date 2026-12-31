package com.eic.auth_service.security;

import com.eic.auth_service.entity.MyUser;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.List;

import static com.eic.auth_service.constants.AppConstants.ROLE_PREFIX;

/**
 * Wraps a {@link MyUser} in the form Spring Security understands.
 * Account expiry, locking and disabling are not used, so those checks always return true.
 */
@RequiredArgsConstructor
public class UserPrincipal implements UserDetails
{
    private final MyUser user;

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of(new SimpleGrantedAuthority(ROLE_PREFIX + user.getRole().name()));
    }

    // Return type is Collection as a user can have multiple roles/permissions/authorities.


    @Override
    public String getPassword() {
        return user.getPassword();
    }

    @Override
    public String getUsername() {
        return user.getEmail();
    }

    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    @Override
    public boolean isAccountNonLocked() {
        return true;
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    @Override
    public boolean isEnabled() {
        return true;
    }
}
