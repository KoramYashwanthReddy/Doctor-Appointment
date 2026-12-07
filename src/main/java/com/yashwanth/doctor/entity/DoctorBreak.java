package com.yashwanth.doctor.entity;

import jakarta.persistence.*;
import java.time.LocalTime;

@Entity
@Table(name = "doctor_break")
public class DoctorBreak {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private LocalTime breakStart;
    private LocalTime breakEnd;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "schedule_id", nullable = false)
    private DoctorSchedule doctorSchedule;

    // =====================
    // GETTERS
    // =====================

    public Long getId() { return id; }

    public LocalTime getBreakStart() { return breakStart; }

    public LocalTime getBreakEnd() { return breakEnd; }

    public DoctorSchedule getDoctorSchedule() { return doctorSchedule; }

    // =====================
    // SETTERS
    // =====================

    public void setBreakStart(LocalTime breakStart) { 
        this.breakStart = breakStart; 
    }

    public void setBreakEnd(LocalTime breakEnd) { 
        this.breakEnd = breakEnd; 
    }

    public void setDoctorSchedule(DoctorSchedule doctorSchedule) { 
        this.doctorSchedule = doctorSchedule; 
    }
}