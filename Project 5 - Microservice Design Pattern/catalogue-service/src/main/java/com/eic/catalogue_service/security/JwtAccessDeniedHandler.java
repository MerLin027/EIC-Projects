package com.eic.catalogue_service.security;

import com.eic.catalogue_service.dto.ErrorResponse;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.stereotype.Component;
import tools.jackson.databind.json.JsonMapper;

import java.io.IOException;
import java.time.LocalDateTime;

import static com.eic.catalogue_service.constants.AppConstants.CHAR_ENCODING;
import static com.eic.catalogue_service.constants.AppConstants.FORBIDDEN_MESSAGE;

/**
 * Writes the 403 JSON response when a logged-in user lacks the role an endpoint requires.
 * Needed because security errors happen before the controllers, where the global exception handler can't catch them.
 */
@Component
@RequiredArgsConstructor
public class JwtAccessDeniedHandler implements AccessDeniedHandler
{
    private final JsonMapper jsonMapper;
    //
    @Override
    public void handle(HttpServletRequest request, HttpServletResponse response, AccessDeniedException accessDeniedException)
            throws IOException, ServletException
    {
        // Called when the user IS authenticated (valid token) but lacks the required role
        ErrorResponse body = new ErrorResponse(LocalDateTime.now(),
                HttpStatus.FORBIDDEN.value(), // status - 403
                HttpStatus.FORBIDDEN.getReasonPhrase(), // error - "Forbidden"
                FORBIDDEN_MESSAGE, // message
                request.getRequestURI(),
                null); // no field details
        response.setStatus(HttpStatus.FORBIDDEN.value());
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setCharacterEncoding(CHAR_ENCODING);
        jsonMapper.writeValue(response.getOutputStream(), body);
        // No ResponseEntity, hence we need to manually configure the response
    }
}
