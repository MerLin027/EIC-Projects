package com.eic.catalogue_service.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.method.HandlerTypePredicate;
import org.springframework.web.servlet.config.annotation.ApiVersionConfigurer;
import org.springframework.web.servlet.config.annotation.PathMatchConfigurer;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebConfig implements WebMvcConfigurer
{
    public void configureApiVersioning(ApiVersionConfigurer configurer) // Method 1 - How to read the version?
    {
        configurer.usePathSegment(1, path -> path.value().startsWith("/api/"));
    }
    //
    public void configurePathMatch(PathMatchConfigurer configurer) // Method 2 - How to change the URLs?
    {
        configurer.addPathPrefix("/api/{version}",
                HandlerTypePredicate.forBasePackage("com.eic.catalogue_service"));
    }
}

/*
    NOTES:-
    1 - WebMvcConfigurer interface has many optional methods for adjusting how Spring handles web requests
    2 - configurer is a settings object that Spring hands you
    3 - usePathSegment(...) says the version is in the URL, at position 1
    4 - path -> path.value().startsWith("/api/") is a lambda that answers yes or no: "given this URL, should I look for a version?"
    5 - addPathPrefix(...) adds "/api/{version}" placed in front of your controller's path and controls which controllers get it - here,
        specifically, only those in your controllers package
 */
