package com.studentdetection.service;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class QRServiceTest {

    @Test
    void testGenerateEncryptedPayload() {
        QRService qrService = new QRService();
        
        String collegePin = "STU123";
        String deviceId = "DEV456";
        
        String payload = qrService.generateEncryptedPayload(collegePin, deviceId);
        
        // Verify the payload starts with "SDS:"
        assertTrue(payload.startsWith("SDS:"), "Payload should start with SDS:");
        
        // Verify we can decrypt it and get back the same data
        try {
            java.util.Map<String, Object> decrypted = qrService.decryptQR(payload);
            assertEquals(collegePin, decrypted.get("cp"));
            assertEquals(deviceId, decrypted.get("did"));
            
            long expiry = ((Number) decrypted.get("exp")).longValue();
            long now = System.currentTimeMillis();
            long twelveHoursInMillis = 12L * 60 * 60 * 1000;
            
            // Check that expiry is within a reasonable range of 12 hours from now
            assertTrue(expiry > now + twelveHoursInMillis - 60000, "Expiry too early");
            assertTrue(expiry < now + twelveHoursInMillis + 60000, "Expiry too late");
            
        } catch (Exception e) {
            fail("Decryption failed: " + e.getMessage());
        }
        
        System.out.println("Generated Encrypted Payload: " + payload);
    }
}