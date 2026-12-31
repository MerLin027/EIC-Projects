package com.eic.catalogue_service.config;

import com.eic.catalogue_service.security.JwtAuthFilter;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.access.hierarchicalroles.RoleHierarchy;
import org.springframework.security.access.hierarchicalroles.RoleHierarchyImpl;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import static com.eic.catalogue_service.constants.AppConstants.*;

/**
 * Security rules for the catalogue: reading products and categories needs the USER role, changing them needs ADMIN.
 * Requests are stateless and identified by {@link JwtAuthFilter}.
 */
@Configuration
@EnableWebSecurity // turns on Spring Security's web support and lets us configure it
@RequiredArgsConstructor
public class SecurityConfig
{
    private final AuthenticationEntryPoint authenticationEntryPoint;
    private final AccessDeniedHandler accessDeniedHandler;
    //
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http, JwtAuthFilter jwtAuthFilter) throws Exception
    {
        return http
                .csrf(csrf -> csrf.disable())
                .sessionManagement(session ->
                        session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(PUBLIC_URLS).permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/*/products/**", "/api/*/categories/**").hasRole(USER)
                        .requestMatchers("/api/*/products/**", "/api/*/categories/**").hasRole(ADMIN)
                        .anyRequest().authenticated())
                .exceptionHandling(e -> e
                                .authenticationEntryPoint(authenticationEntryPoint) // 401 - Unauthenticated
                                .accessDeniedHandler(accessDeniedHandler)) // 403 - Unauthorized
                .addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class)
                .build();
    }
    //
    /**
     * Makes ADMIN include everything USER can do, so admins pass the USER checks too.
     */
    @Bean
    public RoleHierarchy roleHierarchy() // Spring finds this bean when checking hasRole(...)
    {
        return RoleHierarchyImpl.withDefaultRolePrefix() // withDefaultRolePrefix() adds "ROLE_"
                 .role("ADMIN").implies("USER")
                .build();
    }
}

/*
 NOTE:-
 1 - ** means this path and anything under it
 2 - hasRole(...) checks for the authority list through the authenticated object stored in SecurityContext
 3 - addFilterBefore(...) places our custom filter in the chain so the user is identified before the access rules are
     checked. UsernamePasswordAuthenticationFilter is only used as a position marker since we have no form login.
 */

