package com.studentdetection;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

@SpringBootApplication
public class StudentDetectionApplication {
    public static void main(String[] args) {
        SpringApplication.run(StudentDetectionApplication.class, args);
        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
        String password = encoder.encode("admin12312");
        System.out.println("BCrypt Hash = " + password);


    }
}