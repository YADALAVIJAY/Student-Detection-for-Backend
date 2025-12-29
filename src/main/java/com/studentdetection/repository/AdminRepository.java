package com.studentdetection.repository;

import com.studentdetection.entity.Admin;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface AdminRepository extends JpaRepository<Admin, Long> {
    Optional<Admin> findByCollegePin(String collegePin);
    boolean existsByCollegePin(String collegePin);
}
