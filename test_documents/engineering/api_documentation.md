# REST API Documentation v2

**Department:** Engineering
**Sensitivity:** Public
**Allowed Roles:** engineering, employee, exec
**Generated:** 2026-12-11

---

REST API Documentation v2

Base URL: https://api.companay.com/v2
Authentication: Bearer token (OAuth 2.0)

Rate Limits
- Authenticated: 1,000 req/min
- Anonymous: 100 req/min
- Burst: 2x limit for 10 seconds

Common Headers
- Authorization: Bearer <token>
- Content-Type: application/json
- Accept: application/json
- Idempotency-Key: <uuid> (for POST/PUT/PATCH)

Error Format
{
  "error": {
    "code": "VALIDATION_ERROR",
    "message": "Description of error",
    "details": [{"field": "email", "issue": "invalid format"}]
  }
}

Core Endpoints

Authentication
POST   /auth/token           - Exchange credentials for access token
POST   /auth/refresh         - Refresh access token
POST   /auth/revoke          - Revoke token
GET    /auth/userinfo        - Get current user info

Users
GET    /users                - List users (paginated)
POST   /users                - Create user
GET    /users/{id}           - Get user
PATCH  /users/{id}           - Update user
DELETE /users/{id}           - Delete user
GET    /users/{id}/projects  - User's projects

Projects
GET    /projects             - List projects (filter: status, owner, member)
POST   /projects             - Create project
GET    /projects/{id}        - Get project
PATCH  /projects/{id}        - Update project
DELETE /projects/{id}        - Delete project
GET    /projects/{id}/tasks  - Project tasks
POST   /projects/{id}/members - Add member
DELETE /projects/{id}/members/{userId} - Remove member

Tasks
GET    /tasks                - List tasks (filter: project, assignee, status)
POST   /tasks                - Create task
GET    /tasks/{id}           - Get task
PATCH  /tasks/{id}           - Update task
DELETE /tasks/{id}           - Delete task
POST   /tasks/{id}/comments  - Add comment
GET    /tasks/{id}/comments  - List comments

Files
POST   /files/upload         - Initiate upload (returns presigned URL)
POST   /files/complete       - Complete multipart upload
GET    /files/{id}           - Get file metadata
GET    /files/{id}/download  - Get download URL
DELETE /files/{id}           - Delete file

Search
GET    /search               - Global search (q, type, filters)
POST   /search/semantic      - Semantic search (vector)

Webhooks
POST   /webhooks             - Register webhook
GET    /webhooks             - List webhooks
DELETE /webhooks/{id}        - Delete webhook
GET    /webhooks/{id}/deliveries - Delivery history

Pagination
- Query params: page, per_page (max 100)
- Response includes: data, pagination {page, per_page, total, total_pages}

Versioning
- URL path versioning (/v2/)
- Deprecation notice: 6 months
- Sunset header on deprecated endpoints