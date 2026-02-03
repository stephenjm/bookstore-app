# Spring Boot Onboarding Guide

**Welcome to the Bookstore API Project!** 🚀

This guide is designed for developers who are new to Spring Boot. We'll explain the key concepts, annotations, and testing practices used in this project at a level that's easy to understand.

---

## Table of Contents

1. [Why Spring Boot?](#why-spring-boot)
2. [Understanding Spring Boot Annotations](#understanding-spring-boot-annotations)
3. [Testing with Mockito](#testing-with-mockito)
4. [Getting Started](#getting-started)
5. [Additional Resources](#additional-resources)

---

## Why Spring Boot?

### What is Spring Boot?

Spring Boot is a powerful Java framework that makes it incredibly easy to build production-ready REST APIs and web applications. Think of it as a "batteries included" framework that provides everything you need out of the box.

### Why We Chose Spring Boot for Our REST API

We chose Spring Boot for this Bookstore API for several compelling reasons:

#### 1. **Convention Over Configuration**
Spring Boot uses sensible defaults, so you don't have to spend hours configuring XML files or writing boilerplate code. For example, it automatically:
- Sets up a web server (Tomcat)
- Configures database connections
- Handles JSON serialization/deserialization
- Manages dependency injection

#### 2. **Built-in REST API Support**
Creating RESTful web services is incredibly straightforward. With just a few annotations, you can:
- Define HTTP endpoints (`GET`, `POST`, `PUT`, `DELETE`)
- Handle request/response data automatically
- Validate input data
- Return proper HTTP status codes

#### 3. **Enterprise-Grade Features**
Spring Boot includes production-ready features out of the box:
- **Security**: Built-in authentication and authorization (Spring Security)
- **Database Access**: Powerful ORM with Spring Data JPA
- **Caching**: Easy-to-configure caching mechanisms
- **Monitoring**: Health checks and metrics via Actuator
- **Transaction Management**: Automatic database transaction handling

#### 4. **Extensive Ecosystem**
Spring Boot integrates seamlessly with:
- Various databases (MySQL, PostgreSQL, MongoDB, etc.)
- Testing frameworks (JUnit, Mockito)
- Cloud platforms (AWS, Azure, Google Cloud)
- Message queues, caching systems, and more

#### 5. **Developer Productivity**
- **Auto-reload**: Changes are reflected immediately during development
- **Embedded Server**: No need to deploy to external application servers
- **Easy Testing**: Built-in support for unit and integration testing
- **Great Documentation**: Extensive documentation and large community

#### 6. **Industry Standard**
Spring Boot is used by thousands of companies worldwide, from startups to Fortune 500 enterprises. This means:
- Abundant job opportunities
- Large community for support
- Proven reliability and performance

---

## Understanding Spring Boot Annotations

Annotations are special markers in Java code (starting with `@`) that tell Spring Boot how to handle your classes and methods. Let's explore the key annotations used in this project.

### Application-Level Annotations

#### `@SpringBootApplication`

**Location:** `StarterApplication.java`

```java
@SpringBootApplication
public class StarterApplication {
    public static void main(String[] args) {
        SpringApplication.run(StarterApplication.class, args);
    }
}
```

**What it does:**
- This is a **meta-annotation** (combines three annotations in one)
- Marks the main entry point of your Spring Boot application
- Enables auto-configuration, component scanning, and configuration properties

**The three annotations it combines:**
1. `@Configuration`: Allows you to define beans (objects managed by Spring)
2. `@EnableAutoConfiguration`: Automatically configures your Spring application based on dependencies
3. `@ComponentScan`: Tells Spring to scan for components in the current package and sub-packages

**In simple terms:** This annotation bootstraps your entire Spring Boot application. It's like flipping the "on" switch!

---

### Controller Layer Annotations

Controllers handle incoming HTTP requests and return responses. They're the entry point for your REST API.

#### `@RestController`

**Location:** `BookController.java`, `AuthController.java`, etc.

```java
@RestController
@RequestMapping("/books")
public class BookController {
    // ...
}
```

**What it does:**
- Marks this class as a REST API controller
- Automatically converts return values to JSON (or XML)
- Combines `@Controller` and `@ResponseBody`

**In simple terms:** "This class handles web requests and returns data as JSON."

#### `@RequestMapping`

```java
@RequestMapping("/books")
public class BookController { ... }
```

**What it does:**
- Defines the base URL path for all endpoints in this controller
- In this example, all endpoints will start with `/books`

**In simple terms:** "All HTTP requests starting with `/books` come to this controller."

#### `@GetMapping`, `@PostMapping`, `@PutMapping`, `@DeleteMapping`

**Example from `BookController.java`:**

```java
@GetMapping
public ResponseEntity<?> listAll(Pageable pageable) {
    // Returns list of books
}

@PostMapping
@PreAuthorize("hasRole('ADMIN')")
public ResponseEntity<BookDto> create(@Valid @RequestBody CreateBookRequest req) {
    // Creates a new book
}

@PutMapping("/{isbn}")
@PreAuthorize("hasRole('ADMIN')")
public BookDto update(@PathVariable String isbn, @Valid @RequestBody UpdateBookRequest req) {
    // Updates an existing book
}

@DeleteMapping("/{isbn}")
@PreAuthorize("hasRole('ADMIN')")
public ResponseEntity<Void> delete(@PathVariable String isbn) {
    // Deletes a book
}
```

**What they do:**
- **`@GetMapping`**: Handles HTTP GET requests (retrieve data)
- **`@PostMapping`**: Handles HTTP POST requests (create new data)
- **`@PutMapping`**: Handles HTTP PUT requests (update existing data)
- **`@DeleteMapping`**: Handles HTTP DELETE requests (delete data)

**In simple terms:** These map HTTP methods to Java methods. They tell Spring Boot which method to call for each type of request.

#### `@PathVariable`

```java
@GetMapping("/{isbn}")
public BookDto getBook(@PathVariable String isbn) {
    // isbn comes from the URL path
}
```

**What it does:**
- Extracts a value from the URL path
- In the example, `{isbn}` in the URL becomes the `isbn` parameter

**Example:** If someone calls `GET /books/9780306406157`, the `isbn` parameter will be `"9780306406157"`.

**In simple terms:** "Get this value from the URL and use it as a method parameter."

#### `@RequestParam`

```java
@GetMapping("/search")
public ResponseEntity<?> search(@RequestParam Optional<String> title,
                                @RequestParam Optional<String> author) {
    // title and author come from query parameters
}
```

**What it does:**
- Extracts values from query parameters (the `?key=value` part of URLs)
- Can be required or optional

**Example:** For `GET /books/search?title=Java&author=Smith`, the parameters will be `title="Java"` and `author="Smith"`.

**In simple terms:** "Get this value from the URL's query string."

#### `@RequestBody`

```java
@PostMapping
public ResponseEntity<BookDto> create(@RequestBody CreateBookRequest req) {
    // req is automatically parsed from JSON in the request body
}
```

**What it does:**
- Converts JSON (or XML) in the request body into a Java object
- Automatically deserializes the data

**In simple terms:** "Take the JSON data sent in the request and convert it to a Java object for me."

#### `@Valid`

```java
@PostMapping
public ResponseEntity<BookDto> create(@Valid @RequestBody CreateBookRequest req) {
    // Validates req before entering the method
}
```

**What it does:**
- Triggers validation based on annotations in the request object (like `@NotNull`, `@Size`, etc.)
- If validation fails, automatically returns a `400 Bad Request` response

**In simple terms:** "Check that the data is valid before processing it."

---

### Service Layer Annotations

Services contain the business logic of your application.

#### `@Service`

**Location:** `BookServiceImpl.java`, `OrderServiceImpl.java`, etc.

```java
@Service
@Transactional
public class BookServiceImpl implements BookService {
    // Business logic here
}
```

**What it does:**
- Marks this class as a service component
- Spring automatically creates and manages an instance of this class
- Makes it available for dependency injection

**In simple terms:** "This class contains business logic and should be managed by Spring."

#### `@Transactional`

```java
@Service
@Transactional
public class BookServiceImpl implements BookService {
    
    @Override
    @Transactional(readOnly = true)
    public Page<BookDto> listAll(Pageable pageable) {
        // Read-only operation
    }
    
    @Override
    public BookDto create(CreateBookRequest req) {
        // This runs in a transaction
    }
}
```

**What it does:**
- Wraps method(s) in a database transaction
- If an exception occurs, all database changes are rolled back (undone)
- Ensures data consistency

**Types:**
- **`@Transactional`**: Full read-write transaction
- **`@Transactional(readOnly = true)`**: Optimized for read-only operations

**In simple terms:** "If something goes wrong during this operation, undo all database changes."

---

### Repository Layer Annotations

Repositories handle database access. Spring Data JPA makes this incredibly simple.

#### Repository Interface

**Location:** `BookRepository.java`

```java
public interface BookRepository extends JpaRepository<Book, String>, JpaSpecificationExecutor<Book> {
}
```

**What it does:**
- You just define an interface, Spring implements it for you!
- `JpaRepository<Book, String>` provides built-in methods:
  - `findAll()`: Get all books
  - `findById(id)`: Find a book by ID
  - `save(book)`: Create or update a book
  - `delete(book)`: Delete a book
  - `existsById(id)`: Check if a book exists
- `JpaSpecificationExecutor` adds support for complex queries

**In simple terms:** "Spring generates all the database code for me. I just define an interface!"

---

### Security Annotations

#### `@PreAuthorize`

**Location:** `BookController.java`

```java
@PostMapping
@PreAuthorize("hasRole('ADMIN')")
public ResponseEntity<BookDto> create(@Valid @RequestBody CreateBookRequest req) {
    // Only users with ADMIN role can access this
}
```

**What it does:**
- Restricts access based on user roles or permissions
- Automatically returns `403 Forbidden` if user doesn't have permission

**Common expressions:**
- `hasRole('ADMIN')`: User must have ADMIN role
- `hasRole('USER')`: User must have USER role
- `hasAnyRole('ADMIN', 'USER')`: User must have either role
- `isAuthenticated()`: User must be logged in

**In simple terms:** "Only authorized users can call this method."

---

### Dependency Injection

#### Constructor Injection

**Location:** `BookController.java`, `BookServiceImpl.java`

```java
@RestController
@RequestMapping("/books")
public class BookController {

    private final BookService bookService;

    // Constructor - Spring automatically injects BookService
    public BookController(BookService bookService) {
        this.bookService = bookService;
    }
}
```

**What it does:**
- Spring automatically provides (injects) the required dependencies
- No need for `new BookService()` - Spring handles object creation
- This is the recommended way to inject dependencies (better than `@Autowired`)

**In simple terms:** "Spring, please give me an instance of BookService when creating this controller."

---

### Validation Annotations

These annotations go on your DTO (Data Transfer Object) classes.

```java
public class CreateBookRequest {
    
    @NotBlank(message = "ISBN is required")
    private String isbn;
    
    @NotBlank(message = "Title is required")
    @Size(max = 255, message = "Title must not exceed 255 characters")
    private String title;
    
    @NotNull(message = "Price is required")
    @DecimalMin(value = "0.0", inclusive = false, message = "Price must be positive")
    private BigDecimal price;
}
```

**Common validation annotations:**
- `@NotNull`: Value cannot be null
- `@NotBlank`: String cannot be null, empty, or whitespace
- `@Size(min, max)`: String/Collection must be within size range
- `@Min(value)`, `@Max(value)`: Number must be within range
- `@DecimalMin`, `@DecimalMax`: Decimal number validation
- `@Email`: Must be a valid email format
- `@Pattern(regexp)`: Must match a regular expression

**In simple terms:** "Automatically validate input data and return helpful error messages."

---

## Testing with Mockito

Testing is crucial for maintaining high-quality code. **Mockito** is a powerful mocking framework that makes it easy to write unit tests in Java.

### What is Mockito?

Mockito allows you to create **mock objects** - fake versions of real objects that you can control during testing. This lets you:
- Test classes in isolation (without their dependencies)
- Control what values methods return
- Verify that certain methods were called
- Write fast, reliable unit tests

### Why We Use Mockito

1. **Isolation**: Test one class at a time without starting a database or web server
2. **Speed**: Mock objects are fast - no network calls, no database queries
3. **Control**: You decide what values methods return, making tests predictable
4. **Verification**: Ensure methods are called with the correct parameters

### Mockito Basics from Our Codebase

Let's break down a real test from `BookServiceTest.java`:

```java
public class BookServiceTest {

    private BookRepository bookRepository;
    private BookServiceImpl bookService;

    @BeforeEach
    public void setup() {
        // Create a mock repository
        bookRepository = mock(BookRepository.class);
        
        // Create the service with the mock repository
        bookService = new BookServiceImpl(bookRepository);
        
        // Configure default behavior: when save() is called, return the input
        when(bookRepository.save(any())).thenAnswer(i -> i.getArgument(0));
    }

    @Test
    public void create_duplicateIsbn_throwsConflict() {
        // Arrange: Set up test data
        CreateBookRequest req = new CreateBookRequest();
        req.setIsbn("9780306406157");
        req.setTitle("Test Book");
        req.setAuthor("Test Author");
        req.setPublisher("Test Publisher");
        
        // Configure mock: when existsById is called with this ISBN, return true
        when(bookRepository.existsById("9780306406157")).thenReturn(true);
        
        // Act & Assert: Call the method and expect an exception
        assertThrows(ConflictException.class, () -> bookService.create(req));
    }
}
```

### Key Mockito Concepts

#### 1. Creating Mock Objects

```java
// Method 1: Using mock() method
BookRepository bookRepository = mock(BookRepository.class);

// Method 2: Using @Mock annotation (requires @ExtendWith(MockitoExtension.class))
@Mock
private BookRepository bookRepository;
```

**What it does:** Creates a fake version of `BookRepository` that you can control.

#### 2. Stubbing: Defining Mock Behavior with `when().thenReturn()`

```java
// When findById() is called with "123", return a book
when(bookRepository.findById("9780306406157"))
    .thenReturn(Optional.of(testBook));

// When save() is called with any argument, return that argument
when(bookRepository.save(any())).thenAnswer(i -> i.getArgument(0));

// When existsById() is called with this ISBN, return true
when(bookRepository.existsById("9780306406157")).thenReturn(true);
```

**What it does:** Tells the mock object what to return when a method is called.

**Common stubbing methods:**
- `.thenReturn(value)`: Return a specific value
- `.thenThrow(exception)`: Throw an exception
- `.thenAnswer(answer)`: Execute custom logic
- `.thenReturn(value1, value2, ...)`: Return different values on subsequent calls

#### 3. Argument Matchers

```java
// Match any argument
when(bookRepository.save(any())).thenReturn(testBook);

// Match any String argument
when(bookRepository.findById(anyString())).thenReturn(Optional.of(testBook));

// Match a specific value
when(bookRepository.findById("9780306406157")).thenReturn(Optional.of(testBook));

// Match any argument of a specific type
when(bookRepository.save(any(Book.class))).thenReturn(testBook);
```

**Common matchers:**
- `any()`: Any object
- `anyString()`, `anyInt()`, `anyLong()`: Any value of that type
- `eq(value)`: Specific value
- `isNull()`, `isNotNull()`: Null checks

#### 4. Verification: Checking Method Calls

```java
// Verify a method was called once
verify(bookRepository).save(any());

// Verify a method was called with specific arguments
verify(inventoryService).decrementInventory("9780306406157", 2);

// Verify a method was never called
verify(bookRepository, never()).delete(any());

// Verify a method was called multiple times
verify(bookRepository, times(2)).findById("9780306406157");

// Verify no interactions occurred
verifyNoInteractions(bookRepository);
```

**What it does:** Confirms that your code called the expected methods with the right parameters.

### Advanced Mockito Patterns

#### Using @ExtendWith(MockitoExtension.class)

**Example from `OrderServiceImplTest.java`:**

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

    @BeforeEach
    void setUp() {
        // Setup test data
    }

    @Test
    void shouldCreateOrderSuccessfully() {
        // Test code
    }
}
```

**What the annotations do:**

- **`@ExtendWith(MockitoExtension.class)`**: Enables Mockito in JUnit 5 tests
- **`@Mock`**: Creates mock objects automatically
- **`@InjectMocks`**: Creates an instance of the class and injects the mocks into it
  - In this example, Spring creates an `OrderServiceImpl` and injects the three mock repositories

#### Mocking Void Methods

```java
// When a void method is called, do nothing (default behavior)
doNothing().when(bookRepository).delete(any());

// When a void method is called, throw an exception
doThrow(new RuntimeException("Error")).when(authenticationManager)
    .authenticate(any());
```

#### Verifying Method Call Order

```java
// Create an order for verification
InOrder inOrder = inOrder(bookRepository, inventoryService);

// Verify methods were called in this specific order
inOrder.verify(bookRepository).findById("9780306406157");
inOrder.verify(inventoryService).decrementInventory("9780306406157", 2);
inOrder.verify(bookRepository).save(any());
```

### Real-World Test Example

Let's analyze a complete test from `AuthControllerTest.java`:

```java
@Test
public void login_badCredentials_returns401() {
    // ARRANGE: Set up test data and mock behavior
    LoginRequest req = new LoginRequest();
    req.setUsername("user1");
    req.setPassword("wrong");

    // Configure the mock to throw an exception when authenticate() is called
    doThrow(new BadCredentialsException("bad"))
        .when(authenticationManager)
        .authenticate(any(UsernamePasswordAuthenticationToken.class));
    
    MockHttpServletRequest servletReq = new MockHttpServletRequest();
    servletReq.setRemoteAddr("127.0.0.1");
    
    when(userService.isLocked("user1")).thenReturn(false);

    // ACT: Call the method being tested
    var resp = authController.login(req, servletReq);

    // ASSERT: Verify the result
    assertThat(resp.getStatusCode().value()).isEqualTo(401);
}
```

**Test breakdown:**

1. **Arrange (Setup):**
   - Create test data (`LoginRequest`)
   - Configure mocks to simulate bad credentials
   - Set up a fake HTTP request

2. **Act (Execute):**
   - Call the method being tested (`login()`)

3. **Assert (Verify):**
   - Check that the response status is `401 Unauthorized`

This is the **AAA pattern** (Arrange, Act, Assert) - a best practice for writing clean tests.

### Mockito Best Practices

1. **Keep Tests Focused**: Each test should verify one specific behavior
2. **Use Descriptive Test Names**: Name tests to describe what they test (e.g., `create_duplicateIsbn_throwsConflict`)
3. **Don't Over-Mock**: Only mock external dependencies, not the class under test
4. **Verify What Matters**: Only verify the important method calls
5. **Use @BeforeEach**: Set up common test data in a `@BeforeEach` method
6. **Test Edge Cases**: Test error conditions, not just the happy path

### Common Testing Patterns in This Project

#### Testing Service Layer

```java
@Test
public void listAll_returnsPage() {
    // Arrange
    Pageable pageable = PageRequest.of(0, 10);
    List<Book> books = List.of(new Book("9780306406157", "Title", "Author", "Publisher"));
    when(bookRepository.findAll(pageable)).thenReturn(new PageImpl<>(books));
    
    // Act
    var page = bookService.listAll(pageable);
    
    // Assert
    assertThat(page.getTotalElements()).isEqualTo(1);
}
```

#### Testing Controller Layer

```java
@Test
public void register_success_returns201() {
    // Arrange
    RegisterRequest req = new RegisterRequest();
    req.setUsername("user1");
    req.setPassword("strongpass");
    when(userService.register(any())).thenReturn(new UserDto(1L, "user1", null, null));
    
    // Act
    var resp = authController.register(req);
    
    // Assert
    assertThat(resp.getStatusCode().value()).isEqualTo(201);
}
```

#### Testing Exception Handling

```java
@Test
public void update_nonexistent_throwsNotFound() {
    // Arrange
    UpdateBookRequest req = new UpdateBookRequest();
    req.setTitle("Title");
    when(bookRepository.findById("9780306406157")).thenReturn(Optional.empty());
    
    // Act & Assert
    assertThrows(NotFoundException.class, () -> bookService.update("9780306406157", req));
}
```

---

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
