package com.yashwanth.doctor.repository;

import com.yashwanth.doctor.entity.PendingRegistration;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.Optional;

public interface PendingRegistrationRepository extends JpaRepository<PendingRegistration, Long> {

    Optional<PendingRegistration> findByEmail(String email);

    void deleteByEmail(String email);

    void deleteByOtpExpiresAtBefore(LocalDateTime cutoff);
}
