package com.eic.auth_service.security;

import com.eic.auth_service.dto.ErrorResponse;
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

import static com.eic.auth_service.constants.AppConstants.AUTH_REQUIRED_MESSAGE;
import static com.eic.auth_service.constants.AppConstants.CHAR_ENCODING;

/**
 * Writes the 401 JSON response when a request without valid authentication hits a protected URL.
 * Needed because security errors happen before the controllers, where the global exception handler can't catch them.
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
        // Reached when a request without a login hits a protected URL
        ErrorResponse body = new ErrorResponse(LocalDateTime.now(),
                HttpStatus.UNAUTHORIZED.value(),
                HttpStatus.UNAUTHORIZED.getReasonPhrase(),
                AUTH_REQUIRED_MESSAGE,
                request.getRequestURI(),
                null);
        //
        response.setStatus(HttpStatus.UNAUTHORIZED.value());
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setCharacterEncoding(CHAR_ENCODING);
        jsonMapper.writeValue(response.getOutputStream(), body);
    }
}