package com.studentdetection.repository;

import com.studentdetection.entity.Student;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public interface StudentRepository extends JpaRepository<Student, Long> {
    Optional<Student> findByCollegePin(String collegePin);
    Boolean existsByCollegePin(String collegePin);
}