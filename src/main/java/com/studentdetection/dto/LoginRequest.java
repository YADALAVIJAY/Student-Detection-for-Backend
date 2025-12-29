package com.studentdetection.dto;

public class LoginRequest {
    private String collegePin;
    private String password;
    
    private String role; // "ADMIN" or "STUDENT"

    // Constructors
    public LoginRequest() {}
    
    public LoginRequest(String collegePin, String password, String role) {
        this.collegePin = collegePin;
        this.password = password;
        this.role = role;
    }
    
    // Getters and Setters
    public String getCollegePin() {
        return collegePin;
    }
    
    public void setCollegePin(String collegePin) {
        this.collegePin = collegePin;
    }
    
    public String getPassword() {
        return password;
    }
    
    public void setPassword(String password) {
        this.password = password;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }
}