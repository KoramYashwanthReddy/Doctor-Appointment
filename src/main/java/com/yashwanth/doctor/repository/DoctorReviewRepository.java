package com.yashwanth.doctor.repository;

import com.yashwanth.doctor.entity.DoctorReview;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface DoctorReviewRepository
        extends JpaRepository<DoctorReview, Long> {

    boolean existsByAppointmentId(Long appointmentId);

    List<DoctorReview> findByDoctorId(Long doctorId);
}