# API Documentation

## Base URL
- Development: `http://localhost:8080`
- Staging: `https://staging-api.bookstore.com`
- Production: `https://api.bookstore.com`

## Authentication
Currently: No authentication (to be implemented)
Future: JWT Bearer token authentication

## Response Format

### Success Response (2xx)
```json
{
  "status": "success",
  "data": { ... },
  "timestamp": "2025-01-15T10:30:00Z"
}
```

### Error Response (4xx, 5xx)
```json
{
  "status": "error",
  "error": "ERROR_CODE",
  "message": "Human readable message",
  "timestamp": "2025-01-15T10:30:00Z"
}
```

## Common HTTP Status Codes
- `200 OK` - Request succeeded
- `201 Created` - Resource created
- `400 Bad Request` - Invalid request data
- `404 Not Found` - Resource not found
- `409 Conflict` - Resource conflict
- `500 Internal Server Error` - Server error

## Rate Limiting
Current: Unlimited
Future: Implement per-IP rate limiting

## API Endpoints
(Add specific endpoints as they're implemented)

### Example: Books API
- `GET /api/books` - List all books
- `GET /api/books/{id}` - Get book by ID
- `POST /api/books` - Create new book
- `PUT /api/books/{id}` - Update book
- `DELETE /api/books/{id}` - Delete book

## Error Codes

| Code | Meaning | HTTP Status |
|------|---------|-------------|
| BOOK_NOT_FOUND | Book does not exist | 404 |
| INVALID_INPUT | Request validation failed | 400 |
| DUPLICATE_ENTRY | Resource already exists | 409 |
| SERVER_ERROR | Internal server error | 500 |

## Versioning Strategy
API is currently v1 (no versioning).
Future: Implement API versioning via URL path (`/api/v1/`, `/api/v2/`)
