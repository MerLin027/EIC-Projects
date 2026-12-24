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
                        .requestMatchers("/v3/api-docs/**", "/swagger-ui/**", "/swagger-ui.html").permitAll()
                        .requestMatchers("/error").permitAll()
                        .requestMatchers(HttpMethod.GET, "/products/**", "/categories/**").hasRole("USER")
                        .requestMatchers("/products/**", "/categories/**").hasRole("ADMIN")
                        .anyRequest().authenticated())
                .exceptionHandling(e -> e
                                .authenticationEntryPoint(authenticationEntryPoint) // 401 - Unauthenticated
                                .accessDeniedHandler(accessDeniedHandler)) // 403 - Unauthorized
                .addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class)
                .build();
    }
    //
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

