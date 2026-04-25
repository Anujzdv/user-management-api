# User Management API

A secure, production-ready REST API built with **Spring Boot**, **JWT Authentication**, **Spring Data JPA**, and **MySQL/H2 Database**.

Perfect for learning Spring Boot architecture with clean layered design!

---

## 📋 Quick Start

**Prerequisites:** Java 17+, Maven 3.6+

**Build & Run:**
```bash
git clone https://github.com/Anujzdv/user-management-api.git
cd user-management-api
mvn clean install
mvn spring-boot:run
```

**Server runs on:** `http://localhost:8080/api`

**H2 Console:** `http://localhost:8080/api/h2-console` (Username: sa)

---

## ✨ Features

- ✅ **User Registration** - Register with email validation
- ✅ **JWT Authentication** - Secure token-based auth
- ✅ **Bcrypt Password Hashing** - Industry-standard security
- ✅ **CRUD Operations** - Create, Read, Update, Delete users
- ✅ **Soft Delete** - Mark inactive, preserve data
- ✅ **Input Validation** - All inputs validated
- ✅ **Global Exception Handler** - Consistent error responses
- ✅ **CORS Support** - Frontend integration ready
- ✅ **H2 Database** - In-memory for testing
- ✅ **MySQL Support** - Production-ready

---

## 🏗️ Architecture

**Layered Architecture:**
```
Controllers (HTTP) 
    ↓
Service Layer (Business Logic)
    ↓
Repository Layer (Database)
    ↓
Database (H2 / MySQL)
```

---

## 📡 API Endpoints (Summary)

### Public Endpoints:
```
POST   /api/auth/register          - Register new user
POST   /api/auth/login             - Login & get JWT token
POST   /api/auth/validate-token    - Validate JWT token
GET    /api/users/check-email/{email} - Check email exists
```

### Protected Endpoints (require JWT):
```
GET    /api/users                  - Get all users
GET    /api/users/{id}             - Get user by ID
GET    /api/users/profile/me       - Get current user profile
PUT    /api/users/{id}             - Update user
DELETE /api/users/{id}             - Delete user (soft delete)
```

---

## 🔐 Authentication

**All protected endpoints require:**
```
Authorization: Bearer {jwt_token}
```

**Get token:**
1. `POST /api/auth/login` with email & password
2. Response includes `token` (24-hour expiry)
3. Store token in localStorage
4. Include in all subsequent requests

---

## 🧪 Testing with Postman

### Register User:
```http
POST http://localhost:8080/api/auth/register
Content-Type: application/json

{
  "name": "John Doe",
  "email": "john@example.com",
  "password": "SecurePass123"
}
```

### Login:
```http
POST http://localhost:8080/api/auth/login
Content-Type: application/json

{
  "email": "john@example.com",
  "password": "SecurePass123"
}
```

Response includes token. Copy it!

### Get All Users (Protected):
```http
GET http://localhost:8080/api/users
Authorization: Bearer {token_from_login}
```

**[See README-FULL.md for complete documentation]**

---

## 📊 Project Structure

```
src/main/java/com/example/usermanagement/
├── controllers/          (HTTP endpoints)
├── services/            (Business logic)
├── repositories/        (Database access)
├── models/              (Entities)
├── dto/                 (Request/Response objects)
├── security/            (JWT, Filters)
├── exceptions/          (Custom exceptions)
└── config/              (Security, Exception handler)
```

---

## 🔒 Security Features

- ✅ BCrypt password hashing
- ✅ JWT token authentication (24-hour expiry)
- ✅ Email unique constraint
- ✅ Input validation (@NotBlank, @Email, @Size)
- ✅ Soft delete pattern
- ✅ Stateless authentication
- ✅ Global exception handling

---

## 📊 Database Schema

```sql
CREATE TABLE users (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    email VARCHAR(100) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    created_at TIMESTAMP NOT NULL,
    updated_at TIMESTAMP,
    is_active BOOLEAN NOT NULL DEFAULT true
);
```

---

## ⚠️ Error Handling

All errors return consistent JSON format:
```json
{
  "success": false,
  "message": "Error description",
  "data": null,
  "timestamp": 1234567890000
}
```

HTTP Status Codes:
- **200**: Success
- **201**: Created
- **400**: Validation error
- **401**: Unauthorized (invalid token)
- **404**: Not found
- **409**: Conflict (email exists)
- **500**: Server error

---

## 🎓 Key Concepts (Interview Ready)

**Q: Difference between Entity and DTO?**
- Entity = Database model (includes passwords)
- DTO = API model (safe for clients)

**Q: Why layered architecture?**
- Separation of concerns
- Easy testing
- Reusable components

**Q: How JWT works?**
1. User logs in → gets token
2. Includes token in every request
3. Server validates token signature & expiration

**Q: Why BCrypt passwords?**
- One-way encryption
- Very slow (prevents brute-force)
- Automatic salt generation

**Q: What's soft delete?**
- Mark users as inactive instead of deleting
- Preserves data for compliance
- Can be recovered

---

## 🚀 Next Steps

1. **Test endpoints** with Postman
2. **View database** via H2 console
3. **Add features** - email verification, roles, etc.
4. **Switch to MySQL** - Update application-mysql.properties
5. **Deploy** - Change JWT secret, enable HTTPS

---

## 📄 License

MIT License - Open source

---

**Happy Learning! Build Great APIs!** 🎉
