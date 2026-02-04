# Bruno E2E Testing - Quick Start Guide

**Time to complete:** 5 minutes  
**Prerequisites:** Spring Boot application running on port 7100

---

## ⚡ Quick Start (5 Minutes)

### Step 1: Install Bruno
```bash
brew install bruno
```

### Step 2: Start Your Application
```bash
cd /path/to/project
./gradlew bootRun
```

Wait for message: `Started StarterApplication in X seconds`

### Step 3: Run Tests
```bash
# In new terminal window
bruno run ./bruno-tests --env local
```

### Step 4: View Results
```
✓ 10 test collections passed
✓ 26+ assertions passed
✓ All endpoints responding correctly
✓ Time: ~2-5 seconds
```

---

## 📋 What Gets Tested

| Test # | Endpoint | Purpose |
|--------|----------|---------|
| 01 | POST /auth/login | User authentication |
| 02 | GET /v2/books/{isbn} | Retrieve book with inventory |
| 03 | POST /v2/shopping-cart/items | Add item to cart |
| 04 | GET /v2/shopping-cart | View cart |
| 05 | POST /v2/orders | Create order |
| 06 | GET /v2/orders/{id} | Get order details |
| 07 | POST /v2/orders/{id}/complete | Complete order (admin) |
| 08 | GET /v2/orders?page=0 | List user orders |
| 09 | DELETE /v2/shopping-cart | Clear cart |
| 10 | POST /v2/orders/{id}/cancel | Cancel order |

---

## 🔧 Customization

### Change Test Credentials

Edit `bruno-tests/environments/local.json`:

```json
{
  "baseUrl": "http://localhost:7100",
  "username": "your-username",
  "password": "your-password"
}
```

### Change Port

If your app runs on different port:

Edit `bruno-tests/environments/local.json`:
```json
{
  "baseUrl": "http://localhost:YOUR_PORT"
}
```

---

## 🎯 Common Commands

```bash
# Run all tests
bruno run ./bruno-tests --env local

# Run specific test
bruno run ./bruno-tests --env local --only "01_Auth_Login"

# Run against dev
bruno run ./bruno-tests --env dev

# Interactive GUI
bruno
# Then: File > Open > ./bruno-tests
```

---

## ✅ Success Criteria

All tests should show:
```
✓ Login successful
✓ Auth token returned
✓ Get book successful
✓ Book has required fields
✓ Inventory info present
✓ Item added to cart
✓ Cart has items
... (and more)
```

If any test fails:
1. Check application is running: `curl http://localhost:7100/`
2. Check credentials in environment config
3. Check test data exists in database

---

## 🚀 Next Steps

1. **Integrate with CI/CD** - See BRUNO_CICD_INTEGRATION.md
2. **Add more tests** - Copy and modify existing .bru files
3. **Set up for team** - Commit to Git, team runs same tests

---

**Status:** ✅ Ready to use  
**Need help?** Check README.md for detailed documentation
