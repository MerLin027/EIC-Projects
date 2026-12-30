package com.eic.auth_service.constants;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class AppConstants
{
    public static final String ROLE_CLAIM = "role";
    public static final String ROLE_PREFIX = "ROLE_";
    public static final String TOKEN_TYPE = "Bearer";
    public static final String AUTH_REQUIRED_MESSAGE = "Authentication required";
    public static final String FORBIDDEN_MESSAGE = "You do not have permission to perform this action";
    public static final String CHAR_ENCODING =  "UTF-8";

    public static final String [] PUBLIC_URLS =
            {
                    "/v3/api-docs/**",
                    "/swagger-ui/**",
                    "/swagger-ui.html",
                    "/error",
                    "/api/*/auth/register",
                    "/api/*/auth/login"
            };
}