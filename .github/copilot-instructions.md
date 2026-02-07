# GitHub Copilot Instructions for Bookstore V2 API

## Project Overview

This is a **Spring Boot 4.0.2** REST API for a bookstore application with comprehensive order management, inventory tracking, shopping cart functionality, and monitoring capabilities. The project is production-ready with Phase 1-2 complete (as of Feb 2, 2026).

**Tech Stack:**
- Java 17
- Spring Boot 4.0.2 (Web, Data JPA, Security, Actuator, Cache)
- MySQL database with Flyway migrations
- Caffeine caching
- Prometheus + Grafana monitoring
- Docker and Docker Compose
- Gradle build system

## Architecture Principles

### Layered Architecture
Follow the existing layered architecture pattern:
- **Controllers** (`controller/`) - REST endpoints, request/response handling
- **Services** (`service/` and `service/impl/`) - Business logic, interfaces and implementations
- **Repositories** (`repository/`) - Data access layer using Spring Data JPA
- **Models** (`model/`) - JPA entities
- **DTOs** (`dto/`) - Data transfer objects for API requests/responses
- **Security** (`security/`) - Authentication, authorization, rate limiting
- **Config** (`config/`) - Application configuration classes
- **Exceptions** (`exception/`) - Custom exceptions and global exception handler
- **Audit** (`audit/`) - Audit logging functionality

### Concurrency & Caching Strategy
- **Cache Layer (L1):** Inventory reads are cached for 2 hours using Caffeine
- **DB Layer (L2):** Inventory decrements use atomic transactions to prevent negative stock
- **Eventual Consistency:** Cache eviction on admin updates ensures data consistency
- This pattern prevents overselling while maintaining high performance

## Coding Standards

### General Guidelines
- Follow existing code style and conventions in the repository
- Use meaningful variable and method names that clearly express intent
- Keep methods focused and single-purpose (Single Responsibility Principle)
- Prefer composition over inheritance
- Write self-documenting code; add comments only when necessary to explain complex logic

### Java Conventions
- Use Java 17 features appropriately (var, records, pattern matching, etc.)
- Follow standard Java naming conventions:
  - Classes: PascalCase
  - Methods/variables: camelCase
  - Constants: UPPER_SNAKE_CASE
  - Packages: lowercase
- Use `@Override` annotation consistently
- Prefer constructor injection over field injection for dependencies
- Use Optional for potentially null return values in service methods

### Spring Boot Best Practices
- Use `@RestController` for REST endpoints
- Apply appropriate HTTP status codes (200, 201, 400, 404, 500)
- Use `@Transactional` for operations that modify database state
- Leverage Spring's dependency injection; avoid manual instantiation
- Use `@Value` or `@ConfigurationProperties` for externalized configuration
- Apply proper validation using `@Valid` and validation annotations

### Database & JPA
- Use Flyway migrations for all schema changes (located in `src/main/resources/db/migration/`)
- Follow naming convention: `V{version}__{description}.sql` (e.g., `V1__Create_books_table.sql`)
- Use JPA entity relationships appropriately (`@OneToMany`, `@ManyToOne`, etc.)
- Prefer repository query methods or `@Query` annotations over native queries when possible
- Always consider transaction boundaries and locking strategies for concurrent operations

### Security
- All endpoints require authentication by default (configured in SecurityConfig)
- Use role-based access control: `ROLE_USER` and `ROLE_ADMIN`
- Sensitive operations (order completion, cancellation) require `ROLE_ADMIN`
- Never log or expose sensitive information (passwords, tokens)
- Use BCrypt for password hashing (already configured)

### Error Handling
- Use custom exception classes in `exception/` package for domain-specific errors
- `GlobalExceptionHandler` handles all exceptions and returns consistent error responses
- Return appropriate HTTP status codes:
  - 400 (Bad Request): Invalid input, business rule violations
  - 404 (Not Found): Resource doesn't exist
  - 409 (Conflict): Concurrent modification conflicts
  - 500 (Internal Server Error): Unexpected system errors

## Testing Standards

### Test Structure
- **Unit Tests:** Test individual components in isolation
- **Integration Tests:** Test component interactions with database using Testcontainers
- **E2E Tests:** Full workflow tests covering multiple endpoints

### Test Guidelines
- Aim for 75%+ code coverage on service layer (critical business logic)
- Use descriptive test method names: `should{ExpectedBehavior}_when{StateOrCondition}`
- Follow Arrange-Act-Assert (AAA) pattern
- Use Testcontainers for integration tests requiring MySQL
- Mock external dependencies in unit tests using Mockito
- Test both success and failure scenarios
- Test edge cases and boundary conditions

### Running Tests
```bash
# All tests
./gradlew test

# Unit tests only
./gradlew test -Dtestcontainers.disable=true

# Integration tests
./gradlew integrationTest

# Generate coverage report
./gradlew test jacocoTestReport
```

## Build & Deployment

### Local Development
```bash
# Build
./gradlew clean build

# Run with Docker (app + database + monitoring)
docker-compose -f docker-compose-monitoring.yml up --build

# Run without monitoring
docker compose up --build
```

### Environment
- Application runs on port 8081
- MySQL runs on port 3306 (Docker)
- Prometheus on port 9090
- Grafana on port 3000

### Important Files
- `application.properties` - Main configuration
- `docker-compose.yml` - Basic deployment
- `docker-compose-monitoring.yml` - Full stack with monitoring
- `Dockerfile` - Application container

## API Conventions

### Versioning
- V1 endpoints: `/books`, `/users` (legacy)
- V2 endpoints: `/v2/books`, `/v2/orders`, `/v2/shopping-cart` (current)

### Request/Response Format
- Use JSON for all request and response bodies
- Follow REST conventions for HTTP methods:
  - GET: Retrieve resources
  - POST: Create resources
  - PUT: Update resources (full)
  - PATCH: Partial updates
  - DELETE: Remove resources

### Pagination
- Use `page` (0-indexed) and `size` parameters for paginated endpoints
- Return `Page<T>` objects from Spring Data

### Authentication
- Use HTTP Basic Auth for simplicity (development/demo)
- Credentials (examples only): <ADMIN_USERNAME>/<ADMIN_PASSWORD> (ROLE_ADMIN), <USER_USERNAME>/<USER_PASSWORD> (ROLE_USER)
- Include credentials in curl: `curl -u <USER_USERNAME>:<USER_PASSWORD>`

## Common Patterns

### Service Layer Pattern
```java
@Service
@Transactional
public class ExampleServiceImpl implements ExampleService {
    
    private final ExampleRepository repository;
    
    public ExampleServiceImpl(ExampleRepository repository) {
        this.repository = repository;
    }
    
    @Override
    public Optional<Example> findById(Long id) {
        return repository.findById(id);
    }
}
```

### Controller Pattern
```java
@RestController
@RequestMapping("/v2/examples")
public class ExampleController {
    
    private final ExampleService service;
    
    public ExampleController(ExampleService service) {
        this.service = service;
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<ExampleDto> getExample(@PathVariable Long id) {
        return service.findById(id)
            .map(ResponseEntity::ok)
            .orElse(ResponseEntity.notFound().build());
    }
}
```

### Caching Pattern
```java
@Cacheable(value = "examples", key = "#id")
public Example findById(Long id) {
    return repository.findById(id)
        .orElseThrow(() -> new NotFoundException("Example not found"));
}

@CacheEvict(value = "examples", key = "#id")
public void updateExample(Long id, Example example) {
    // Update logic
}
```

## Monitoring & Observability

### Actuator Endpoints
- Health: `/actuator/health`
- Metrics: `/actuator/prometheus`
- Info: `/actuator/info`

### Prometheus Metrics
- Custom metrics can be added using Micrometer
- Business metrics should be tracked (orders created, inventory levels, etc.)
- Follow naming convention: `application_name_metric_name`

### Documentation
- Monitoring stack documentation in `/monitoring/` directory
- Start with `PROMETHEUS_GRAFANA_ONBOARDING.md` for setup
- Use `QUICK_REFERENCE_CARD.md` for daily operations

## File Organization

### Adding New Features
When adding new features:
1. Create JPA entity in `model/`
2. Create repository interface in `repository/`
3. Create service interface in `service/` and implementation in `service/impl/`
4. Create DTOs in `dto/` if needed
5. Create controller in `controller/`
6. Add database migration in `src/main/resources/db/migration/`
7. Write comprehensive tests

### Documentation
- Update README.md for significant changes
- Add API documentation in `/docs/api-docs/` for new endpoints
- Update monitoring dashboards if adding new metrics

## Troubleshooting Common Issues

### Build Issues
- Clean build: `./gradlew clean build`
- Clear Gradle cache: `rm -rf ~/.gradle/caches/`

### Database Issues
- Check connection in `application.properties`
- Verify MySQL is running: `docker ps`
- Reset database: `./scripts/db-reset.sh`

### Cache Issues
- Restart application to clear in-memory cache
- Check cache configuration in `CacheConfig`

### Test Failures
- Ensure Testcontainers is properly configured
- Check Docker is running for integration tests
- Verify MySQL test container can start

## Security Guidelines

### Dependencies
- Keep dependencies up to date using Dependabot
- Review security advisories regularly
- Use dependency scanning tools

### Code Security
- Never commit secrets or credentials
- Use environment variables for sensitive configuration
- Validate all user input
- Use parameterized queries to prevent SQL injection
- Apply CSRF protection for state-changing operations

### Data Protection
- Audit sensitive operations (already implemented in `audit/` package)
- Log security events (authentication, authorization failures)
- Protect personally identifiable information (PII)

## Performance Considerations

### Caching
- Inventory reads are cached (2-hour TTL)
- Consider caching for frequently accessed data
- Monitor cache hit rates via Actuator metrics

### Database Optimization
- Use appropriate indexes on frequently queried columns
- Consider pagination for large result sets
- Use fetch strategies wisely to avoid N+1 queries
- Monitor query performance via Prometheus

### Concurrency
- Use optimistic or pessimistic locking for concurrent updates
- Consider eventual consistency patterns where appropriate
- Test concurrent access scenarios

## Project-Specific Notes

### Phases
- **Phase 1 (Complete):** Order management, inventory, shopping cart
- **Phase 2 (Complete):** Monitoring stack, documentation
- **Future Phases:** Training materials, advanced operations

### Known Limitations
- HTTP Basic Auth (suitable for demo, not production)
- Single-node deployment (can be scaled horizontally)
- Cache is in-memory (consider Redis for multi-node deployments)

### Important Files to Review
- `README.md` - Project overview and quick start
- `/docs/api-docs/V2_API_DOCUMENTATION.md` - Complete API reference
- `/monitoring/PROMETHEUS_GRAFANA_ONBOARDING.md` - Monitoring setup
- `MASTER_IMPLEMENTATION_CHECKLIST.md` - Project status

## Getting Help

- Check existing documentation in `/docs/` and `/monitoring/` directories
- Review similar implementations in existing controllers/services
- Consult Spring Boot documentation for framework-specific questions
- For monitoring questions, see `/monitoring/QUICK_REFERENCE_CARD.md`
