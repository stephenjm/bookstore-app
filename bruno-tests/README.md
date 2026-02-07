# Bruno E2E API Testing - Bookstore V2 API

**Version:** 1.0  
**Created:** February 2, 2026  
**Purpose:** End-to-end API testing for Bookstore V2 REST API

---

## 📋 Table of Contents

1. [Overview](#overview)
2. [Quick Start](#quick-start)
3. [Directory Structure](#directory-structure)
4. [Environment Configuration](#environment-configuration)
5. [Test Collections](#test-collections)
6. [Running Tests](#running-tests)
7. [CI/CD Integration](#cicd-integration)
8. [Troubleshooting](#troubleshooting)

---

## Overview

This Bruno test collection provides comprehensive e2e testing for the Bookstore V2 API, covering:

✅ **Authentication** - Login and token management  
✅ **Books API** - Retrieve books with inventory information  
✅ **Shopping Cart** - Full cart lifecycle management  
✅ **Orders** - Create, retrieve, complete, and cancel orders  

**Key Features:**
- Environment-based testing (Local, Dev, Production)
- Automatic token management
- Pre-request and post-response scripts
- Comprehensive assertions for each endpoint
- Portable configuration (relative paths)

---

## Quick Start

### 1. Install Bruno

```bash
# macOS
brew install bruno

# Linux
# Download from https://www.usebruno.com/downloads

# Windows
choco install bruno
```

### 2. Run Tests Locally

```bash
# Start the Spring Boot application
cd /path/to/project
./gradlew bootRun

# In another terminal, run tests
bruno run ./bruno-tests --env local
```

### 3. View Results

```
✓ 01_Auth_Login
  ✓ Login successful
  ✓ Auth token returned

✓ 02_Books_GetBook
  ✓ Get book successful
  ✓ Book has required fields
  ✓ Inventory info present

... (more test results)
```

---

## Directory Structure

```
bruno-tests/
├── bruno.json                          # Collection metadata
├── collections/                        # API request definitions
│   ├── 01_Auth_Login.bru
│   ├── 02_Books_GetBook.bru
│   ├── 03_Cart_AddItem.bru
│   ├── 04_Cart_GetCart.bru
│   ├── 05_Orders_CreateOrder.bru
│   ├── 06_Orders_GetOrder.bru
│   ├── 07_Orders_CompleteOrder.bru
│   ├── 08_Orders_ListOrders.bru
│   ├── 09_Cart_ClearCart.bru
│   └── 10_Orders_CancelOrder.bru
├── environments/                       # Environment configurations
│   ├── local.json
│   ├── dev.json
│   └── prod.json
└── README.md                           # This file
```

---

## Environment Configuration

### Local Environment

```json
{
  "baseUrl": "http://localhost:7100",
  "apiVersion": "v2",
  "username": "user",
  "password": "userpass",
  "adminUsername": "admin",
  "adminPassword": "adminpass"
}
```

**When to use:** Local development and testing

**Setup:**
1. Start Spring Boot: `./gradlew bootRun`
2. App runs on `http://localhost:7100`
3. Test users are auto-seeded by DataInitializer

**Important (security):** Do NOT commit real credentials to the repository. Instead:

- Copy `bruno-tests/environments/local.json.example` → `bruno-tests/environments/local.json` and update the `password`/`adminPassword` fields locally. The repository now includes `local.json.example` with placeholders and the real `local.json` is ignored by `.gitignore`.
- Alternatively, export environment variables in your shell before running Bruno:

```bash
export ADMIN_DEFAULT_PASSWORD="adminpass"
export USER_DEFAULT_PASSWORD="userpass"
bruno run ./bruno-tests --env local
```

This allows safe local testing without storing credentials in source control.

---

### Development Environment

```json
{
  "baseUrl": "https://dev-api.bookstore.com",
  "apiVersion": "v2",
  "username": "dev_user",
  "password": "dev_userpass"
}
```

**When to use:** Testing against development deployment

**Setup:**
1. Update `baseUrl` to your dev server URL
2. Update credentials if different from local
3. Run: `bruno run ./bruno-tests --env dev`

---

### Production Environment

```json
{
  "baseUrl": "https://api.bookstore.com",
  "apiVersion": "v2",
  "username": "prod_user",
  "password": "prod_userpass"
}
```

**When to use:** Smoke testing production (read-only operations recommended)

**Setup:**
1. Update `baseUrl` to your production URL
2. Use read-only test account credentials
3. Run: `bruno run ./bruno-tests --env prod`

---

## Test Collections

### 1. Authentication (01_Auth_Login)

**Purpose:** Login and retrieve authentication token

**Endpoint:** `POST /auth/login`

**What it tests:**
- ✅ Successful login with credentials
- ✅ Valid JWT token returned
- ✅ Token stored in variable for subsequent requests

**Usage:**
```bash
bruno run ./bruno-tests --env local
```

---

### 2. Books - Get Book (02_Books_GetBook)

**Purpose:** Retrieve book details with inventory information

**Endpoint:** `GET /v2/books/{isbn}`

**What it tests:**
- ✅ Book retrieval with valid ISBN
- ✅ Required fields present (isbn, title, author, availableQuantity)
- ✅ Inventory quantity is numeric
- ✅ Authentication required

**Example ISBN:** `9780306406157`

---

### 3. Shopping Cart - Add Item (03_Cart_AddItem)

**Purpose:** Add book to shopping cart

**Endpoint:** `POST /v2/shopping-cart/items?bookIsbn={isbn}&quantity={qty}`

**What it tests:**
- ✅ Item successfully added to cart
- ✅ Cart item count incremented
- ✅ Cart structure valid (cartId, items, totalPrice)

---

### 4. Shopping Cart - Get Cart (04_Cart_GetCart)

**Purpose:** Retrieve current shopping cart contents

**Endpoint:** `GET /v2/shopping-cart`

**What it tests:**
- ✅ Cart retrieval successful
- ✅ Cart structure complete (cartId, items, itemCount, totalPrice)
- ✅ Items array properly formatted

---

### 5. Orders - Create Order (05_Orders_CreateOrder)

**Purpose:** Create a new order from cart items

**Endpoint:** `POST /v2/orders`

**What it tests:**
- ✅ Order created successfully (201 status)
- ✅ Order has unique ID
- ✅ Initial status is PENDING
- ✅ Order structure complete (userId, orderDate, totalPrice, items)
- ✅ Order ID saved for subsequent requests

---

### 6. Orders - Get Order (06_Orders_GetOrder)

**Purpose:** Retrieve specific order details

**Endpoint:** `GET /v2/orders/{orderId}`

**What it tests:**
- ✅ Order retrieval successful
- ✅ Correct order returned (ID matches)
- ✅ Order structure complete
- ✅ Order items array valid

---

### 7. Orders - Complete Order (07_Orders_CompleteOrder)

**Purpose:** Complete order (Admin only)

**Endpoint:** `POST /v2/orders/{orderId}/complete`

**What it tests:**
- ✅ Order completed successfully (200 status)
- ✅ Order status changed to COMPLETED
- ✅ Admin authentication required

---

### 8. Orders - List Orders (08_Orders_ListOrders)

**Purpose:** Retrieve paginated list of user's orders

**Endpoint:** `GET /v2/orders?page=0&size=10`

**What it tests:**
- ✅ Orders list retrieved successfully
- ✅ Results are paginated
- ✅ Pagination metadata present (size, totalElements, totalPages)
- ✅ Content array exists

---

### 9. Shopping Cart - Clear Cart (09_Cart_ClearCart)

**Purpose:** Clear all items from shopping cart

**Endpoint:** `DELETE /v2/shopping-cart`

**What it tests:**
- ✅ Cart cleared successfully
- ✅ Item count is 0
- ✅ Items array is empty

---

### 10. Orders - Cancel Order (10_Orders_CancelOrder)

**Purpose:** Cancel a pending order

**Endpoint:** `POST /v2/orders/{orderId}/cancel`

**What it tests:**
- ✅ Order cancelled successfully (200 status)
- ✅ Order status changed to CANCELLED
- ✅ Can only cancel PENDING orders

---

## Running Tests

### Run All Tests

```bash
bruno run ./bruno-tests --env local
```

**Output:**
```
✓ 01_Auth_Login
  ✓ Login successful
  ✓ Auth token returned

✓ 02_Books_GetBook
  ✓ Get book successful
  ✓ Book has required fields
  ✓ Inventory info present

... (10 test collections × 2-4 assertions each)

Total: 26+ assertions passed
Time: ~2-5 seconds
```

---

### Run Specific Test

```bash
bruno run ./bruno-tests --env local --only "01_Auth_Login"
```

---

### Run Against Different Environment

```bash
# Development
bruno run ./bruno-tests --env dev

# Production (read-only recommended)
bruno run ./bruno-tests --env prod
```

---

### Use Bruno GUI

```bash
# Open interactive UI
bruno
# Then: File > Open > ./bruno-tests
# Select environment and run collections manually
```

---

## CI/CD Integration

### GitHub Actions Workflow

Create `.github/workflows/e2e-tests.yml`:

```yaml
name: E2E API Tests

on:
  push:
    branches: [ main, develop ]
  pull_request:
    branches: [ main ]

jobs:
  e2e-tests:
    runs-on: ubuntu-latest
    
    services:
      mysql:
        image: mysql:8.0
        env:
          MYSQL_ROOT_PASSWORD: root
          MYSQL_DATABASE: bookstore
        options: >-
          --health-cmd="mysqladmin ping"
          --health-interval=10s
          --health-timeout=5s
          --health-retries=3
        ports:
          - 3306:3306
    
    steps:
      - uses: actions/checkout@v3
      
      - name: Set up Java
        uses: actions/setup-java@v3
        with:
          java-version: '17'
          distribution: 'temurin'
      
      - name: Start application
        run: |
          ./gradlew bootRun &
          sleep 15
        env:
          SPRING_DATABASE_PRIMARY_URL: jdbc:mysql://localhost:3306/bookstore
      
      - name: Install Bruno CLI
        run: npm install -g @usebruno/cli
      
      - name: Run E2E Tests
        run: bruno run ./bruno-tests --env local
      
      - name: Upload results
        if: always()
        uses: actions/upload-artifact@v3
        with:
          name: bruno-test-results
          path: ./bruno-tests/results/
```

---

### GitLab CI Integration

Create `.gitlab-ci.yml`:

```yaml
e2e-tests:
  image: ubuntu:latest
  services:
    - mysql:8.0
  before_script:
    - apt-get update && apt-get install -y openjdk-17-jdk nodejs npm
    - npm install -g @usebruno/cli
  script:
    - ./gradlew bootRun &
    - sleep 15
    - bruno run ./bruno-tests --env local
  after_script:
    - pkill -f gradlew
```

---

## Troubleshooting

### Issue: "Connection refused" on localhost:7100

**Solution:**
```bash
# Make sure Spring Boot is running
./gradlew bootRun

# Check if port 7100 is in use
lsof -i :9090

# If in use, kill process or change port in application.properties
server.port=9091
```

---

### Issue: Authentication failure

**Solution:**
1. Verify credentials in environment config match application users
2. Check DataInitializer.java for test user setup
3. Ensure Spring Security is configured correctly

**Test locally with curl:**
```bash
curl -X POST http://localhost:7100/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"user","password":"userpass"}'
```

---

### Issue: "Book not found" (404)

**Solution:**
1. Verify ISBN exists: `9780306406157`
2. Check database has test data (DataInitializer)
3. Run: `./gradlew bootRun --args='--debug'` to see logs

---

### Issue: Tests pass locally but fail in CI/CD

**Solution:**
1. Check environment configuration matches CI/CD setup
2. Ensure MySQL is running in CI/CD pipeline
3. Verify database migrations ran: `SELECT * FROM flyway_schema_history;`
4. Check Spring Boot startup logs in CI/CD

---

## Best Practices

✅ **Always update environment** before running tests
```bash
bruno run ./bruno-tests --env local  # NOT PROD by default!
```

✅ **Keep credentials secure**
- Never commit real credentials to git
- Use CI/CD secrets for production
- Use local test accounts for local/dev

✅ **Test order matters**
- Tests are numbered to run in sequence
- Auth login must succeed first (sets token)
- Cart operations must follow book retrieval

✅ **Add more tests**
- Copy existing .bru file and modify
- Add new assertions as needed
- Keep naming consistent (NN_Category_Action.bru)

---

## Next Steps

1. ✅ **Run locally:** `bruno run ./bruno-tests --env local`
2. ✅ **Modify as needed:** Update collections for your endpoints
3. ✅ **Add to CI/CD:** Use GitHub Actions workflow (above)
4. ✅ **Scale tests:** Add more endpoints as API grows

---

## Resources

- **Bruno Documentation:** https://www.usebruno.com
- **API Endpoints:** See `V2_API_DOCUMENTATION.md`
- **Test Credentials:** See `DataInitializer.java`
- **Database Schema:** See Flyway migrations in `db/migration/`

---

**Status:** ✅ Ready to use  
**Last Updated:** February 2, 2026  
**Maintainer:** Your Team
