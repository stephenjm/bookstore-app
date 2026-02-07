# V2 API Quick Start Guide

## What's New in V2

✨ **Phase 1 Implementation:**
- Orders: Create, track, complete, and cancel orders
- Inventory Management: Track stock levels with Spring Cache
- Shopping Cart: Persistent, DB-backed shopping carts
- Concurrency: Spring Cache (Caffeine) for handling high load with eventual consistency

## Getting Started

### 1. Build and Run

```bash
# Build the project
./gradlew clean build

# Start with Docker Compose (includes MySQL + app)
docker compose up --build
```

### 2. Access the API

Default credentials (dev profile):
- Admin: `<ADMIN_USERNAME>` / `<ADMIN_PASSWORD>`
- User: `<USER_USERNAME>` / `<USER_PASSWORD>`

API runs on: `http://localhost:7100`

### 3. Try V2 Endpoints

#### List all Books with Inventory
```bash
curl -u <USER_USERNAME>:<USER_PASSWORD> http://localhost:7100/v2/books/9780306406157
```

Response:
```json
{
  "isbn": "9780306406157",
  "title": "Sample Book 1",
  "author": "Author A",
  "publisher": "Publisher X",
  "price": 9.99,
  "availableQuantity": 10,
  "category": "General"
}
```

#### Add Item to Shopping Cart
```bash
curl -u <USER_USERNAME>:<USER_PASSWORD> -X POST \
  "http://localhost:7100/v2/shopping-cart/items?bookIsbn=9780306406157&quantity=2"
```

#### View Shopping Cart
```bash
curl -u <USER_USERNAME>:<USER_PASSWORD> http://localhost:7100/v2/shopping-cart
```

Response:
```json
{
  "cartId": 1,
  "items": [
    {
      "bookIsbn": "9780306406157",
      "bookTitle": "Sample Book 1",
      "quantity": 2,
      "price": 9.99,
      "subtotal": 19.98
    }
  ],
  "itemCount": 1,
  "totalPrice": 19.98
}
```

#### Place an Order
```bash
curl -u <USER_USERNAME>:<USER_PASSWORD> -X POST http://localhost:7100/v2/orders \
  -H "Content-Type: application/json" \
  -d '{
    "items": [
      {"bookIsbn": "9780306406157", "quantity": 2}
    ],
    "notes": "Rush delivery"
  }'
```

Response (201 Created):
```json
{
  "id": 1,
  "userId": 1,
  "orderDate": "2026-02-01T12:30:00Z",
  "status": "PENDING",
  "totalPrice": 19.98,
  "notes": "Rush delivery",
  "items": [
    {
      "bookIsbn": "9780306406157",
      "bookTitle": "Sample Book 1",
      "quantity": 2,
      "priceAtPurchase": 9.99
    }
  ]
}
```

**Note:** On successful order creation, inventory automatically decrements by the ordered quantity!

#### View Your Orders
```bash
curl -u <USER_USERNAME>:<USER_PASSWORD> "http://localhost:7100/v2/orders?page=0&size=10"
```

#### Complete an Order (Admin Only)
```bash
curl -u admin:adminpass -X POST \
  http://localhost:7100/v2/orders/1/complete
```

#### Cancel an Order
```bash
curl -u <USER_USERNAME>:<USER_PASSWORD> -X POST \
  http://localhost:7100/v2/orders/1/cancel
```

**Note:** Cancelling a PENDING order restores inventory!

---

## Concurrency & Caching in Action

### High Load Scenario

```bash
# Simulate 100 concurrent reads (cache hits, <1ms each)
for i in {1..100}; do
  curl -s -u user:userpass http://localhost:7100/v2/books/9780306406157 &
done

# All requests served from cache (2-hour TTL)
# Zero additional DB queries!
```

### Inventory Consistency

```bash
# Admin updates inventory
curl -u admin:adminpass -X PUT http://localhost:7100/books/9780306406157 \
  -H "Content-Type: application/json" \
  -d '{"title":"Sample Book 1","author":"Author A","publisher":"Publisher X"}'

# Cache is automatically invalidated (@CacheEvict)

# Next read fetches fresh data from DB
curl -u user:userpass http://localhost:7100/v2/books/9780306406157
```

---

## Database Schema Changes (V3 Migration)

Flyway migration V3 automatically creates:

```sql
-- Inventory table
CREATE TABLE inventory (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  book_isbn VARCHAR(13) NOT NULL UNIQUE,
  quantity INT NOT NULL DEFAULT 1,
  reserved INT NOT NULL DEFAULT 0,
  ...
);

-- Orders table
CREATE TABLE orders (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  user_id BIGINT NOT NULL,
  order_date TIMESTAMP,
  status VARCHAR(20) NOT NULL DEFAULT 'PENDING',
  total_price DECIMAL(10,2),
  ...
);

-- Order items table
CREATE TABLE order_items (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  order_id BIGINT NOT NULL,
  book_isbn VARCHAR(13) NOT NULL,
  quantity INT NOT NULL,
  price_at_purchase DECIMAL(10,2),
  ...
);

-- Shopping cart table
CREATE TABLE shopping_cart (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  user_id BIGINT NOT NULL UNIQUE,
  ...
);

-- Cart items table
CREATE TABLE cart_items (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  cart_id BIGINT NOT NULL,
  book_isbn VARCHAR(13) NOT NULL,
  quantity INT NOT NULL DEFAULT 1,
  ...
);
```

Books table is also enhanced:
```sql
ALTER TABLE books ADD COLUMN price DECIMAL(10, 2) DEFAULT 9.99;
ALTER TABLE books ADD COLUMN description VARCHAR(1000);
ALTER TABLE books ADD COLUMN category VARCHAR(50) DEFAULT 'General';
```

---

## Testing

### Run All Tests (Unit + Integration)
```bash
./gradlew test
```

### Run Only Unit Tests
```bash
./gradlew test -Dtestcontainers.disable=true
```

### Run Only Integration Tests
```bash
./gradlew integrationTest
```

---

## Performance Tips

### For Development
- Cache TTL is 2 hours by default
- Monitor cache hits in logs
- Use `@Cacheable` for read operations
- Use `@CacheEvict` for write operations

### For Production
- Consider adding Redis for distributed caching (Phase 2)
- Monitor cache hit ratio via Actuator metrics
- Set up alerts for cache miss spikes
- Use read replicas for scaling reads (already configured via DB routing)

---

## Troubleshooting

### Order Creation Fails with "Insufficient inventory"
- Check current inventory: `GET /v2/books/{isbn}`
- Admin can update inventory: `PUT /books/{isbn}`

### Cart is Empty After Session Expires
- Cart is persisted in DB (not session-based)
- Login again and call `GET /v2/shopping-cart`
- Your previous cart items will still be there

### Inventory Not Updated After Admin Change
- Cache invalidation is automatic
- Next read will query DB and update cache
- If not visible, clear cache manually (dev only): restart app

### Multiple Users Ordering Last Item
- Both receive inventory check at same time
- Only first to commit transaction succeeds
- Second gets 400: "Insufficient inventory"
- No overselling possible

---

## Next Steps

After Phase 1 (Orders + Inventory) is stable:

- **Phase 2**: Add reviews, ratings, categories, wishlist
- **Phase 3**: Payment integration (Stripe)
- **Phase 4**: Email notifications, shipping tracking
- **Phase 5**: Recommendation engine, analytics

---

## Full V2 API Documentation

For detailed endpoint reference, see: `V2_API_DOCUMENTATION.md`

---

## Support

For issues or questions:
1. Check V2_API_DOCUMENTATION.md for endpoint details
2. Review Docker Compose logs: `docker compose logs app`
3. Verify database: `docker exec -it bookstore-db mysql -uroot -prootpass bookstore`
4. Check application logs for caching/transaction details
