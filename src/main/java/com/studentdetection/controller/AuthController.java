package com.studentdetection.controller;

import com.studentdetection.dto.LoginRequest;
import com.studentdetection.dto.LoginResponse;
import com.studentdetection.entity.Student;
import com.studentdetection.repository.StudentRepository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "*")
public class AuthController {

    @Autowired
    private StudentRepository studentRepository;
    
    @Autowired
    private com.studentdetection.repository.AdminRepository adminRepository;

    @Autowired
    private BCryptPasswordEncoder passwordEncoder;

    // ---------------- REGISTER ----------------
    @PostMapping("/register")
    public ResponseEntity<?> registerStudent(@RequestBody Student student) {

        // ✅ College PIN validation
        if (student.getCollegePin() == null || student.getCollegePin().length() != 10) {
            return ResponseEntity.badRequest()
                    .body("College PIN must be exactly 10 characters");
        }

        // ✅ Password validation (RAW password)
        if (student.getPassword() == null || student.getPassword().length() != 10) {
            return ResponseEntity.badRequest()
                    .body("Password must be exactly 10 characters");
        }

        if (studentRepository.existsByCollegePin(student.getCollegePin())) {
            return ResponseEntity.badRequest()
                    .body("Student with this college PIN already exists");
        }

        // 🔐 Encrypt AFTER validation
        student.setPassword(passwordEncoder.encode(student.getPassword()));
        
        // Role removed from Student entity
        // student.setRole("STUDENT"); 

        return ResponseEntity.ok(studentRepository.save(student));
    }

    // ---------------- LOGIN -----------------
    @PostMapping("/login")
    public ResponseEntity<?> loginStudent(@RequestBody LoginRequest loginRequest) {
        
        String role = loginRequest.getRole();

        // ---------------- ADMIN LOGIN ----------------
        if ("ADMIN".equalsIgnoreCase(role)) {
            java.util.Optional<com.studentdetection.entity.Admin> adminOpt = adminRepository.findByCollegePin(loginRequest.getCollegePin()); 
            
            if (adminOpt.isPresent()) {
                 com.studentdetection.entity.Admin admin = adminOpt.get();
                 if (passwordEncoder.matches(loginRequest.getPassword(), admin.getPassword())) {
                     LoginResponse response = new LoginResponse(
                         "Login successful for admin: " + admin.getName(),
                         "ADMIN",
                         admin.getId(),
                         admin.getCollegePin(), 
                         admin.getName()
                     );
                     return ResponseEntity.ok(response);
                 } else {
                     // PROOF OF CONNECTION: We found the user in the DB, but password failed.
                     return ResponseEntity.badRequest().body("Connection Successful. Found Admin: '" + admin.getName() + "' but Password was Incorrect.");
                 }
            } else {
                return ResponseEntity.badRequest().body("Admin Account Not Found in Database for PIN: " + loginRequest.getCollegePin());
            }
        }
        
        // ---------------- STUDENT LOGIN ----------------
        // Default to student if role is null or explicitly STUDENT
        
        Student student = studentRepository
                .findByCollegePin(loginRequest.getCollegePin())
                .orElse(null);

        if (student == null) {
            return ResponseEntity.badRequest().body("Student not found");
        }

        if (!passwordEncoder.matches(
                loginRequest.getPassword(),
                student.getPassword())) {
            return ResponseEntity.badRequest().body("Invalid Student Credentials");
        }

        // Return login response
        LoginResponse response = new LoginResponse(
            "Login successful for student: " + student.getName(),
            "STUDENT",
            student.getId(),
            student.getCollegePin(),
            student.getName()
        );

        return ResponseEntity.ok(response);
    }
}
