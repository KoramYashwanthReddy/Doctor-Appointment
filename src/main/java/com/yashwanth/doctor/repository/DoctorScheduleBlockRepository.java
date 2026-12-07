package com.yashwanth.doctor.repository;

import com.yashwanth.doctor.entity.DoctorScheduleBlock;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;

public interface DoctorScheduleBlockRepository
        extends JpaRepository<DoctorScheduleBlock, Long> {

    boolean existsByDoctorNameAndStartTimeLessThanEqualAndEndTimeGreaterThanEqual(
            String doctorName,
            LocalDateTime start,
            LocalDateTime end
    );
    
    List<DoctorScheduleBlock> findByDoctorNameAndStartTimeBetween(
            String doctorName,
            LocalDateTime start,
            LocalDateTime end);

}
