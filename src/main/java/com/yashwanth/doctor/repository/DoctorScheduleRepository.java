package com.yashwanth.doctor.repository;

import com.yashwanth.doctor.entity.*;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.DayOfWeek;
import java.util.Optional;

public interface DoctorScheduleRepository
        extends JpaRepository<DoctorSchedule, Long> {

    // ✅ Existing Professional Relation-Based Method
    Optional<DoctorSchedule> findByDoctorAndDayOfWeek(
            Doctor doctor,
            DayOfWeek dayOfWeek);

    // ✅ Added for backward compatibility (doctorName usage)
    Optional<DoctorSchedule> findByDoctor_NameAndDayOfWeek(
            String doctorName,
            DayOfWeek dayOfWeek);
}