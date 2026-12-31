package com.eic.auth_service.dto;

import com.fasterxml.jackson.annotation.JsonInclude;

/**
 * Reply for both auth endpoints. Null fields are left out of the JSON, so registering returns only
 * {@code id}, {@code name} and {@code email}, while logging in returns only the token fields.
 *
 * @param tokenType always "Bearer"
 * @param expiresIn token lifetime in milliseconds
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record AuthResponse(Long id,
                           String name,
                           String email,
                           String token,
                           String tokenType,
                           Long expiresIn)
{
}
