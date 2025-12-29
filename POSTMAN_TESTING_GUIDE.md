# Postman Testing Guide - Secure Student Detection Backend

## Base URL
```
http://localhost:8088
```

---

## 🔐 Authentication Endpoints

### 1. Register Student
**Method:** `POST`  
**URL:** `http://localhost:8088/api/auth/register`  
**Headers:**
```
Content-Type: application/json
```

**Request Body (JSON):**
```json
{
  "collegePin": "1234567890",
  "name": "John Doe",
  "department": "Computer Science",
  "branch": "CSE",
  "batch": "2024",
  "village": "Sample Village",
  "mandal": "Sample Mandal",
  "email": "john.doe@example.com",
  "phone": "9876543210",
  "passedOutYear": 2024,
  "profileImage": "https://example.com/profile.jpg",
  "password": "password12"
}
```

**Important Notes:**
- `collegePin` must be exactly 10 characters
- `password` must be exactly 10 characters
- `collegePin` must be unique

**Expected Response (200 OK):**
```json
{
  "id": 1,
  "collegePin": "1234567890",
  "name": "John Doe",
  "department": "Computer Science",
  "branch": "CSE",
  "batch": "2024",
  "village": "Sample Village",
  "mandal": "Sample Mandal",
  "email": "john.doe@example.com",
  "phone": "9876543210",
  "passedOutYear": 2024,
  "profileImage": "https://example.com/profile.jpg",
  "password": "$2a$10$..." // Hashed password
}
```

---

### 2. Login Student
**Method:** `POST`  
**URL:** `http://localhost:8088/api/auth/login`  
**Headers:**
```
Content-Type: application/json
```

**Request Body (JSON):**
```json
{
  "collegePin": "1234567890",
  "password": "password12"
}
```

**Expected Response (200 OK):**
```
Login successful for student: John Doe
```

**Error Responses:**
- `400 Bad Request`: "Student not found" or "Invalid credentials"

---

## 📱 QR Code Endpoints

### 3. Generate QR Code
**Method:** `GET`  
**URL:** `http://localhost:8088/api/qr/generate/{collegePin}/{deviceId}`

**Example:**
```
http://localhost:8088/api/qr/generate/1234567890/device123
```

**Path Parameters:**
- `collegePin`: Student's college PIN (10 characters)
- `deviceId`: Device identifier (e.g., "device123", "phone001")

**Expected Response (200 OK):**
```json
{
  "qrUrl": "http://localhost:8088/api/scan/verify-web?collegePin=1234567890&expiry=1234567890123&deviceId=device123",
  "qrCodeImage": "iVBORw0KGgoAAAANSUhEUgAA..." // Base64 encoded PNG image
}
```

**Note:** The QR code URL is valid for 12 hours from generation time.

---

## 🔍 QR Scan Verification Endpoints

### 4. Verify QR Code (Browser/HTML Response)
**Method:** `GET`  
**URL:** `http://localhost:8088/api/scan/verify-web`

**Query Parameters:**
- `collegePin` (required): Student's college PIN
- `expiry` (required): Expiry timestamp in milliseconds
- `deviceId` (optional): Device identifier
- `location` (optional): Location string

**Example URL:**
```
http://localhost:8088/api/scan/verify-web?collegePin=1234567890&expiry=1735689600000&deviceId=device123&location=Building-A
```

**Headers (for HTML response - default):**
```
Accept: text/html
```
OR no Accept header (defaults to HTML)

**Expected Response (200 OK):**
- Returns HTML page with student details

**Error Responses:**
- `400 Bad Request`: "QR Code Expired"
- `404 Not Found`: "Student Not Found"
- `403 Forbidden`: "Suspicious Scan Detected"

---

### 5. Verify QR Code (JSON Response)
**Method:** `GET`  
**URL:** `http://localhost:8088/api/scan/verify-web`

**Query Parameters:**
- `collegePin` (required): Student's college PIN
- `expiry` (required): Expiry timestamp in milliseconds
- `deviceId` (optional): Device identifier
- `location` (optional): Location string

**Example URL:**
```
http://localhost:8088/api/scan/verify-web?collegePin=1234567890&expiry=1735689600000&deviceId=device123&location=Building-A
```

**Headers:**
```
Accept: application/json
```

**Expected Response (200 OK):**
```json
{
  "id": 1,
  "collegePin": "1234567890",
  "name": "John Doe",
  "department": "Computer Science",
  "branch": "CSE",
  "batch": "2024",
  "village": "Sample Village",
  "mandal": "Sample Mandal",
  "email": "john.doe@example.com",
  "phone": "9876543210",
  "passedOutYear": 2024,
  "profileImage": "https://example.com/profile.jpg"
}
```

---

## 👨‍💼 Admin Endpoints

### 6. Get All Students
**Method:** `GET`  
**URL:** `http://localhost:8088/api/admin/students`

**Headers:**
```
Accept: application/json
```

**Expected Response (200 OK):**
```json
[
  {
    "id": 1,
    "collegePin": "1234567890",
    "name": "John Doe",
    "department": "Computer Science",
    "branch": "CSE",
    "batch": "2024",
    "village": "Sample Village",
    "mandal": "Sample Mandal",
    "email": "john.doe@example.com",
    "phone": "9876543210",
    "passedOutYear": 2024,
    "profileImage": "https://example.com/profile.jpg"
  }
]
```

---

### 7. Get All Scan Logs
**Method:** `GET`  
**URL:** `http://localhost:8088/api/admin/scan-logs`

**Headers:**
```
Accept: application/json
```

**Expected Response (200 OK):**
```json
[
  {
    "id": 1,
    "collegePin": "1234567890",
    "deviceId": "device123",
    "scanTime": "2024-01-15T10:30:00",
    "location": "Building-A",
    "status": "NORMAL"
  }
]
```

---

### 8. Get Scan Logs by Student
**Method:** `GET`  
**URL:** `http://localhost:8088/api/admin/scan-logs/{collegePin}`

**Example:**
```
http://localhost:8088/api/admin/scan-logs/1234567890
```

**Path Parameters:**
- `collegePin`: Student's college PIN

**Expected Response (200 OK):**
```json
[
  {
    "id": 1,
    "collegePin": "1234567890",
    "deviceId": "device123",
    "scanTime": "2024-01-15T10:30:00",
    "location": "Building-A",
    "status": "NORMAL"
  }
]
```

---

### 9. Delete Student
**Method:** `DELETE`  
**URL:** `http://localhost:8088/api/admin/students/{id}`

**Example:**
```
http://localhost:8088/api/admin/students/1
```

**Path Parameters:**
- `id`: Student ID (Long)

**Expected Response (200 OK):**
```
Student deleted successfully
```

**Error Response:**
- `404 Not Found`: If student with given ID doesn't exist

---

## 📝 Complete Testing Workflow

### Step 1: Register a Student
```
POST http://localhost:8088/api/auth/register
Body: {
  "collegePin": "1234567890",
  "name": "John Doe",
  "department": "Computer Science",
  "branch": "CSE",
  "batch": "2024",
  "village": "Sample Village",
  "mandal": "Sample Mandal",
  "email": "john.doe@example.com",
  "phone": "9876543210",
  "passedOutYear": 2024,
  "profileImage": "https://example.com/profile.jpg",
  "password": "password12"
}
```

### Step 2: Login
```
POST http://localhost:8088/api/auth/login
Body: {
  "collegePin": "1234567890",
  "password": "password12"
}
```

### Step 3: Generate QR Code
```
GET http://localhost:8088/api/qr/generate/1234567890/device123
```

### Step 4: Verify QR Code (HTML - Browser)
```
GET http://localhost:8088/api/scan/verify-web?collegePin=1234567890&expiry=1735689600000&deviceId=device123&location=Building-A
Header: Accept: text/html
```

### Step 5: Verify QR Code (JSON - API)
```
GET http://localhost:8088/api/scan/verify-web?collegePin=1234567890&expiry=1735689600000&deviceId=device123&location=Building-A
Header: Accept: application/json
```

### Step 6: View All Students (Admin)
```
GET http://localhost:8088/api/admin/students
```

### Step 7: View Scan Logs (Admin)
```
GET http://localhost:8088/api/admin/scan-logs
```

### Step 8: View Scan Logs for Specific Student (Admin)
```
GET http://localhost:8088/api/admin/scan-logs/1234567890
```

---

## 🧪 Sample Test Data

### Student 1
```json
{
  "collegePin": "1234567890",
  "name": "John Doe",
  "department": "Computer Science",
  "branch": "CSE",
  "batch": "2024",
  "village": "Sample Village",
  "mandal": "Sample Mandal",
  "email": "john.doe@example.com",
  "phone": "9876543210",
  "passedOutYear": 2024,
  "profileImage": "https://via.placeholder.com/150",
  "password": "password12"
}
```

### Student 2
```json
{
  "collegePin": "0987654321",
  "name": "Jane Smith",
  "department": "Electronics",
  "branch": "ECE",
  "batch": "2023",
  "village": "Another Village",
  "mandal": "Another Mandal",
  "email": "jane.smith@example.com",
  "phone": "9876543211",
  "passedOutYear": 2023,
  "profileImage": "https://via.placeholder.com/150",
  "password": "password12"
}
```

---

## ⚠️ Important Notes

1. **College PIN**: Must be exactly 10 characters
2. **Password**: Must be exactly 10 characters (for registration)
3. **QR Code Expiry**: QR codes are valid for 12 hours from generation
4. **Expiry Timestamp**: Use `System.currentTimeMillis() + (12L * 60 * 60 * 1000)` for valid expiry
5. **Device ID**: Optional but recommended for ML analysis
6. **Location**: Optional but recommended for ML analysis
7. **CORS**: All endpoints allow CORS from any origin (`*`)

---

## 🔧 Postman Collection Setup Tips

1. Create a **Collection** named "Student Detection API"
2. Create **Folders** for:
   - Authentication
   - QR Code
   - QR Scan
   - Admin
3. Set **Collection Variables**:
   - `baseUrl`: `http://localhost:8088`
   - `collegePin`: `1234567890`
   - `deviceId`: `device123`
4. Use variables in URLs: `{{baseUrl}}/api/auth/register`
5. Save responses as **Examples** for reference

---

## 📊 Expected Status Codes

- `200 OK`: Successful request
- `400 Bad Request`: Validation error or invalid input
- `403 Forbidden`: Suspicious scan detected
- `404 Not Found`: Resource not found
- `500 Internal Server Error`: Server error

---

## 🐛 Common Issues & Solutions

1. **"College PIN must be exactly 10 characters"**
   - Ensure collegePin is exactly 10 characters

2. **"Password must be exactly 10 characters"**
   - Ensure password is exactly 10 characters

3. **"QR Code Expired"**
   - Generate a new QR code or use a future expiry timestamp

4. **"Student Not Found"**
   - Register the student first or check the collegePin

5. **Connection Refused**
   - Ensure the backend is running on port 8088
   - Check `application.properties` for correct port configuration







