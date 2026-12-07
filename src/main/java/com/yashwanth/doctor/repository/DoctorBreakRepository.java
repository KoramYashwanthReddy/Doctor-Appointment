package com.yashwanth.doctor.repository;

import com.yashwanth.doctor.entity.DoctorBreak;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DoctorBreakRepository
        extends JpaRepository<DoctorBreak, Long> {
}