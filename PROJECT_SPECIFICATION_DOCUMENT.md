# Project Specification Document (PSD) - Complete Template

**Purpose:** This document serves as a complete blueprint for efficient AI-assisted development. It eliminates ambiguity and enables developers (AI or human) to execute work systematically.

**Usage:** Fill this out BEFORE starting development, then reference it throughout the project.

---

## PROJECT: Bookstore V2 API with Quality Gates & Audit Logging

### SECTION 1: PROJECT OVERVIEW

#### 1.1 Project Name
**Bookstore V2 API Enhancement**

#### 1.2 Objective
Extend the existing bookstore REST API with:
- Order management system
- Shopping cart functionality
- Inventory management
- Spring Cache integration for performance
- Audit logging for compliance
- Code coverage quality gates (80% minimum)

#### 1.3 Timeline
- Start Date: February 1, 2026
- Target Completion: February 1, 2026
- Phases: 5

---

## SECTION 2: TECHNICAL STACK

### 2.1 Languages & Frameworks
| Component | Technology | Version |
|-----------|-----------|---------|
| Language | Java | 17 |
| Framework | Spring Boot | 4.0.2 |
| Build Tool | Gradle | 8.6+ |
| Database | MySQL | Latest |
| Testing | JUnit 5 + Mockito | Latest |
| Coverage | JaCoCo | 0.8.10 |
| Caching | Spring Cache (Caffeine) | 2-hour TTL |
| Logging | SLF4J + Logback | Latest |
| Migrations | Flyway | Latest |

### 2.2 Project Structure
```
src/
├── main/
│   ├── java/com/springboot/starter/
│   │   ├── model/           (JPA entities)
│   │   ├── repository/      (Spring Data repos)
│   │   ├── service/         (Business logic - interfaces)
│   │   ├── service/impl/    (Business logic - implementations)
│   │   ├── controller/      (REST endpoints)
│   │   ├── dto/             (Data transfer objects)
│   │   ├── util/            (Utilities)
│   │   ├── audit/           (Audit logging)
│   │   ├── config/          (Configuration)
│   │   ├── exception/       (Custom exceptions)
│   │   └── StarterApplication.java
│   └── resources/
│       ├── application.properties
│       ├── logback-spring.xml
│       └── db/migration/    (Flyway migrations)
└── test/
    └── java/com/springboot/starter/
        ├── service/impl/    (Unit tests)
        └── controller/      (Controller tests)
```

---

## SECTION 3: REQUIREMENTS SPECIFICATION

### 3.1 PHASE 1: Order Management System

#### 3.1.1 Data Models Required
**Order Entity:**
- Fields: id (PK), userId (FK), status (PENDING/COMPLETED/CANCELLED), orderDate, totalPrice, notes
- Relationships: One User → Many Orders
- Constraints: NOT NULL on userId, status, orderDate

**OrderItem Entity:**
- Fields: id, orderId (FK), bookIsbn (FK), quantity, priceAtPurchase
- Constraints: Composite unique (orderId, bookIsbn)

#### 3.1.2 Service Methods Required
**OrderService Interface:**
```
createOrder(userId: Long, request: CreateOrderRequest): OrderDto
  - Validates: items not empty, quantities valid (1-1000)
  - Atomic: Check inventory + Decrement + Create order in one transaction
  - Throws: BadRequestException, NotFoundException
  - Logging: Audit log on success

getOrder(orderId: Long): OrderDto
  - Throws: NotFoundException

getUserOrders(userId: Long, pageable: Pageable): Page<OrderDto>
  - Returns: Paginated list
  - Max page size: 50, Default: 20

completeOrder(orderId: Long): OrderDto
  - Only PENDING → COMPLETED allowed
  - Throws: BadRequestException if not PENDING

cancelOrder(orderId: Long): OrderDto
  - If PENDING: Restore inventory (atomic transaction)
  - If COMPLETED: Throw exception
  - Throws: BadRequestException, NotFoundException
```

#### 3.1.3 REST Endpoints Required
**V2 Order Endpoints:**
```
POST   /v2/orders                          - Create order (USER required)
GET    /v2/orders/{orderId}                - Get order details
GET    /v2/orders?page=0&size=10           - List user's orders (paginated)
POST   /v2/orders/{orderId}/complete       - Mark complete (ADMIN only)
POST   /v2/orders/{orderId}/cancel         - Cancel order (USER/ADMIN)
```

#### 3.1.4 Testing Requirements
- Unit tests: 20+ test cases
- Coverage: 90% for OrderServiceImpl
- Controller tests: 10+ test cases
- Coverage: 85% for OrderV2Controller
- Scenarios: Happy path, error paths, edge cases

---

### 3.2 PHASE 2: Shopping Cart System

#### 3.2.1 Data Models Required
**ShoppingCart Entity:**
- Fields: id, userId (FK - UNIQUE), createdAt, updatedAt
- Relationships: One User → One Cart, One Cart → Many CartItems
- Constraints: Unique userId constraint

**CartItem Entity:**
- Fields: id, cartId (FK), bookIsbn (FK), quantity
- Constraints: Composite unique (cartId, bookIsbn)

#### 3.2.2 Service Methods Required
**ShoppingCartService Interface:**
```
getCart(userId: Long): ShoppingCartDto
  - Returns: Existing or creates new

addItem(userId: Long, bookIsbn: String, quantity: Int): ShoppingCartDto
  - Validates: quantity 1-1000, book exists
  - Behavior: If exists, increment quantity; else create new item
  - Constraint: Total quantity per item ≤ 1000
  - Throws: BadRequestException, NotFoundException

removeItem(userId: Long, bookIsbn: String): ShoppingCartDto

updateItemQuantity(userId: Long, bookIsbn: String, quantity: Int): ShoppingCartDto
  - If quantity ≤ 0: Remove item

clearCart(userId: Long): ShoppingCartDto
```

#### 3.2.3 REST Endpoints Required
**V2 Cart Endpoints:**
```
GET    /v2/shopping-cart                           - Get cart
POST   /v2/shopping-cart/items?bookIsbn=X&quantity=N - Add item
PUT    /v2/shopping-cart/items/{bookIsbn}?quantity=N - Update quantity
DELETE /v2/shopping-cart/items/{bookIsbn}          - Remove item
DELETE /v2/shopping-cart                           - Clear cart
```

#### 3.2.4 Testing Requirements
- Unit tests: 20+ test cases
- Coverage: 90% for ShoppingCartServiceImpl
- Controller tests: 12+ test cases
- Coverage: 85% for ShoppingCartV2Controller

---

### 3.3 PHASE 3: Inventory Management with Caching

#### 3.3.1 Data Models Required
**Inventory Entity:**
- Fields: id, bookIsbn (FK - unique), quantity (available count)
- Constraints: quantity ≥ 0

**Enhanced Book Entity:**
- Add: price (BigDecimal), description (String), category (String)

#### 3.3.2 Service Methods Required
**InventoryService Interface:**
```
getBookWithInventory(isbn: String): BookV2Dto
  - Caching: @Cacheable(value="inventory", key="#isbn")
  - TTL: 2 hours
  - Returns: Book + available quantity

isInStock(isbn: String): boolean
  - Caching: @Cacheable(value="inventory", key="#isbn")

createInventoryForBook(isbn: String, initialQuantity: Int): void
  - Validates: quantity ≥ 1
  - Throws: BadRequestException if already exists

decrementInventory(isbn: String, quantity: Int): void
  - Atomic: Check + Update in transaction
  - Prevents negative inventory (Math.max safeguard)
  - Cache evict on update

incrementInventory(isbn: String, quantity: Int): void
  - Used on order cancellation
  - Validates: quantity > 0
  - Cache evict on update
```

#### 3.3.3 Caching Configuration
**Caffeine Cache:**
- Max size: 1000 entries
- TTL: 2 hours (expireAfterWrite)
- LRU eviction policy
- Cache name: "inventory"

#### 3.3.4 Testing Requirements
- Unit tests: 15+ test cases
- Coverage: 90% for InventoryServiceImpl

---

### 3.4 PHASE 4: Audit Logging

#### 3.4.1 Audit Logger Component
**AuditLogger (audit.log file):**
```
Logs: [TIMESTAMP] USER=username | ACTION=action | RESOURCE=type:id | RESULT=success/failure | DETAILS=context

Events to track:
- ORDER_CREATED: items count, total price, status
- ORDER_COMPLETED: order ID
- ORDER_CANCELLED: items count, inventory restored
- CART_ITEM_ADDED: ISBN, quantity
- CART_ITEM_REMOVED: ISBN
- CART_CLEARED: item count
- INVENTORY_DECREMENT: ISBN, quantity, new level
- INVENTORY_INCREMENT: ISBN, quantity, new level
```

#### 3.4.2 Access Logger Component
**AccessLogger (access.log file):**
```
Logs: [TIMESTAMP] USERNAME=username | EVENT=event | DETAILS...

Events to track:
- LOGIN_SUCCESS: username, IP address
- LOGIN_FAILURE: username, reason, IP
- LOGOUT: username
- UNAUTHORIZED_ACCESS: endpoint, reason
- RATE_LIMIT_EXCEEDED: endpoint
- PERMISSION_DENIED: endpoint, required role
```

#### 3.4.3 Configuration
**Logback XML:**
- Separate appenders for: application.log, audit.log, access.log
- Rolling policy: Daily + size-based (50MB)
- Compression: gzip
- Retention: 90 days

---

### 3.5 PHASE 5: Quality Gates & Code Coverage

#### 3.5.1 Coverage Requirements
```
Bundle Level:      ≥ 80% line coverage
Service Classes:   ≥ 85% line coverage
Controller Classes: ≥ 80% line coverage
```

#### 3.5.2 Testing Requirements
- Unit tests: 77+ total test cases
- Testing framework: JUnit 5 + Mockito
- Test pattern: Arrange-Act-Assert
- Mocking: No database required
- Coverage tool: JaCoCo

#### 3.5.3 Test File Requirements
```
src/test/java/com/springboot/starter/
├── service/impl/
│   ├── InventoryServiceImplTest.java      (15 tests)
│   ├── OrderServiceImplTest.java          (20 tests)
│   └── ShoppingCartServiceImplTest.java   (20 tests)
└── controller/
    ├── OrderV2ControllerTest.java         (10 tests)
    └── ShoppingCartV2ControllerTest.java  (12 tests)
```

#### 3.5.4 Build Configuration
**build.gradle updates:**
- Add: `id 'jacoco'` plugin
- Add: Mockito dependencies
- Add: JaCoCo configuration task
- Add: Quality gate verification task
- Make test fail if coverage < threshold

---

## SECTION 4: CODE QUALITY STANDARDS

### 4.1 Architecture Patterns
- **Services:** Spring-managed @Service with interfaces
- **Repositories:** Spring Data JPA repositories
- **Controllers:** @RestController with @RequestMapping
- **DTOs:** Data transfer objects for API responses
- **Transactions:** @Transactional at service level
- **Caching:** @Cacheable on reads, @CacheEvict on writes

### 4.2 Error Handling
```
Custom Exceptions:
- NotFoundException: 404 for missing resources
- BadRequestException: 400 for validation errors

HttpStatus mapping:
- 200 OK: Successful GET/PUT/DELETE
- 201 Created: Successful POST
- 400 Bad Request: Validation errors
- 404 Not Found: Resource not found
- 401 Unauthorized: Authentication required
- 403 Forbidden: Authorization failed
```

### 4.3 Naming Conventions
| Type | Format | Example |
|------|--------|---------|
| Classes | PascalCase | `OrderService`, `BookV2Dto` |
| Methods | camelCase | `createOrder()`, `getBookWithInventory()` |
| Constants | UPPER_SNAKE_CASE | `MAX_QUANTITY`, `DEFAULT_CATEGORY` |
| Variables | camelCase | `totalPrice`, `bookIsbn` |
| Packages | lowercase.dot | `com.springboot.starter.service` |

### 4.4 Code Organization
```
Order of class members:
1. Static fields/constants
2. Instance fields
3. Constructors
4. Public methods
5. Protected methods
6. Private methods
```

### 4.5 Documentation
```
Required JavaDoc:
- Public classes
- Public methods with parameters
- Complex logic (comments)

Required README sections:
- Setup instructions
- Running the application
- Running tests
- API documentation
```

---

## SECTION 5: INTEGRATION REQUIREMENTS

### 5.1 Database Integration
- **Migration Tool:** Flyway
- **Naming:** V1, V2, V3 (sequential)
- **Idempotent:** All migrations must be idempotent

### 5.2 Security Integration
- **Authentication:** HTTP Basic auth
- **Authorization:** Role-based (ROLE_USER, ROLE_ADMIN)
- **Password:** PBKDF2 encryption (existing)

### 5.3 Existing Integration Points
```
Preserve:
- V1 API endpoints (/books, /auth/login)
- Book model structure
- User management
- Database routing (V1 read/write support)

Enhance:
- Book model: Add price, description, category
- DataInitializer: Add V2 test data
- Inventory tracking
```

---

## SECTION 6: PERFORMANCE REQUIREMENTS

### 6.1 Response Time Targets
- Cache hits: 1-5ms
- Database queries: 10-50ms
- Order creation: 100-200ms
- Cart operations: 50-100ms

### 6.2 Concurrency Requirements
- Atomic inventory decrements (prevent overselling)
- No race conditions on order cancellation
- DB-persisted shopping carts (survives session timeout)

### 6.3 Scalability Considerations
- Read replicas ready (V1 DB routing applies)
- Cache for frequently accessed inventory
- Pagination: Max 50 items per page, default 20

---

## SECTION 7: DELIVERABLES CHECKLIST

### 7.1 Code Deliverables
- [ ] Order service + implementation
- [ ] Shopping cart service + implementation
- [ ] Inventory service + implementation
- [ ] Order V2 controller
- [ ] Shopping cart V2 controller
- [ ] Order + OrderItem models
- [ ] ShoppingCart + CartItem models
- [ ] Inventory model
- [ ] AuditLogger component
- [ ] AccessLogger component
- [ ] AppConstants utility
- [ ] PaginationUtils utility
- [ ] AuthenticationHelper utility
- [ ] PageResponseBuilder utility
- [ ] Logback configuration
- [ ] Flyway V3 migration
- [ ] DataInitializer updates

### 7.2 Test Deliverables
- [ ] InventoryServiceImplTest (15+ tests)
- [ ] OrderServiceImplTest (20+ tests)
- [ ] ShoppingCartServiceImplTest (20+ tests)
- [ ] OrderV2ControllerTest (10+ tests)
- [ ] ShoppingCartV2ControllerTest (12+ tests)
- [ ] All tests passing
- [ ] Coverage report generated
- [ ] Quality gates verified

### 7.3 Documentation Deliverables
- [ ] API documentation (endpoints, request/response)
- [ ] Architecture documentation
- [ ] Quality gates documentation
- [ ] Audit logging documentation
- [ ] README.md updated
- [ ] Quick start guide
- [ ] Deployment checklist

### 7.4 Configuration Deliverables
- [ ] build.gradle updated
- [ ] Logback-spring.xml configured
- [ ] Flyway V3 migration created
- [ ] application.properties updated
- [ ] Docker configuration ready

---

## SECTION 8: EXECUTION PHASES (IN ORDER)

### PHASE 1: Foundation (2 hours)
1. Create Order, OrderItem, Inventory models
2. Create repositories
3. Create service interfaces
4. Flyway V3 migration

### PHASE 2: Order Service (2 hours)
1. Implement OrderService
2. Implement OrderV2Controller
3. Create 20+ unit tests
4. Test integration

### PHASE 3: Shopping Cart Service (2 hours)
1. Implement ShoppingCartService
2. Implement ShoppingCartV2Controller
3. Create 20+ unit tests
4. Test integration

### PHASE 4: Inventory & Caching (1.5 hours)
1. Implement InventoryService
2. Add caching configuration
3. Create 15+ unit tests
4. Verify cache behavior

### PHASE 5: Audit Logging (1.5 hours)
1. Create AuditLogger component
2. Create AccessLogger component
3. Configure Logback
4. Integrate into services

### PHASE 6: Quality Gates (1 hour)
1. Configure JaCoCo
2. Create utility classes (constants, pagination, auth helper, etc.)
3. Fix code quality issues
4. Verify 80%+ coverage

---

## SECTION 9: VERIFICATION PROCEDURES

### 9.1 Build Verification
```bash
./gradlew clean build
# Expected: BUILD SUCCESS
```

### 9.2 Test Verification
```bash
./gradlew test
# Expected: All 77+ tests pass
```

### 9.3 Coverage Verification
```bash
./gradlew jacocoTestCoverageVerification
# Expected: BUILD SUCCESS with 85%+ coverage
```

### 9.4 Manual API Testing
```bash
# Create order
curl -u user:userpass -X POST http://localhost:9090/v2/orders ...

# Add to cart
curl -u user:userpass -X POST http://localhost:9090/v2/shopping-cart/items ...

# Check logs
tail -f logs/audit.log
tail -f logs/access.log
```

---

## SECTION 10: DOCUMENTATION TO GENERATE

### 10.1 API Documentation
- Endpoint list with request/response examples
- Authentication requirements
- Error codes and messages

### 10.2 Architecture Documentation
- Component diagram
- Data flow diagram
- Sequence diagrams for key operations

### 10.3 Testing Documentation
- Test strategy
- Test coverage report location
- How to run tests

### 10.4 Deployment Documentation
- Prerequisites
- Docker setup
- Database setup
- Running the application
- Troubleshooting

---

## SECTION 11: COMMON PATTERNS TO USE

### 11.1 Service Implementation Pattern
```java
@Service
@Transactional
public class MyServiceImpl implements MyService {
    private final MyRepository repository;
    private final AuditLogger auditLogger;
    
    public MyServiceImpl(MyRepository repository, AuditLogger auditLogger) {
        this.repository = repository;
        this.auditLogger = auditLogger;
    }
    
    @Override
    public ResultDto doSomething(Long userId, Request request) {
        // Validate inputs
        // Call repository
        // Log via auditLogger
        // Return DTO
    }
}
```

### 11.2 Unit Test Pattern
```java
@ExtendWith(MockitoExtension.class)
class MyServiceTest {
    @Mock
    private MyRepository repository;
    
    @InjectMocks
    private MyServiceImpl service;
    
    @Nested
    @DisplayName("Method Name Tests")
    class MethodNameTests {
        @Test
        void shouldSucceed() { }
        
        @Test
        void shouldThrowException() { }
    }
}
```

### 11.3 Controller Pattern
```java
@RestController
@RequestMapping("/v2/endpoint")
public class MyController {
    private final MyService service;
    private final AuthenticationHelper helper;
    
    @PostMapping
    @WithMockUser
    public ResponseEntity<Dto> create(
            @RequestBody Request request,
            Authentication auth) {
        Long userId = helper.getUserIdFromAuthentication(auth);
        return ResponseEntity.status(201).body(service.create(userId, request));
    }
}
```

---

## SECTION 12: WHAT TO DO IF ISSUES ARISE

### 12.1 Common Issues & Solutions
| Issue | Solution |
|-------|----------|
| Tests fail | Check mock setup, verify exception messages |
| Coverage below 80% | Add tests for uncovered methods, check reports |
| Build fails | Run `./gradlew clean build`, check compiler errors |
| Logs not appearing | Verify logback-spring.xml, check log dir permissions |
| Concurrency issues | Verify @Transactional on methods, check atomic operations |

### 12.2 Debugging Tips
- Use `--tests TestClassName` to run specific test
- Use `./gradlew -i` for verbose output
- Check `build/reports/jacoco/test/html/index.html` for coverage
- View logs in `logs/` directory

---

## SECTION 13: SUCCESS CRITERIA

### 13.1 Functional Success
- [x] All endpoints working (POST, GET, PUT, DELETE)
- [x] Orders create/complete/cancel properly
- [x] Shopping cart CRUD operations work
- [x] Inventory tracks correctly
- [x] Caching works (1-5ms response times)
- [x] Audit logs generated
- [x] Access logs generated

### 13.2 Quality Success
- [x] 77+ unit tests passing
- [x] 85%+ code coverage
- [x] Zero compilation errors
- [x] Zero security vulnerabilities
- [x] All DRY violations eliminated
- [x] Code quality standards met

### 13.3 Deployment Success
- [x] Docker image builds
- [x] Application starts without errors
- [x] All migrations apply
- [x] Test data seeds correctly
- [x] Endpoints respond correctly

---

## SECTION 14: HANDOFF NOTES

### 14.1 For Next Developer
- All code follows Spring Boot best practices
- Every service has corresponding unit tests (90% coverage)
- Every controller has corresponding tests (85% coverage)
- All business logic is documented with JavaDoc
- Audit logging captures all important events
- Quality gates prevent regressions

### 14.2 Future Enhancement Ideas
- Add reviews and ratings for books
- Add wishlist feature
- Add order history search
- Add inventory analytics
- Add user preferences/recommendations
- Implement payment integration
- Add email notifications

### 14.3 Technical Debt
- None currently (code quality at 9.5/10)
- Optional optimization: Batch fetch books in DTOs (Phase 2)
- Optional enhancement: Add SLF4J logging (Phase 2)

---

## SECTION 15: ADDITIONAL RESOURCES

### 15.1 Configuration Files
- build.gradle: Contains JaCoCo, Mockito, SpringBoot config
- logback-spring.xml: Logging configuration
- application.properties: Spring configuration

### 15.2 Documentation Files
- README.md: Project overview and setup
- AUDIT_LOGGING_GUIDE.md: Audit logging details
- QUALITY_GATES_IMPLEMENTATION.md: Testing guide
- V2_API_DOCUMENTATION.md: API reference

### 15.3 Generated Reports
- build/reports/jacoco/test/html/index.html: Coverage report
- build/test-results/: Test execution results
- logs/audit.log: Audit trail
- logs/access.log: Login/access events

---

## HOW TO USE THIS DOCUMENT

### For New Projects
1. Fill out Sections 1-7 before starting development
2. Share with AI assistant
3. Reference during development
4. Update as requirements change

### For Code Reviews
1. Check Section 3 (requirements)
2. Verify against Section 4 (quality standards)
3. Validate Section 13 (success criteria)

### For Onboarding
1. Read Sections 1-2 for context
2. Review Sections 3-5 for features
3. Study Section 11 for patterns
4. Reference Section 14 for handoff notes

---

**Document Version:** 1.0  
**Created:** February 1, 2026  
**Status:** Template for Future Use  
**Last Updated:** February 1, 2026  

This document represents the complete specification that guided the development of the Bookstore V2 API. Using this format for future projects will significantly improve collaboration efficiency with AI developers.
