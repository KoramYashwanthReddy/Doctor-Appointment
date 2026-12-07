package com.yashwanth.doctor.entity;

import jakarta.persistence.*;
import java.time.LocalTime;

@Entity
@Table(name = "doctor_shift")
public class DoctorShift {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private LocalTime shiftStart;
    private LocalTime shiftEnd;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "schedule_id", nullable = false)
    private DoctorSchedule doctorSchedule;

    // =====================
    // GETTERS
    // =====================

    public Long getId() { return id; }

    public LocalTime getShiftStart() { return shiftStart; }

    public LocalTime getShiftEnd() { return shiftEnd; }

    public DoctorSchedule getDoctorSchedule() { return doctorSchedule; }

    // =====================
    // SETTERS
    // =====================

    public void setShiftStart(LocalTime shiftStart) { 
        this.shiftStart = shiftStart; 
    }

    public void setShiftEnd(LocalTime shiftEnd) { 
        this.shiftEnd = shiftEnd; 
    }

    public void setDoctorSchedule(DoctorSchedule doctorSchedule) { 
        this.doctorSchedule = doctorSchedule; 
    }
}