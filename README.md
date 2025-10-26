# Smart Expense Tracker (Backend)

Simplified Spring Boot REST API with JWT authentication. Update `application.properties` with your MySQL credentials and run.

Available endpoints:
- POST /api/auth/register
- POST /api/auth/login
- CRUD under /api/expenses (requires Authorization header with Bearer token)
