package com.yashwanth.doctor.dto;

import java.time.DayOfWeek;

public class DoctorScheduleDTO {

    // Instead of sending full Doctor object
    private Long doctorId;

    private DayOfWeek dayOfWeek;

    private Boolean workingDay;

    private Integer slotDurationMinutes;

    private Integer slotCapacity;

    public DoctorScheduleDTO() {}

    // =====================
    // GETTERS
    // =====================

    public Long getDoctorId() {
        return doctorId;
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

    // =====================
    // SETTERS
    // =====================

    public void setDoctorId(Long doctorId) {
        this.doctorId = doctorId;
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
}