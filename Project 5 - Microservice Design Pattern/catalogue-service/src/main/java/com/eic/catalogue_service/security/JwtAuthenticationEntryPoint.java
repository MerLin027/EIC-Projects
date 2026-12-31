package com.eic.catalogue_service.security;

import com.eic.catalogue_service.dto.ErrorResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.stereotype.Component;
import tools.jackson.databind.json.JsonMapper;

import java.io.IOException;
import java.time.LocalDateTime;

import static com.eic.catalogue_service.constants.AppConstants.*;

/**
 * Writes the 401 JSON response when a request without valid authentication hits a protected URL.
 * The message says whether the token was missing, expired or invalid, based on what {@link JwtAuthFilter} recorded.
 */
@Component
@RequiredArgsConstructor
public class JwtAuthenticationEntryPoint implements AuthenticationEntryPoint
{
    private final JsonMapper jsonMapper;
    //
    @Override
    public void commence(HttpServletRequest request,
                         HttpServletResponse response,
                         AuthenticationException authException) throws IOException
    {
        // The reason stored by JwtAuthFilter (expired / invalid / ...).
        // Absent when no token was sent at all.
        String message = (String) request.getAttribute(JWT_ERROR_ATTRIBUTE);
        if(message == null)
            message = AUTH_REQUIRED_MESSAGE;
        //
        ErrorResponse body = new ErrorResponse(LocalDateTime.now(),
                HttpStatus.UNAUTHORIZED.value(),
                HttpStatus.UNAUTHORIZED.getReasonPhrase(),
                message,
                request.getRequestURI(),
                null);
        //
        response.setStatus(HttpStatus.UNAUTHORIZED.value());
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setCharacterEncoding(CHAR_ENCODING);
        jsonMapper.writeValue(response.getOutputStream(), body);
    }
}
