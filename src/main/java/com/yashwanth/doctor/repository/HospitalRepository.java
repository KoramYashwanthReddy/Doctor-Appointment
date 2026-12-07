package com.yashwanth.doctor.repository;

import com.yashwanth.doctor.entity.Hospital;
import org.springframework.data.jpa.repository.JpaRepository;

public interface HospitalRepository extends JpaRepository<Hospital, Long> {
}