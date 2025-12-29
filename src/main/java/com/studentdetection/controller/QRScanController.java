package com.studentdetection.controller;

import com.studentdetection.entity.Student;
import com.studentdetection.entity.QRScanLog;
import com.studentdetection.repository.StudentRepository;
import com.studentdetection.repository.QRScanRepository;
import com.studentdetection.service.MLService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;

@RestController
@RequestMapping("/api/scan")
@CrossOrigin(origins = "*")
public class QRScanController {

    @Autowired
    private StudentRepository studentRepository;

    @Autowired
    private QRScanRepository qrScanRepository;

    @Autowired
    private MLService mlService;

    /**
     * QR scan via phone camera
     * Browser → HTML
     * API / Postman → JSON
     */
    /*
     * LEGACY WEB VERIFICATION - DISABLED FOR SECURITY
     * accessible only via Admin App
     *
    @GetMapping(
        value = "/verify-web",
        produces = { MediaType.TEXT_HTML_VALUE, MediaType.APPLICATION_JSON_VALUE }
    )
    public ResponseEntity<?> verifyWebQR(
            @RequestParam String collegePin,
            @RequestParam long expiry,
            @RequestParam(required = false) String deviceId,
            @RequestParam(required = false) String location,
            @RequestHeader(value = "Accept", required = false) String accept) {

        return ResponseEntity.status(403).body("Access Denied: Use Admin Scanner");
    }
    */

    // ---------- HTML RESPONSE ----------
    private String studentHtml(Student s) {
        String profileImageUrl = s.getProfileImage() != null && !s.getProfileImage().isEmpty() 
            ? s.getProfileImage() 
            : "https://via.placeholder.com/150"; // Default placeholder image
                
        // Build HTML response manually to avoid text block issues
        String html = "<!DOCTYPE html>" +
            "<html>" +
            "<head>" +
            "<title>Student Profile - Secure Detection System</title>" +
            "<style>" +
            "* { margin: 0; padding: 0; box-sizing: border-box; font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, Oxygen, Ubuntu, Cantarell, 'Open Sans', 'Helvetica Neue', sans-serif; }" +
            "body { background-color: #f8fafc; min-height: 100vh; display: flex; justify-content: center; align-items: center; padding: 20px; }" +
            ".profile-card { width: 100%; max-width: 420px; background: #ffffff; border-radius: 16px; box-shadow: 0 10px 25px -5px rgba(0, 0, 0, 0.1), 0 10px 10px -5px rgba(0, 0, 0, 0.04); overflow: hidden; transition: all 0.3s ease; }" +
            ".profile-card:hover { box-shadow: 0 20px 25px -5px rgba(0, 0, 0, 0.1), 0 10px 10px -5px rgba(0, 0, 0, 0.04); transform: translateY(-2px); }" +
            ".header { background: #1e293b; padding: 20px 20px 15px; text-align: center; color: white; }" +
            ".header h1 { font-size: 22px; font-weight: 600; margin-bottom: 4px; letter-spacing: -0.025em; }" +
            ".header p { font-size: 14px; opacity: 0.8; font-weight: 400; }" +
            ".profile-image-container { position: relative; margin: 12.5px auto 10px; width: 110px; height: 110px; border-radius: 50%; border: 4px solid white; background: white; box-shadow: 0 4px 6px -1px rgba(0, 0, 0, 0.1), 0 2px 4px -1px rgba(0, 0, 0, 0.06); }" +
            ".profile-image { width: 100%; height: 100%; border-radius: 50%; object-fit: cover; background-color: #f1f5f9; transition: transform 0.3s ease; } .profile-image:hover { transform: scale(1.05); }" +
            ".profile-details { padding: 30px; }" +
            ".detail-item { display: flex; justify-content: space-between; padding: 14px 0; border-bottom: 1px solid #e2e8f0; }" +
            ".detail-item:last-child { border-bottom: none; }" +
            ".detail-label { font-weight: 500; color: #64748b; flex: 1; font-size: 15px; }" +
            ".detail-value { flex: 2; text-align: right; color: #1e293b; word-break: break-word; font-weight: 500; font-size: 15px; }" +
            ".verification-badge { display: inline-block; background: #059669; color: white; padding: 8px 16px; border-radius: 9999px; font-size: 13px; font-weight: 600; margin-top: 20px; text-align: center; letter-spacing: 0.025em; box-shadow: 0 1px 3px 0 rgba(0, 0, 0, 0.1), 0 1px 2px 0 rgba(0, 0, 0, 0.06); }" +
            ".footer { text-align: center; padding: 20px; color: #94a3b8; font-size: 13px; border-top: 1px solid #e2e8f0; background-color: #f8fafc; }" +
            ".institution-name { font-weight: 600; color: #475569; margin-top: 4px; }" +
            "@media (max-width: 480px) { .profile-card { margin: 10px; } .profile-details { padding: 20px; } }" +
            "</style>" +
            "</head>" +
            "<body>" +
            "<div class=\"profile-card\">" +
            "<div class=\"header\">" +
            "<h1>Student Verification</h1>" +
            "<p>Secure Detection System</p>" +
            "</div>" +
            "<div class=\"profile-image-container\">" +
            "<img src=\"" + profileImageUrl + "\" alt=\"Profile Image\" class=\"profile-image\" onerror=\"this.src='https://via.placeholder.com/150';\">" +
            "</div>" +
            "<div class=\"profile-details\">" +
            "<div class=\"detail-item\">" +
            "<span class=\"detail-label\">Full Name</span>" +
            "<span class=\"detail-value\">" + (s.getName() != null ? s.getName() : "N/A") + "</span>" +
            "</div>" +
            "<div class=\"detail-item\">" +
            "<span class=\"detail-label\">College PIN</span>" +
            "<span class=\"detail-value\">" + (s.getCollegePin() != null ? s.getCollegePin() : "N/A") + "</span>" +
            "</div>" +
            "<div class=\"detail-item\">" +
            "<span class=\"detail-label\">Department</span>" +
            "<span class=\"detail-value\">" + (s.getDepartment() != null ? s.getDepartment() : "N/A") + "</span>" +
            "</div>" +
            "<div class=\"detail-item\">" +
            "<span class=\"detail-label\">Branch</span>" +
            "<span class=\"detail-value\">" + (s.getBranch() != null ? s.getBranch() : "N/A") + "</span>" +
            "</div>" +
            "<div class=\"detail-item\">" +
            "<span class=\"detail-label\">Batch</span>" +
            "<span class=\"detail-value\">" + (s.getBatch() != null ? s.getBatch() : "N/A") + "</span>" +
            "</div>" +
            "<div class=\"detail-item\">" +
            "<span class=\"detail-label\">Village</span>" +
            "<span class=\"detail-value\">" + (s.getVillage() != null ? s.getVillage() : "N/A") + "</span>" +
            "</div>" +
            "<div class=\"detail-item\">" +
            "<span class=\"detail-label\">Mandal</span>" +
            "<span class=\"detail-value\">" + (s.getMandal() != null ? s.getMandal() : "N/A") + "</span>" +
            "</div>" +
            "<div class=\"detail-item\">" +
            "<span class=\"detail-label\">Email</span>" +
            "<span class=\"detail-value\">" + (s.getEmail() != null ? s.getEmail() : "N/A") + "</span>" +
            "</div>" +
            "<div class=\"detail-item\">" +
            "<span class=\"detail-label\">Phone</span>" +
            "<span class=\"detail-value\">" + (s.getPhone() != null ? s.getPhone() : "N/A") + "</span>" +
            "</div>" +
            "<div class=\"detail-item\">" +
            "<span class=\"detail-label\">Passed Out</span>" +
            "<span class=\"detail-value\">" + (s.getPassedOutYear() != null ? s.getPassedOutYear().toString() : "N/A") + "</span>" +
            "</div>" +
            "<div class=\"verification-badge\">" +
            "✓ VERIFIED BY QR SCAN" +
            "</div>" +
            "</div>" +
            "<div class=\"footer\">" +
            "<p>This profile has been verified through secure QR code scanning</p>" +
            "<p class=\"institution-name\">Secure Student Detection System</p>" +
            "</div>" +
            "</div>" +
            "</body>" +
            "</html>";
                
        return html;
    }

    // ---------- ERROR RESPONSE ----------
    private Object htmlOrJson(String accept, String message) {
        if (accept != null && accept.contains("application/json")) {
            return message;
        }
        return "<h2 style='color:red;text-align:center'>" + message + "</h2>";
    }
}    