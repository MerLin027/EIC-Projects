package com.eic.auth_service.security;

import com.eic.auth_service.entity.MyUser;
import com.eic.auth_service.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class UserDetailsServiceImpl implements UserDetailsService
{
    private final UserRepository repository;
    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException
    {
        MyUser user = repository.findByEmail(email).orElseThrow(() ->
                new UsernameNotFoundException("Username not found"));
        return new UserPrincipal(user);
    }
}
