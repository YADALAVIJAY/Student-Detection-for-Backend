# Admin Access Guide - Role-Based Authentication

## Overview

The system now supports role-based authentication with two roles:
- **STUDENT** - Default role for regular students
- **ADMIN** - Administrative role with access to admin features

## How to Create an Admin User

### Option 1: Register with Admin Role (via API)

When registering a new user, include `"role": "ADMIN"` in the request body:

```json
POST http://localhost:8088/api/auth/register
{
  "collegePin": "ADMIN12345",
  "name": "Admin User",
  "department": "Administration",
  "branch": "Admin",
  "batch": "2024",
  "village": "Admin",
  "mandal": "Admin",
  "email": "admin@example.com",
  "phone": "1234567890",
  "passedOutYear": 2024,
  "profileImage": "",
  "password": "adminpass1",
  "role": "ADMIN"
}
```

### Option 2: Update Existing User to Admin (via Database)

1. Connect to your MySQL database
2. Update the student record:

```sql
UPDATE student 
SET role = 'ADMIN' 
WHERE college_pin = 'YOUR_COLLEGE_PIN';
```

### Option 3: Set Default Role During Registration

The system defaults to "STUDENT" if no role is specified. To create an admin, explicitly set `role: "ADMIN"` in the registration request.

## Login Flow

### Student Login
1. Login with College PIN and Password
2. System returns role: "STUDENT"
3. Redirected to `/dashboard` (Student Dashboard)
4. Can access:
   - View profile
   - Generate QR codes

### Admin Login
1. Login with Admin College PIN and Password
2. System returns role: "ADMIN"
3. Redirected to `/admin` (Admin Dashboard)
4. Can access:
   - View all students
   - View scan logs
   - Delete students
   - All student features

## Frontend Navigation

### Student Dashboard (`/dashboard`)
- Shows student profile
- Generate QR codes
- If admin, shows link to Admin Dashboard

### Admin Dashboard (`/admin`)
- **Only accessible to ADMIN role**
- View all students
- Delete students
- Navigate to Scan Logs

### Scan Logs (`/scan-logs`)
- **Only accessible to ADMIN role**
- View all scan activities
- Filter by College PIN

## API Endpoints

### Login Response Format
```json
{
  "message": "Login successful for admin: Admin User",
  "role": "ADMIN",
  "studentId": 1,
  "collegePin": "ADMIN12345",
  "name": "Admin User"
}
```

### Role-Based Access
- **STUDENT**: Can access `/dashboard`, `/qr-generator`
- **ADMIN**: Can access all routes including `/admin`, `/scan-logs`

## Security Notes

1. **Current Implementation**: Admin endpoints are still open (`.permitAll()`)
2. **Frontend Protection**: Frontend routes check role before allowing access
3. **Backend Protection**: Can be enhanced with JWT tokens and role-based security filters

## Testing Admin Access

1. **Create Admin User**:
   ```bash
   POST http://localhost:8088/api/auth/register
   {
     "collegePin": "ADMIN12345",
     "name": "Admin",
     "department": "IT",
     "branch": "Admin",
     "password": "adminpass1",
     "role": "ADMIN"
   }
   ```

2. **Login as Admin**:
   ```bash
   POST http://localhost:8088/api/auth/login
   {
     "collegePin": "ADMIN12345",
     "password": "adminpass1"
   }
   ```

3. **Access Admin Dashboard**:
   - Frontend: `http://localhost:4200/admin`
   - Will automatically redirect based on role

## Role Values

- `"STUDENT"` - Default role
- `"ADMIN"` - Administrative role
- Case-insensitive (converted to uppercase automatically)





