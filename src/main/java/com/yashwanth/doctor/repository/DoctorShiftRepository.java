package com.yashwanth.doctor.repository;

import com.yashwanth.doctor.entity.DoctorShift;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DoctorShiftRepository
        extends JpaRepository<DoctorShift, Long> {
}