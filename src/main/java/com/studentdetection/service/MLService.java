package com.studentdetection.service;

import com.studentdetection.entity.QRScanLog;
import com.studentdetection.repository.QRScanRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class MLService {
    
    @Autowired
    private QRScanRepository qrScanRepository;
    
    /**
     * Analyze QR scan data to detect anomalies
     * @param collegePin
     * @param deviceId
     * @param location
     * @return true if scan is normal, false if suspicious
     */
    public boolean analyzeScan(String collegePin, String deviceId, String location) {
        // Get previous scans for this student
        List<QRScanLog> previousScans = qrScanRepository.findByCollegePinOrderByScanTimeDesc(collegePin);
        
        if (previousScans.isEmpty()) {
            // First scan is always considered normal
            return true;
        }
        
        QRScanLog latestScan = previousScans.get(0);
        LocalDateTime now = LocalDateTime.now();
        
        // Feature 1: Check scan count (too many scans in short time)
        long recentScans = previousScans.stream()
            .filter(scan -> Duration.between(scan.getScanTime(), now).toMinutes() < 5)
            .count();
            
        if (recentScans > 3) {
            // Too many scans in last 5 minutes - suspicious
            return false;
        }
        
        // Feature 2: Check time gap between scans
        Duration timeGap = Duration.between(latestScan.getScanTime(), now);
        if (timeGap.getSeconds() < 30 && !latestScan.getDeviceId().equals(deviceId)) {
            // Very short time gap with different device - suspicious
            return false;
        }
        
        // Feature 3: Check location consistency
        if (!latestScan.getLocation().equals(location) && timeGap.toMinutes() < 2) {
            // Different location within 2 minutes - suspicious
            return false;
        }
        
        // Feature 4: Check for same device scanning multiple times
        long sameDeviceScans = previousScans.stream()
            .filter(scan -> scan.getDeviceId().equals(deviceId))
            .count();
            
        if (sameDeviceScans > 10) {
            // Same device used too many times - suspicious
            return false;
        }
        
        // If all checks pass, scan is considered normal
        return true;
    }
}