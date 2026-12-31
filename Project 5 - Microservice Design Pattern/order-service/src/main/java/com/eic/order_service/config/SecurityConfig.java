package com.eic.order_service.config;

import com.eic.order_service.security.JwtAuthFilter;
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

import static com.eic.order_service.constants.AppConstants.*;

/**
 * Security rules for orders: changing an order's status needs the ADMIN role, every other order endpoint needs USER.
 * Requests are stateless and identified by {@link JwtAuthFilter}.
 * <p>
 * Whether a user may see a particular order is checked in {@link com.eic.order_service.service.OrderService}, not here.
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
                        .requestMatchers(HttpMethod.PATCH, "/api/*/orders/*/status").hasRole(ADMIN)
                        .requestMatchers("/api/*/orders/**").hasRole(USER)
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
                 .role(ADMIN).implies(USER)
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

