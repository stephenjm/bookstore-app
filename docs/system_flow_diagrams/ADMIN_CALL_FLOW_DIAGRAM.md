# Admin Call Flow Diagram - Bookstore V2 API

**Date:** February 1, 2026  
**Purpose:** Visual representation of admin operations and workflows  
**Scope:** All admin-accessible endpoints and operations  

---

## 1. ADMIN AUTHENTICATION FLOW

```
┌─────────────────┐
│   Admin User    │
└────────┬────────┘
         │
         │ 1. Login with credentials
         │ POST /auth/login
         ▼
┌──────────────────────────┐
│ AuthController           │
│ - Validate credentials   │
└────────┬─────────────────┘
         │
         │ 2. Check username/password
         │ PBKDF2 decrypt
         ▼
┌──────────────────────────┐
│ UserRepository           │
│ findByUsername()         │
└────────┬─────────────────┘
         │
         │ 3. Verify ROLE_ADMIN
         ▼
┌──────────────────────────┐
│ AuthenticationManager    │
│ - Update lastAccess      │
│ - Generate session       │
└────────┬─────────────────┘
         │
         │ 4. Return JWT/Session
         │ HTTP 200 OK
         ▼
┌──────────────────┐
│  Admin Logged In │
│  (Authenticated) │
└──────────────────┘
```

---

## 2. ADMIN BOOK MANAGEMENT FLOW

### 2.1 Add New Book

```
┌─────────────────┐
│   Admin User    │
│  (Authenticated)│
└────────┬────────┘
         │
         │ 1. Create book with metadata
         │ POST /v2/admin/books
         │ (ROLE_ADMIN required)
         ▼
┌──────────────────────────┐
│ BookV2Controller         │
│ @PostMapping("/admin/")  │
└────────┬─────────────────┘
         │
         │ 2. Validate input
         │ - ISBN-13 format
         │ - Unique ISBN
         │ - Required fields
         ▼
┌──────────────────────────┐
│ BookService              │
│ createBook()             │
└────────┬─────────────────┘
         │
         │ 3. Save book to DB
         ▼
┌──────────────────────────┐
│ BookRepository           │
│ save(book)               │
└────────┬─────────────────┘
         │
         │ 4. Clear cache
         │ @CacheEvict("books")
         ▼
┌──────────────────────────┐
│ InventoryService         │
│ createInventoryForBook() │
│ (initial quantity = 1)   │
└────────┬─────────────────┘
         │
         │ 5. Create inventory entry
         ▼
┌──────────────────────────┐
│ InventoryRepository      │
│ save(inventory)          │
└────────┬─────────────────┘
         │
         │ 6. Audit log
         │ AuditLogger.logBookCreated()
         ▼
┌──────────────────┐
│  Book Added      │
│  HTTP 201        │
│  Created         │
└──────────────────┘
```

### 2.2 Update Book Details

```
┌─────────────────┐
│   Admin User    │
└────────┬────────┘
         │
         │ 1. Update book metadata
         │ PUT /v2/admin/books/{isbn}
         ▼
┌──────────────────────────┐
│ BookV2Controller         │
│ @PutMapping("/admin/")   │
└────────┬─────────────────┘
         │
         │ 2. Fetch existing book
         ▼
┌──────────────────────────┐
│ BookRepository           │
│ findById(isbn)           │
└────────┬─────────────────┘
         │
         │ 3. Validate ISBN-13
         │    (no ISBN changes)
         ▼
┌──────────────────────────┐
│ BookService              │
│ updateBook()             │
└────────┬─────────────────┘
         │
         │ 4. Update fields
         │ - title, author
         │ - publisher, price
         │ - description, category
         ▼
┌──────────────────────────┐
│ BookRepository           │
│ save(updatedBook)        │
└────────┬─────────────────┘
         │
         │ 5. Evict cache
         │ @CacheEvict("books")
         │ @CacheEvict("inventory")
         ▼
┌──────────────────┐
│  Book Updated    │
│  HTTP 200 OK     │
└──────────────────┘
```

### 2.3 Delete Book

```
┌─────────────────┐
│   Admin User    │
└────────┬────────┘
         │
         │ 1. Delete book
         │ DELETE /v2/admin/books/{isbn}
         ▼
┌──────────────────────────┐
│ BookV2Controller         │
│ @DeleteMapping("/admin")│
└────────┬─────────────────┘
         │
         │ 2. Verify book exists
         ▼
┌──────────────────────────┐
│ BookRepository           │
│ findById(isbn)           │
└────────┬─────────────────┘
         │
         │ 3. Check for active orders
         │ (Cannot delete if pending)
         ▼
┌──────────────────────────┐
│ OrderRepository          │
│ findByBookIsbn()         │
└────────┬─────────────────┘
         │
    NO   │   YES
    ┌────┴────┐
    │          │ (Orders exist)
    │          │ Return HTTP 409
    │          │ Conflict
    │          │
    │    ┌─────────────────┐
    │    │ Cannot Delete   │
    │    │ Book in Use     │
    │    └─────────────────┘
    │
    │ 4. Delete book & inventory
    ▼
┌──────────────────────────┐
│ BookRepository           │
│ deleteById(isbn)         │
└────────┬─────────────────┘
         │
         │ 5. Delete inventory
         ▼
┌──────────────────────────┐
│ InventoryRepository      │
│ deleteByBookIsbn()       │
└────────┬─────────────────┘
         │
         │ 6. Clear cache
         │ @CacheEvict("books")
         │ @CacheEvict("inventory")
         ▼
┌──────────────────┐
│  Book Deleted    │
│  HTTP 204        │
│  No Content      │
└──────────────────┘
```

---

## 3. ADMIN INVENTORY MANAGEMENT FLOW

### 3.1 Adjust Inventory (Stock Addition)

```
┌─────────────────┐
│   Admin User    │
└────────┬────────┘
         │
         │ 1. Add stock
         │ POST /v2/admin/inventory/{isbn}/add
         │ Body: { quantity: 50 }
         ▼
┌──────────────────────────┐
│ InventoryV2Controller    │
│ @PostMapping("/add")     │
└────────┬─────────────────┘
         │
         │ 2. Validate quantity
         │ - quantity > 0
         │ - quantity <= 1000
         ▼
┌──────────────────────────┐
│ InventoryService         │
│ incrementInventory()     │
└────────┬─────────────────┘
         │
         │ 3. Fetch inventory
         ▼
┌──────────────────────────┐
│ InventoryRepository      │
│ findByBookIsbn()         │
└────────┬─────────────────┘
         │
         │ 4. Update quantity
         │ new = old + 50
         ▼
┌──────────────────────────┐
│ InventoryRepository      │
│ save(updated)            │
└────────┬─────────────────┘
         │
         │ 5. Evict cache
         │ @CacheEvict("inventory")
         ▼
┌──────────────────────────┐
│ AuditLogger              │
│ logInventoryAdjustment() │
│ ACTION=INVENTORY_ADD     │
└────────┬─────────────────┘
         │
         │ 6. Response
         ▼
┌──────────────────────────┐
│ Return InventoryDto      │
│ { isbn, quantity: 150 }  │
│ HTTP 200 OK              │
└──────────────────────────┘
```

### 3.2 View Inventory Levels

```
┌─────────────────┐
│   Admin User    │
└────────┬────────┘
         │
         │ 1. Get all inventory
         │ GET /v2/admin/inventory?page=0&size=20
         ▼
┌──────────────────────────┐
│ InventoryV2Controller    │
│ @GetMapping              │
└────────┬─────────────────┘
         │
         │ 2. Normalize pagination
         │ PaginationUtils.normalizePage()
         ▼
┌──────────────────────────┐
│ InventoryService         │
│ getAllInventory(pageable)│
└────────┬─────────────────┘
         │
         │ 3. Query database
         ▼
┌──────────────────────────┐
│ InventoryRepository      │
│ findAll(pageable)        │
│ (Spring Data Page)       │
└────────┬─────────────────┘
         │
         │ 4. Build response
         │ PageResponseBuilder
         │ .buildPageResponse()
         ▼
┌──────────────────────────┐
│ Return Page<InventoryDto>│
│ {                        │
│   content: [             │
│     {isbn, quantity}     │
│   ],                     │
│   page: {                │
│     totalElements: 500   │
│     totalPages: 25       │
│   }                      │
│ }                        │
│ HTTP 200 OK              │
└──────────────────────────┘
```

---

## 4. ADMIN ORDER MANAGEMENT FLOW

### 4.1 Mark Order as Complete

```
┌─────────────────┐
│   Admin User    │
└────────┬────────┘
         │
         │ 1. Complete order
         │ POST /v2/orders/{orderId}/complete
         │ (ROLE_ADMIN required)
         ▼
┌──────────────────────────┐
│ OrderV2Controller        │
│ @PostMapping("/complete")│
└────────┬─────────────────┘
         │
         │ 2. Extract admin ID
         │ AuthenticationHelper
         │ .getUserIdFromAuth()
         ▼
┌──────────────────────────┐
│ OrderService             │
│ completeOrder()          │
└────────┬─────────────────┘
         │
         │ 3. Fetch order
         ▼
┌──────────────────────────┐
│ OrderRepository          │
│ findById(orderId)        │
└────────┬─────────────────┘
         │
         │ 4. Check status
    ┌────┴────┐
    │          │
  PENDING   NOT PENDING
    │          │
    │    HTTP 400
    │    Bad Request
    │    "Cannot complete
    │    non-pending order"
    │
    │ 5. Update status
    ▼
┌──────────────────────────┐
│ Order.setStatus(         │
│   ORDER_STATUS_COMPLETED)│
└────────┬─────────────────┘
         │
         │ 6. Save to DB
         ▼
┌──────────────────────────┐
│ OrderRepository          │
│ save(order)              │
└────────┬─────────────────┘
         │
         │ 7. Audit log
         ▼
┌──────────────────────────┐
│ AuditLogger              │
│ logOrderCompleted()      │
│ admin + orderId          │
└────────┬─────────────────┘
         │
         │ 8. Response
         ▼
┌──────────────────────────┐
│ Return OrderDto          │
│ { id, status: COMPLETED }│
│ HTTP 200 OK              │
└──────────────────────────┘
```

### 4.2 View All Orders (Paginated)

```
┌─────────────────┐
│   Admin User    │
└────────┬────────┘
         │
         │ 1. Get all orders
         │ GET /v2/admin/orders?page=0&size=20
         ▼
┌──────────────────────────┐
│ OrderV2Controller        │
│ (if admin endpoint added)│
└────────┬─────────────────┘
         │
         │ 2. Normalize pagination
         │ Default: 20 items
         │ Max: 50 items
         ▼
┌──────────────────────────┐
│ OrderService             │
│ getAllOrders(pageable)   │
└────────┬─────────────────┘
         │
         │ 3. Query all orders
         ▼
┌──────────────────────────┐
│ OrderRepository          │
│ findAll(pageable)        │
└────────┬─────────────────┘
         │
         │ 4. Build response
         │ with pagination metadata
         ▼
┌──────────────────────────┐
│ Return Page<OrderDto>    │
│ HTTP 200 OK              │
│ { content: [...],        │
│   page: {...} }          │
└──────────────────────────┘
```

---

## 5. ADMIN ANALYTICS/REPORTING FLOW

### 5.1 Get Inventory Status Report

```
┌─────────────────┐
│   Admin User    │
│ (Dashboard)     │
└────────┬────────┘
         │
         │ 1. Request inventory report
         │ GET /v2/admin/reports/inventory
         ▼
┌──────────────────────────┐
│ ReportController         │
│ (if implemented)         │
└────────┬─────────────────┘
         │
         │ 2. Query all books & inventory
         ▼
┌──────────────────────────┐
│ BookRepository           │
│ findAll()                │
└────────┬─────────────────┘
         │
         │ 3. For each book:
         │    Get inventory level
         ▼
┌──────────────────────────┐
│ InventoryRepository      │
│ findByBookIsbn(isbn)     │
│ (Called multiple times)  │
└────────┬─────────────────┘
         │
         │ 4. Aggregate data
         │ - Total books: N
         │ - Low stock: M
         │ - Out of stock: L
         ▼
┌──────────────────────────┐
│ Return Report            │
│ {                        │
│   totalBooks: 500,       │
│   lowStockItems: 45,     │
│   outOfStock: 12,        │
│   totalValue: $XX,XXX    │
│ }                        │
│ HTTP 200 OK              │
└──────────────────────────┘
```

### 5.2 Get Sales Report

```
┌─────────────────┐
│   Admin User    │
└────────┬────────┘
         │
         │ 1. Request sales report
         │ GET /v2/admin/reports/sales
         │ ?startDate=2026-02-01&endDate=2026-02-28
         ▼
┌──────────────────────────┐
│ ReportController         │
└────────┬─────────────────┘
         │
         │ 2. Query orders by date range
         ▼
┌──────────────────────────┐
│ OrderRepository          │
│ findByOrderDateBetween() │
└────────┬─────────────────┘
         │
         │ 3. Calculate metrics
         │ - Total orders
         │ - Total revenue
         │ - Average order value
         │ - Top selling books
         ▼
┌──────────────────────────┐
│ Return SalesReport       │
│ {                        │
│   period: "Feb 2026",    │
│   totalOrders: 150,      │
│   totalRevenue: $3,500,  │
│   avgOrderValue: $23.33, │
│   topBooks: [...]        │
│ }                        │
│ HTTP 200 OK              │
└──────────────────────────┘
```

---

## 6. ADMIN USER MANAGEMENT FLOW

### 6.1 Register New Admin (Protected Endpoint)

```
┌──────────────────────────┐
│ Existing Admin User      │
│ (Super admin required)   │
└────────┬─────────────────┘
         │
         │ 1. Create new admin
         │ POST /v2/admin/users/register-admin
         │ Body: {
         │   username: "newadmin",
         │   password: "SecurePass123!"
         │ }
         ▼
┌──────────────────────────┐
│ AdminController          │
│ @PostMapping("/register")│
└────────┬─────────────────┘
         │
         │ 2. Validate input
         │ - Username not exists
         │ - Password meets policy
         │   (8+ chars, special chars)
         ▼
┌──────────────────────────┐
│ UserService              │
│ registerAdmin()          │
└────────┬─────────────────┘
         │
         │ 3. Hash password
         │ PBKDF2 encryption
         ▼
┌──────────────────────────┐
│ Create User entity       │
│ - username               │
│ - encrypted password     │
│ - role: ROLE_ADMIN       │
│ - lastAccess: null       │
└────────┬─────────────────┘
         │
         │ 4. Save to DB
         ▼
┌──────────────────────────┐
│ UserRepository           │
│ save(user)               │
└────────┬─────────────────┘
         │
         │ 5. Audit log
         ▼
┌──────────────────────────┐
│ AuditLogger              │
│ logAdminCreated()        │
│ by: existingAdmin        │
│ new: newadmin            │
└────────┬─────────────────┘
         │
         │ 6. Response
         ▼
┌──────────────────────────┐
│ Return UserDto           │
│ { username, role, id }   │
│ HTTP 201 Created         │
└──────────────────────────┘
```

---

## 7. ADMIN ACTIVITY AUDIT TRAIL FLOW

### 7.1 View Audit Logs

```
┌─────────────────┐
│   Admin User    │
│ (Security team) │
└────────┬────────┘
         │
         │ 1. Get audit trail
         │ GET /v2/admin/logs/audit
         │ ?action=BOOK_CREATED&limit=50
         ▼
┌──────────────────────────┐
│ AuditController          │
│ (if implemented)         │
└────────┬─────────────────┘
         │
         │ 2. Query audit logs
         │ (Read from: logs/audit.log)
         ▼
┌──────────────────────────┐
│ AuditLog file parser     │
│ Read & filter:           │
│ - By action type         │
│ - By username            │
│ - By date range          │
│ - By resource type       │
└────────┬─────────────────┘
         │
         │ 3. Format response
         ▼
┌──────────────────────────┐
│ Return AuditTrail        │
│ [                        │
│   {                      │
│     timestamp,           │
│     user,                │
│     action,              │
│     resource,            │
│     result,              │
│     details              │
│   }, ...                 │
│ ]                        │
│ HTTP 200 OK              │
└──────────────────────────┘
```

### 7.2 View Access Logs

```
┌─────────────────┐
│   Admin User    │
│ (Security team) │
└────────┬────────┘
         │
         │ 1. Get access logs
         │ GET /v2/admin/logs/access
         │ ?event=LOGIN_FAILURE&limit=50
         ▼
┌──────────────────────────┐
│ AccessLogController      │
└────────┬─────────────────┘
         │
         │ 2. Query access logs
         │ (Read from: logs/access.log)
         ▼
┌──────────────────────────┐
│ AccessLog file parser    │
│ Filter by:               │
│ - Event type             │
│ - Username               │
│ - IP address             │
│ - Date range             │
└────────┬─────────────────┘
         │
         │ 3. Detect patterns
         │ - Brute force attacks
         │ - Unusual access times
         │ - Rate limiting triggers
         ▼
┌──────────────────────────┐
│ Return AccessTrail       │
│ [                        │
│   {                      │
│     timestamp,           │
│     username,            │
│     event,               │
│     ip,                  │
│     status               │
│   }, ...                 │
│ ]                        │
│ HTTP 200 OK              │
└──────────────────────────┘
```

---

## 8. COMPLETE ADMIN DASHBOARD FLOW

### 8.1 Initial Dashboard Load

```
┌─────────────────┐
│   Admin User    │
│ Opens Dashboard │
└────────┬────────┘
         │
         │ Parallel requests:
         │ 1. GET /v2/admin/dashboard/stats
         │ 2. GET /v2/admin/reports/sales
         │ 3. GET /v2/admin/reports/inventory
         │ 4. GET /v2/admin/logs/recent
         ▼
┌──────────────────────────┐
│ DashboardController      │
│ (Main coordinator)       │
└────────┬─────────────────┘
         │
    ┌────┼────┬────┬────┐
    │    │    │    │    │
    ▼    ▼    ▼    ▼    ▼
   [1]  [2]  [3]  [4]  [5]
    │    │    │    │    │
    ▼    ▼    ▼    ▼    ▼
Stats  Sales Inv Recent Auth
Report Report  Logs    Status

    │    │    │    │    │
    ▼    ▼    ▼    ▼    ▼
┌──────────────────────────┐
│ Aggregate all data       │
│ Cache dashboard response │
│ (2 hour TTL)             │
└────────┬─────────────────┘
         │
         │ Return Dashboard
         │ {
         │   stats: {...},
         │   sales: {...},
         │   inventory: {...},
         │   recentActivity: [...],
         │   systemHealth: {...}
         │ }
         │ HTTP 200 OK
         ▼
┌──────────────────────────┐
│ Admin Dashboard Rendered │
│ (Real-time updates)      │
└──────────────────────────┘
```

---

## 9. ERROR HANDLING FLOW (Admin Operations)

### 9.1 Authorization Failure

```
┌─────────────────┐
│   Non-Admin     │
│     User        │
└────────┬────────┘
         │
         │ Attempt: DELETE /v2/admin/books/{isbn}
         ▼
┌──────────────────────────┐
│ BookV2Controller         │
│ @DeleteMapping("/admin")│
└────────┬─────────────────┘
         │
         │ @PreAuthorize("hasRole('ADMIN')")
         │ Check: ROLE_ADMIN?
         ▼
    NO   │   YES
    ┌────┴────┐
    │         │
    │    Proceed
    │         │
    ▼
Spring Security
intercepts

    ▼
┌──────────────────────────┐
│ AccessLogger             │
│ logPermissionDenied()    │
│ - username               │
│ - endpoint               │
│ - required role: ADMIN   │
│ - actual role: USER      │
└────────┬─────────────────┘
         │
         │ Return Error
         ▼
┌──────────────────────────┐
│ HTTP 403 Forbidden       │
│ {                        │
│   error: "Access Denied",│
│   message: "User must..." │
│   timestamp               │
│ }                        │
└──────────────────────────┘
```

### 9.2 Validation Error

```
┌─────────────────┐
│   Admin User    │
└────────┬────────┘
         │
         │ POST /v2/admin/books
         │ Body: {
         │   isbn: "123",  ❌ Invalid (not 13 digits)
         │   title: "",    ❌ Empty
         │   author: "..."
         │ }
         ▼
┌──────────────────────────┐
│ BookV2Controller         │
│ @PostMapping("/admin")   │
└────────┬─────────────────┘
         │
         │ @Valid @RequestBody
         │ Validate against constraints
         ▼
┌──────────────────────────┐
│ Validation fails         │
│ - ISBN pattern invalid   │
│ - Title required         │
└────────┬─────────────────┘
         │
         │ AuditLogger
         │ .logFailure()
         ▼
┌──────────────────────────┐
│ HTTP 400 Bad Request     │
│ {                        │
│   error: "Invalid input",│
│   violations: [          │
│     {                    │
│       field: "isbn",     │
│       message: "Must be" │
│     },                   │
│     {                    │
│       field: "title",    │
│       message: "Required"│
│     }                    │
│   ]                      │
│ }                        │
└──────────────────────────┘
```

---

## 10. ADMIN CONCURRENT OPERATIONS FLOW

### 10.1 Race Condition Handling: Inventory Adjustments

```
Admin 1                              Admin 2
│                                    │
│ 1. GET /v2/admin/inventory/ISBN   │
│    Read: quantity = 100            │
│                                    │
│                                    │ 1. GET /v2/admin/inventory/ISBN
│                                    │    Read: quantity = 100
│                                    │
│ 2. POST /add                       │
│    quantity = 50                   │
│    Calculation: 100 + 50 = 150     │
│                                    │ 2. POST /add
│                                    │    quantity = 30
│                                    │    Calculation: 100 + 30 = 130
│                                    │
│ 3. Save: SET quantity = 150        │
│                                    │ 3. Save: SET quantity = 130
│                                    │    (Last write wins - PROBLEM!)
▼                                    ▼
Database now shows: 130 (incorrect!)
Expected: 180
Problem: Race condition
Solution: @Transactional + 
         Pessimistic locking
         OR
         Database constraints
```

**Resolution:**

```
Admin 1                              Admin 2
│                                    │
│ 1. BEGIN TRANSACTION               │
│    SELECT inventory WHERE isbn=X   │
│    FOR UPDATE (lock)               │
│                                    │
│                                    │ 1. BEGIN TRANSACTION
│                                    │    SELECT (waits for lock)
│                                    │
│ 2. quantity = 100 + 50 = 150      │
│                                    │
│ 3. UPDATE inventory SET quantity   │
│    COMMIT (release lock)           │
│                                    │ 2. (Lock acquired now)
│                                    │    quantity = 150 + 30 = 180
│                                    │    UPDATE inventory
│                                    │    COMMIT
▼                                    ▼
Database shows: 180 ✅ (Correct!)
```

---

## 11. ADMIN SESSION MANAGEMENT FLOW

```
┌─────────────────┐
│   Admin Login   │
└────────┬────────┘
         │
         │ Authenticate
         ▼
┌──────────────────────────┐
│ Session Created          │
│ - Session ID: ABC123     │
│ - lastAccess: 14:30:00   │
│ - Role: ADMIN            │
│ - Timeout: 30 min        │
└────────┬─────────────────┘
         │
         │ Active Operations
         │ (Session valid)
         ▼
┌──────────────────────────┐
│ Admin performing tasks   │
│ - Update books           │
│ - Adjust inventory       │
│ - View orders            │
│ - Check logs             │
└────────┬─────────────────┘
         │
    ┌────┴────┐
    │          │
 30 min pass  Active
    │          │
    │    Reset timeout
    │    lastAccess
    │          │
    ▼          ▼
Timeout    Continue
    │
    ▼
┌──────────────────────────┐
│ Session Expired          │
│ AccessLogger             │
│ logSessionTimeout()      │
│ - username: admin1       │
│ - duration: 30 min       │
└────────┬─────────────────┘
         │
         │ Redirect to login
         ▼
┌──────────────────────────┐
│ HTTP 401 Unauthorized    │
│ Session expired          │
│ Please login again       │
└──────────────────────────┘
```

---

## 12. KEY DECISION POINTS FOR ADMINS

```
┌──────────────────────────────────────────┐
│ Admin starts task                        │
└────────┬─────────────────────────────────┘
         │
    ┌────┴─────────────────────┬───────────────┐
    │                          │               │
 Book Ops              Inventory Ops      Order Ops
    │                          │               │
    ├─Add Book                 │               │
    ├─Update Book              ├─View Levels   │
    ├─Delete Book              ├─Add Stock     │
    │                          │               │
    │                     ┌────┴────┐    ├─Complete Order
    │                     │          │    ├─View Orders
    │                  Low Stock?    │    ├─Cancel Order
    │                     │          │    │
    │               YES   NO          │    │ 
    │                │     │         │    │
    │          Alert  │    │         │    │
    │                │     │         │    │
    └────┬────────────┴─────┴────────┴────┴────┬────┘
         │
    ┌────┴─────────────────────────────────────┐
    │ All operations logged to audit.log       │
    │ All access logged to access.log          │
    │ Success/Failure recorded                 │
    └─────────────────────────────────────────┘
```

---

## 13. ADMIN QUICK REFERENCE - COMMON WORKFLOWS

### Daily Morning Checklist
```
1. Check Dashboard
   GET /v2/admin/dashboard/stats
   
2. Review Low Stock Items
   GET /v2/admin/reports/inventory
   Filter: Low stock items
   
3. Check Sales Yesterday
   GET /v2/admin/reports/sales
   Date range: yesterday
   
4. Review Failed Login Attempts
   GET /v2/admin/logs/access
   Event: LOGIN_FAILURE
   
5. Check System Audit Trail
   GET /v2/admin/logs/audit
   Time: Last 24 hours
```

### Weekly Book Inventory Update
```
1. Review inventory levels
   GET /v2/admin/inventory?page=0&size=50
   
2. For low-stock items:
   POST /v2/admin/inventory/{isbn}/add
   Add quantity based on sales
   
3. For discontinued items:
   DELETE /v2/admin/books/{isbn}
   (Only if no active orders)
   
4. Add new releases:
   POST /v2/admin/books
   Create with initial inventory
   
5. Verify all changes in audit log
   GET /v2/admin/logs/audit
```

### Monthly Analysis
```
1. Generate sales report
   GET /v2/admin/reports/sales
   Date range: This month
   
2. Identify best sellers
   Analyze TOP BOOKS from report
   
3. Check inventory turnover
   GET /v2/admin/reports/inventory
   Calculate: Sold / Average Stock
   
4. Review user activity
   GET /v2/admin/logs/access
   Identify patterns
   
5. Security audit
   GET /v2/admin/logs/access
   Event: UNAUTHORIZED_ACCESS, RATE_LIMIT
```

---

## 14. ADMIN API ENDPOINTS SUMMARY

```
AUTHENTICATION
POST   /auth/login                        - Admin login

BOOK MANAGEMENT  
POST   /v2/admin/books                    - Create book
PUT    /v2/admin/books/{isbn}             - Update book
DELETE /v2/admin/books/{isbn}             - Delete book

INVENTORY MANAGEMENT
GET    /v2/admin/inventory                - List all (paginated)
GET    /v2/admin/inventory/{isbn}         - Get specific item
POST   /v2/admin/inventory/{isbn}/add     - Increase stock
POST   /v2/admin/inventory/{isbn}/remove  - Decrease stock

ORDER MANAGEMENT
GET    /v2/admin/orders                   - List all orders
POST   /v2/orders/{orderId}/complete      - Mark complete (ADMIN role)

REPORTING
GET    /v2/admin/reports/sales            - Sales report
GET    /v2/admin/reports/inventory        - Inventory report
GET    /v2/admin/dashboard/stats          - Dashboard summary

LOGGING
GET    /v2/admin/logs/audit               - Audit trail
GET    /v2/admin/logs/access              - Access logs

USER MANAGEMENT
POST   /v2/admin/users/register-admin     - Create new admin
GET    /v2/admin/users                    - List users
```

---

## 15. ADMIN SECURITY & COMPLIANCE FLOW

```
┌─────────────────┐
│ Admin Operation │
└────────┬────────┘
         │
         ├─ Authentication Check
         │  └─ HTTP Basic Auth
         │
         ├─ Authorization Check
         │  └─ @PreAuthorize("hasRole('ADMIN')")
         │
         ├─ Input Validation
         │  └─ @Valid constraints
         │
         ├─ Rate Limiting (Optional)
         │  └─ Max 100 requests/min
         │
         ├─ IP Validation (Optional)
         │  └─ Whitelist check
         │
         ├─ Transaction Management
         │  └─ @Transactional
         │     Atomic operations
         │
         ├─ Audit Logging
         │  └─ AuditLogger
         │     All changes recorded
         │
         ├─ Access Logging
         │  └─ AccessLogger
         │     All access logged
         │
         ├─ Cache Management
         │  └─ @CacheEvict
         │     Invalidate on change
         │
         └─ Error Handling
            └─ Try/catch
               Log errors
               Return safe messages
```

---

## NOTES

- **All timestamps** use ISO-8601 format (UTC)
- **All monetary values** are in USD with 2 decimals
- **All ISBNs** must be exactly 13 digits
- **All operations** are logged to audit/access logs
- **All admin actions** require ROLE_ADMIN
- **Session timeout** is 30 minutes of inactivity
- **Rate limiting** applies to prevent abuse
- **Caching** invalidates on write operations
- **Transactions** are atomic for data consistency

---

**Diagram Version:** 1.0  
**Created:** February 1, 2026  
**Scope:** Complete admin operations  
**Status:** Ready for reference  
