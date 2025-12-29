package com.studentdetection.dto;

public class LoginResponse {
    private String message;
    private String role;
    private Long studentId;
    private String collegePin;
    private String name;
    
    public LoginResponse() {}
    
    public LoginResponse(String message, String role, Long studentId, String collegePin, String name) {
        this.message = message;
        this.role = role;
        this.studentId = studentId;
        this.collegePin = collegePin;
        this.name = name;
    }
    
    // Getters and Setters
    public String getMessage() {
        return message;
    }
    
    public void setMessage(String message) {
        this.message = message;
    }
    
    public String getRole() {
        return role;
    }
    
    public void setRole(String role) {
        this.role = role;
    }
    
    public Long getStudentId() {
        return studentId;
    }
    
    public void setStudentId(Long studentId) {
        this.studentId = studentId;
    }
    
    public String getCollegePin() {
        return collegePin;
    }
    
    public void setCollegePin(String collegePin) {
        this.collegePin = collegePin;
    }
    
    public String getName() {
        return name;
    }
    
    public void setName(String name) {
        this.name = name;
    }
}





