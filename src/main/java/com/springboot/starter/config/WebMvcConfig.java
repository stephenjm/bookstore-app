package com.springboot.starter.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Register the DatabaseRoutingInterceptor to enable read/write routing.
 */
@Configuration
public class WebMvcConfig implements WebMvcConfigurer {

    private final DatabaseRoutingInterceptor routingInterceptor;

    public WebMvcConfig(DatabaseRoutingInterceptor routingInterceptor) {
        this.routingInterceptor = routingInterceptor;
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(routingInterceptor).addPathPatterns("/**");
    }
}
