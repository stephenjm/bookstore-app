---
description: 'Copilot instructions for the Bookstore app: API design, data validation, auth, tests, and deployment guidance.'
applyTo: '**/*'
---

# Bookstore App — Copilot Instructions

## Purpose
Help Copilot suggest secure and maintainable patterns for the Bookstore application: clear APIs, validation, auth, test coverage, and deployment hygiene.

## Do
- Use strong input validation and parameterized queries for database access.
- Implement role-based access control for admin vs user actions.
- Provide consistent error handling and avoid leaking internal details in errors.
- Document API contracts and include example requests/responses.
- Include unit and integration tests for core flows (catalog, checkout, orders).

## Don't
- Don't store payment credentials in repo; use payment provider tokenization.
- Don't expose internal implementation details in public-facing APIs.
- Don't skip pagination and rate limits on list endpoints.

## Testing & Validation
- Unit tests for business logic and validation.
- Integration tests for checkout and order lifecycle (use mocked payment provider).
- Contract tests for public APIs to prevent accidental breaking changes.

## CI / Tooling Recommendations
- Run linting, test, and dependency scanning on PRs.
- Include end-to-end smoke tests for release pipelines.
- Fail builds on vulnerable dependency findings for critical libs.

## PR checklist
- [ ] Tests added/updated for behavior changes
- [ ] No secrets or payment keys in diffs
- [ ] API changes documented
