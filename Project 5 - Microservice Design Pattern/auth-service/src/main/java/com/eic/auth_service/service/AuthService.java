package com.eic.auth_service.service;

import com.eic.auth_service.dto.AuthResponse;
import com.eic.auth_service.dto.LoginRequest;
import com.eic.auth_service.dto.RegisterRequest;
import com.eic.auth_service.entity.MyUser;
import com.eic.auth_service.exception.DuplicateResourceException;
import com.eic.auth_service.mapper.AuthMapper;
import com.eic.auth_service.repository.UserRepository;
import com.eic.auth_service.security.JwtService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import static com.eic.auth_service.constants.AppConstants.ROLE_PREFIX;
import static com.eic.auth_service.constants.AppConstants.TOKEN_TYPE;

/**
 * Business logic for registering users and logging them in.
 */
@Service
public class AuthService
{
    private final UserRepository repository;
    private final AuthMapper mapper;
    private final PasswordEncoder encoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final Long expirationTime;
    //
    public AuthService(UserRepository repository, AuthMapper mapper, PasswordEncoder encoder,
                       AuthenticationManager authenticationManager, JwtService jwtService,
                       @Value("${jwt.expiration-ms}") Long expirationTime)
    {
        this.repository = repository;
        this.mapper = mapper;
        this.encoder = encoder;
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
        this.expirationTime = expirationTime;
    }
    //
    /**
     * Registers a new user with the USER role. The email is trimmed and lowercased, and the password is hashed before saving.
     *
     * @return the new user's id, name and email; no token, the user has to log in for that
     * @throws DuplicateResourceException if the email is already registered
     */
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
    /**
     * Checks the credentials and issues a JWT carrying the user's email and role.
     *
     * @return only the token, its type and its lifetime
     * @throws AuthenticationException if the email or password is wrong
     */
    public AuthResponse verify(LoginRequest request) throws AuthenticationException
    {
        Authentication authentication = authenticationManager
                .authenticate(new UsernamePasswordAuthenticationToken(request.email(),request.password()));
        // If authenticate fails, it throws AuthenticationException
        String role = authentication.getAuthorities()
                .stream()
                .findFirst()
                .map(GrantedAuthority::getAuthority)
                .orElseThrow(() -> new IllegalArgumentException("Authenticated user has no ROLE_CLAIM"))
                .replaceFirst("^" + ROLE_PREFIX, "");
        // 1 - getAuthorities() returns the collection of the user's authorities
        // 2 - .stream().findFirst() takes the first element and returns an optional
        // 3 - .map(GrantedAuthority::getAuthority) turns the authority object into its text eg - "ROLE_ADMIN"
        // 4 - orElseThrow(...) throws an exception if there's no ROLE_CLAIM
        // 5 - .replaceFirst(...) removes "ROLE_" from the start of the string
        String token = jwtService.generateToken(authentication.getName(), role);
        // authentication.getName() returns the logged-in user's identifier (username) -> email
        // Generates JWT using the AUTHENTICATED Email
        return new AuthResponse(
                null,
                null,
                null,
                token,
                TOKEN_TYPE,
                expirationTime);
   }
}