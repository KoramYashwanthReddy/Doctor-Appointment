package com.yashwanth.doctor.repository;

import com.yashwanth.doctor.entity.Doctor;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface DoctorRepository extends JpaRepository<Doctor, Long> {

    Optional<Doctor> findByName(String name);
    boolean existsByEmail(String email);

    // 🔥 Suggestion Engine Queries
    List<Doctor> findBySpecializationIgnoreCaseAndActiveTrue(String specialization);

    List<Doctor> findBySpecializationIgnoreCaseAndHospital_NameIgnoreCaseAndActiveTrue(
            String specialization,
            String hospitalName
    );
}