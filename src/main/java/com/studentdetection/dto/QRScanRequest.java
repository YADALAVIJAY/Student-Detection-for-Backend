package com.studentdetection.dto;

public class QRScanRequest {
    private String encryptedData;
    private String deviceId;
    private String location;
    
    // Constructors
    public QRScanRequest() {}
    
    public QRScanRequest(String encryptedData, String deviceId, String location) {
        this.encryptedData = encryptedData;
        this.deviceId = deviceId;
        this.location = location;
    }
    
    // Getters and Setters
    public String getEncryptedData() {
        return encryptedData;
    }
    
    public void setEncryptedData(String encryptedData) {
        this.encryptedData = encryptedData;
    }
    
    public String getDeviceId() {
        return deviceId;
    }
    
    public void setDeviceId(String deviceId) {
        this.deviceId = deviceId;
    }
    
    public String getLocation() {
        return location;
    }
    
    public void setLocation(String location) {
        this.location = location;
    }
}