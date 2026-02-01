# Bookstore REST API

Simple Spring Boot REST API for a bookstore.
This is built with Java, Spring Boot, Spring Data JPA, Spring Security, and MySQL with 
the assistance of Docker for easy setup.
Github Copilot helped generate parts of this code based on prompts.

Goal: demonstrate a simple REST API with authentication, authorization, data persistence,
pagination, search, and database scaling (read/write splitting) as well as Docker usage.

## Features
- REST API for managing books (CRUD)
- Search books by title, author, publisher, ISBN
- Pagination support for listing and searching books
- User authentication and authorization (ROLE_USER, ROLE_ADMIN)
- Seeded admin and user accounts
- MySQL database with Docker Compose
- Database scaling with read/write splitting support
- Unit and integration tests
- Dockerfile for containerization

## Future Improvements
- Add Swagger/OpenAPI documentation
- Implement caching for frequently accessed data
- Add more comprehensive error handling
- Implement rate limiting to prevent abuse
- CI/CD pipeline for automated testing and deployment
- Add more user roles and permissions
- Implement JWT token refresh mechanism
- Add logging and monitoring
- Enhance API to mimic real-world bookstore features (orders, inventory, etc.)

Default server port: 9090

Seeded accounts:
- admin / adminpass (ROLE_ADMIN)
- user / userpass (ROLE_USER)

Build
```
./gradlew clean build
```

Run locally
Set DB env vars or edit `application.properties` then:
```
./gradlew bootRun
# or
java -jar build/libs/starter-0.0.1-SNAPSHOT.jar
```

Docker
```
docker build -t bookstore:latest .
docker run -e SPRING_DATASOURCE_URL=jdbc:mysql://host.docker.internal:3306/bookstore -e SPRING_DATASOURCE_USERNAME=root -e SPRING_DATASOURCE_PASSWORD=pass -p 9090:9090 bookstore:latest
```

API
- GET /books
- GET /books/search?title=&author=&publisher=&isbn=
  - Pagination: supported via `page` (0-based) and `size` query params, e.g. `/books?page=0&size=10` or `/books/search?title=Java&page=0&size=5`.
  - Example search request (find books with title containing "Sample"):

```bash
curl "http://localhost:9090/books/search?title=Sample&page=0&size=10"
```

Example paged response (JSON):

```json
{
  "content": [
    {
      "isbn": "9780306406157",
      "title": "Sample Book 1",
      "author": "Author A",
      "publisher": "Publisher X"
    },
    {
      "isbn": "9783161484100",
      "title": "Sample Book 2",
      "author": "Author B",
      "publisher": "Publisher Y"
    }
  ],
  "page": {
    "size": 10,
    "totalElements": 2,
    "totalPages": 1,
    "number": 0
  }
}
```

- Note: the server enforces a maximum page size of 50 to protect against large responses; any `size` parameter greater than 50 will be capped to 50. The default page size when not provided is 20.

- POST /books (ADMIN)
- PUT /books/{isbn} (ADMIN)
- DELETE /books/{isbn} (ADMIN)
- POST /auth/register
- POST /auth/login
- POST /admin/users (ADMIN)

Tests
```
./gradlew test
```

## Database Scaling: Read/Write Splitting

The application supports **read/write database splitting** to handle high concurrent load:

- **Primary (Write)**: Handles all INSERT/UPDATE/DELETE operations (admin book updates/creates/deletes)
- **Replica (Read)**: Handles all SELECT operations (book lists, searches, pagination)

### How It Works

- Methods marked with `@Transactional(readOnly=true)` are routed to the **replica** database
- All other transactions default to the **primary** database
- Read operations (e.g., `BookService.listAll()`, `BookService.search()`) use the replica
- Write operations (e.g., `BookService.create()`, `BookService.update()`, `BookService.delete()`) use the primary

### Configuration

Set environment variables to use separate databases:

```bash
# Primary (Write) Database
SPRING_DATABASE_PRIMARY_URL=jdbc:mysql://primary-host:3306/bookstore
SPRING_DATABASE_PRIMARY_USERNAME=root
SPRING_DATABASE_PRIMARY_PASSWORD=password

# Replica (Read) Database - Optional, defaults to primary if not set
SPRING_DATABASE_REPLICA_URL=jdbc:mysql://replica-host:3306/bookstore
SPRING_DATABASE_REPLICA_USERNAME=root
SPRING_DATABASE_REPLICA_PASSWORD=password
```

### Docker Compose with Replication

The updated `docker-compose.yml` includes separate MySQL instances:

```bash
docker compose up --build
```

- **Primary** runs on port 3306 (internal: db-primary:3306)
- **Replica** runs on port 3307 (internal: db-replica:3306)
- Both are configured with binary logging (required for replication)

### Single Database (Default Behavior)

If `SPRING_DATABASE_REPLICA_URL` is not set or empty, the replica defaults to the primary. This allows:
- Development: use a single database
- Production: enable scaling by configuring separate replica(s)

### Scaling Benefits

| Scenario | Before | After |
|----------|--------|-------|
| 100 concurrent reads + 5 writes | Pool contention, ~50ms latency | Reads on replica (5ms), writes on primary (50ms) |
| 1000 concurrent reads + 50 writes | Connection pool exhausted | Separate pools prevent blocking |
| Add read replicas | Not possible | Configure `SPRING_DATABASE_REPLICA_URL` to any read replica |

### Next Steps for Production

1. **Set up MySQL Replication**:
   - Configure the replica to replicate from the primary using `CHANGE MASTER TO`
   - Monitor replication lag: `SHOW SLAVE STATUS;`

2. **Use a Load Balancer**:
   - Route multiple replicas via a proxy (ProxySQL, MySQL Router)
   - Example: Point `SPRING_DATABASE_REPLICA_URL` to the proxy

3. **Monitor Replication Lag**:
   - Set alerts if replica lag exceeds threshold (e.g., >5 seconds)
   - Consider eventual consistency for reads (acceptable for book searches)

### Example: 3-Replica Setup

```bash
export SPRING_DATABASE_PRIMARY_URL=jdbc:mysql://primary.example.com:3306/bookstore
export SPRING_DATABASE_REPLICA_URL=jdbc:mysql://proxy.example.com:3306/bookstore  # ProxySQL load-balancing 3 replicas
```
