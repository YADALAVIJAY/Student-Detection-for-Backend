package com.studentdetection.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "student")
public class Student {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(unique = true)
    private String collegePin;
    
    private String name;
    private String department;
    private String branch;
    private String batch;
    private String village;
    private String mandal;
    private String email;
    private String phone;
    private Integer passedOutYear;
    private String profileImage;
    private String password;
    
    
    // Role field removed as part of separation
    
    // Constructors
    public Student() {}
    
    public Student(String collegePin, String name, String department, String branch, 
                   String batch, String village, String mandal, String email, 
                   String phone, Integer passedOutYear, String profileImage, String password) {
        this.collegePin = collegePin;
        this.name = name;
        this.department = department;
        this.branch = branch;
        this.batch = batch;
        this.village = village;
        this.mandal = mandal;
        this.email = email;
        this.phone = phone;
        this.passedOutYear = passedOutYear;
        this.profileImage = profileImage;
        this.password = password;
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
    
    public String getName() {
        return name;
    }
    
    public void setName(String name) {
        this.name = name;
    }
    
    public String getDepartment() {
        return department;
    }
    
    public void setDepartment(String department) {
        this.department = department;
    }
    
    public String getBranch() {
        return branch;
    }
    
    public void setBranch(String branch) {
        this.branch = branch;
    }
    
    public String getBatch() {
        return batch;
    }
    
    public void setBatch(String batch) {
        this.batch = batch;
    }
    
    public String getVillage() {
        return village;
    }
    
    public void setVillage(String village) {
        this.village = village;
    }
    
    public String getMandal() {
        return mandal;
    }
    
    public void setMandal(String mandal) {
        this.mandal = mandal;
    }
    
    public String getEmail() {
        return email;
    }
    
    public void setEmail(String email) {
        this.email = email;
    }
    
    public String getPhone() {
        return phone;
    }
    
    public void setPhone(String phone) {
        this.phone = phone;
    }
    
    public Integer getPassedOutYear() {
        return passedOutYear;
    }
    
    public void setPassedOutYear(Integer passedOutYear) {
        this.passedOutYear = passedOutYear;
    }
    
    public String getProfileImage() {
        return profileImage;
    }
    
    public void setProfileImage(String profileImage) {
        this.profileImage = profileImage;
    }
    
    public String getPassword() {
        return password;
    }
    
    public void setPassword(String password) {
        this.password = password;
    }
}