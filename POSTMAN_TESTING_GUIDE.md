# 🧪 Quick Postman Testing Guide

**Complete walkthrough to test all APIs step-by-step**

---

## ✅ Checklist

Your application is running at: **http://localhost:8080/api**

Postman download: https://www.postman.com/downloads/

---

## Step 1️⃣ : Register a New User

**Request:**
```
Method: POST
URL: http://localhost:8080/api/auth/register
Headers:
  Content-Type: application/json

Body (raw JSON):
{
  "name": "John Doe",
  "email": "john@example.com",
  "password": "SecurePass123"
}
```

**Expected Response (201):**
```json
{
  "success": true,
  "message": "User registered successfully",
  "data": {
    "id": 1,
    "name": "John Doe",
    "email": "john@example.com",
    "createdAt": "2024-01-15T10:30:00",
    "isActive": true
  },
  "timestamp": 1705325400000
}
```

✅ **Success!** User created with ID: 1

---

## Step 2️⃣ : Try Duplicate Email (Error Test)

**Request:**
```
POST http://localhost:8080/api/auth/register
{
  "name": "Jane Smith",
  "email": "john@example.com",  # Same email!
  "password": "AnotherPass123"
}
```

**Expected Response (409):**
```json
{
  "success": false,
  "message": "Email already registered: john@example.com",
  "data": null,
  "timestamp": 1705325400000
}
```

✅ **Perfect!** Error handling works

---

## Step 3️⃣ : Login & Get JWT Token

**Request:**
```
Method: POST
URL: http://localhost:8080/api/auth/login
Headers:
  Content-Type: application/json

Body (raw JSON):
{
  "email": "john@example.com",
  "password": "SecurePass123"
}
```

**Expected Response (200):**
```json
{
  "success": true,
  "message": "Login successful",
  "data": {
    "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJzdWIiOiJqb2huQGV4YW1wbGUuY29tIiwiaWF0IjoxNjc1MzUwMDAwLCJleHAiOjE2NzUzNjE4MDB9.hqWGSaFpvbrXkOWc7lmbrX7i_bxbygzuN9GG6WxPcgw",
    "user": {
      "id": 1,
      "name": "John Doe",
      "email": "john@example.com",
      "createdAt": "2024-01-15T10:30:00",
      "isActive": true
    },
    "tokenType": "Bearer"
  },
  "timestamp": 1705325400000
}
```

✅ **Got the token!** Copy the long `token` value. You'll need it for next steps.

**Save token in Postman environment:**
- Click: `Environments` (bottom left)
- Create new environment: `user-management`
- Add variable: `token` = `{paste the token value here}`

---

## Step 4️⃣ : Get All Users (Protected)

**Request:**
```
Method: GET
URL: http://localhost:8080/api/users

Headers:
  Authorization: Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...

OR use Postman's Bearer Token feature:
  In "Authorization" tab → Type: "Bearer Token" → Paste token
```

**Expected Response (200):**
```json
{
  "success": true,
  "message": "Users retrieved successfully",
  "data": [
    {
      "id": 1,
      "name": "John Doe",
      "email": "john@example.com",
      "createdAt": "2024-01-15T10:30:00",
      "isActive": true
    }
  ],
  "timestamp": 1705325400000
}
```

✅ **Works!** You can see the user you registered

---

## Step 5️⃣ : Get User by ID

**Request:**
```
Method: GET
URL: http://localhost:8080/api/users/1

Authorization: Bearer {token}
```

**Expected Response (200):**
```json
{
  "success": true,
  "message": "User retrieved successfully",
  "data": {
    "id": 1,
    "name": "John Doe",
    "email": "john@example.com",
    "createdAt": "2024-01-15T10:30:00",
    "isActive": true
  },
  "timestamp": 1705325400000
}
```

✅ **Success!**

---

## Step 6️⃣ : Get Current User Profile

**Request:**
```
Method: GET
URL: http://localhost:8080/api/users/profile/me

Authorization: Bearer {token}
```

**Expected Response (200):**
```json
{
  "success": true,
  "message": "Profile retrieved successfully",
  "data": {
    "id": 1,
    "name": "John Doe",
    "email": "john@example.com",
    "createdAt": "2024-01-15T10:30:00",
    "isActive": true
  },
  "timestamp": 1705325400000
}
```

✅ **Perfect!** Gets logged-in user's profile (extracted from JWT)

---

## Step 7️⃣ : Update User

**Request:**
```
Method: PUT
URL: http://localhost:8080/api/users/1

Headers:
  Content-Type: application/json
  Authorization: Bearer {token}

Body (raw JSON):
{
  "name": "John Updated",
  "password": "NewPassword456"
}
```

**Expected Response (200):**
```json
{
  "success": true,
  "message": "User updated successfully",
  "data": {
    "id": 1,
    "name": "John Updated",
    "email": "john@example.com",
    "createdAt": "2024-01-15T10:30:00",
    "isActive": true
  },
  "timestamp": 1705325400000
}
```

✅ **Updated!** Name and password changed

**Test:** Try logging in with new password `NewPassword456` ✓

---

## Step 8️⃣ : Test Without Valid Token (Error)

**Request:**
```
Method: GET
URL: http://localhost:8080/api/users

Headers:
  Authorization: Bearer invalid_token_12345
```

**Expected Response (401):**
```json
{
  "error": "Unauthorized - Invalid or missing token"
}
```

✅ **Excellent!** Security working - rejects invalid tokens

---

## Step 9️⃣ : Test Missing Token Header (Error)

**Request:**
```
Method: GET
URL: http://localhost:8080/api/users

(No Authorization header)
```

**Expected Response (401):**
```json
{
  "error": "Unauthorized - Invalid or missing token"
}
```

✅ **Expected!** Requires authentication

---

## Step 🔟 : Delete User (Soft Delete)

**Request:**
```
Method: DELETE
URL: http://localhost:8080/api/users/1

Authorization: Bearer {token}
```

**Expected Response (200):**
```json
{
  "success": true,
  "message": "User deleted successfully",
  "data": null,
  "timestamp": 1705325400000
}
```

✅ **Deleted!** (Soft delete - marked as inactive)

**Verify:** Try to login with john@example.com - it should FAIL
*(Because user is now inactive)*

---

## Step 1️⃣1️⃣ : Register Second User

**Request:**
```
POST http://localhost:8080/api/auth/register
{
  "name": "Jane Smith",
  "email": "jane@example.com",
  "password": "JanePass123"
}
```

**Response:**
```json
{
  "id": 2,
  "name": "Jane Smith",
  ...
}
```

✅ **Created user ID: 2**

---

## Step 1️⃣2️⃣ : Get All Users (See Both)

**Request:**
```
GET http://localhost:8080/api/users
Authorization: Bearer {token_of_any_active_user}
```

**Expected:** Should show users with `is_active: true`
- User 1 (john@example.com) → NOT shown (deleted/inactive)
- User 2 (jane@example.com) → Shown

✅ **Soft delete working!** Inactive users hidden

---

## Step 1️⃣3️⃣ : Test Validation Error

**Request:**
```
POST http://localhost:8080/api/auth/register
{
  "name": "",  # Empty!
  "email": "invalid-email",  # Wrong format!
  "password": "123"  # Too short!
}
```

**Expected Response (400):**
```json
{
  "success": false,
  "message": "Validation failed: ...",
  "data": null,
  "timestamp": 1705325400000
}
```

✅ **Validation working!**

---

## 🎯 Summary - What You've Tested

✅ User Registration
✅ Duplicate email error handling
✅ User Login
✅ JWT token generation
✅ Get all users
✅ Get user by ID
✅ Get current profile
✅ Update user
✅ Delete user (soft delete)
✅ Invalid token rejection
✅ Missing token rejection
✅ Validation errors
✅ Soft delete behavior

---

## 🔍 Postman Tips

### **Save as Collection:**
1. Create folder called "User Management API Tests"
2. Move all requests into it
3. Export as Collection (for sharing)

### **Use Environment Variables:**
```
{{base_url}} = http://localhost:8080/api
{{token}} = {your_jwt_token}
```

Then requests become:
```
GET {{base_url}}/users
Authorization: Bearer {{token}}
```

### **Pre-request Script (Auto-login):**
```javascript
// Run after login to auto-save token
var jsonData = pm.response.json();
pm.environment.set("token", jsonData.data.token);
```

### **Tests Tab (Assertions):**
```javascript
// Check success response
pm.test("Response success is true", function() {
    var jsonData = pm.response.json();
    pm.expect(jsonData.success).to.equal(true);
});

// Check status code
pm.test("Response status is 200", function() {
    pm.response.to.have.status(200);
});
```

---

## 🔄 Complete Workflow (Copy-Paste Ready)

1. **Register:**
   ```
   POST /api/auth/register
   { "name": "Test User", "email": "test@example.com", "password": "Pass123456" }
   ```

2. **Login:**
   ```
   POST /api/auth/login
   { "email": "test@example.com", "password": "Pass123456" }
   ```
   → Copy token from response

3. **Get Users:**
   ```
   GET /api/users
   Authorization: Bearer {token}
   ```

4. **Update:**
   ```
   PUT /api/users/{id}
   { "name": "Updated Name" }
   Authorization: Bearer {token}
   ```

5. **Delete:**
   ```
   DELETE /api/users/{id}
   Authorization: Bearer {token}
   ```

---

## 📊 View Database (H2 Console)

1. Go to: `http://localhost:8080/api/h2-console`
2. Username: `sa`
3. Password: (leave empty)
4. JDBC URL: `jdbc:h2:mem:usermanagementdb`
5. Click **Connect**

**Useful queries:**
```sql
-- See all users
SELECT * FROM users;

-- See only active users
SELECT * FROM users WHERE is_active = true;

-- Check hashed passwords
SELECT email, password FROM users LIMIT 1;

-- Count users
SELECT COUNT(*) FROM users;
```

---

## 🚀 Advanced Testing

### **Concurrent Requests:**
1. Open multiple tabs
2. Test from different users
3. See how JWT isolates users

### **Token Expiry:**
- Default: 24 hours
- Edit `application.properties`: `jwt.expiration.ms=3600000` (1 hour)
- Restart app
- Wait 1 hour (or modify time during testing)

### **Security Testing:**
- Try SQL injection in email
- Try XSS in name field
- Try very long passwords
- All should be handled gracefully

---

**You're ready to test!** 🎉

Next: Deploy to production, add more features, build frontend!
