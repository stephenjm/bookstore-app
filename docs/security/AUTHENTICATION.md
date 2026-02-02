# Authentication & Authorization Guide

## Overview
This document outlines the authentication and authorization strategy for the Bookstore application.

## Authentication Strategy

### Current State
- No authentication implemented (public API)

### Implementation Plan

#### Phase 2a: JWT Authentication
1. User credentials → Generate JWT token
2. JWT token stored on client
3. JWT token sent with each request
4. Server validates token signature

#### Phase 2b: Refresh Token Strategy
1. Access token: Short-lived (15 minutes)
2. Refresh token: Long-lived (7 days)
3. Client refreshes before expiry

### JWT Token Structure
```
Header: {
  "alg": "HS256",
  "typ": "JWT"
}

Payload: {
  "sub": "user-123",
  "email": "user@example.com",
  "roles": ["USER"],
  "iat": 1234567890,
  "exp": 1234568890
}

Signature: HMAC-SHA256(header.payload, secret)
```

## Authorization Strategy

### Role-Based Access Control (RBAC)

**Roles:**
- `ROLE_ADMIN` - Full access, user management
- `ROLE_MANAGER` - Dashboard, reporting
- `ROLE_USER` - Buy books, view profile
- `ROLE_GUEST` - Browse books only

### Endpoint Authorization

```
GET /api/books                    → GUEST (public)
POST /api/books                   → ADMIN only
GET /api/orders                   → USER, ADMIN
POST /api/orders                  → USER, ADMIN
DELETE /api/orders/{id}           → ADMIN only
GET /api/admin/reports            → ADMIN, MANAGER
```

## Password Security

### Password Requirements
- Minimum length: 12 characters
- Must contain: uppercase, lowercase, number, special character
- No dictionary words
- No previous 5 passwords

### Password Hashing
- Algorithm: bcrypt
- Strength: 12 rounds
- Salted automatically

### Password Storage
```java
BCryptPasswordEncoder encoder = new BCryptPasswordEncoder(12);
String hashedPassword = encoder.encode(rawPassword);
```

## Multi-Factor Authentication (Future)

### Implementation
- TOTP (Time-based One-Time Password)
- SMS-based OTP
- Hardware security keys

### Flow
1. User enters username/password
2. System sends OTP to registered phone
3. User enters OTP
4. JWT token issued

## API Security Headers

### CORS Configuration
```
Access-Control-Allow-Origin: https://app.bookstore.com
Access-Control-Allow-Methods: GET, POST, PUT, DELETE
Access-Control-Allow-Headers: Content-Type, Authorization
Access-Control-Max-Age: 3600
```

### Security Headers
```
Strict-Transport-Security: max-age=31536000; includeSubDomains
X-Content-Type-Options: nosniff
X-Frame-Options: DENY
X-XSS-Protection: 1; mode=block
Content-Security-Policy: default-src 'self'
```

## Rate Limiting

### Strategy
- Per-IP address
- Per-user (authenticated)
- Per-endpoint

### Configuration
```
/api/auth/login: 5 requests/minute
/api/orders: 100 requests/minute
/api/books: 500 requests/minute
```

### Implementation
- Lua script in Redis
- Sliding window algorithm
- Returns 429 Too Many Requests

## Secrets Management

### Secrets to Protect
- JWT signing key
- Database passwords
- API keys for external services
- Payment gateway credentials

### Storage
**Development:** `.env.local` file (gitignored)
**Staging/Prod:** Environment variables or vault

### Rotation Policy
- JWT signing key: Every 90 days
- API keys: Every 60 days
- Database passwords: Every 30 days
- Payment credentials: Every 30 days

### Vault Integration (Future)
- HashiCorp Vault
- Dynamic credentials
- Automatic rotation
- Audit logging

## Audit Logging

### Events to Log
- Successful login
- Failed login attempts
- Permission denials
- Data modifications (create, update, delete)
- Admin actions
- Access to sensitive data

### Log Format
```json
{
  "event": "ORDER_CREATED",
  "user_id": "user-123",
  "resource": "Order #12345",
  "action": "CREATE",
  "timestamp": "2025-01-15T10:30:00Z",
  "ip_address": "192.168.1.1",
  "user_agent": "Mozilla/5.0...",
  "result": "SUCCESS"
}
```

### Retention
- Audit logs: 2 years
- Non-repudiation: Cryptographically signed

## Session Management

### Session Duration
- Web UI: 1 hour inactivity timeout
- Mobile: 7 days
- Admin: 30 minutes inactivity timeout

### Session Invalidation
- Logout: Immediate
- Password change: Invalidate all sessions
- Role change: Immediate
- Account suspension: Immediate

## OAuth 2.0 Integration (Future)

### Supported Providers
- Google
- GitHub
- Microsoft

### Flow
1. User clicks "Login with Google"
2. Redirect to Google authorization
3. Google redirects back with code
4. Server exchanges code for token
5. Server creates JWT for user

## Compliance

### Standards
- OWASP Authentication Cheat Sheet
- NIST SP 800-63B (Digital Identity Guidelines)
- CWE-521 (Weak Password Requirements)

### Checklist
- [ ] Passwords hashed with bcrypt
- [ ] JWT tokens validated on every request
- [ ] HTTPS enforced
- [ ] CORS properly configured
- [ ] Rate limiting implemented
- [ ] Audit logs enabled
- [ ] MFA available
- [ ] Secrets vault integrated
- [ ] Security headers configured

## Integration Guide

See `docs/operations/SECURITY_SETUP.md` for detailed implementation instructions.
