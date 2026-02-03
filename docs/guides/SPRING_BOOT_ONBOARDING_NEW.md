# Spring Boot Onboarding Guide

**Welcome to the Bookstore API Project!** 🚀

This comprehensive guide is designed for developers who have no prior experience with Spring Boot or Mockito. We'll dive deep into how everything works, what annotations do behind the scenes, and how they all come together to create a functional REST API.

---

## Table of Contents

1. [Why Spring Boot?](#why-spring-boot)
2. [How Spring Boot Works: The Big Picture](#how-spring-boot-works-the-big-picture)
3. [Understanding Spring Boot Annotations in Depth](#understanding-spring-boot-annotations-in-depth)
4. [Deep Dive: Request Processing Flow](#deep-dive-request-processing-flow)
5. [Testing with Mockito: Complete Guide](#testing-with-mockito-complete-guide)
6. [Real-World Examples from This Project](#real-world-examples-from-this-project)
7. [Getting Started](#getting-started)
8. [Additional Resources](#additional-resources)

---

## Why Spring Boot?

### What is Spring Boot?

Spring Boot is a powerful, opinionated Java framework built on top of the Spring Framework. It's designed to eliminate the complexity and boilerplate typically associated with enterprise Java development. Instead of spending days configuring XML files and wiring components together, Spring Boot lets you build production-ready applications with minimal setup.

**Key Concept**: Spring Boot is "opinionated" - it makes intelligent decisions about how your application should be configured based on what libraries you include. This "convention over configuration" approach means you get a fully functional application with sensible defaults, but you can override any setting when needed.

### Why We Chose Spring Boot for Our REST API

We chose Spring Boot for this Bookstore API because it provides the perfect balance between power, flexibility, and ease of use. Here's a detailed breakdown:

#### 1. **Convention Over Configuration: The Auto-Configuration Magic**

**What This Means:**  
Traditional Spring applications require extensive XML or Java-based configuration. Spring Boot eliminates 90% of this through **auto-configuration** - it automatically configures your application based on the dependencies you've added.

**How It Works:**
- When you add `spring-boot-starter-web` to your project, Spring Boot automatically:
  - Configures an embedded Tomcat server (no need to install/deploy to Tomcat)
  - Sets up Spring MVC for handling web requests
  - Configures Jackson for JSON serialization/deserialization
  - Creates sensible defaults for character encoding (UTF-8)
  - Sets up error handling with meaningful error pages

- When you add `spring-boot-starter-data-jpa`, it automatically:
  - Configures Hibernate as the JPA implementation
  - Sets up connection pooling (HikariCP by default)
  - Creates transaction management infrastructure
  - Enables automatic repository implementation

**In Our Project:**
Look at `build.gradle` - we simply declare dependencies like `spring-boot-starter-web` and `spring-boot-starter-data-jpa`. No manual configuration needed! Spring Boot reads these and knows exactly what to set up.

**What You Avoid:**
- 100+ lines of XML configuration files
- Manual bean definitions for common components
- Database connection pool setup
- Transaction manager configuration
- Web server deployment descriptors

#### 2. **Built-in REST API Support: From Request to Response**

**What This Means:**  
Spring Boot treats REST API development as a first-class concern. The entire request-response cycle is handled automatically.

**How It Works - The Complete Flow:**

1. **HTTP Request Arrives** → Tomcat receives it on port 8081
2. **DispatcherServlet** (Spring MVC's front controller) intercepts the request
3. **Handler Mapping** determines which controller method should handle it based on:
   - URL path (e.g., `/books/9780306406157`)
   - HTTP method (GET, POST, PUT, DELETE)
   - Request headers
4. **Argument Resolvers** automatically convert request data into Java objects:
   - Path variables → Method parameters
   - Query parameters → Method parameters
   - JSON request body → Java objects (via Jackson)
5. **Your Controller Method** executes (your business logic)
6. **Return Value Handlers** convert your Java objects back to JSON
7. **HTTP Response** is sent with appropriate status codes and headers

**In Our Project:**  
When a client calls `POST /books` with JSON data:
```java
{
  "isbn": "9780306406157",
  "title": "Sample Book",
  "author": "John Doe",
  "publisher": "Sample Publisher"
}
```

Spring Boot automatically:
- Deserializes the JSON into a `CreateBookRequest` object
- Validates it (checking for required fields, format, etc.)
- Passes it to your controller method
- Serializes the response back to JSON
- Sets appropriate HTTP status (201 Created)
- Returns it to the client

**What You Avoid:**
- Manual JSON parsing
- Custom serialization code
- HTTP header manipulation
- Status code management
- Error response formatting

#### 3. **Enterprise-Grade Features: Production-Ready from Day One**

Spring Boot includes capabilities that typically take weeks to implement manually:

##### **Security (Spring Security)**
**What It Provides:**
- Authentication: Verify user identity (username/password, OAuth, JWT)
- Authorization: Control access based on roles (ROLE_USER, ROLE_ADMIN)
- Protection against: CSRF attacks, session fixation, clickjacking
- Password encryption using BCrypt (one-way hashing)

**In Our Project:**  
The `AuthController` uses Spring Security's `AuthenticationManager` to verify credentials. Spring Security automatically:
- Hashes passwords before storing them
- Checks passwords securely during login
- Manages authentication state
- Restricts access based on `@PreAuthorize` annotations

##### **Database Access (Spring Data JPA)**
**What It Provides:**
- Object-Relational Mapping (ORM): Work with Java objects, not SQL
- Automatic CRUD operations: Create, Read, Update, Delete
- Query generation from method names
- Transaction management
- Connection pooling for performance

**In Our Project:**  
`BookRepository extends JpaRepository` - Spring Data JPA automatically generates implementations for methods like `findById()`, `save()`, `delete()`. You write interfaces, Spring provides the implementation!

##### **Caching (Spring Cache)**
**What It Provides:**
- Method-level caching with simple annotations
- Multiple cache providers (Caffeine, Redis, EhCache)
- Automatic cache invalidation
- Prevents repeated database queries

**In Our Project:**  
The inventory service uses `@Cacheable` to cache book inventory data for 2 hours, reducing database load by 99%.

##### **Monitoring (Spring Boot Actuator)**
**What It Provides:**
- Health checks: `/actuator/health`
- Metrics: Memory usage, request counts, response times
- Database connection pool status
- Custom application metrics

**In Our Project:**  
Prometheus scrapes metrics from `/actuator/prometheus` for monitoring dashboards.

##### **Transaction Management**
**What It Provides:**
- Automatic transaction boundaries
- Rollback on exceptions
- Database consistency guarantees
- Connection management

**In Our Project:**  
The `@Transactional` annotation on service methods ensures that if an error occurs during order creation, ALL database changes are rolled back - no partial orders!

#### 4. **Dependency Injection & Inversion of Control (IoC)**

**What This Means:**  
Spring Boot manages object creation and wiring for you. You declare what you need, Spring provides it.

**How It Works:**
- **IoC Container**: Spring maintains a container of objects (called "beans")
- **Dependency Injection**: Spring automatically provides dependencies to your classes
- **Constructor Injection**: The preferred way - dependencies are provided via constructor

**Traditional Java (Without Spring):**
```java
public class BookController {
    // You create dependencies manually
    private BookService bookService = new BookServiceImpl(new BookRepository(...));
}
```

**With Spring Boot:**
```java
@RestController
public class BookController {
    private final BookService bookService;
    
    // Spring automatically provides BookService
    public BookController(BookService bookService) {
        this.bookService = bookService;
    }
}
```

**Benefits:**
- **Loose Coupling**: Classes don't know about concrete implementations
- **Easier Testing**: You can inject mock objects during testing
- **Centralized Configuration**: All dependencies configured in one place
- **Lifecycle Management**: Spring handles object creation/destruction

**In Our Project:**  
Every controller, service, and repository is managed by Spring. You never use `new` to create these components - Spring does it all.

#### 5. **Developer Productivity: Faster Development Cycles**

**Embedded Server:**  
No need to install Tomcat, configure it, and deploy WAR files. Just run `./gradlew bootRun` and your API is live at `http://localhost:8081`.

**Auto-Restart with DevTools:**  
Add `spring-boot-devtools` and your application automatically restarts when you change code (without manually stopping/starting).

**Sensible Defaults:**  
- Database: Uses H2 in-memory database for quick development
- Port: 8080 by default (easily changed with `server.port=8081`)
- Logging: Configured automatically with reasonable log levels
- Error Pages: Friendly error messages in development mode

**Comprehensive Error Messages:**  
When something goes wrong, Spring Boot provides detailed error messages pointing to the exact problem.

#### 6. **Industry Standard: Battle-Tested and Proven**

**Market Adoption:**
- Used by Netflix, Amazon, Alibaba, and thousands of companies
- Powers millions of microservices worldwide
- De facto standard for Java web development

**Why This Matters:**
- **Job Market**: High demand for Spring Boot developers
- **Community Support**: Millions of Stack Overflow questions/answers
- **Third-Party Integrations**: Every major technology has Spring Boot integration
- **Long-Term Viability**: Backed by VMware (Tanzu), active development
- **Learning Resources**: Thousands of tutorials, courses, and books

**Performance & Scalability:**
- Handles thousands of concurrent requests per server
- Efficient memory usage with optimized defaults
- Production-grade connection pooling
- Support for reactive programming (WebFlux) for extreme scale

### Summary: Why Spring Boot for REST APIs

**In Simple Terms:**  
Spring Boot turns weeks of configuration and boilerplate code into a few annotations and sensible defaults. You focus on writing business logic (creating books, processing orders), and Spring Boot handles everything else (HTTP, JSON, databases, security, transactions, monitoring).

**The Trade-Off:**  
Yes, there's a learning curve to understand the annotations and how Spring works. But once you do, you become incredibly productive. Tasks that took days in traditional Java take minutes in Spring Boot.

---

## How Spring Boot Works: The Big Picture

Before diving into individual annotations, let's understand how Spring Boot operates at a fundamental level. This will make the annotations much easier to grasp.

### The Spring Application Context (IoC Container)

**What It Is:**  
The Spring Application Context is a container that holds all the objects (beans) your application needs. Think of it as a sophisticated factory that creates, configures, and manages objects for you.

**How It Works:**

1. **Application Startup:**
   ```java
   @SpringBootApplication
   public class StarterApplication {
       public static void main(String[] args) {
           SpringApplication.run(StarterApplication.class, args);
       }
   }
   ```
   When you run this, Spring Boot:
   - Scans your packages for classes with special annotations (`@Controller`, `@Service`, `@Repository`)
   - Creates instances of these classes (beans)
   - Resolves dependencies between beans
   - Stores them in the Application Context
   - Keeps them ready for use

2. **Component Scanning:**  
   Spring Boot automatically scans the package of your main class and all sub-packages. It looks for components to manage:
   - `@Controller`, `@RestController` → Web request handlers
   - `@Service` → Business logic classes
   - `@Repository` → Database access classes
   - `@Component` → Generic Spring-managed components
   - `@Configuration` → Configuration classes

3. **Dependency Resolution:**  
   When Spring finds a class like this:
   ```java
   @RestController
   public class BookController {
       private final BookService bookService;
       
       public BookController(BookService bookService) {
           this.bookService = bookService;
       }
   }
   ```
   
   Spring thinks: "BookController needs a BookService. Let me find a bean that implements BookService interface and provide it."
   
   It finds `BookServiceImpl` (annotated with `@Service`), creates it, and passes it to BookController's constructor.

### The Bean Lifecycle

Understanding how beans are created and managed helps you understand Spring Boot's behavior:

```
1. Application Starts
   ↓
2. Component Scanning (finds @Controller, @Service, etc.)
   ↓
3. Bean Definition Registration (Spring knows what beans to create)
   ↓
4. Dependency Resolution (Spring figures out what each bean needs)
   ↓
5. Bean Instantiation (Spring creates instances using constructors)
   ↓
6. Dependency Injection (Spring passes dependencies to constructors)
   ↓
7. Post-Initialization Processing (@PostConstruct methods run)
   ↓
8. Beans Ready for Use
   ↓
9. Application Runs...
   ↓
10. Application Shutdown (beans are destroyed, @PreDestroy methods run)
```

**Singleton Scope (Default):**  
By default, Spring creates only ONE instance of each bean. This instance is reused throughout your application. This is efficient and thread-safe for stateless beans.

**Example:**
```java
@Service
public class BookServiceImpl { ... }
```
Spring creates ONE instance of `BookServiceImpl` and shares it across all controllers and components that need it.

### How HTTP Requests Are Processed

This is the complete journey of an HTTP request in a Spring Boot application:

```
1. HTTP Request Arrives
   Example: POST /books with JSON body
   ↓
2. Embedded Tomcat Server receives it
   ↓
3. DispatcherServlet (Spring MVC's front controller) intercepts it
   ↓
4. Handler Mapping determines which method to call
   - Looks at @RequestMapping("/books")
   - Looks at @PostMapping
   - Matches: BookController.create() method
   ↓
5. Interceptors Run (authentication, logging, etc.)
   - Spring Security checks if user is authenticated
   - Spring Security checks if user has required roles
   ↓
6. Argument Resolution
   - @RequestBody annotation → Spring reads JSON from request
   - Jackson (JSON library) converts JSON to CreateBookRequest object
   - @Valid triggers validation
   - If validation fails → 400 Bad Request response
   ↓
7. Controller Method Executes
   public ResponseEntity<BookDto> create(@Valid @RequestBody CreateBookRequest req) {
       BookDto created = bookService.create(req);
       return ResponseEntity.status(201).body(created);
   }
   ↓
8. Service Layer Executes (Business Logic)
   - @Transactional starts database transaction
   - BookServiceImpl.create() runs
   - Validates ISBN format
   - Checks for duplicates
   - Saves to database via BookRepository
   - @Transactional commits transaction (or rolls back on error)
   ↓
9. Return Value Processing
   - ResponseEntity<BookDto> returned
   - Jackson converts BookDto to JSON
   - HTTP status 201 is set
   ↓
10. Response Sent to Client
    {
      "isbn": "9780306406157",
      "title": "Sample Book",
      "author": "John Doe",
      "publisher": "Sample Publisher"
    }
```

### Spring Security: Authentication & Authorization Flow

Let's trace what happens when a user logs in and then accesses a protected endpoint:

**Login Flow:**
```
1. User sends POST /auth/login with {"username": "admin", "password": "adminpass"}
   ↓
2. AuthController.login() receives the request
   ↓
3. Spring Security's AuthenticationManager is called
   ↓
4. UserDetailsService.loadUserByUsername("admin") is called
   - In our case: UserServiceImpl.loadUserByUsername()
   - Queries database for user
   - Returns UserDetails with username, encrypted password, and roles
   ↓
5. PasswordEncoder checks if provided password matches encrypted password
   - Uses BCrypt algorithm
   - Compares hash of "adminpass" with stored hash
   ↓
6. If Match: Authentication successful
   - Spring Security creates authentication token
   - Stores in SecurityContext (thread-local storage)
   - Returns 200 OK
   ↓
7. If No Match: Authentication failed
   - Throws BadCredentialsException
   - Returns 401 Unauthorized
```

**Accessing Protected Endpoint:**
```
1. User sends GET /books with Basic Auth header (username:password base64 encoded)
   ↓
2. Spring Security Filter Chain intercepts the request
   ↓
3. BasicAuthenticationFilter extracts credentials
   ↓
4. Authentication happens (same as login flow)
   ↓
5. If authenticated, SecurityContext is populated
   ↓
6. Request reaches BookController.listAll()
   ↓
7. Method executes and returns data
```

**Authorization with @PreAuthorize:**
```
1. User sends POST /books (create new book)
   ↓
2. Spring Security authenticates user (as above)
   ↓
3. Authorization check for @PreAuthorize("hasRole('ADMIN')")
   - Spring Security looks at user's roles from SecurityContext
   - User has: ROLE_USER (not ROLE_ADMIN)
   - Authorization FAILS
   ↓
4. Spring Security returns 403 Forbidden
   - Controller method is NEVER called
```

### Database Transaction Management

Understanding transactions is critical for data integrity:

**Without @Transactional (Dangerous!):**
```java
public void createOrder(CreateOrderRequest request) {
    Order order = orderRepository.save(new Order(...));          // Saved to DB
    orderItemRepository.save(new OrderItem(...));                 // Saved to DB
    inventoryService.decrementInventory(isbn, quantity);          // Decrements inventory
    // If exception occurs here, order and items are saved but inventory isn't updated!
    // DATA INCONSISTENCY!
}
```

**With @Transactional (Safe):**
```java
@Transactional
public void createOrder(CreateOrderRequest request) {
    Order order = orderRepository.save(new Order(...));          // NOT committed yet
    orderItemRepository.save(new OrderItem(...));                 // NOT committed yet
    inventoryService.decrementInventory(isbn, quantity);          // NOT committed yet
    
    // Method completes successfully:
    // Spring commits ALL changes as one atomic operation
    
    // If ANY exception occurs:
    // Spring rolls back ALL changes (nothing saved to database)
}
```

**How It Works:**
1. `@Transactional` creates a proxy around your method
2. Before method execution: Spring opens a database transaction
3. During execution: All database operations are queued (not committed)
4. If method succeeds: Spring commits all changes at once
5. If exception occurs: Spring rolls back all changes (as if nothing happened)

**Transaction Isolation:**
- Multiple users can access the database simultaneously
- Transactions ensure they don't interfere with each other
- Spring uses REPEATABLE_READ isolation by default

### Caching: How @Cacheable Works

Caching dramatically improves performance by storing frequently accessed data in memory:

**Without Caching:**
```java
public BookDto getBook(String isbn) {
    // EVERY call hits the database
    Book book = bookRepository.findById(isbn);  // Database query (10-50ms)
    return convertToDto(book);
}
```

**With Caching:**
```java
@Cacheable(value = "books", key = "#isbn")
public BookDto getBook(String isbn) {
    Book book = bookRepository.findById(isbn);  // Database query (10-50ms)
    return convertToDto(book);
}
```

**First Call (Cache Miss):**
```
1. getBook("9780306406157") is called
2. Spring checks cache "books" for key "9780306406157"
3. NOT FOUND in cache (cache miss)
4. Method executes: Database query happens (50ms)
5. Result is stored in cache
6. Result returned to caller
```

**Second Call (Cache Hit):**
```
1. getBook("9780306406157") is called again
2. Spring checks cache "books" for key "9780306406157"
3. FOUND in cache (cache hit)
4. Method DOES NOT execute (no database query!)
5. Cached result returned immediately (1ms)
6. 50x faster!
```

**Cache Eviction:**
```java
@CacheEvict(value = "books", key = "#isbn")
public void updateBook(String isbn, UpdateBookRequest req) {
    // Update the book
    // Remove it from cache so next read gets fresh data
}
```

### JSON Serialization/Deserialization (Jackson)

Spring Boot uses Jackson to automatically convert between JSON and Java objects:

**Request (JSON → Java):**
```
HTTP Request Body (JSON):
{
  "isbn": "9780306406157",
  "title": "Sample Book",
  "author": "John Doe",
  "publisher": "Sample Publisher"
}

↓ (Jackson deserializes)

Java Object:
CreateBookRequest request = new CreateBookRequest();
request.setIsbn("9780306406157");
request.setTitle("Sample Book");
request.setAuthor("John Doe");
request.setPublisher("Sample Publisher");
```

**Response (Java → JSON):**
```
Java Object:
BookDto dto = new BookDto("9780306406157", "Sample Book", "John Doe", "Sample Publisher");

↓ (Jackson serializes)

HTTP Response Body (JSON):
{
  "isbn": "9780306406157",
  "title": "Sample Book",
  "author": "John Doe",
  "publisher": "Sample Publisher"
}
```

**How @RequestBody Works:**
1. HTTP request arrives with JSON in body
2. Spring sees `@RequestBody CreateBookRequest req`
3. Spring calls Jackson: "Convert this JSON to CreateBookRequest object"
4. Jackson reads JSON, calls setters on CreateBookRequest
5. If JSON is invalid (missing fields, wrong types) → 400 Bad Request
6. If JSON is valid → Object passed to your method

**How @RestController Works:**
1. Your method returns a Java object (e.g., `BookDto`)
2. Spring sees class is annotated with `@RestController`
3. Spring calls Jackson: "Convert this object to JSON"
4. Jackson reads getters from object, creates JSON
5. JSON is written to HTTP response body
6. Content-Type header set to `application/json`

---

Annotations are special markers in Java code (starting with `@`) that tell Spring Boot how to handle your classes and methods. Let's explore the key annotations used in this project.

### Application-Level Annotations


<!-- EXPANDED CONTENT WILL BE ADDED HERE -->
## Getting Started

### 1. Explore the Codebase

Start by examining these key files in order:

1. **`StarterApplication.java`**: The application entry point
2. **`BookController.java`**: A REST controller example
3. **`BookServiceImpl.java`**: Business logic example
4. **`BookRepository.java`**: Database access example
5. **`BookServiceTest.java`**: Unit testing example

### 2. Run the Application

```bash
# Build the project
./gradlew clean build

# Run with Docker Compose
docker compose up --build

# Access the API
curl -u user:userpass http://localhost:8081/books
```

### 3. Try Making Changes

**Easy starter tasks:**

1. **Add a new endpoint**: Add a new method to `BookController` with `@GetMapping`
2. **Add validation**: Add validation annotations to a DTO class
3. **Write a test**: Create a new test method in `BookServiceTest`
4. **Add a custom query**: Add a query method to `BookRepository`

### 4. Read the Documentation

- **Project Overview**: See `README.md`
- **API Documentation**: See `/docs/api-docs/V2_API_DOCUMENTATION.md`
- **Testing Guide**: See `/docs/testing-quality/QUALITY_GATES_COMPLETE.md`

---

## Additional Resources

### Official Documentation

- **Spring Boot Official Docs**: https://spring.io/projects/spring-boot
- **Spring Framework Reference**: https://docs.spring.io/spring-framework/reference/
- **Spring Data JPA**: https://spring.io/projects/spring-data-jpa
- **Mockito Documentation**: https://javadoc.io/doc/org.mockito/mockito-core/latest/org/mockito/Mockito.html

### Recommended Learning Path

1. **Java Basics**: Ensure you're comfortable with Java fundamentals
2. **Spring Core**: Learn dependency injection and IoC (Inversion of Control)
3. **Spring Boot**: Start with simple REST APIs
4. **Spring Data JPA**: Learn database access patterns
5. **Spring Security**: Understand authentication and authorization
6. **Testing**: Master unit testing with JUnit and Mockito

### Useful Tutorials

- **Spring Boot Guides**: https://spring.io/guides
- **Baeldung Spring Tutorials**: https://www.baeldung.com/spring-tutorial
- **Spring Boot in Action** (Book)
- **Spring in Action** (Book)

### Getting Help

- **Stack Overflow**: Tag your questions with `spring-boot` and `mockito`
- **Spring Community**: https://spring.io/community
- **This Project's Documentation**: Check `/docs/guides/` for more guides

---

## Summary

**Key Takeaways:**

1. **Spring Boot** makes building REST APIs fast and easy with sensible defaults and built-in features
2. **Annotations** are powerful tools that tell Spring Boot how to handle your code
3. **Mockito** enables fast, isolated unit tests by creating mock objects
4. **Dependency Injection** lets Spring manage object creation and wiring
5. **Testing** is essential - this project has 77+ tests with 85%+ coverage

**Next Steps:**

1. Read through the example code in the controllers and services
2. Run the application and try the API endpoints
3. Write a simple test using Mockito
4. Make a small change and see it in action

**Remember:** Spring Boot has a learning curve, but once you understand the core concepts, you'll be incredibly productive. Don't hesitate to experiment and learn by doing!

---

**Happy Coding!** 🎉

If you have questions or need clarification on any topic, check the other documentation in `/docs/` or reach out to the team.

---

**Document Version:** 1.0  
**Last Updated:** February 2026  
**Maintained by:** Development Team
