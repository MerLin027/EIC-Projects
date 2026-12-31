package com.eic.auth_service.mapper;

import com.eic.auth_service.dto.AuthResponse;
import com.eic.auth_service.dto.LoginRequest;
import com.eic.auth_service.dto.RegisterRequest;
import com.eic.auth_service.entity.MyUser;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

/**
 * Converts between auth DTOs and {@link MyUser}. MapStruct generates the implementation at compile time.
 * <p>
 * The password is not mapped on registration, because {@link com.eic.auth_service.service.AuthService} has to hash it first.
 */
@Mapper(componentModel = "spring")
public interface AuthMapper
{
    // RegisterRequest -> MyUser (used on /auth/register)
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "password", ignore = true) // the service hashes it
    @Mapping(target = "role", ignore = true) // default role - USER
    MyUser toEntity(RegisterRequest request);

    // LoginRequest -> MyUser
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "name", ignore = true) // not in a login request
    @Mapping(target = "role", ignore = true)
    MyUser toEntity(LoginRequest request);

    // MyUser -> AuthResponse (used for the /auth/register reply)
    @Mapping(target = "token", ignore = true)
    @Mapping(target = "tokenType", ignore = true)
    @Mapping(target = "expiresIn", ignore = true)
    AuthResponse toRegisterResponse(MyUser user);
}
