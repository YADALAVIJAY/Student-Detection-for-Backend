package com.studentdetection.repository;

import com.studentdetection.entity.QRScanLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface QRScanRepository extends JpaRepository<QRScanLog, Long> {
    List<QRScanLog> findByCollegePin(String collegePin);
    List<QRScanLog> findByDeviceId(String deviceId);
    List<QRScanLog> findByCollegePinOrderByScanTimeDesc(String collegePin);
}