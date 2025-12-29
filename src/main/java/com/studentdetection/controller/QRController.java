package com.studentdetection.controller;

import com.studentdetection.service.QRService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/qr")
@CrossOrigin(origins = "*")
public class QRController {
    
    @Autowired
    private QRService qrService;
    
    @GetMapping("/generate/{collegePin}/{deviceId}")
    public ResponseEntity<?> generateQRCode(@PathVariable String collegePin, @PathVariable String deviceId) {
        try {
            String encryptedData = qrService.generateEncryptedPayload(collegePin, deviceId);
            
            String qrCodeBase64 = qrService.generateQRCodeBase64(encryptedData, 200, 200);
            
            return ResponseEntity.ok(new QRResponse(encryptedData, qrCodeBase64));
        } catch (Exception e) {
            return ResponseEntity.status(500).body("Error generating QR code: " + e.getMessage());
        }
    }
    
    // Response DTO
    public static class QRResponse {
        private String qrUrl;
        private String qrCodeImage;
        
        public QRResponse(String qrUrl, String qrCodeImage) {
            this.qrUrl = qrUrl;
            this.qrCodeImage = qrCodeImage;
        }
        
        // Getters and setters
        public String getQrUrl() {
            return qrUrl;
        }
        
        public void setQrUrl(String qrUrl) {
            this.qrUrl = qrUrl;
        }
        
        public String getQrCodeImage() {
            return qrCodeImage;
        }
        
        public void setQrCodeImage(String qrCodeImage) {
            this.qrCodeImage = qrCodeImage;
        }
    }
}