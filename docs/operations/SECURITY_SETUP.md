# Security Implementation Guide

## Phase 2a: JWT Authentication Setup

### 1. Generate JWT Secret Key

```bash
# Generate a secure random key (use in production)
openssl rand -base64 32

# Example output: 
# dGVzdC1zZWNyZXQta2V5LWZvci1qd3QtdG9rZW4tdHJpcGxlLWVuY29kZWQ=
```

### 2. Configure JWT Secret

**In `application-dev.yml`:**
```yaml
app:
  security:
    jwt:
      secret: ${JWT_SECRET:your-dev-secret-key-change-in-production}
      expiration: 900000  # 15 minutes
      refresh-expiration: 604800000  # 7 days
```

**In `application-prod.yml`:**
```yaml
app:
  security:
    jwt:
      secret: ${JWT_SECRET}  # MUST be set via environment variable
      expiration: 900000
      refresh-expiration: 604800000
```

### 3. Create JWT Provider Class

```java
package com.bookstore.security;

import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;

@Component
public class JwtProvider {
    
    @Value("${app.security.jwt.secret}")
    private String jwtSecret;
    
    @Value("${app.security.jwt.expiration}")
    private long jwtExpiration;
    
    public String generateToken(String username, String email) {
        SecretKey key = Keys.hmacShaKeyFor(jwtSecret.getBytes(StandardCharsets.UTF_8));
        
        return Jwts.builder()
                .subject(username)
                .claim("email", email)
                .issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis() + jwtExpiration))
                .signWith(key, SignatureAlgorithm.HS256)
                .compact();
    }
    
    public String getUsernameFromToken(String token) {
        SecretKey key = Keys.hmacShaKeyFor(jwtSecret.getBytes(StandardCharsets.UTF_8));
        return Jwts.parser()
                .verifyWith(key)
                .build()
                .parseSignedClaims(token)
                .getPayload()
                .getSubject();
    }
    
    public boolean validateToken(String token) {
        try {
            SecretKey key = Keys.hmacShaKeyFor(jwtSecret.getBytes(StandardCharsets.UTF_8));
            Jwts.parser()
                    .verifyWith(key)
                    .build()
                    .parseSignedClaims(token);
            return true;
        } catch (JwtException | IllegalArgumentException e) {
            return false;
        }
    }
}
```

### 4. Create JWT Filter

```java
package com.bookstore.security;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {
    
    @Autowired
    private JwtProvider jwtProvider;
    
    @Override
    protected void doFilterInternal(HttpServletRequest request, 
                                  HttpServletResponse response, 
                                  FilterChain filterChain)
            throws ServletException, IOException {
        
        try {
            String jwt = getJwtFromRequest(request);
            
            if (jwt != null && jwtProvider.validateToken(jwt)) {
                String username = jwtProvider.getUsernameFromToken(jwt);
                
                UsernamePasswordAuthenticationToken authentication =
                        new UsernamePasswordAuthenticationToken(username, null, null);
                
                SecurityContextHolder.getContext().setAuthentication(authentication);
            }
        } catch (Exception e) {
            logger.error("Cannot set user authentication: {}", e);
        }
        
        filterChain.doFilter(request, response);
    }
    
    private String getJwtFromRequest(HttpServletRequest request) {
        String bearerToken = request.getHeader("Authorization");
        if (bearerToken != null && bearerToken.startsWith("Bearer ")) {
            return bearerToken.substring(7);
        }
        return null;
    }
}
```

### 5. Create Login Controller

```java
package com.bookstore.controller;

import com.bookstore.security.JwtProvider;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    
    @Autowired
    private JwtProvider jwtProvider;
    
    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest request) {
        // TODO: Validate credentials against database
        // For now, accept any credentials
        
        String token = jwtProvider.generateToken(request.getUsername(), "user@example.com");
        
        return ResponseEntity.ok(new LoginResponse(token));
    }
    
    static class LoginRequest {
        public String username;
        public String password;
    }
    
    static class LoginResponse {
        public String token;
        
        public LoginResponse(String token) {
            this.token = token;
        }
    }
}
```

---

## Phase 2b: Password Hashing with bcrypt

### Configure BCrypt

**In `application-dev.yml`:**
```yaml
app:
  security:
    password:
      strength: 10  # Development
```

**In `application-prod.yml`:**
```yaml
app:
  security:
    password:
      strength: 12  # Production (slower, more secure)
```

### Create Password Encoder

```java
package com.bookstore.security;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class PasswordEncoder {
    
    @Value("${app.security.password.strength:12}")
    private int strength;
    
    public String encode(String rawPassword) {
        return new BCryptPasswordEncoder(strength).encode(rawPassword);
    }
    
    public boolean matches(String rawPassword, String encodedPassword) {
        return new BCryptPasswordEncoder().matches(rawPassword, encodedPassword);
    }
}
```

---

## Phase 2c: API Rate Limiting

### Using Redis for Rate Limiting

**Add to `build.gradle`:**
```gradle
implementation 'org.springframework.boot:spring-boot-starter-data-redis'
implementation 'org.springframework.boot:spring-boot-starter-cache'
implementation 'io.github.resilience4j:resilience4j-ratelimiter:2.1.0'
```

### Create Rate Limit Annotation

```java
package com.bookstore.security;

import java.lang.annotation.*;

@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface RateLimit {
    int requests() default 100;
    int minutes() default 1;
    String key() default ""; // IP address or user ID
}
```

### Create Rate Limiting Interceptor

```java
package com.bookstore.security;

import org.springframework.web.servlet.HandlerInterceptor;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

public class RateLimitingInterceptor implements HandlerInterceptor {
    
    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        // TODO: Implement rate limiting logic
        // Check Redis for request count
        // Increment counter
        // Check if limit exceeded
        // Return 429 if exceeded
        
        return true;
    }
}
```

---

## Phase 2d: CORS Configuration

### Configure CORS in Spring Security

```java
package com.bookstore.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.Arrays;
import java.util.List;

@Configuration
public class CorsConfig {
    
    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();
        
        // Configure allowed origins
        configuration.setAllowedOrigins(List.of(
            "http://localhost:7300",      // Development
            "https://app.bookstore.com"   // Production
        ));
        
        // Configure allowed methods
        configuration.setAllowedMethods(Arrays.asList("GET", "POST", "PUT", "DELETE", "OPTIONS"));
        
        // Configure allowed headers
        configuration.setAllowedHeaders(Arrays.asList("*"));
        
        // Configure exposed headers
        configuration.setExposedHeaders(Arrays.asList("Authorization", "Content-Type"));
        
        // Allow credentials
        configuration.setAllowCredentials(true);
        
        // Cache preflight for 1 hour
        configuration.setMaxAge(3600L);
        
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/api/**", configuration);
        
        return source;
    }
}
```

---

## Phase 2e: Security Headers

### Add Security Headers Filter

```java
package com.bookstore.security;

import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

@Component
public class SecurityHeadersFilter extends OncePerRequestFilter {
    
    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                  HttpServletResponse response,
                                  FilterChain filterChain)
            throws ServletException, IOException {
        
        // HSTS - Force HTTPS
        response.setHeader("Strict-Transport-Security", 
            "max-age=31536000; includeSubDomains; preload");
        
        // Prevent content sniffing
        response.setHeader("X-Content-Type-Options", "nosniff");
        
        // Clickjacking protection
        response.setHeader("X-Frame-Options", "DENY");
        
        // XSS protection
        response.setHeader("X-XSS-Protection", "1; mode=block");
        
        // Content Security Policy
        response.setHeader("Content-Security-Policy",
            "default-src 'self'; " +
            "script-src 'self' 'unsafe-inline'; " +
            "style-src 'self' 'unsafe-inline'; " +
            "img-src 'self' data: https:; " +
            "font-src 'self' data:; " +
            "connect-src 'self'; " +
            "frame-ancestors 'none'");
        
        // Referrer Policy
        response.setHeader("Referrer-Policy", "strict-origin-when-cross-origin");
        
        filterChain.doFilter(request, response);
    }
}
```

---

## Testing Security

### Test JWT Authentication
```bash
# Get token
curl -X POST http://localhost:7100/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"user","password":"pass"}'

# Use token
curl http://localhost:7100/api/books \
  -H "Authorization: Bearer YOUR_TOKEN_HERE"
```

### Test CORS
```bash
curl -X OPTIONS http://localhost:7100/api/books \
  -H "Origin: http://localhost:7300" \
  -H "Access-Control-Request-Method: GET" \
  -v
```

### Test Security Headers
```bash
curl -I http://localhost:7100/api/books | grep -E "Strict-Transport-Security|X-Content-Type-Options|X-Frame-Options"
```

---

## Production Checklist

- [ ] Generate strong JWT secret key (32+ characters)
- [ ] Set JWT_SECRET environment variable
- [ ] Enable HTTPS/TLS
- [ ] Configure CORS for production domains only
- [ ] Implement rate limiting
- [ ] Enable audit logging
- [ ] Set up password hashing with bcrypt
- [ ] Implement MFA (optional but recommended)
- [ ] Configure Web Application Firewall (WAF)
- [ ] Enable DDoS protection
- [ ] Regular security audits
- [ ] Penetration testing

---

## Resources

- Spring Security: https://spring.io/projects/spring-security
- OWASP: https://owasp.org
- JWT: https://jwt.io
- bcrypt: https://bcrypt-generator.com
