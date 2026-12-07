package com.yashwanth.doctor.entity;

import jakarta.persistence.*;
import java.time.DayOfWeek;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(
    name = "doctor_schedule",
    uniqueConstraints = {
        @UniqueConstraint(columnNames = {"doctor_id", "dayOfWeek"})
    }
)
public class DoctorSchedule {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // ===============================
    // RELATION WITH DOCTOR
    // ===============================
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "doctor_id", nullable = false)
    private Doctor doctor;

    // ===============================
    // SCHEDULE DETAILS
    // ===============================
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private DayOfWeek dayOfWeek;

    @Column(nullable = false)
    private Boolean workingDay = true;

    @Column(nullable = false)
    private Integer slotDurationMinutes;

    @Column(nullable = false)
    private Integer slotCapacity;

    // ===============================
    // RELATION WITH SHIFTS
    // ===============================
    @OneToMany(mappedBy = "doctorSchedule",
            cascade = CascadeType.ALL,
            orphanRemoval = true)
    private List<DoctorShift> shifts = new ArrayList<>();

    // ===============================
    // RELATION WITH BREAKS
    // ===============================
    @OneToMany(mappedBy = "doctorSchedule",
            cascade = CascadeType.ALL,
            orphanRemoval = true)
    private List<DoctorBreak> breaks = new ArrayList<>();


    // =====================================================
    // GETTERS
    // =====================================================

    public Long getId() {
        return id;
    }

    public Doctor getDoctor() {
        return doctor;
    }

    public DayOfWeek getDayOfWeek() {
        return dayOfWeek;
    }

    public Boolean getWorkingDay() {
        return workingDay;
    }

    public Integer getSlotDurationMinutes() {
        return slotDurationMinutes;
    }

    public Integer getSlotCapacity() {
        return slotCapacity;
    }

    public List<DoctorShift> getShifts() {
        return shifts;
    }

    public List<DoctorBreak> getBreaks() {
        return breaks;
    }


    // =====================================================
    // SETTERS
    // =====================================================

    public void setDoctor(Doctor doctor) {
        this.doctor = doctor;
    }

    public void setDayOfWeek(DayOfWeek dayOfWeek) {
        this.dayOfWeek = dayOfWeek;
    }

    public void setWorkingDay(Boolean workingDay) {
        this.workingDay = workingDay;
    }

    public void setSlotDurationMinutes(Integer slotDurationMinutes) {
        this.slotDurationMinutes = slotDurationMinutes;
    }

    public void setSlotCapacity(Integer slotCapacity) {
        this.slotCapacity = slotCapacity;
    }

    public void setShifts(List<DoctorShift> shifts) {
        this.shifts = shifts;
    }

    public void setBreaks(List<DoctorBreak> breaks) {
        this.breaks = breaks;
    }


    // =====================================================
    // HELPER METHODS (Professional Practice)
    // =====================================================

    public void addShift(DoctorShift shift) {
        shifts.add(shift);
        shift.setDoctorSchedule(this);
    }

    public void addBreak(DoctorBreak doctorBreak) {
        breaks.add(doctorBreak);
        doctorBreak.setDoctorSchedule(this);
    }
}