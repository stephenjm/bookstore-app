package com.springboot.starter.config;

import com.springboot.starter.service.UserService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.csrf.CookieCsrfTokenRepository;
import org.springframework.security.web.header.writers.ReferrerPolicyHeaderWriter;

@Configuration
@EnableMethodSecurity
public class SecurityConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        // BCrypt with strength 12 is more secure than PBKDF2 for password hashing
        // BCrypt has better resistance to GPU-based brute force attacks
        return new BCryptPasswordEncoder(12);
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
                // CSRF Protection: Re-enabled with cookie-based token repository
                // For REST API, clients must include CSRF token in request headers
                .csrf(csrf -> csrf
                    .csrfTokenRepository(CookieCsrfTokenRepository.withHttpOnlyFalse())
                    // Disable CSRF for certain endpoints (health checks, metrics)
                    .ignoringRequestMatchers("/actuator/**", "/auth/login", "/auth/register")
                )
                
                // Session Management: STATELESS for REST API
                .sessionManagement(sm -> sm.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                
                // Security Headers
                .headers(headers -> headers
                    // Content Security Policy - Restrict resource loading
                    .contentSecurityPolicy(csp -> csp
                        .policyDirectives("default-src 'self'; script-src 'self'; style-src 'self' 'unsafe-inline'; img-src 'self' data:; font-src 'self'; connect-src 'self'; frame-ancestors 'none'")
                    )
                    // Prevent MIME type sniffing
                    .contentTypeOptions(contentTypeOptions -> {})
                    // XSS Protection header (deprecated but still useful for legacy browsers)
                    .xssProtection(xss -> {})
                    // Prevent clickjacking by blocking iframe embedding
                    .frameOptions(frameOptions -> frameOptions.deny())
                    // Referrer Policy - Control referrer information
                    .referrerPolicy(referrer -> referrer
                        .policy(ReferrerPolicyHeaderWriter.ReferrerPolicy.STRICT_ORIGIN_WHEN_CROSS_ORIGIN)
                    )
                    // HSTS - Force HTTPS (uncomment in production with HTTPS)
                    // .httpStrictTransportSecurity(hsts -> hsts
                    //     .includeSubDomains(true)
                    //     .maxAgeInSeconds(31536000)
                    // )
                )
                
                // Authorization Rules
                .authorizeHttpRequests(auth -> auth
                        // Public endpoints (read-only)
                        .requestMatchers(HttpMethod.GET, "/books", "/books/search").permitAll()
                        // Authentication endpoints
                        .requestMatchers("/auth/**").permitAll()
                        // Actuator endpoints (should be restricted in production)
                        .requestMatchers("/actuator/health", "/actuator/prometheus").permitAll()
                        .requestMatchers("/actuator/**").hasRole("ADMIN")
                        // Admin-only endpoints
                        .requestMatchers(HttpMethod.POST, "/admin/**").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.POST, "/books").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.PUT, "/books/**").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.DELETE, "/books/**").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.POST, "/v2/orders/*/complete").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.POST, "/v2/orders/*/cancel").hasRole("ADMIN")
                        // All other requests require authentication
                        .anyRequest().authenticated()
                )
                
                // HTTP Basic Authentication
                // NOTE: In production, enforce HTTPS by uncommenting the following line:
                // .requiresChannel(channel -> channel.anyRequest().requiresSecure())
                .httpBasic(httpBasic -> { });
                
        return http.build();
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration authenticationConfiguration) throws Exception {
        return authenticationConfiguration.getAuthenticationManager();
    }
}
