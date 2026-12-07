package com.yashwanth.doctor.repository;

import com.yashwanth.doctor.entity.DoctorLeave;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;

public interface DoctorLeaveRepository
        extends JpaRepository<DoctorLeave, Long> {

    boolean existsByDoctorNameAndStartDateLessThanEqualAndEndDateGreaterThanEqual(
            String doctorName,
            LocalDate date1,
            LocalDate date2
    );
}
