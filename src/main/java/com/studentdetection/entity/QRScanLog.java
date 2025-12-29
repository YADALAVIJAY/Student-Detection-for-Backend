package com.studentdetection.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "qr_scan_logs")
public class QRScanLog {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    private String collegePin;
    private String deviceId;
    
    @Column(name = "scan_time")
    private LocalDateTime scanTime;
    
    private String location;
    private String status;
    
    // Constructors
    public QRScanLog() {}
    
    public QRScanLog(String collegePin, String deviceId, LocalDateTime scanTime, String location, String status) {
        this.collegePin = collegePin;
        this.deviceId = deviceId;
        this.scanTime = scanTime;
        this.location = location;
        this.status = status;
    }
    
    // Getters and Setters
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public String getCollegePin() {
        return collegePin;
    }
    
    public void setCollegePin(String collegePin) {
        this.collegePin = collegePin;
    }
    
    public String getDeviceId() {
        return deviceId;
    }
    
    public void setDeviceId(String deviceId) {
        this.deviceId = deviceId;
    }
    
    public LocalDateTime getScanTime() {
        return scanTime;
    }
    
    public void setScanTime(LocalDateTime scanTime) {
        this.scanTime = scanTime;
    }
    
    public String getLocation() {
        return location;
    }
    
    public void setLocation(String location) {
        this.location = location;
    }
    
    public String getStatus() {
        return status;
    }
    
    public void setStatus(String status) {
        this.status = status;
    }
}