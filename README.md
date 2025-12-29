# Secure Student Detection System - Backend

This is the backend implementation of the Secure Student Detection System using QR Code + Machine Learning.

## 🎯 Project Objective

To securely identify students using unique QR codes and Machine Learning to detect fake, duplicate, or abnormal scans.

## 🧠 Why Machine Learning is Used?

Normal QR systems can be copied or shared. ML helps to:
- Detect fake QR usage
- Detect multiple scans by different devices
- Detect abnormal location/time behavior

## 🏗️ System Architecture

```
Student Login (Java/Spring Boot)
        ↓
QR Code Generation (URL-based)
        ↓
QR Scan (Phone Camera)
        ↓
Browser Redirect → Student Details
        ↓
ML Validation Engine
        ↓
MySQL Database (Logs + Students)
```

## 🔐 Security Features

- URL-based QR code with expiry
- ML-based anomaly detection
- JWT authentication
- Password hashing (BCrypt)
- Admin monitoring

## 📁 Project Structure

```
secure-student-detection-backend/
│
├── pom.xml
├── src/
│   └── main/
│       ├── java/com/studentdetection/
│       │   ├── StudentDetectionApplication.java
│       │   ├── controller/
│       │   │   ├── AuthController.java
│       │   │   ├── QRController.java
│       │   │   ├── QRScanController.java
│       │   │   └── AdminController.java
│       │   ├── service/
│       │   │   ├── QRService.java
│       │   │   ├── MLService.java
│       │   │   └── AESUtil.java
│       │   ├── entity/
│       │   │   ├── Student.java
│       │   │   └── QRScanLog.java
│       │   ├── repository/
│       │   │   ├── StudentRepository.java
│       │   │   └── QRScanRepository.java
│       │   ├── dto/
│       │   │   ├── LoginRequest.java
│       │   │   └── QRScanRequest.java
│       │   ├── config/
│       │   │   └── SecurityConfig.java
│       │   └── exception/
│       │       ├── GlobalExceptionHandler.java
│       │       └── CustomException.java
│       └── resources/
│           ├── application.properties
│           └── static/
├── ml/
│   └── anomaly_detection.py
└── README.md
```

## 🚀 Getting Started

### Prerequisites

- Java 21
- Maven
- MySQL Server
- Python 3.8+ (for ML components)

### Installation

1. Clone the repository
2. Configure database settings in `src/main/resources/application.properties`
3. Create a MySQL database named `student_detection`
4. Build the project:
   ```bash
   mvn clean install
   ```

### Running the Application

```bash
mvn spring-boot:run
```

The application will start on port 8080.

## 🧪 API Endpoints

### Authentication
- `POST /api/auth/register` - Register a new student
- `POST /api/auth/login` - Login as a student

### QR Code
- `GET /api/qr/generate/{collegePin}/{deviceId}` - Generate URL-based QR code for student verification

### QR Scan
- `GET /api/scan/verify-web` - Verify scanned QR code and display student details in browser

### Admin
- `GET /api/admin/students` - Get all students
- `GET /api/admin/scan-logs` - Get all scan logs
- `GET /api/admin/scan-logs/{collegePin}` - Get scan logs for a student
- `DELETE /api/admin/students/{id}` - Delete a student

## 🤖 Machine Learning Component

The ML component uses Isolation Forest algorithm for anomaly detection. It analyzes:
- Scan count patterns
- Device ID consistency
- Time gaps between scans
- Location consistency

Run the ML script periodically to detect suspicious activities:
```bash
python ml/anomaly_detection.py
```

## 🗄️ Database Schema

### Student Table
```sql
CREATE TABLE student (
  id INT PRIMARY KEY AUTO_INCREMENT,
  college_pin VARCHAR(20) UNIQUE,
  name VARCHAR(100),
  department VARCHAR(50),
  branch VARCHAR(50),
  batch VARCHAR(20),
  village VARCHAR(50),
  mandal VARCHAR(50),
  email VARCHAR(100),
  phone VARCHAR(15),
  passed_out_year INT,
  profile_image VARCHAR(255),
  password VARCHAR(255)
);
```