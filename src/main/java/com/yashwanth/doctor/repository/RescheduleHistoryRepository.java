package com.yashwanth.doctor.repository;

import com.yashwanth.doctor.entity.RescheduleHistory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RescheduleHistoryRepository
        extends JpaRepository<RescheduleHistory, Long> {

    long countByAppointmentId(Long appointmentId);

    Page<RescheduleHistory> findByAppointmentId(Long appointmentId, Pageable pageable);
}
