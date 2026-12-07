package com.yashwanth.doctor.repository;

import com.yashwanth.doctor.entity.DoctorPayout;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface DoctorPayoutRepository
        extends JpaRepository<DoctorPayout, Long> {

    List<DoctorPayout> findByDoctorName(String doctorName);
}