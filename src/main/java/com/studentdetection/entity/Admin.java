package com.studentdetection.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "admin")
public class Admin {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String username;   // ✅ ADD THIS

    @Column(nullable = false, unique = true)
    private String collegePin;

    @Column(nullable = false)
    private String password;

    private String name;

    private String role;

    // -------- GETTERS & SETTERS --------

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getUsername() {           // ✅ REQUIRED
        return username;
    }

    public void setUsername(String username) {  // ✅ REQUIRED
        this.username = username;
    }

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

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }
}
