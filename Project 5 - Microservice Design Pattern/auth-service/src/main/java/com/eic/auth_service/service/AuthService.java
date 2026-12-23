package com.eic.auth_service.service;

import com.eic.auth_service.dto.AuthResponse;
import com.eic.auth_service.dto.LoginRequest;
import com.eic.auth_service.dto.RegisterRequest;
import com.eic.auth_service.entity.MyUser;
import com.eic.auth_service.exception.DuplicateResourceException;
import com.eic.auth_service.mapper.AuthMapper;
import com.eic.auth_service.repository.UserRepository;
import com.eic.auth_service.security.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthService
{
    private final UserRepository repository;
    private final AuthMapper mapper;
    private final PasswordEncoder encoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    @Value("${jwt.expiration-ms}")
    private Long expirationTime;

    //
    public AuthResponse create(RegisterRequest request) throws DuplicateResourceException
    {
        MyUser user  = mapper.toEntity(request);
        String email = user.getEmail().trim().toLowerCase();
        if(repository.existsByEmail(email))
            throw new DuplicateResourceException("Email " + email + " already exists");
        user.setEmail(email);
        user.setPassword(encoder.encode(request.password()));
        return mapper.toRegisterResponse(repository.save(user));
    }
    //
    public AuthResponse verify(LoginRequest request) throws AuthenticationException
    {
        Authentication authentication = authenticationManager
                .authenticate(new UsernamePasswordAuthenticationToken(request.email(),request.password()));
        // If authenticate fails, it throws AuthenticationException
        String role = authentication.getAuthorities()
                .stream()
                .findFirst()
                .map(GrantedAuthority::getAuthority)
                .orElseThrow(() -> new IllegalArgumentException("Authenticated user has no role"))
                .replaceFirst("^ROLE_", "");
        // 1 - getAuthorities() returns the collection of the user's authorities
        // 2 - .stream().findFirst() takes the first element and returns an optional
        // 3 - .map(GrantedAuthority::getAuthority) turns the authority object into its text eg - "ROLE_ADMIN"
        // 4 - orElseThrow(...) throws an exception if there's no role
        // 5 - .replaceFirst(...) removes "ROLE_" from the start of the string
        String token = jwtService.generateToken(authentication.getName(), role);
        // authentication.getName() returns the logged-in user's identifier (username) -> email
        // Generates JWT using the AUTHENTICATED Email
        return new AuthResponse(
                null,
                null,
                null,
                token,
                "Bearer",
                expirationTime);
   }
}