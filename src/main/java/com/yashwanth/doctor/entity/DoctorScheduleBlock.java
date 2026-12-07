package com.yashwanth.doctor.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "doctor_schedule_blocks")
public class DoctorScheduleBlock {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String doctorName;

    private LocalDateTime startTime;
    private LocalDateTime endTime;

    public DoctorScheduleBlock() {}

    public DoctorScheduleBlock(String doctorName,
                               LocalDateTime startTime,
                               LocalDateTime endTime) {
        this.doctorName = doctorName;
        this.startTime = startTime;
        this.endTime = endTime;
    }

    public String getDoctorName() { return doctorName; }
    public LocalDateTime getStartTime() { return startTime; }
    public LocalDateTime getEndTime() { return endTime; }
}
