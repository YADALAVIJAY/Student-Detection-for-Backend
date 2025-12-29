package com.studentdetection.config;

import com.studentdetection.entity.Admin;
import com.studentdetection.repository.AdminRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class DataInitializer implements CommandLineRunner {

    @Autowired
    private AdminRepository adminRepository;

    @Autowired
    private BCryptPasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) throws Exception {

        // ---------------- DEFAULT ADMIN ----------------
        if (adminRepository.count() == 0) {

            Admin admin = new Admin();
            admin.setUsername("admin");                       // ✅ REQUIRED
            admin.setCollegePin("1234567890");                // 10-digit PIN
            admin.setPassword(passwordEncoder.encode("admin12345")); // BCrypt
            admin.setName("System Administrator");
            admin.setRole("ADMIN");

            adminRepository.save(admin);

            System.out.println("✅ Default Admin created");
            System.out.println("PIN: 1234567890 | Password: admin12345");
        }

        // ---------------- REQUESTED ADMIN ----------------
        Admin admin2 = adminRepository
                .findByCollegePin("GGUGGU1001")
                .orElse(new Admin());

        admin2.setUsername("requested_admin");               // ✅ REQUIRED
        admin2.setCollegePin("GGUGGU1001");
        admin2.setPassword(passwordEncoder.encode("admin12312")); // BCrypt
        admin2.setName("Requested Admin");
        admin2.setRole("ADMIN");

        adminRepository.save(admin2);

        System.out.println("✅ Requested Admin created/updated");
        System.out.println("PIN: GGUGGU1001 | Password: admin12312");
    }
}
