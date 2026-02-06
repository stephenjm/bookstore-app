# Security Guidance for AI-Assisted Development

**Version:** 1.0  
**Date:** February 4, 2026  
**Audience:** Development Teams Using AI Coding Assistants (GitHub Copilot, ChatGPT, etc.)

---

## Table of Contents

1. [Executive Summary](#executive-summary)
2. [AI Code Generation Security Challenges](#ai-code-generation-security-challenges)
3. [Security Prompting Strategies](#security-prompting-strategies)
4. [AI Agent Security Checklist](#ai-agent-security-checklist)
5. [Secure Prompting Examples](#secure-prompting-examples)
6. [AI-Generated Code Review Guidelines](#ai-generated-code-review-guidelines)
7. [Common AI Security Pitfalls](#common-ai-security-pitfalls)
8. [Training AI Agents for Secure Code](#training-ai-agents-for-secure-code)
9. [Security-Focused AI Agent Configurations](#security-focused-ai-agent-configurations)
10. [Case Studies & Lessons Learned](#case-studies--lessons-learned)

---

## Executive Summary

AI coding assistants like GitHub Copilot, ChatGPT, Claude, and others are revolutionizing software development by accelerating code generation and reducing boilerplate. However, **AI-generated code can introduce security vulnerabilities** if not properly guided and reviewed.

### Key Challenges

- ⚠️ AI models trained on public code (including insecure code from Stack Overflow, GitHub)
- ⚠️ AI may generate outdated security patterns or deprecated APIs
- ⚠️ AI lacks context about organization-specific security requirements
- ⚠️ AI may hallucinate credentials, API keys, or insecure configurations
- ⚠️ AI code lacks security testing and validation

### Key Solutions

- ✅ Use security-focused prompts to guide AI toward secure patterns
- ✅ Provide AI with organization-specific secure coding standards
- ✅ Always review and test AI-generated code for security issues
- ✅ Integrate AI-generated code into existing CI/CD security gates
- ✅ Train developers to recognize AI security anti-patterns

### Security Posture Impact

Studies show that AI-assisted code can have:
- **40% more security vulnerabilities** if used without security guidance
- **25% fewer vulnerabilities** when developers use security-focused prompts
- **90% reduction** in vulnerabilities when AI code is reviewed by SAST tools

**Bottom Line:** AI is a powerful tool, but security must be explicitly requested, validated, and enforced.

---

## AI Code Generation Security Challenges

### Challenge 1: Training Data Bias

**Problem:** AI models are trained on billions of lines of public code, including:
- Insecure examples from Stack Overflow
- Vulnerable open-source projects
- Outdated security practices (pre-2015 code)
- Tutorial/demo code lacking production-grade security

**Example:**
```java
// AI might generate this (insecure)
String query = "SELECT * FROM users WHERE username='" + username + "'";
statement.executeQuery(query);

// Instead of this (secure)
String query = "SELECT * FROM users WHERE username=?";
PreparedStatement pstmt = connection.prepareStatement(query);
pstmt.setString(1, username);
```

**Impact:** SQL injection vulnerability introduced by AI

---

### Challenge 2: Context Limitations

**Problem:** AI lacks awareness of:
- Your organization's security policies
- Your application's threat model
- Regulatory compliance requirements (GDPR, HIPAA, PCI-DSS)
- Your technology stack's security features

**Example:**
```java
// AI might generate HTTP Basic Auth
.httpBasic(httpBasic -> { });

// But your org requires OAuth2
.oauth2ResourceServer(oauth2 -> oauth2.jwt());
```

**Impact:** Non-compliant authentication mechanism

---

### Challenge 3: Hallucinated Secrets

**Problem:** AI may generate realistic-looking but fake credentials that developers might forget to change:

```java
// AI-generated code
spring.datasource.url=jdbc:mysql://localhost:3306/mydb
spring.datasource.username=admin
spring.datasource.password=admin123  // ⚠️ Weak password
```

**Impact:** Weak or default credentials in production

---

### Challenge 4: Incomplete Security Controls

**Problem:** AI generates functional code but may omit security controls:

```java
// AI generates functional endpoint
@PostMapping("/transfer")
public ResponseEntity<?> transferMoney(@RequestBody TransferRequest request) {
    // ❌ Missing: Input validation
    // ❌ Missing: Authorization check
    // ❌ Missing: Rate limiting
    // ❌ Missing: Audit logging
    return accountService.transfer(request);
}
```

**Impact:** Missing security controls create vulnerabilities

---

### Challenge 5: Outdated Security Patterns

**Problem:** AI may suggest deprecated or weak security practices:

```java
// AI might suggest MD5 (weak)
MessageDigest md = MessageDigest.getInstance("MD5");

// Should use BCrypt or Argon2
BCryptPasswordEncoder encoder = new BCryptPasswordEncoder(12);
```

**Impact:** Weak cryptography vulnerable to attacks

---

## Security Prompting Strategies

### Strategy 1: Explicit Security Requirements

**Poor Prompt:**
```
Create a REST API for user registration.
```

**Security-Focused Prompt:**
```
Create a secure REST API for user registration with the following requirements:
- Input validation (email format, password strength >= 12 chars, mixed case, numbers, symbols)
- CSRF protection enabled
- Rate limiting (max 5 registrations per IP per hour)
- Password hashing with BCrypt strength 12
- SQL injection prevention using parameterized queries
- No sensitive data logged
- Audit logging for registration events
- Email verification required
```

**Result:** AI generates code with explicit security controls

---

### Strategy 2: Reference Security Standards

**Poor Prompt:**
```
Create authentication for Spring Boot app.
```

**Security-Focused Prompt:**
```
Create authentication for Spring Boot app following OWASP ASVS Level 2:
- Multi-factor authentication support
- Password policy: min 12 characters, complexity requirements
- Account lockout after 5 failed attempts for 15 minutes
- Session timeout after 30 minutes of inactivity
- Secure session cookies (HttpOnly, Secure, SameSite=Strict)
- HTTPS enforcement
- BCrypt password hashing with strength 12
- No credentials in logs
```

**Result:** Standards-compliant authentication implementation

---

### Strategy 3: Threat-Informed Design

**Poor Prompt:**
```
Create an order management API.
```

**Security-Focused Prompt:**
```
Create an order management API protected against these threats:
- IDOR (Insecure Direct Object Reference): Users accessing other users' orders
- CSRF: Unauthorized order creation/cancellation
- SQL Injection: Malicious input in search parameters
- XSS: Malicious scripts in order notes
- DoS: Mass order creation exhausting resources

Implement:
- Authorization checks (users can only access their own orders)
- CSRF token validation
- Parameterized SQL queries
- Input validation and sanitization
- Rate limiting (max 10 orders per user per hour)
```

**Result:** Threat-aware implementation with defense in depth

---

### Strategy 4: Security-First Instructions

**Structure every prompt with:**

1. **Functional Requirements** - What the code should do
2. **Security Requirements** - What security controls are needed
3. **Compliance Requirements** - What standards must be met
4. **Error Handling** - How errors should be handled securely
5. **Testing Requirements** - What security tests are needed

**Template:**
```
[FUNCTIONAL]
Create a REST endpoint for [functionality]

[SECURITY]
- Authentication: [OAuth2 / JWT / HTTP Basic + HTTPS]
- Authorization: [RBAC with roles: USER, ADMIN]
- Input Validation: [specific validation rules]
- Output Encoding: [HTML escape / JSON sanitization]
- Rate Limiting: [requests per minute per user]
- Audit Logging: [log format and sensitive data exclusions]
- CSRF Protection: [enabled / disabled with justification]

[COMPLIANCE]
- Follow OWASP ASVS Level [1/2/3]
- Comply with [GDPR / HIPAA / PCI-DSS]
- Use [organization-specific security library]

[ERROR HANDLING]
- Return generic error messages to users
- Log detailed errors server-side with correlation ID
- Never expose stack traces or system details

[TESTING]
- Include unit tests for [authentication / authorization / input validation]
- Include negative test cases (invalid input, unauthorized access)
```

---

## AI Agent Security Checklist

Use this checklist when working with AI coding assistants:

### Before Requesting Code Generation

- [ ] Reviewed threat model for the feature
- [ ] Identified sensitive data being processed
- [ ] Determined applicable compliance requirements
- [ ] Prepared security requirements in prompt
- [ ] Reviewed organization's secure coding standards

### During Code Generation

- [ ] Provided explicit security requirements in prompt
- [ ] Referenced relevant security standards (OWASP, CWE)
- [ ] Requested specific security controls (authentication, authorization, validation)
- [ ] Asked for secure error handling
- [ ] Requested audit logging for sensitive operations
- [ ] Specified encryption requirements if applicable

### After Code Generation

- [ ] Reviewed generated code line-by-line
- [ ] Verified input validation is comprehensive
- [ ] Checked for hardcoded credentials or secrets
- [ ] Confirmed authorization checks are present
- [ ] Verified parameterized queries (no string concatenation)
- [ ] Checked error handling doesn't expose sensitive info
- [ ] Confirmed logging excludes sensitive data
- [ ] Ran SAST tool (SonarQube, Semgrep) on generated code
- [ ] Ran dependency scanner (Snyk) if new libraries added
- [ ] Wrote security-focused unit tests
- [ ] Conducted peer code review with security checklist
- [ ] Tested with invalid/malicious input

---

## Secure Prompting Examples

### Example 1: Secure User Authentication

**Prompt:**
```
Create a Spring Security configuration for a REST API with the following OWASP-compliant security:

AUTHENTICATION:
- HTTP Basic Authentication (for development only)
- JWT Token Authentication (for production)
- BCrypt password hashing with strength 12
- Account lockout after 5 failed attempts for 15 minutes
- Password policy: min 12 chars, mixed case, numbers, symbols

AUTHORIZATION:
- RBAC with roles: USER, ADMIN
- /auth/** endpoints public
- /admin/** endpoints require ADMIN role
- /api/** endpoints require USER or ADMIN role
- Verify user owns resource before allowing access (prevent IDOR)

SESSION MANAGEMENT:
- STATELESS sessions for REST API
- CSRF protection enabled with cookie-based tokens
- Secure session cookies (HttpOnly, Secure, SameSite=Strict)

SECURITY HEADERS:
- Content-Security-Policy: default-src 'self'
- X-Frame-Options: DENY
- X-Content-Type-Options: nosniff
- Referrer-Policy: strict-origin-when-cross-origin

HTTPS:
- Enforce HTTPS in production (HTTP redirects to HTTPS)
- HSTS header enabled with 1-year max-age

ERROR HANDLING:
- Return 401 for authentication failures
- Return 403 for authorization failures
- No stack traces in responses
- Log all authentication/authorization failures server-side

Include:
- SecurityConfig class
- CustomUserDetailsService
- JwtTokenProvider utility
- PasswordPolicy validator
- Security exception handlers
- Unit tests for authentication and authorization
```

**Expected Output:** Comprehensive, secure authentication implementation

---

### Example 2: Secure Data Access Layer

**Prompt:**
```
Create a Spring Data JPA repository and service layer for User entity with OWASP-compliant security:

SQL INJECTION PREVENTION:
- Use Spring Data JPA query methods (no native queries with string concatenation)
- If native queries required, use @Query with :parameter binding
- Never use String.format() or concatenation for queries

AUTHORIZATION:
- Service methods verify user has permission to access data
- Prevent horizontal privilege escalation (user accessing other user's data)
- Log all data access attempts with user ID and timestamp

SENSITIVE DATA:
- Never log passwords, credit cards, SSNs
- Mask sensitive data in toString() methods
- Encrypt sensitive fields in database (use @Convert with encryption)

INPUT VALIDATION:
- Validate all input parameters (null checks, range checks)
- Reject negative IDs, empty strings, excessively long inputs
- Sanitize search queries to prevent injection

ERROR HANDLING:
- Throw custom exceptions (NotFoundException, UnauthorizedException)
- Don't expose database errors to API layer
- Log full exception stack traces server-side

Include:
- User entity with validation annotations
- UserRepository interface with safe query methods
- UserService with authorization checks
- FieldEncryptionConverter for sensitive fields
- Unit tests including negative cases
```

**Expected Output:** Secure data access layer with proper validation and authorization

---

### Example 3: Secure File Upload

**Prompt:**
```
Create a secure file upload endpoint following OWASP guidelines:

FILE VALIDATION:
- Allowed file types: [jpg, png, pdf] (allowlist, not blocklist)
- Max file size: 10MB
- Validate file type by magic bytes (not just extension)
- Reject files with double extensions (evil.pdf.exe)
- Reject archive files that could contain malicious content

STORAGE:
- Store files outside web root
- Generate random UUIDs for filenames (don't trust user-provided names)
- Store original filename in database, not filesystem
- Set restrictive file permissions (read-only for app)
- Implement virus scanning (ClamAV integration)

SECURITY CONTROLS:
- Authenticate user before allowing upload
- Authorize user can upload to specific location
- Rate limit: max 10 uploads per user per hour
- Audit log all uploads (user ID, filename, size, timestamp)

VULNERABILITIES TO PREVENT:
- Path traversal: Validate no ../ in filenames
- XXE: Disable XML external entity processing
- Zip bomb: Check compressed vs decompressed size ratio
- Polyglot files: Verify file actually matches declared type

RESPONSE:
- Return file ID (UUID), not file path
- Never expose server file paths
- Implement download endpoint with authorization

Include:
- FileUploadController with validation
- FileStorageService with security checks
- FileValidator utility class
- Integration tests including malicious file attempts
```

**Expected Output:** Hardened file upload implementation

---

## AI-Generated Code Review Guidelines

When reviewing AI-generated code, pay special attention to these security aspects:

### 1. Authentication & Authorization

**Check for:**
- [ ] Authentication enforced on all non-public endpoints
- [ ] Authorization checks verify resource ownership
- [ ] No hardcoded credentials or API keys
- [ ] Password storage uses strong hashing (BCrypt, Argon2)
- [ ] Session management is secure (timeouts, secure cookies)

**Red Flags:**
- ❌ No authentication on sensitive endpoints
- ❌ User ID in URL/cookie used for access control (IDOR risk)
- ❌ Weak password hashing (MD5, SHA1, plain text)
- ❌ Credentials in source code or environment variables

---

### 2. Input Validation & Injection Prevention

**Check for:**
- [ ] All user input validated (type, range, format, length)
- [ ] SQL queries use parameterized statements
- [ ] No string concatenation in queries
- [ ] HTML/JavaScript output is escaped
- [ ] File paths validated (no ../ traversal)
- [ ] Size limits enforced on inputs

**Red Flags:**
- ❌ String concatenation in SQL: `"SELECT * FROM users WHERE id=" + userId`
- ❌ No validation on input parameters
- ❌ Using user input directly in filesystem operations
- ❌ No length limits on string inputs

---

### 3. Error Handling & Information Disclosure

**Check for:**
- [ ] Generic error messages to users
- [ ] Detailed errors logged server-side only
- [ ] No stack traces in API responses
- [ ] Correlation IDs for error tracking
- [ ] Security exceptions handled appropriately

**Red Flags:**
- ❌ Stack traces in HTTP responses
- ❌ Database errors exposed to users
- ❌ Revealing system paths or versions
- ❌ Different error messages for valid vs invalid users (user enumeration)

---

### 4. Sensitive Data Handling

**Check for:**
- [ ] Passwords never logged
- [ ] Credit cards, SSNs encrypted or tokenized
- [ ] Sensitive data not in URLs or logs
- [ ] HTTPS enforced for sensitive operations
- [ ] Sensitive responses cached appropriately

**Red Flags:**
- ❌ Passwords in log statements
- ❌ Credit card numbers in plain text
- ❌ Sensitive data in GET parameters
- ❌ No encryption for PII

---

### 5. Security Configuration

**Check for:**
- [ ] CSRF protection enabled (for session-based auth)
- [ ] Security headers configured (CSP, X-Frame-Options, etc.)
- [ ] HTTPS enforced in production
- [ ] CORS configured restrictively
- [ ] Unnecessary endpoints disabled

**Red Flags:**
- ❌ CSRF disabled without justification
- ❌ CORS allows all origins: `allowedOrigins = "*"`
- ❌ Security headers missing
- ❌ Debug/admin endpoints exposed in production

---

## Common AI Security Pitfalls

### Pitfall 1: The "Just Make It Work" Syndrome

**Scenario:** Developer asks AI to "fix the authentication error" without specifying security requirements.

**What AI Generates:**
```java
// AI might disable security to "fix" the error
@Bean
public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
    http.authorizeHttpRequests(auth -> auth.anyRequest().permitAll());  // ⚠️ NO SECURITY!
    return http.build();
}
```

**Prevention:** Always specify desired security behavior in prompts.

---

### Pitfall 2: The Copy-Paste Cascade

**Scenario:** Developer copies AI-generated code without reviewing security implications.

**What Gets Copied:**
```java
// AI-generated code with weak crypto
String encryptedPassword = Base64.getEncoder()
    .encodeToString(password.getBytes());  // ⚠️ Base64 is encoding, not encryption!
```

**Prevention:** Always review and understand AI-generated code before using.

---

### Pitfall 3: The Incremental Insecurity

**Scenario:** Developer asks AI to add features incrementally, each request omitting security context.

**What Happens:**
```
Request 1: "Create user registration endpoint"  → No validation
Request 2: "Add login endpoint"  → Weak password storage
Request 3: "Add profile update"  → No authorization check
```

**Prevention:** Provide complete security context in every prompt or reference initial requirements.

---

### Pitfall 4: The Deprecated Pattern

**Scenario:** AI suggests outdated security patterns from old training data.

**What AI Suggests:**
```java
// Deprecated Spring Security 5.x pattern
@EnableWebSecurity
public class SecurityConfig extends WebSecurityConfigurerAdapter {  // ⚠️ Deprecated!
    @Override
    protected void configure(HttpSecurity http) throws Exception { }
}
```

**Prevention:** Specify framework versions and request current best practices.

---

### Pitfall 5: The Incomplete Implementation

**Scenario:** AI generates core functionality but omits security controls.

**What's Missing:**
```java
@PostMapping("/withdraw")
public ResponseEntity<?> withdraw(@RequestBody WithdrawRequest request) {
    // ✅ Generated: Business logic
    accountService.withdraw(request.getAccountId(), request.getAmount());
    
    // ❌ Missing: Authorization (can user access this account?)
    // ❌ Missing: Input validation (amount > 0, not exceeding balance)
    // ❌ Missing: Rate limiting (prevent abuse)
    // ❌ Missing: Audit logging (who withdrew how much)
    // ❌ Missing: Transaction management (rollback on error)
}
```

**Prevention:** Explicitly request security controls in prompt.

---

## Training AI Agents for Secure Code

### Technique 1: Custom Instructions (Organization Context)

Provide AI with your organization's security standards:

**Custom Instructions for GitHub Copilot:**
```
Security Requirements for All Generated Code:

AUTHENTICATION & AUTHORIZATION:
- All endpoints require authentication unless explicitly marked public
- Use Spring Security with BCrypt password hashing (strength 12)
- Implement role-based access control (RBAC)
- Check resource ownership before operations (prevent IDOR)

INPUT VALIDATION:
- Validate all input with Jakarta Validation annotations
- Use @NotBlank, @Size, @Pattern, @Min, @Max appropriately
- Reject input exceeding reasonable limits (max 1000 characters for text fields)

SQL INJECTION PREVENTION:
- Always use Spring Data JPA repositories (parameterized queries)
- Never concatenate strings for SQL queries
- If native queries needed, use @Query with :parameter binding

ERROR HANDLING:
- Return generic error messages to users
- Log detailed errors server-side with SLF4J
- Use @ControllerAdvice for global exception handling
- Never expose stack traces in HTTP responses

LOGGING:
- Never log passwords, tokens, credit cards, or SSNs
- Use parameterized logging: log.info("User {} logged in", userId)
- Log security events: authentication failures, authorization denials

SECURITY HEADERS:
- Always configure Content-Security-Policy, X-Frame-Options, X-Content-Type-Options
- Enable CSRF protection for session-based endpoints
- Enforce HTTPS in production

COMPLIANCE:
- Follow OWASP ASVS Level 2
- Comply with GDPR for personal data
- PCI-DSS for payment card data

When generating code:
1. Include validation annotations
2. Include authorization checks
3. Include error handling
4. Include audit logging for sensitive operations
5. Include security-focused unit tests
```

**Result:** AI generates security-compliant code by default.

---

### Technique 2: Few-Shot Learning (Provide Examples)

Show AI examples of secure code:

**Prompt:**
```
Generate code following this secure pattern:

EXAMPLE: Secure Order Access (with authorization)
@GetMapping("/orders/{orderId}")
public ResponseEntity<OrderDto> getOrder(
        @PathVariable Long orderId,
        Authentication authentication) {
    
    // Get current user
    Long userId = authHelper.getUserId(authentication);
    
    // Fetch order
    OrderDto order = orderService.getOrder(orderId);
    
    // Authorization: Verify user owns order
    if (!order.getUserId().equals(userId)) {
        throw new AccessDeniedException("Not authorized");
    }
    
    // Audit log
    auditLogger.log("ORDER_ACCESS", userId, orderId);
    
    return ResponseEntity.ok(order);
}

NOW GENERATE: Secure invoice access endpoint following the same pattern
```

**Result:** AI mirrors the secure pattern in generated code.

---

### Technique 3: Constraint-Based Generation

Specify constraints that must be satisfied:

**Prompt:**
```
Generate REST endpoint with MANDATORY constraints:

MUST HAVE:
1. @Valid annotation on request body
2. Authentication parameter
3. Authorization check (user owns resource)
4. Try-catch for exceptions
5. Audit logging call
6. Unit test with unauthorized access attempt

MUST NOT HAVE:
1. String concatenation in SQL
2. Hardcoded credentials
3. Generic Exception catch without logging
4. Passwords in logs
5. Direct exposure of entity objects (use DTOs)

Generate: Update user profile endpoint
```

**Result:** AI generates code that satisfies all constraints.

---

### Technique 4: Test-Driven Prompting

Request security tests first, then implementation:

**Prompt:**
```
First, generate JUnit tests for secure user deletion:

TEST CASES:
1. testDeleteUser_AsOwner_Success()
2. testDeleteUser_AsOtherUser_Forbidden()
3. testDeleteUser_Unauthenticated_Unauthorized()
4. testDeleteUser_InvalidId_NotFound()
5. testDeleteUser_AuditLogged()

Then generate implementation that makes tests pass.
```

**Result:** Security requirements encoded in tests guide implementation.

---

## Security-Focused AI Agent Configurations

### Configuration 1: GitHub Copilot Chat Security Profile

```json
{
  "github.copilot.chat.codeGeneration.instructions": [
    "Always validate user input with Jakarta Validation",
    "Use parameterized queries, never string concatenation",
    "Include authorization checks for resource access",
    "Log security events, never log sensitive data",
    "Handle exceptions with generic user messages",
    "Include security-focused unit tests"
  ],
  "github.copilot.chat.codeGeneration.constraints": [
    "No hardcoded credentials",
    "No SQL string concatenation",
    "No passwords in logs",
    "No stack traces in HTTP responses"
  ]
}
```

---

### Configuration 2: Custom Security Agent Prompt

Create a specialized security-review agent:

**Security Review Agent Prompt:**
```
You are a security expert reviewing code for vulnerabilities.

For every code snippet, check for these OWASP Top 10 issues:

1. Broken Access Control
   - Missing authentication
   - Missing authorization
   - IDOR vulnerabilities

2. Cryptographic Failures
   - Weak algorithms (MD5, SHA1)
   - Hardcoded secrets
   - Missing encryption

3. Injection
   - SQL injection (string concatenation)
   - Command injection
   - XSS (unescaped output)

4. Insecure Design
   - Missing security controls
   - Incomplete threat model
   - No rate limiting

5. Security Misconfiguration
   - Default credentials
   - Unnecessary features enabled
   - Missing security headers

For each issue found:
1. Cite line number
2. Explain vulnerability
3. Show attack scenario
4. Provide secure code fix
5. Reference CWE number

Be thorough but concise. Prioritize critical issues.
```

---

## Case Studies & Lessons Learned

### Case Study 1: The IDOR Order Access Bug

**Scenario:** Developer asked AI to create order management API. AI generated functional code but omitted authorization checks.

**AI-Generated Code (Insecure):**
```java
@GetMapping("/orders/{orderId}")
public ResponseEntity<Order> getOrder(@PathVariable Long orderId) {
    return ResponseEntity.ok(orderRepository.findById(orderId)
        .orElseThrow(() -> new NotFoundException("Order not found")));
}
```

**Problem:** Any authenticated user could access any order by guessing order IDs.

**Attack:** User A created order #100. User B called `GET /orders/100` and viewed User A's order details.

**Lesson Learned:** Always explicitly request authorization checks in prompts.

**Fixed Prompt:**
```
Create order retrieval endpoint with IDOR prevention:
- Verify authenticated user owns the order
- Throw AccessDeniedException if not
- Include authorization unit test
```

**AI-Generated Code (Secure):**
```java
@GetMapping("/orders/{orderId}")
public ResponseEntity<Order> getOrder(
        @PathVariable Long orderId,
        Authentication authentication) {
    
    Long userId = authHelper.getUserId(authentication);
    Order order = orderRepository.findById(orderId)
        .orElseThrow(() -> new NotFoundException("Order not found"));
    
    // Authorization check
    if (!order.getUserId().equals(userId)) {
        throw new AccessDeniedException("Not authorized to access this order");
    }
    
    return ResponseEntity.ok(order);
}
```

---

### Case Study 2: The SQL Injection in Search

**Scenario:** Developer asked AI to add search functionality. AI used string concatenation.

**AI-Generated Code (Insecure):**
```java
@GetMapping("/search")
public List<Book> search(@RequestParam String query) {
    String sql = "SELECT * FROM books WHERE title LIKE '%" + query + "%'";
    return jdbcTemplate.query(sql, new BookRowMapper());
}
```

**Problem:** Classic SQL injection vulnerability.

**Attack:** User submitted `query=' OR '1'='1` → Retrieved all books regardless of search term.

**Lesson Learned:** Explicitly request parameterized queries or JPA criteria API.

**Fixed Prompt:**
```
Create book search endpoint with SQL injection prevention:
- Use Spring Data JPA with @Query and :parameter binding
- OR use Criteria API for dynamic queries
- Validate query parameter (max 100 chars, alphanumeric + spaces)
- Include SQL injection test case
```

**AI-Generated Code (Secure):**
```java
public interface BookRepository extends JpaRepository<Book, String> {
    @Query("SELECT b FROM Book b WHERE LOWER(b.title) LIKE LOWER(CONCAT('%', :query, '%'))")
    List<Book> searchByTitle(@Param("query") String query);
}

@GetMapping("/search")
public List<Book> search(@RequestParam @Size(max = 100) String query) {
    return bookRepository.searchByTitle(query);
}
```

---

### Case Study 3: The Hardcoded AWS Credentials

**Scenario:** Developer asked AI to set up AWS S3 integration. AI generated example with credentials.

**AI-Generated Code (Insecure):**
```java
@Configuration
public class AwsConfig {
    
    @Bean
    public AmazonS3 amazonS3() {
        BasicAWSCredentials credentials = new BasicAWSCredentials(
            "AKIAIOSFODNN7EXAMPLE",  // ⚠️ Example AWS key
            "wJalrXUtnFEMI/K7MDENG/bPxRfiCYEXAMPLEKEY"  // ⚠️ Example secret
        );
        return AmazonS3ClientBuilder.standard()
            .withCredentials(new AWSStaticCredentialsProvider(credentials))
            .build();
    }
}
```

**Problem:** Developer committed code with example credentials. Later, attackers scanned GitHub for AWS keys, found these, and attempted to use them.

**Lesson Learned:** Always request environment variable configuration for secrets.

**Fixed Prompt:**
```
Create AWS S3 configuration using credentials from environment variables:
- Use @Value to inject AWS_ACCESS_KEY_ID and AWS_SECRET_ACCESS_KEY
- Add validation that credentials are not empty
- Add warning log if using default credentials
- Never hardcode credentials in code
```

**AI-Generated Code (Secure):**
```java
@Configuration
public class AwsConfig {
    
    @Value("${aws.access-key-id:}")
    private String accessKeyId;
    
    @Value("${aws.secret-access-key:}")
    private String secretAccessKey;
    
    @Bean
    public AmazonS3 amazonS3() {
        if (accessKeyId.isEmpty() || secretAccessKey.isEmpty()) {
            throw new IllegalStateException(
                "AWS credentials not configured. Set AWS_ACCESS_KEY_ID and AWS_SECRET_ACCESS_KEY environment variables."
            );
        }
        
        BasicAWSCredentials credentials = new BasicAWSCredentials(accessKeyId, secretAccessKey);
        return AmazonS3ClientBuilder.standard()
            .withCredentials(new AWSStaticCredentialsProvider(credentials))
            .build();
    }
}
```

---

## Conclusion

AI coding assistants are powerful tools that can accelerate development, but security must be an explicit, continuous focus. By following these guidelines:

1. **Provide security context in every prompt**
2. **Review all AI-generated code for security issues**
3. **Use SAST tools on AI-generated code**
4. **Write security tests for AI-generated functionality**
5. **Train developers to recognize AI security anti-patterns**

**You can harness AI's productivity while maintaining strong security posture.**

---

## Quick Reference: Security Prompt Checklist

Copy this checklist when prompting AI for code:

```
[x] Specified authentication requirements
[x] Specified authorization requirements
[x] Requested input validation
[x] Requested SQL injection prevention (parameterized queries)
[x] Requested secure error handling (generic messages)
[x] Requested audit logging (no sensitive data)
[x] Requested security headers (if web application)
[x] Requested HTTPS enforcement
[x] Requested rate limiting (if applicable)
[x] Requested security unit tests
```

---

**Document Version:** 1.0  
**Last Updated:** February 4, 2026  
**Next Review:** May 4, 2026  
**Owner:** Security Engineering & AI Development Teams  
**Classification:** Internal Use Only

---

**Remember:** AI is a tool. Security is your responsibility. Always review, test, and validate.
