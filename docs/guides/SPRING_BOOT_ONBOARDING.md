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

1. **HTTP Request Arrives** → Tomcat receives it on port 7100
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
No need to install Tomcat, configure it, and deploy WAR files. Just run `./gradlew bootRun` and your API is live at `http://localhost:7100`.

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


---

## Understanding Spring Boot Annotations in Depth

Annotations are the backbone of Spring Boot. They're special markers (starting with `@`) that provide metadata to Spring about how to handle classes, methods, and fields. This section provides the MOST COMPREHENSIVE explanation of each annotation - not just what they do, but how they work internally, complete request flows, real examples from this codebase, and what happens if you don't use them.

### Core Concept: Annotations Drive Everything

**Key Insight**: Annotations aren't just documentation - they're instructions that cause Spring to generate code, create proxies, intercept methods, and add behavior at runtime.

**Processing happens through:**
1. **Component Scanning** (startup): Finds @Controller, @Service, @Repository, @Component
2. **Bean Registration** (startup): Creates instances, stores in Application Context
3. **Proxy Creation** (startup): For @Transactional, @Cacheable, @PreAuthorize
4. **Runtime Interception**: Proxies intercept method calls, add functionality

---

## @SpringBootApplication - The Master Switch

**Location:** `StarterApplication.java`

### What It Does - Complete Explanation

This is a **meta-annotation** combining:
- `@Configuration`: Makes class a source of bean definitions
- `@EnableAutoConfiguration`: Triggers auto-configuration based on classpath
- `@ComponentScan`: Scans for components from this package downward

### How It Works: The Complete 11-Phase Startup Sequence

```
Phase 1: JVM & Bootstrap (0-100ms)
- main() executes
- SpringApplication.run() called
- Banner printed
- ApplicationContext type determined: Web

Phase 2: Environment Prep (100-200ms)
- Load application.properties
- Process environment variables
- Process command-line args
- Build property hierarchy

Phase 3: Component Scanning (200-500ms)
- Scan from com.springboot.starter downward
- Find @Controller, @Service, @Repository
- Create bean definitions
- Map dependencies

Phase 4: Auto-Configuration (300-800ms)
- Check classpath
- spring-boot-starter-web → Configure Tomcat, Spring MVC, Jackson
- spring-boot-starter-data-jpa → Configure Hibernate, connection pool
- spring-boot-starter-security → Configure filters, authentication

Phase 5: Bean Ordering (50-100ms)
- Build dependency graph
- Topological sort for creation order

Phase 6: Instantiation (200-500ms)
- Create beans in dependency order
- Inject dependencies via constructors

Phase 7: Post-Processing (100-300ms)
- Create proxies for @Transactional
- Create proxies for @Cacheable
- Create proxies for @PreAuthorize

Phase 8: Web Server Start (200-500ms)
- Start Tomcat on port 7100
- Register DispatcherServlet
- Register Security filters
- Register request mappings

Phase 9: Ready
- ApplicationReadyEvent fired
- "Started in X seconds" logged

TOTAL: 1-3 seconds
```

### Real Example from Our Codebase

```java
@SpringBootApplication
public class StarterApplication {
    public static void main(String[] args) {
        SpringApplication.run(StarterApplication.class, args);
    }
}
```

This 7-line class gives us:
- Web server on 8081
- 5+ REST endpoints
- Database connection pool
- Security framework
- Transaction management
- JSON serialization
- Input validation
- Error handling

### What Happens Without It

You'd need 400+ lines of XML:
- web.xml (60 lines)
- applicationContext.xml (150 lines)
- spring-mvc.xml (100 lines)
- security-context.xml (100 lines)
Plus manual Tomcat installation

### Common Pitfalls

❌ Wrong package structure - components not found
❌ Multiple @SpringBootApplication classes - conflicts
❌ Excluding required auto-configurations

✅ Keep one @SpringBootApplication
✅ All components in sub-packages
✅ Trust auto-configuration

---

## @RestController - REST API Handler

**Location:** `BookController.java`, `AuthController.java`

### What It Does - Complete Explanation

Combines `@Controller` + `@ResponseBody`:
- Marks class as web request handler
- Automatically serializes return values to JSON

### How It Works: Complete HTTP Request Flow

```
Example: GET /books?page=0&size=20

Step 1: Network (0ms)
- TCP connection to port 7100
- HTTP request received

Step 2: Tomcat (1-2ms)
- Connector receives request
- Creates HttpServletRequest/Response

Step 3: Security Filters (2-10ms)
- BasicAuthenticationFilter extracts credentials
- Authenticates user
- Stores in SecurityContext

Step 4: DispatcherServlet (10-12ms)
- Receives request
- Path: /books, Method: GET

Step 5: Handler Mapping (12-14ms)
- Finds matching method
- GET /books → BookController.listAll()

Step 6: Argument Resolution (16-20ms)
- Query params: page=0, size=20
- Creates Pageable object

Step 7: Method Execution (20-80ms)
- listAll(pageable) called
- Service layer executes
- Database query runs
- Results returned

Step 8: JSON Serialization (80-100ms)
- Jackson converts objects to JSON
- @RestController triggers automatic serialization

Step 9: Response (100-110ms)
- Status: 200 OK
- Content-Type: application/json
- Body: JSON string

Total: ~110ms
```

### Real Example

```java
@RestController
@RequestMapping("/books")
public class BookController {
    private final BookService bookService;
    
    public BookController(BookService bookService) {
        this.bookService = bookService;
    }
    
    @GetMapping
    public ResponseEntity<?> listAll(Pageable pageable) {
        var page = bookService.listAll(pageable);
        Map<String, Object> body = new HashMap<>();
        body.put("content", page.getContent());
        body.put("page", Map.of(
            "size", page.getSize(),
            "totalElements", page.getTotalElements()
        ));
        return ResponseEntity.ok(body);  // ← Auto JSON!
    }
}
```

### What Happens Without It

- Class not recognized as controller
- Endpoints not registered
- 404 Not Found
- No JSON conversion

---

## @GetMapping, @PostMapping, @PutMapping, @DeleteMapping

### HTTP Method Mappings

**Location:** Throughout `BookController.java`

### What They Do

Map HTTP methods to Java methods:
- `@GetMapping`: HTTP GET (retrieve data)
- `@PostMapping`: HTTP POST (create data)
- `@PutMapping`: HTTP PUT (update data)
- `@DeleteMapping`: HTTP DELETE (delete data)

### RESTful Semantics

```java
@GetMapping          // GET /books - List books (safe, idempotent)
@GetMapping("/{isbn}") // GET /books/123 - Get one book
@PostMapping         // POST /books - Create book (not idempotent)
@PutMapping("/{isbn}") // PUT /books/123 - Update book (idempotent)
@DeleteMapping("/{isbn}") // DELETE /books/123 - Delete book (idempotent)
```

### Real Example - Complete POST Flow

```java
@PostMapping
@PreAuthorize("hasRole('ADMIN')")
public ResponseEntity<BookDto> create(@Valid @RequestBody CreateBookRequest req) {
    BookDto created = bookService.create(req);
    return ResponseEntity.status(201).body(created);
}
```

**What happens:**
1. Client sends: POST /books with JSON body
2. Security checks: User has ROLE_ADMIN?
3. JSON deserialization: CreateBookRequest object created
4. Validation: @Valid triggers field validation
5. Method executes: bookService.create(req)
6. Transaction: @Transactional wraps database operations
7. JSON serialization: BookDto → JSON
8. Response: 201 Created with JSON body

---

## @PathVariable - URL Parameter Extraction

**Location:** `BookController.update()`, `BookController.delete()`

### What It Does

Extracts values from URL path segments.

### Example

```java
@PutMapping("/{isbn}")
public BookDto update(@PathVariable String isbn, 
                     @Valid @RequestBody UpdateBookRequest req) {
    return bookService.update(isbn, req);
}

// PUT /books/9780306406157
// isbn = "9780306406157"
```

### How It Works

```
1. Request: PUT /books/9780306406157
2. Pattern match: /books/{isbn}
3. Extract: isbn = "9780306406157"
4. Type conversion: String (no conversion needed)
5. Pass to method parameter
```

### Type Conversion

```java
@GetMapping("/users/{userId}")
public User getUser(@PathVariable Long userId) {
    // GET /users/42 → userId = 42L (String→Long)
}

@GetMapping("/sessions/{sessionId}")
public Session get(@PathVariable UUID sessionId) {
    // Automatic UUID parsing
}
```

### Multiple Path Variables

```java
@GetMapping("/books/{isbn}/reviews/{reviewId}")
public Review getReview(@PathVariable String isbn,
                       @PathVariable Long reviewId) {
    // GET /books/9780306406157/reviews/5
    // isbn = "9780306406157", reviewId = 5L
}
```

---

## @RequestParam - Query Parameter Extraction

**Location:** `BookController.search()`

### What It Does

Extracts values from query string (`?key=value`).

### Example

```java
@GetMapping("/search")
public ResponseEntity<?> search(
        @RequestParam Optional<String> title,
        @RequestParam Optional<String> author,
        @RequestParam Optional<String> publisher,
        Pageable pageable) {
    var page = bookService.search(title, author, publisher, pageable);
    return ResponseEntity.ok(page);
}

// GET /books/search?title=Java&author=Smith&page=0&size=20
// title = Optional["Java"]
// author = Optional["Smith"]
// page/size → Pageable object
```

### Optional vs Required

```java
// Required (default)
@RequestParam String title
// GET /books?title=Java ✓
// GET /books → 400 Bad Request (missing required parameter)

// Optional
@RequestParam(required = false) String title
// GET /books?title=Java → title = "Java"
// GET /books → title = null

// Optional with default
@RequestParam(defaultValue = "10") int size
// GET /books?size=20 → size = 20
// GET /books → size = 10 (default)

// Using Optional<T>
@RequestParam Optional<String> title
// GET /books?title=Java → Optional["Java"]
// GET /books → Optional.empty()
```

---

## @RequestBody - HTTP Body Deserialization

**Location:** `BookController.create()`, `AuthController.login()`

### What It Does

Converts JSON/XML in HTTP request body to Java object.

### Example

```java
@PostMapping
public ResponseEntity<BookDto> create(@Valid @RequestBody CreateBookRequest req) {
    BookDto created = bookService.create(req);
    return ResponseEntity.status(201).body(created);
}
```

### How It Works - Complete Flow

```
Client sends:
POST /books
Content-Type: application/json
{
  "isbn": "9780306406157",
  "title": "Moby Dick",
  "author": "Herman Melville",
  "publisher": "Penguin"
}

↓

Spring Processing:
1. Sees @RequestBody CreateBookRequest req
2. Reads Content-Type: application/json
3. Selects HttpMessageConverter: MappingJackson2HttpMessageConverter
4. Jackson reads JSON from request InputStream
5. Jackson creates: new CreateBookRequest()
6. Jackson calls setters:
   - setIsbn("9780306406157")
   - setTitle("Moby Dick")
   - setAuthor("Herman Melville")
   - setPublisher("Penguin")
7. Object ready for use

↓

If JSON invalid:
- HttpMessageNotReadableException
- Returns 400 Bad Request
```

### With @Valid - Validation Integration

```java
@PostMapping
public ResponseEntity<BookDto> create(@Valid @RequestBody CreateBookRequest req) {
    // @Valid triggers validation BEFORE method executes
}
```

**CreateBookRequest class:**
```java
public class CreateBookRequest {
    @NotBlank(message = "ISBN is required")
    private String isbn;
    
    @NotBlank(message = "Title is required")
    @Size(max = 255)
    private String title;
    
    @NotBlank
    private String author;
    
    @NotBlank
    private String publisher;
}
```

**Validation flow:**
```
1. JSON deserialized to CreateBookRequest object
2. @Valid triggers validation
3. Checks @NotBlank on isbn → Pass ✓
4. Checks @NotBlank on title → Pass ✓
5. Checks @Size(max=255) on title → Pass ✓
6. All validations pass → Method executes

If validation fails:
- MethodArgumentNotValidException thrown
- Returns 400 Bad Request
- Response body contains validation errors:
  {
    "timestamp": "2025-02-10T10:30:00",
    "status": 400,
    "error": "Bad Request",
    "errors": [
      {"field": "isbn", "message": "ISBN is required"}
    ]
  }
```

---

## @Service - Business Logic Layer

**Location:** `BookServiceImpl.java`, `UserServiceImpl.java`

### What It Does

- Marks class as service component (business logic)
- Makes it a Spring-managed bean (singleton by default)
- Available for dependency injection

### Example

```java
@Service
@Transactional
public class BookServiceImpl implements BookService {
    
    private final BookRepository bookRepository;
    
    public BookServiceImpl(BookRepository bookRepository) {
        this.bookRepository = bookRepository;
    }
    
    @Override
    public BookDto create(CreateBookRequest req) {
        String isbn = IsbnUtils.normalize(req.getIsbn());
        if (!IsbnUtils.isValidIsbn13(isbn)) {
            throw new BadRequestException("Invalid ISBN-13");
        }
        if (bookRepository.existsById(isbn)) {
            throw new ConflictException("ISBN already exists");
        }
        Book book = new Book(isbn, req.getTitle(), req.getAuthor(), req.getPublisher());
        book = bookRepository.save(book);
        return new BookDto(book.getIsbn(), book.getTitle(), book.getAuthor(), book.getPublisher());
    }
}
```

### Bean Lifecycle

```
1. Component scanning finds @Service class
2. Bean definition registered: bookServiceImpl
3. Dependencies identified: BookRepository
4. Instance created: new BookServiceImpl(bookRepository)
5. @Transactional proxy created (wraps instance)
6. Bean stored in Application Context
7. Available for injection into controllers
```

---

## @Transactional - Database Transaction Management

**Location:** `BookServiceImpl.java`, `OrderServiceImpl.java`

### What It Does - Critical for Data Integrity

Wraps methods in database transactions:
- Begins transaction before method
- Commits if successful
- Rolls back if exception occurs

### Example

```java
@Service
@Transactional  // All methods transactional by default
public class BookServiceImpl {
    
    @Override
    @Transactional(readOnly = true)  // Optimized for reads
    public Page<BookDto> listAll(Pageable pageable) {
        return bookRepository.findAll(pageable)
            .map(b -> new BookDto(...));
    }
    
    @Override
    public BookDto create(CreateBookRequest req) {
        // This runs in a transaction
        // If ANY exception → rollback
        String isbn = normalize(req.getIsbn());
        validateIsbn(isbn);  // May throw exception
        checkDuplicates(isbn);  // May throw exception
        Book book = bookRepository.save(new Book(...));  // DB write
        return toDto(book);
    }
}
```

### How It Works - The Proxy Pattern

```
Without @Transactional:
Client → BookServiceImpl.create() → Database

With @Transactional:
Client → TransactionProxy.create() → BookServiceImpl.create() → Database
         ↑                                                      
         Intercepts call, manages transaction

Sequence:
1. Client calls: bookService.create(req)
2. Proxy intercepts the call
3. Proxy begins transaction: conn.setAutoCommit(false)
4. Proxy calls real method: bookServiceImpl.create(req)
5. Method executes (may throw exception)
6a. If success: Proxy commits: conn.commit()
6b. If exception: Proxy rollbacks: conn.rollback()
7. Proxy returns result or rethrows exception
```

### Critical Example: Order Creation

```java
@Transactional
public OrderDto createOrder(Long userId, CreateOrderRequest req) {
    // Step 1: Create order
    Order order = new Order(userId, BigDecimal.ZERO);
    
    // Step 2: Add items
    for (OrderLineItem item : req.getItems()) {
        Book book = bookRepository.findById(item.getBookIsbn())
            .orElseThrow(() -> new NotFoundException("Book not found"));
        
        OrderItem orderItem = new OrderItem(item.getBookIsbn(), 
                                            item.getQuantity(), 
                                            book.getPrice());
        order.addItem(orderItem);
        
        // Step 3: Decrement inventory
        inventoryService.decrementInventory(item.getBookIsbn(), item.getQuantity());
    }
    
    // Step 4: Save order
    order = orderRepository.save(order);
    
    // If ANY step fails → ALL changes are rolled back!
    // No partial orders, no inventory inconsistencies
    
    return toDto(order);
}
```

**Without @Transactional (DANGEROUS):**
```java
public OrderDto createOrder(Long userId, CreateOrderRequest req) {
    Order order = orderRepository.save(new Order(...));  // ✓ Saved
    OrderItem item = new OrderItem(...);
    order.addItem(item);                                  // ✓ Added
    inventoryService.decrementInventory(isbn, qty);       // ✓ Decremented
    // Exception occurs here!
    orderRepository.save(order);                          // ✗ NOT SAVED
    
    // Result: Order saved, inventory decremented, but items NOT saved
    // DATA INCONSISTENCY!
}
```

**With @Transactional (SAFE):**
```java
@Transactional
public OrderDto createOrder(Long userId, CreateOrderRequest req) {
    Order order = orderRepository.save(new Order(...));  // Not committed yet
    OrderItem item = new OrderItem(...);
    order.addItem(item);                                  // Not committed yet
    inventoryService.decrementInventory(isbn, qty);       // Not committed yet
    // Exception occurs here!
    // @Transactional ROLLS BACK all changes
    // Nothing saved to database
    // DATA INTEGRITY MAINTAINED!
}
```

---

## @Repository - Data Access Layer

**Location:** `BookRepository.java`

### What It Does

- Marks interface as repository (data access)
- Spring Data JPA auto-implements the interface
- No code needed - Spring generates implementation

### Example

```java
public interface BookRepository extends JpaRepository<Book, String>, 
                                       JpaSpecificationExecutor<Book> {
    // That's it! Spring implements everything:
    // - findAll()
    // - findById(id)
    // - save(entity)
    // - delete(entity)
    // - existsById(id)
    // - count()
    // Plus dynamic query support via JpaSpecificationExecutor
}
```

### How Spring Implements It

```
1. Spring Data JPA scans for interfaces extending JpaRepository
2. For each interface:
   - Creates dynamic proxy using Java Proxy API
   - Proxy implements all methods
   - findById(id) → entityManager.find(Book.class, id)
   - save(entity) → entityManager.persist(entity) or merge(entity)
   - delete(entity) → entityManager.remove(entity)
3. Proxy registered as bean: bookRepository
```

### Generated SQL Examples

```java
bookRepository.findAll()
→ SELECT b.isbn, b.title, b.author, b.publisher FROM book b

bookRepository.findById("9780306406157")
→ SELECT b.isbn, b.title, b.author, b.publisher FROM book b WHERE b.isbn = ?

bookRepository.save(book)
→ INSERT INTO book (isbn, title, author, publisher) VALUES (?, ?, ?, ?)
   or UPDATE book SET title=?, author=?, publisher=? WHERE isbn=?

bookRepository.delete(book)
→ DELETE FROM book WHERE isbn = ?

bookRepository.existsById("9780306406157")
→ SELECT COUNT(b) FROM book b WHERE b.isbn = ?
```

---

## @PreAuthorize - Method-Level Security

**Location:** `BookController.create()`, `update()`, `delete()`

### What It Does

Restricts method access based on user roles/permissions.

### Example

```java
@PostMapping
@PreAuthorize("hasRole('ADMIN')")  // Only ADMINs can create books
public ResponseEntity<BookDto> create(@Valid @RequestBody CreateBookRequest req) {
    BookDto created = bookService.create(req);
    return ResponseEntity.status(201).body(created);
}
```

### How It Works - The Security Check Flow

```
Client sends: POST /books (authenticated as user with ROLE_USER)

Step 1: Security Filter Chain
- BasicAuthenticationFilter authenticates user
- SecurityContext populated:
  * Principal: username="user"
  * Authorities: [ROLE_USER]

Step 2: Request reaches Controller
- DispatcherServlet finds method: create()
- Sees @PreAuthorize("hasRole('ADMIN')")

Step 3: MethodSecurityInterceptor (Proxy)
- Intercepts method call BEFORE execution
- Evaluates expression: hasRole('ADMIN')
- Checks SecurityContext authorities: [ROLE_USER]
- ROLE_ADMIN not found!
- Authorization FAILS

Step 4: Access Denied
- Throws AccessDeniedException
- Spring Security catches it
- Returns 403 Forbidden
- Method NEVER EXECUTES

Client receives: 403 Forbidden
```

**With ADMIN role:**
```
SecurityContext: [ROLE_ADMIN]
↓
hasRole('ADMIN') → TRUE ✓
↓
Method executes
↓
Book created
↓
Returns 201 Created
```

### Security Expressions

```java
@PreAuthorize("hasRole('ADMIN')")
// User must have ROLE_ADMIN

@PreAuthorize("hasRole('USER')")
// User must have ROLE_USER

@PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
// User must have ROLE_ADMIN OR ROLE_MANAGER

@PreAuthorize("isAuthenticated()")
// User must be logged in (any role)

@PreAuthorize("hasRole('ADMIN') and #userId == principal.id")
// User must be ADMIN AND userId must match authenticated user's ID

@PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
// User must have ROLE_USER OR ROLE_ADMIN
```

---

## @Cacheable & @CacheEvict - Caching

**Location:** Used in `InventoryServiceImpl` (caching inventory lookups)

### What @Cacheable Does

Caches method result - subsequent calls return cached value without executing method.

### Example

```java
@Cacheable(value = "books", key = "#isbn")
public BookDto getBook(String isbn) {
    // This only executes on cache miss
    Book book = bookRepository.findById(isbn)
        .orElseThrow(() -> new NotFoundException("Book not found"));
    return toDto(book);
}
```

### How It Works

```
First Call (Cache Miss):
1. getBook("9780306406157") called
2. CacheInterceptor checks cache "books" for key "9780306406157"
3. NOT FOUND → cache miss
4. Method executes → Database query (50ms)
5. Result stored in cache: books["9780306406157"] = BookDto(...)
6. Result returned

Second Call (Cache Hit):
1. getBook("9780306406157") called again
2. CacheInterceptor checks cache "books" for key "9780306406157"
3. FOUND → cache hit!
4. Method DOES NOT execute (no database query!)
5. Cached result returned immediately (1ms)
6. 50x faster!
```

### @CacheEvict - Removing Stale Data

```java
@CacheEvict(value = "books", key = "#isbn")
public BookDto update(String isbn, UpdateBookRequest req) {
    Book book = bookRepository.findById(isbn)
        .orElseThrow(() -> new NotFoundException("Book not found"));
    book.setTitle(req.getTitle());
    book.setAuthor(req.getAuthor());
    book.setPublisher(req.getPublisher());
    book = bookRepository.save(book);
    
    // After method completes, cache entry is evicted
    // Next getBook(isbn) will hit database for fresh data
    
    return toDto(book);
}
```

---

## Validation Annotations

**Location:** DTOs like `CreateBookRequest`, `RegisterRequest`

### Common Validation Annotations

```java
public class CreateBookRequest {
    
    @NotBlank(message = "ISBN is required")
    private String isbn;
    
    @NotBlank(message = "Title is required")
    @Size(max = 255, message = "Title must not exceed 255 characters")
    private String title;
    
    @NotNull
    @DecimalMin(value = "0.0", inclusive = false)
    private BigDecimal price;
    
    @Email(message = "Invalid email format")
    private String contactEmail;
    
    @Pattern(regexp = "^[0-9]{10,13}$", message = "Invalid ISBN format")
    private String isbnPattern;
}
```

### How Validation Works

```
POST /books with JSON body

Step 1: JSON Deserialization
- @RequestBody creates CreateBookRequest object

Step 2: @Valid Triggers Validation
- Bean Validation framework activated
- Each field validated against annotations

Step 3: Validation Checks
@NotBlank on isbn:
- Check if null → FAIL
- Check if empty → FAIL
- Check if whitespace only → FAIL
- Value: "9780306406157" → PASS ✓

@Size(max=255) on title:
- Length: 10 characters
- Max: 255
- 10 <= 255 → PASS ✓

@DecimalMin("0.0") on price:
- Value: 19.99
- 19.99 > 0.0 → PASS ✓

Step 4a: All Pass
- Method executes normally

Step 4b: Any Fail
- MethodArgumentNotValidException thrown
- Returns 400 Bad Request with error details
```

---

## Deep Dive: Complete Request Processing Flow

Let's trace a COMPLETE request through the entire stack, from network to database and back.

### Scenario: Create a Book (POST /books)

```
═══════════════════════════════════════════════════════════════════
CLIENT REQUEST
═══════════════════════════════════════════════════════════════════
POST http://localhost:7100/books HTTP/1.1
Host: localhost:7100
Content-Type: application/json
Authorization: Basic YWRtaW46YWRtaW5wYXNz
Content-Length: 156

{
  "isbn": "9780306406157",
  "title": "Moby Dick",
  "author": "Herman Melville",
  "publisher": "Penguin Books"
}

═══════════════════════════════════════════════════════════════════
SERVER PROCESSING (Complete Trace)
═══════════════════════════════════════════════════════════════════

[0ms] TCP Connection Established
- Client connects to 127.0.0.1:8081
- TCP 3-way handshake complete

[1ms] HTTP Request Received by Tomcat
- Tomcat Connector parses HTTP request
- Creates HttpServletRequest object
- Creates HttpServletResponse object

[2ms] Spring Security Filter Chain Begins
Filter 1: SecurityContextPersistenceFilter
- Retrieves SecurityContext from session (if exists)
- Creates empty SecurityContext

Filter 2: BasicAuthenticationFilter
- Extracts Authorization header
- Base64 decodes: "admin:adminpass"
- Calls AuthenticationManager.authenticate()

[3ms] Authentication Process
- DaoAuthenticationProvider.authenticate() called
- UserDetailsService.loadUserByUsername("admin") called
- UserServiceImpl.loadUserByUsername() executes:
  → SELECT * FROM users WHERE username = 'admin'
  → User found: id=1, username=admin, password=$2a$10$...(bcrypt hash)
  → Roles: ROLE_ADMIN
- PasswordEncoder.matches("adminpass", storedHash)
  → BCrypt comparison (50-100ms typically)
  → Match: TRUE ✓

[105ms] Authentication Success
- UsernamePasswordAuthenticationToken created
- Principal: User(username=admin, roles=[ROLE_ADMIN])
- Stored in SecurityContext

Filter 3-6: Continue through remaining security filters
- All pass

[110ms] DispatcherServlet Receives Request
- URL: /books
- Method: POST
- Content-Type: application/json
- Principal: admin (ROLE_ADMIN)

[111ms] Handler Mapping
- RequestMappingHandlerMapping consulted
- Searches for: POST /books
- Match found: BookController.create(CreateBookRequest)

[112ms] Authorization Check (@PreAuthorize)
- Method has: @PreAuthorize("hasRole('ADMIN')")
- MethodSecurityInterceptor intercepts
- Evaluates: hasRole('ADMIN')
- User roles: [ROLE_ADMIN]
- ROLE_ADMIN present → Authorization PASS ✓

[115ms] Argument Resolution
- Parameter: @Valid @RequestBody CreateBookRequest req
- Content-Type: application/json
- HttpMessageConverter: MappingJackson2HttpMessageConverter

[116ms] JSON Deserialization
- Jackson reads request body InputStream
- Creates: new CreateBookRequest()
- Maps fields:
  * isbn: "9780306406157"
  * title: "Moby Dick"
  * author: "Herman Melville"
  * publisher: "Penguin Books"

[118ms] Validation (@Valid)
- Bean Validation triggered
- Validates @NotBlank on isbn → PASS ✓
- Validates @NotBlank on title → PASS ✓
- Validates @NotBlank on author → PASS ✓
- Validates @NotBlank on publisher → PASS ✓
- All validations pass

[120ms] Method Invocation
BookController.create(req) called

[121ms] Service Layer
bookService.create(req) called
- This is BookServiceImpl (has @Transactional)
- TransactionInterceptor creates proxy

[122ms] Transaction Begins
- TransactionInterceptor.invoke() executes
- PlatformTransactionManager.getTransaction() called
- Database connection acquired from HikariCP pool
- conn.setAutoCommit(false)
- Transaction started

[123ms] Business Logic Executes
BookServiceImpl.create(req):

Line 1: String norm = IsbnUtils.normalize(req.getIsbn());
- Input: "978-0-306-40615-7"
- Output: "9780306406157" (removes hyphens)

Line 2: if (!IsbnUtils.isValidIsbn13(norm))
- Validates ISBN-13 checksum
- Algorithm: Luhn mod 10 with weights 1,3,1,3...
- Checksum valid → PASS ✓

Line 3: if (bookRepository.existsById(norm))
- JPA query: SELECT COUNT(b) FROM book b WHERE b.isbn = ?
- Parameters: ["9780306406157"]

[125ms] Database Query 1 (existsById)
- PostgreSQL executes: SELECT COUNT(*) FROM book WHERE isbn = '9780306406157'
- Index scan on PRIMARY KEY
- Result: 0 (book doesn't exist)
- No ConflictException thrown

Line 4: Book b = new Book(norm, req.getTitle(), req.getAuthor(), req.getPublisher());
- Creates Book entity:
  * isbn: "9780306406157"
  * title: "Moby Dick"
  * author: "Herman Melville"
  * publisher: "Penguin Books"

Line 5: b = bookRepository.save(b);
- JPA persist operation
- Hibernate generates SQL

[128ms] Database Query 2 (INSERT)
SQL: INSERT INTO book (isbn, title, author, publisher) 
     VALUES (?, ?, ?, ?)
Parameters: 
- "9780306406157"
- "Moby Dick"
- "Herman Melville"
- "Penguin Books"

[132ms] INSERT Complete
- 1 row inserted
- Entity now managed by EntityManager

Line 6: return new BookDto(b.getIsbn(), b.getTitle(), b.getAuthor(), b.getPublisher());
- Creates DTO (Data Transfer Object)
- Returns BookDto

[133ms] Transaction Commit
- TransactionInterceptor sees successful return
- Calls: conn.commit()
- All changes persisted to database
- Connection returned to pool

[135ms] Controller Returns
- Method returns: ResponseEntity.status(201).body(created)
- Status: 201 Created
- Body: BookDto object

[136ms] Return Value Handling
- RequestResponseBodyMethodProcessor handles return
- Sees @RestController on class
- Serializes BookDto to JSON using Jackson

[138ms] JSON Serialization
Jackson serializes BookDto:
{
  "isbn": "9780306406157",
  "title": "Moby Dick",
  "author": "Herman Melville",
  "publisher": "Penguin Books"
}

[140ms] HTTP Response Created
HTTP/1.1 201 Created
Content-Type: application/json
Content-Length: 145
Date: Mon, 10 Feb 2025 10:30:00 GMT

{
  "isbn": "9780306406157",
  "title": "Moby Dick",
  "author": "Herman Melville",
  "publisher": "Penguin Books"
}

[142ms] Response Sent
- Tomcat writes to TCP socket
- Client receives response

═══════════════════════════════════════════════════════════════════
TOTAL TIME: 142ms
═══════════════════════════════════════════════════════════════════

Breakdown:
- Authentication: 103ms (BCrypt password check)
- Authorization: 3ms
- Argument resolution & validation: 8ms
- Business logic: 2ms
- Database queries: 9ms (existsById + INSERT)
- Transaction management: 3ms
- JSON serialization: 3ms
- HTTP handling: 11ms
```

---

## Testing with Mockito: The Complete Guide

Mockito is a powerful mocking framework for writing unit tests. This section provides the MOST COMPREHENSIVE guide to Mockito, explaining not just how to use it, but how it works internally and why it's essential.

### What is Mocking and Why It's Essential

**The Problem:**
```java
// BookServiceImpl depends on BookRepository
@Service
public class BookServiceImpl {
    private final BookRepository bookRepository;  // Needs database!
    
    public BookDto create(CreateBookRequest req) {
        // Queries database
        if (bookRepository.existsById(isbn)) {
            throw new ConflictException();
        }
        // Saves to database
        Book book = bookRepository.save(new Book(...));
        return toDto(book);
    }
}

// How do we test this WITHOUT a real database?
```

**The Solution: Mocking**
```java
@Test
public void create_duplicateIsbn_throwsConflict() {
    // Create FAKE repository (mock)
    BookRepository mockRepository = mock(BookRepository.class);
    
    // Tell mock what to return
    when(mockRepository.existsById("9780306406157")).thenReturn(true);
    
    // Test the service with the mock
    BookServiceImpl service = new BookServiceImpl(mockRepository);
    
    // Verify behavior
    assertThrows(ConflictException.class, () -> service.create(req));
}
```

### Benefits of Mocking

1. **Isolation**: Test ONE class at a time
2. **Speed**: No database, no network - tests run in milliseconds
3. **Control**: Decide what values dependencies return
4. **Reliability**: Tests don't fail due to external systems
5. **Simplicity**: Don't need complex test infrastructure

### Mockito Basics from Our Codebase

**Complete Test Example from BookServiceTest.java:**

```java
package com.springboot.starter.service;

import com.springboot.starter.dto.BookDto;
import com.springboot.starter.dto.CreateBookRequest;
import com.springboot.starter.exception.ConflictException;
import com.springboot.starter.model.Book;
import com.springboot.starter.repository.BookRepository;
import com.springboot.starter.service.impl.BookServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

public class BookServiceTest {

    private BookRepository bookRepository;  // Mock
    private BookServiceImpl bookService;     // Real service under test

    @BeforeEach
    public void setup() {
        // Create mock repository
        bookRepository = mock(BookRepository.class);
        
        // Create real service with mock dependency
        bookService = new BookServiceImpl(bookRepository);
        
        // Configure default behavior
        when(bookRepository.save(any())).thenAnswer(i -> i.getArgument(0));
    }

    @Test
    public void create_duplicateIsbn_throwsConflict() {
        // ARRANGE: Set up test data and mock behavior
        CreateBookRequest req = new CreateBookRequest();
        req.setIsbn("9780306406157");
        req.setTitle("Test Book");
        req.setAuthor("Test Author");
        req.setPublisher("Test Publisher");
        
        // Configure mock: simulate ISBN already exists
        when(bookRepository.existsById("9780306406157")).thenReturn(true);
        
        // ACT & ASSERT: Call method and expect exception
        assertThrows(ConflictException.class, () -> bookService.create(req));
    }
}
```

### How Mockito Works Internally

**When you call `mock(BookRepository.class)`:**
```
1. Mockito uses Bytecode Generation (Byte Buddy library)
2. Creates a NEW class at runtime that implements BookRepository
3. This generated class:
   - Implements all methods from BookRepository
   - Each method returns default values (null, 0, false)
   - Records all method calls for verification
   - Can be configured with when().thenReturn()
4. Returns instance of generated class
```

**Example - Generated Mock Class (conceptual):**
```java
// Mockito generates something like this at runtime:
public class BookRepository$MockitoMock implements BookRepository {
    private Map<MethodCall, Object> stubbedResults = new HashMap<>();
    private List<MethodCall> recordedCalls = new ArrayList<>();
    
    public Optional<Book> findById(String id) {
        recordedCalls.add(new MethodCall("findById", id));
        if (stubbedResults.containsKey("findById" + id)) {
            return stubbedResults.get("findById" + id);
        }
        return Optional.empty();  // Default
    }
    
    public Boolean existsById(String id) {
        recordedCalls.add(new MethodCall("existsById", id));
        if (stubbedResults.containsKey("existsById" + id)) {
            return stubbedResults.get("existsById" + id);
        }
        return false;  // Default
    }
    
    // All other methods similarly implemented...
}
```

### Key Mockito Concepts

#### 1. Creating Mocks

```java
// Method 1: Using mock() method
BookRepository bookRepository = mock(BookRepository.class);

// Method 2: Using @Mock annotation
@ExtendWith(MockitoExtension.class)
public class MyTest {
    @Mock
    private BookRepository bookRepository;  // Mockito creates mock automatically
}

// Method 3: Using MockitoAnnotations.openMocks()
@BeforeEach
public void setup() {
    MockitoAnnotations.openMocks(this);  // Initializes @Mock fields
}
```

#### 2. Stubbing: Defining Mock Behavior

**Basic Stubbing:**
```java
// When findById is called with "123", return a book
Book testBook = new Book("9780306406157", "Test", "Author", "Publisher");
when(bookRepository.findById("9780306406157"))
    .thenReturn(Optional.of(testBook));

// When existsById is called with "123", return true
when(bookRepository.existsById("9780306406157"))
    .thenReturn(true);

// When save is called with any Book, return that book
when(bookRepository.save(any(Book.class)))
    .thenAnswer(invocation -> invocation.getArgument(0));
```

**Advanced Stubbing:**
```java
// Return different values on subsequent calls
when(bookRepository.count())
    .thenReturn(10L)    // First call
    .thenReturn(11L)    // Second call
    .thenReturn(12L);   // Third call

// Throw exception
when(bookRepository.findById("invalid"))
    .thenThrow(new IllegalArgumentException("Invalid ISBN"));

// Custom logic with thenAnswer
when(bookRepository.findById(anyString()))
    .thenAnswer(invocation -> {
        String isbn = invocation.getArgument(0);
        if (isbn.startsWith("978")) {
            return Optional.of(new Book(isbn, "Title", "Author", "Pub"));
        }
        return Optional.empty();
    });
```

#### 3. Argument Matchers

```java
// Match ANY argument
when(bookRepository.save(any())).thenReturn(testBook);

// Match specific type
when(bookRepository.save(any(Book.class))).thenReturn(testBook);

// Match any String
when(bookRepository.findById(anyString())).thenReturn(Optional.of(testBook));

// Match any Integer
when(userRepository.findById(anyLong())).thenReturn(Optional.of(testUser));

// Match specific value
when(bookRepository.findById("9780306406157")).thenReturn(Optional.of(testBook));

// Match with predicate
when(bookRepository.findById(argThat(isbn -> isbn.startsWith("978"))))
    .thenReturn(Optional.of(testBook));

// Combine matchers
when(bookService.search(anyString(), eq("Smith"), any()))
    .thenReturn(results);
```

#### 4. Verification: Checking Method Calls

```java
// Verify method was called once
verify(bookRepository).save(any());

// Verify method was called with specific arguments
verify(inventoryService).decrementInventory("9780306406157", 2);

// Verify method was never called
verify(bookRepository, never()).delete(any());

// Verify method was called multiple times
verify(bookRepository, times(2)).findById("9780306406157");

// Verify at least/at most
verify(bookRepository, atLeast(1)).save(any());
verify(bookRepository, atMost(3)).findAll();

// Verify exact number of interactions
verify(bookRepository, times(1)).existsById(anyString());

// Verify no interactions at all
verifyNoInteractions(bookRepository);

// Verify no more interactions (after specific verified calls)
verify(bookRepository).save(any());
verifyNoMoreInteractions(bookRepository);
```

#### 5. Argument Captors

**Capturing Arguments for Verification:**
```java
@Test
public void create_savesBookWithCorrectIsbn() {
    // Arrange
    CreateBookRequest req = new CreateBookRequest();
    req.setIsbn("978-0-306-40615-7");  // With hyphens
    req.setTitle("Test");
    req.setAuthor("Author");
    req.setPublisher("Publisher");
    
    // Act
    bookService.create(req);
    
    // Assert: Capture the Book that was saved
    ArgumentCaptor<Book> bookCaptor = ArgumentCaptor.forClass(Book.class);
    verify(bookRepository).save(bookCaptor.capture());
    
    Book savedBook = bookCaptor.getValue();
    assertThat(savedBook.getIsbn()).isEqualTo("9780306406157");  // Normalized (no hyphens)
    assertThat(savedBook.getTitle()).isEqualTo("Test");
}
```

### Real-World Test Examples from Our Codebase

#### Example 1: Testing Service Layer (BookServiceTest.java)

```java
@Test
public void listAll_returnsPage() {
    // ARRANGE: Set up test data
    Pageable pageable = PageRequest.of(0, 10);
    List<Book> books = List.of(
        new Book("9780306406157", "Moby Dick", "Herman Melville", "Penguin")
    );
    Page<Book> page = new PageImpl<>(books, pageable, 1);
    
    // Configure mock: when findAll is called, return test page
    when(bookRepository.findAll(pageable)).thenReturn(page);
    
    // ACT: Call the method being tested
    Page<BookDto> result = bookService.listAll(pageable);
    
    // ASSERT: Verify the result
    assertThat(result.getTotalElements()).isEqualTo(1);
    assertThat(result.getContent()).hasSize(1);
    assertThat(result.getContent().get(0).getIsbn()).isEqualTo("9780306406157");
    
    // VERIFY: Repository was called correctly
    verify(bookRepository).findAll(pageable);
}
```

**What This Tests:**
- ✓ Service correctly calls repository
- ✓ Service correctly transforms Book entities to BookDto
- ✓ Pagination is preserved

#### Example 2: Testing Controller Layer (AuthControllerTest.java)

```java
@ExtendWith(MockitoExtension.class)
public class AuthControllerTest {

    @Mock
    private UserService userService;
    
    @Mock
    private AuthenticationManager authenticationManager;
    
    @Mock
    private LoginRateLimiterService loginRateLimiter;
    
    @InjectMocks  // Mockito injects mocks into controller
    private AuthController authController;

    @BeforeEach
    public void setup() {
        // Configure default behaviors
        when(loginRateLimiter.tryConsumeForIp(anyString())).thenReturn(true);
        when(loginRateLimiter.registerFailureForUser(anyString())).thenReturn(true);
    }

    @Test
    public void login_success_returns200() {
        // ARRANGE
        LoginRequest req = new LoginRequest();
        req.setUsername("user1");
        req.setPassword("password");
        
        MockHttpServletRequest servletReq = new MockHttpServletRequest();
        servletReq.setRemoteAddr("127.0.0.1");
        
        when(userService.isLocked("user1")).thenReturn(false);
        // authenticationManager succeeds (doesn't throw exception)
        
        // ACT
        var resp = authController.login(req, servletReq);
        
        // ASSERT
        assertThat(resp.getStatusCode().value()).isEqualTo(200);
        
        // VERIFY: Correct methods called
        verify(loginRateLimiter).tryConsumeForIp("127.0.0.1");
        verify(userService).isLocked("user1");
        verify(authenticationManager).authenticate(any(UsernamePasswordAuthenticationToken.class));
        verify(userService).updateLastAccess(eq("user1"), any(Instant.class));
        verify(loginRateLimiter).resetUser("user1");
        verify(userService).resetFailedAttempts("user1");
    }

    @Test
    public void login_badCredentials_returns401() {
        // ARRANGE
        LoginRequest req = new LoginRequest();
        req.setUsername("user1");
        req.setPassword("wrong");
        
        MockHttpServletRequest servletReq = new MockHttpServletRequest();
        servletReq.setRemoteAddr("127.0.0.1");
        
        when(userService.isLocked("user1")).thenReturn(false);
        
        // Configure authenticationManager to throw exception
        doThrow(new BadCredentialsException("bad"))
            .when(authenticationManager)
            .authenticate(any(UsernamePasswordAuthenticationToken.class));
        
        // ACT
        var resp = authController.login(req, servletReq);
        
        // ASSERT
        assertThat(resp.getStatusCode().value()).isEqualTo(401);
        
        // VERIFY: Failure handling methods called
        verify(loginRateLimiter).registerFailureForUser("user1");
        verify(userService).registerFailedAttempt("user1");
        verify(userService, never()).updateLastAccess(anyString(), any());
    }
}
```

**What This Tests:**
- ✓ Successful login returns 200
- ✓ Failed login returns 401
- ✓ Rate limiting is checked
- ✓ User lockout is checked
- ✓ Failed attempts are registered
- ✓ Success resets failure counters

#### Example 3: Complex Test with Multiple Mocks (OrderServiceImplTest.java)

```java
@ExtendWith(MockitoExtension.class)
@DisplayName("OrderService Tests")
class OrderServiceImplTest {

    @Mock
    private OrderRepository orderRepository;
    
    @Mock
    private BookRepository bookRepository;
    
    @Mock
    private InventoryService inventoryService;
    
    @InjectMocks
    private OrderServiceImpl orderService;

    private Book testBook;
    private Long testUserId = 1L;

    @BeforeEach
    void setUp() {
        testBook = new Book();
        testBook.setIsbn("9780306406157");
        testBook.setTitle("Test Book");
        testBook.setPrice(new BigDecimal("19.99"));
    }

    @Test
    @DisplayName("Should create order successfully with single item")
    void shouldCreateOrderSuccessfully() {
        // ARRANGE
        CreateOrderRequest request = new CreateOrderRequest();
        CreateOrderRequest.OrderLineItem item = new CreateOrderRequest.OrderLineItem();
        item.setBookIsbn("9780306406157");
        item.setQuantity(2);
        request.setItems(List.of(item));
        
        // Configure mocks
        when(bookRepository.findById("9780306406157"))
            .thenReturn(Optional.of(testBook));
        
        when(orderRepository.save(any(Order.class)))
            .thenAnswer(invocation -> {
                Order order = invocation.getArgument(0);
                order.setId(42L);  // Simulate database setting ID
                return order;
            });
        
        // ACT
        OrderDto result = orderService.createOrder(testUserId, request);
        
        // ASSERT
        assertNotNull(result);
        assertEquals(42L, result.getId());
        
        // VERIFY: Correct sequence of calls
        verify(bookRepository).findById("9780306406157");
        verify(inventoryService).decrementInventory("9780306406157", 2);
        verify(orderRepository).save(any(Order.class));
        
        // VERIFY: No unexpected calls
        verifyNoMoreInteractions(inventoryService);
    }

    @Test
    @DisplayName("Should throw exception when book not found")
    void shouldThrowExceptionWhenBookNotFound() {
        // ARRANGE
        CreateOrderRequest request = new CreateOrderRequest();
        CreateOrderRequest.OrderLineItem item = new CreateOrderRequest.OrderLineItem();
        item.setBookIsbn("9780306406157");
        item.setQuantity(1);
        request.setItems(List.of(item));
        
        // Configure mock: Book doesn't exist
        when(bookRepository.findById("9780306406157"))
            .thenReturn(Optional.empty());
        
        // ACT & ASSERT
        assertThrows(NotFoundException.class,
            () -> orderService.createOrder(testUserId, request));
        
        // VERIFY: Inventory was NOT decremented (because book not found)
        verifyNoInteractions(inventoryService);
    }

    @Test
    @DisplayName("Should cancel pending order and restore inventory")
    void shouldCancelPendingOrderSuccessfully() {
        // ARRANGE
        Order testOrder = new Order(testUserId, BigDecimal.ZERO);
        testOrder.setId(42L);
        testOrder.setStatus(AppConstants.ORDER_STATUS_PENDING);
        
        OrderItem item = new OrderItem("9780306406157", 2, new BigDecimal("19.99"));
        testOrder.getItems().add(item);
        
        when(orderRepository.findById(42L)).thenReturn(Optional.of(testOrder));
        when(orderRepository.save(any(Order.class))).thenReturn(testOrder);
        
        // ACT
        OrderDto result = orderService.cancelOrder(42L);
        
        // ASSERT
        assertNotNull(result);
        assertEquals(AppConstants.ORDER_STATUS_CANCELLED, testOrder.getStatus());
        
        // VERIFY: Inventory was restored
        verify(inventoryService).incrementInventory("9780306406157", 2);
        verify(orderRepository).save(testOrder);
    }
}
```

**What This Tests:**
- ✓ Order creation with inventory decrement
- ✓ Error handling when book doesn't exist
- ✓ Order cancellation with inventory restoration
- ✓ Complex multi-step operations
- ✓ Correct sequence of method calls

### Advanced Mockito Patterns

#### Mocking Void Methods

```java
// Configure void method to do nothing (default)
doNothing().when(bookRepository).delete(any());

// Configure void method to throw exception
doThrow(new RuntimeException("Error"))
    .when(bookRepository)
    .delete(any());

// Example: Testing authentication failure
doThrow(new BadCredentialsException("Invalid credentials"))
    .when(authenticationManager)
    .authenticate(any(UsernamePasswordAuthenticationToken.class));
```

#### Verifying Method Call Order

```java
@Test
public void verifyMethodCallOrder() {
    // Act
    orderService.createOrder(userId, request);
    
    // Verify methods called in specific order
    InOrder inOrder = inOrder(bookRepository, inventoryService, orderRepository);
    
    inOrder.verify(bookRepository).findById("9780306406157");
    inOrder.verify(inventoryService).decrementInventory("9780306406157", 2);
    inOrder.verify(orderRepository).save(any(Order.class));
}
```

#### Spying on Real Objects

```java
// Create real object but spy on it (can verify calls while using real methods)
@Spy
private BookServiceImpl bookService;

@Test
public void testWithSpy() {
    // Real method executes, but we can verify it was called
    bookService.create(request);
    
    verify(bookService).create(request);
}
```

### Mockito Best Practices

1. **Keep Tests Focused**
   - Each test should verify ONE specific behavior
   - Don't test multiple scenarios in one test

2. **Use Descriptive Test Names**
   ```java
   // Good
   @Test
   public void create_duplicateIsbn_throwsConflictException()
   
   // Bad
   @Test
   public void test1()
   ```

3. **Follow AAA Pattern**
   ```java
   @Test
   public void testName() {
       // ARRANGE: Set up test data and mocks
       
       // ACT: Call the method being tested
       
       // ASSERT: Verify the result
   }
   ```

4. **Don't Over-Mock**
   - Only mock external dependencies
   - Don't mock the class under test
   - Don't mock value objects (DTOs, entities)

5. **Verify What Matters**
   - Verify important method calls
   - Don't verify every single call
   - Use `verifyNoMoreInteractions()` cautiously

6. **Use @BeforeEach for Setup**
   ```java
   @BeforeEach
   public void setup() {
       // Common test setup
       bookRepository = mock(BookRepository.class);
       bookService = new BookServiceImpl(bookRepository);
   }
   ```

### Common Mockito Mistakes

❌ **Mistake 1: Mixing Real and Mock Dependencies**
```java
// Wrong: Mixing real and mock
BookRepository realRepository = new BookRepositoryImpl();  // Real
BookService mockService = mock(BookService.class);         // Mock
BookController controller = new BookController(mockService); // Inconsistent
```

✅ **Correct: Mock all dependencies for unit tests**
```java
BookRepository mockRepository = mock(BookRepository.class);
BookService bookService = new BookServiceImpl(mockRepository);
// Test bookService in isolation
```

❌ **Mistake 2: Not Stubbing Methods That Return Values**
```java
// Wrong: Mock not configured
BookRepository mockRepository = mock(BookRepository.class);
Optional<Book> result = mockRepository.findById("123");
// result = Optional.empty() (default), not what you want!
```

✅ **Correct: Stub the method**
```java
BookRepository mockRepository = mock(BookRepository.class);
when(mockRepository.findById("123")).thenReturn(Optional.of(testBook));
Optional<Book> result = mockRepository.findById("123");
// result = Optional.of(testBook) ✓
```

❌ **Mistake 3: Verifying Methods Not Called**
```java
// Wrong: Expecting verify to throw exception
verify(bookRepository).save(any());  // If not called, test FAILS
// But test doesn't capture the failure properly
```

✅ **Correct: Use proper assertions**
```java
// Verify was called
verify(bookRepository).save(any());

// Verify was NOT called
verify(bookRepository, never()).delete(any());
```

### Summary: Why Mockito is Essential

**Without Mocking:**
- Tests require database setup
- Tests are slow (hundreds of ms per test)
- Tests are flaky (depend on database state)
- Hard to test error conditions
- Complex test infrastructure needed

**With Mockito:**
- Tests run in milliseconds
- Tests are reliable and repeatable
- Easy to test error paths
- Focus on the code being tested
- Simple test setup

**In Our Project:**
- 77+ tests
- 85%+ code coverage
- All tests run in < 5 seconds
- No database required for unit tests
- Comprehensive coverage of edge cases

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
curl -u user:userpass http://localhost:7100/books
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
