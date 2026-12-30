package com.eic.catalogue_service.constants;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class AppConstants
{
    public static final String ROLE_CLAIM = "role";
    public static final String ROLE_PREFIX = "ROLE_";
    public static final String AUTH_REQUIRED_MESSAGE = "Authentication required";
    public static final String FORBIDDEN_MESSAGE = "You do not have permission to perform this action";
    public static final String CHAR_ENCODING =  "UTF-8";
    //
    public static final String BEARER_PREFIX = "Bearer ";
    public static final String JWT_ERROR_ATTRIBUTE = "jwt.error";
    public static final String TOKEN_MISSING_MESSAGE  = "Token is missing";
    public static final String TOKEN_EXPIRED_MESSAGE = "Token is expired";
    public static final String TOKEN_INVALID_MESSAGE = "Token is invalid";
    //
    public static final String ADMIN = "ADMIN";
    public static final String USER = "USER";
    //
    public static final String [] PUBLIC_URLS =
            {
                    "/v3/api-docs/**",
                    "/swagger-ui/**",
                    "/swagger-ui.html",
                    "/error",
            };
}