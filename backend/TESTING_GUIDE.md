# Quick Testing Guide - New Features

## 🚀 Quick Start

### Build and Start Services
```bash
cd backend
mvn clean install
./startup.bat  # or ./startup.sh on Linux/Mac
```

The services should start on:
- API Gateway: http://localhost:8080
- Restaurant Service: http://localhost:8081
- Order Service: http://localhost:8082

---

## 👤 User Authentication Testing

### 1. Register a New User
```bash
curl -X POST http://localhost:8081/api/v1/users/register \
  -H "Content-Type: application/json" \
  -d '{
    "username": "john_doe",
    "password": "Password123!",
    "email": "john@example.com",
    "firstName": "John",
    "lastName": "Doe",
    "phone": "9876543210",
    "address": "123 Main Street, City"
  }'
```

**Expected Response:**
```json
{
  "userId": "USER_abc12345",
  "username": "john_doe",
  "email": "john@example.com",
  "firstName": "John",
  "lastName": "Doe",
  "phone": "9876543210",
  "address": "123 Main Street, City",
  "isActive": true
}
```

### 2. Login and Get JWT Token
```bash
curl -X POST http://localhost:8081/api/v1/users/login \
  -H "Content-Type: application/json" \
  -d '{
    "username": "john_doe",
    "password": "Password123!"
  }'
```

**Expected Response:**
```json
{
  "userId": "USER_abc12345",
  "username": "john_doe",
  "email": "john@example.com",
  "token": "eyJhbGciOiJIUzUxMiJ9.eyJzdWIiOiJVU0VSX2FiYzEyMzQ1IiwidXNlcm5hbWUiOiJqb2huX2RvZSIsImVtYWlsIjoiam9obkBleGFtcGxlLmNvbSIsInJvbGUiOiJST0xFX1VTRVIiLCJpYXQiOjE3MDMzMzU5OTUsImV4cCI6MTcwMzQyMjM5NX0.xyzabc..."
}
```

**Save the token for subsequent requests!**

### 3. Get User Details
```bash
curl -X GET http://localhost:8081/api/v1/users/USER_abc12345 \
  -H "Authorization: Bearer eyJhbGciOiJIUzUxMiJ9..."
```

### 4. Update User Information
```bash
curl -X PUT http://localhost:8081/api/v1/users/USER_abc12345 \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer eyJhbGciOiJIUzUxMiJ9..." \
  -d '{
    "firstName": "Jonathan",
    "lastName": "Doe",
    "phone": "9876543211",
    "address": "456 Oak Avenue, City"
  }'
```

### 5. Validate JWT Token
```bash
curl -X GET http://localhost:8081/api/v1/users/validate-token \
  -H "Authorization: Bearer eyJhbGciOiJIUzUxMiJ9..."
```

### 6. List All Active Users
```bash
curl -X GET http://localhost:8081/api/v1/users
```

### 7. Deactivate User Account
```bash
curl -X DELETE http://localhost:8081/api/v1/users/USER_abc12345 \
  -H "Authorization: Bearer eyJhbGciOiJIUzUxMiJ9..."
```

---

## 🍕 Menu Items Management Testing

**Prerequisites:**
- User registered and logged in
- Restaurant already exists (use existing restaurantId)

### 1. Create a Menu Item
```bash
curl -X POST http://localhost:8081/api/v1/menu-items \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer <YOUR_TOKEN>" \
  -d '{
    "restaurantId": "REST_abc12345",
    "name": "Margherita Pizza",
    "description": "Classic pizza with fresh basil and mozzarella",
    "price": 250.0,
    "image": "https://example.com/margherita.jpg",
    "isAvailable": true,
    "preparationTime": 15
  }'
```

**Expected Response:**
```json
{
  "itemId": "ITEM_def67890",
  "name": "Margherita Pizza",
  "description": "Classic pizza with fresh basil and mozzarella",
  "price": 250.0,
  "image": "https://example.com/margherita.jpg",
  "isAvailable": true,
  "preparationTime": 15,
  "restaurantId": "REST_abc12345"
}
```

### 2. Get All Menu Items for a Restaurant
```bash
curl -X GET "http://localhost:8081/api/v1/menu-items?restaurantId=REST_abc12345"
```

### 3. Get Available Items Only
```bash
curl -X GET "http://localhost:8081/api/v1/menu-items?restaurantId=REST_abc12345&availableOnly=true"
```

### 4. Get Specific Menu Item
```bash
curl -X GET http://localhost:8081/api/v1/menu-items/ITEM_def67890
```

### 5. Update Menu Item
```bash
curl -X PUT http://localhost:8081/api/v1/menu-items/ITEM_def67890 \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer <YOUR_TOKEN>" \
  -d '{
    "name": "Margherita Pizza - Updated",
    "price": 280.0,
    "isAvailable": true,
    "preparationTime": 18
  }'
```

### 6. Delete Menu Item
```bash
curl -X DELETE http://localhost:8081/api/v1/menu-items/ITEM_def67890 \
  -H "Authorization: Bearer <YOUR_TOKEN>"
```

---

## 🔍 Search and Filtering Testing

### 1. Search Restaurants by Name
```bash
curl -X GET "http://localhost:8081/api/v1/search/restaurants/by-name?query=pizza"
```

### 2. Search Restaurants by Location
```bash
curl -X GET "http://localhost:8081/api/v1/search/restaurants/by-location?query=downtown"
```

### 3. Filter Restaurants by Rating
```bash
curl -X GET "http://localhost:8081/api/v1/search/restaurants/by-rating?minRating=4.0"
```

### 4. List All Active Restaurants
```bash
curl -X GET "http://localhost:8081/api/v1/search/restaurants"
```

### 5. Search Menu Items
```bash
curl -X GET "http://localhost:8081/api/v1/search/menu-items?query=pizza"
```

**Expected Response:**
```json
[
  {
    "itemId": "ITEM_abc123",
    "name": "Pepperoni Pizza",
    "description": "Delicious pizza with pepperoni",
    "price": 300.0,
    "image": "url",
    "isAvailable": true,
    "preparationTime": 15,
    "restaurantId": "REST_xyz789"
  }
]
```

---

## 📦 Order Management Testing

### 1. Create an Order
```bash
curl -X POST http://localhost:8082/api/v1/orders \
  -H "Content-Type: application/json" \
  -d '{
    "userId": "USER_abc12345",
    "restaurantId": "REST_xyz789",
    "deliveryAddress": "123 Main Street, City",
    "totalAmount": 550.0,
    "items": [
      {
        "itemId": "ITEM_def67890",
        "itemName": "Margherita Pizza",
        "quantity": 2,
        "price": 250.0,
        "specialInstructions": "Extra cheese"
      },
      {
        "itemId": "ITEM_ghi12345",
        "itemName": "Garlic Bread",
        "quantity": 1,
        "price": 50.0,
        "specialInstructions": "No butter"
      }
    ]
  }'
```

### 2. Get Order by ID
```bash
curl -X GET http://localhost:8082/api/v1/orders/ORD_abc123
```

### 3. Get Order History for User (✅ Already Implemented)
```bash
curl -X GET http://localhost:8082/api/v1/orders/user/USER_abc12345
```

### 4. Get Orders by Restaurant
```bash
curl -X GET http://localhost:8082/api/v1/orders/restaurant/REST_xyz789
```

### 5. Update Order Status
```bash
curl -X PATCH "http://localhost:8082/api/v1/orders/ORD_abc123/status?status=CONFIRMED"
```

### 6. Cancel Order
```bash
curl -X DELETE http://localhost:8082/api/v1/orders/ORD_abc123
```

---

## ❌ Error Testing

### 1. Test Invalid User Registration (Missing Email)
```bash
curl -X POST http://localhost:8081/api/v1/users/register \
  -H "Content-Type: application/json" \
  -d '{
    "username": "test_user",
    "password": "pass123",
    "firstName": "Test",
    "lastName": "User"
  }'
```

**Expected Response (400 Bad Request):**
```json
{
  "status": 400,
  "message": "Email cannot be empty",
  "timestamp": "2023-12-23T10:30:00",
  "path": "/api/v1/users/register"
}
```

### 2. Test Invalid Menu Item (Price <= 0)
```bash
curl -X POST http://localhost:8081/api/v1/menu-items \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer <YOUR_TOKEN>" \
  -d '{
    "restaurantId": "REST_abc12345",
    "name": "Free Pizza",
    "price": 0.0
  }'
```

**Expected Response (400 Bad Request):**
```json
{
  "status": 400,
  "message": "Menu item price must be greater than 0",
  "timestamp": "2023-12-23T10:30:00",
  "path": "/api/v1/menu-items"
}
```

### 3. Test Not Found Error
```bash
curl -X GET http://localhost:8081/api/v1/users/USER_nonexistent
```

**Expected Response (404 Not Found):**
```json
{
  "status": 404,
  "message": "User not found with ID: USER_nonexistent",
  "timestamp": "2023-12-23T10:30:00",
  "path": "/api/v1/users/USER_nonexistent"
}
```

### 4. Test Unauthorized Access
```bash
curl -X GET http://localhost:8081/api/v1/users/validate-token \
  -H "Authorization: Bearer invalid_token_here"
```

**Expected Response (401 Unauthorized):**
```json
{
  "status": 401,
  "message": "Invalid or expired token",
  "timestamp": "2023-12-23T10:30:00",
  "path": "/api/v1/users/validate-token"
}
```

---

## 📋 Testing Checklist

### User Authentication:
- [ ] Register new user
- [ ] Login and get JWT token
- [ ] Get user details
- [ ] Update user information
- [ ] Validate JWT token
- [ ] List all users
- [ ] Deactivate user
- [ ] Test duplicate email error
- [ ] Test duplicate username error
- [ ] Test invalid password error

### Menu Items:
- [ ] Create menu item
- [ ] Get items by restaurant
- [ ] Get available items only
- [ ] Get specific item
- [ ] Update menu item
- [ ] Delete menu item
- [ ] Test invalid price error
- [ ] Test missing restaurant error

### Search & Filtering:
- [ ] Search restaurants by name
- [ ] Search restaurants by location
- [ ] Filter restaurants by rating
- [ ] List all active restaurants
- [ ] Search menu items

### Order Management:
- [ ] Create order
- [ ] Get order by ID
- [ ] Get order history (user orders)
- [ ] Get orders by restaurant
- [ ] Update order status
- [ ] Cancel order

### Error Handling:
- [ ] Test missing required fields
- [ ] Test invalid data types
- [ ] Test non-existent resources
- [ ] Test unauthorized access
- [ ] Test invalid tokens

---

## 💡 Tips for Testing

1. **Use Postman**: Import the curl commands into Postman for easier testing
2. **Save Tokens**: Store JWT tokens in Postman variables for reuse
3. **Test Invalid Cases**: Always test error scenarios
4. **Use Realistic Data**: Use actual restaurant and item IDs from your database
5. **Check Timestamps**: Verify createdAt and updatedAt are properly set
6. **Monitor Logs**: Watch backend logs for any issues
7. **Database Verification**: Query H2 database to verify data persistence

---

## 🐛 Troubleshooting

### Issue: "User already exists"
- **Cause**: Username or email already registered
- **Solution**: Use a different username/email or delete the user first

### Issue: "Invalid or expired token"
- **Cause**: JWT token is invalid or has expired
- **Solution**: Login again to get a new token, or wait if token was just generated

### Issue: "Restaurant not found"
- **Cause**: Invalid restaurantId provided
- **Solution**: Use a valid restaurantId from the database

### Issue: "Menu item price must be greater than 0"
- **Cause**: Price field is zero or negative
- **Solution**: Provide a positive price value

### Issue: 500 Internal Server Error
- **Cause**: Unexpected error in backend
- **Solution**: Check backend logs, restart service, and try again

---

## 📞 Support

For issues or questions about the implementation:
1. Check the IMPLEMENTATION_SUMMARY.md for detailed documentation
2. Review the IMPLEMENTATION_CHECKLIST.md for completeness verification
3. Check backend logs for error details
4. Ensure all services are running properly

---

**Happy Testing! 🎉**

