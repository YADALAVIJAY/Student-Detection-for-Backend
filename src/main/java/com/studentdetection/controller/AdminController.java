package com.studentdetection.controller;

import com.studentdetection.entity.Student;
import com.studentdetection.entity.QRScanLog;
import com.studentdetection.repository.StudentRepository;
import com.studentdetection.repository.QRScanRepository;
import com.studentdetection.service.QRService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin")
@CrossOrigin(origins = "*")
public class AdminController {
    
    @Autowired
    private StudentRepository studentRepository;
    
    @Autowired
    private QRScanRepository qrScanRepository;

    @Autowired
    private QRService qrService;
    
    @GetMapping("/students")
    public ResponseEntity<List<Student>> getAllStudents() {
        List<Student> students = studentRepository.findAll();
        return ResponseEntity.ok(students);
    }
    
    @GetMapping("/scan-logs")
    public ResponseEntity<List<QRScanLog>> getAllScanLogs() {
        List<QRScanLog> scanLogs = qrScanRepository.findAll();
        return ResponseEntity.ok(scanLogs);
    }
    
    @GetMapping("/scan-logs/{collegePin}")
    public ResponseEntity<List<QRScanLog>> getScanLogsByStudent(@PathVariable String collegePin) {
        List<QRScanLog> scanLogs = qrScanRepository.findByCollegePin(collegePin);
        return ResponseEntity.ok(scanLogs);
    }
    
    @PostMapping("/verify-qr")
    public ResponseEntity<?> verifyQRCode(@RequestBody Map<String, String> request) {
        try {
            String qrData = request.get("qrData");
            if (qrData == null || qrData.isEmpty()) {
                return ResponseEntity.badRequest().body("QR Data is missing");
            }

            // Decrypt
            Map<String, Object> payload = qrService.decryptQR(qrData);
            String collegePin = (String) payload.get("cp");
            long expiry = ((Number) payload.get("exp")).longValue();
            String deviceId = (String) payload.get("did");

            // Check Expiry
            if (System.currentTimeMillis() > expiry) {
                return ResponseEntity.badRequest().body("QR Code Expired");
            }

            // Fetch Student
            Student student = studentRepository.findByCollegePin(collegePin).orElse(null);
            if (student == null) {
                return ResponseEntity.badRequest().body("Student Not Found");
            }

            // Log Scan
            QRScanLog log = new QRScanLog();
            log.setCollegePin(collegePin);
            log.setDeviceId("ADMIN_SCANNER");
            log.setLocation("Admin Dashboard");
            log.setStatus("VERIFIED");
            log.setScanTime(LocalDateTime.now());
            qrScanRepository.save(log);

            return ResponseEntity.ok(student);

        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body("Invalid QR Code: " + e.getMessage());
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.internalServerError().body("Error verifying QR: " + e.getMessage());
        }
    }
    
    @DeleteMapping("/students/{id}")
    public ResponseEntity<?> deleteStudent(@PathVariable Long id) {
        if (id != null && studentRepository.existsById(id)) {
            studentRepository.deleteById(id);
            return ResponseEntity.ok("Student deleted successfully");
        } else {
            return ResponseEntity.notFound().build();
        }
    }
}