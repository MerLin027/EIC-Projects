package com.eic.catalogue_service.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;

import static com.eic.catalogue_service.constants.AppConstants.*;

/**
 * Reads the JWT from the {@code Authorization: Bearer} header and, if it is valid, marks the user as logged in.
 * <p>
 * A bad token doesn't stop the request here. The reason is stored as a request attribute and the request moves on,
 * so public URLs keep working and {@link JwtAuthenticationEntryPoint} can explain the 401 on protected ones.
 */
@Component
@RequiredArgsConstructor
public class JwtAuthFilter extends OncePerRequestFilter
{
    private final JwtService jwtService;
    //
    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException
    {
        String authHeader = request.getHeader("Authorization");
        //
        if(authHeader == null || !authHeader.startsWith(BEARER_PREFIX))
        {
            filterChain.doFilter(request, response);
            // Pass to the next filter in the SecurityFilterChain
            return;
        }
        //
        String token = authHeader.substring(7).trim();
        //
        if(token.isEmpty())
        {
            request.setAttribute(JWT_ERROR_ATTRIBUTE, TOKEN_MISSING_MESSAGE);
            filterChain.doFilter(request, response);
            return;
        }
        //
        try
        {
            Claims claims = jwtService.extractAllClaims(token);// Validates the JWT and extracts the payload (claims)
            String username = claims.getSubject(); // Extracts subject (username)
            String role = claims.get(ROLE_CLAIM, String.class);// Second argument tells JJWT what type to convert to
            //
            if(username == null || role == null || role.isBlank())
            {
                request.setAttribute(JWT_ERROR_ATTRIBUTE, TOKEN_INVALID_MESSAGE);
            }
            else if(SecurityContextHolder.getContext().getAuthentication() == null)
            {
                List<SimpleGrantedAuthority> authorities = List.of(new SimpleGrantedAuthority(ROLE_PREFIX + role));
                // "ADMIN" in the token -> "ROLE_ADMIN", which is what hasRole("ADMIN") looks for

                UsernamePasswordAuthenticationToken authToken =
                        new UsernamePasswordAuthenticationToken(username, null, authorities);

                authToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                // This attaches incoming HTTP request metadata to the authToken such as IP address, it's optional to do
                SecurityContextHolder.getContext().setAuthentication(authToken);
                // SecurityContext - Holds the current authentication information - Spring's record of who is making the current request
                // SecurityContextHolder - Provides access to the current security context
                // Authentication - Represents the authenticated user and their authorities
                // This marks the current user as logged in/authenticated
            }
        }
        catch(ExpiredJwtException e)
        {
            request.setAttribute(JWT_ERROR_ATTRIBUTE, TOKEN_EXPIRED_MESSAGE);
        }
        catch(JwtException | IllegalArgumentException e)
        {
            request.setAttribute(JWT_ERROR_ATTRIBUTE, TOKEN_INVALID_MESSAGE);
        }
        filterChain.doFilter(request, response); // Pass to the next filter in the SecurityFilterChain
    }
}
