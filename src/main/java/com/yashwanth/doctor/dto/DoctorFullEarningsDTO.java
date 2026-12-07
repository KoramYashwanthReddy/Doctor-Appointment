package com.yashwanth.doctor.dto;

public class DoctorFullEarningsDTO {

    private String doctorName;
    private long bookedAppointments;
    private long cancelledAppointments;
    private long completedAppointments;
    private Double lifetimeRevenue;

    // ✅ REQUIRED CONSTRUCTOR
    public DoctorFullEarningsDTO(String doctorName,
                                  long bookedAppointments,
                                  long cancelledAppointments,
                                  long completedAppointments,
                                  Double lifetimeRevenue) {
        this.doctorName = doctorName;
        this.bookedAppointments = bookedAppointments;
        this.cancelledAppointments = cancelledAppointments;
        this.completedAppointments = completedAppointments;
        this.lifetimeRevenue = lifetimeRevenue;
    }

    // ✅ GETTERS
    public String getDoctorName() {
        return doctorName;
    }

    public long getBookedAppointments() {
        return bookedAppointments;
    }

    public long getCancelledAppointments() {
        return cancelledAppointments;
    }

    public long getCompletedAppointments() {
        return completedAppointments;
    }

    public Double getLifetimeRevenue() {
        return lifetimeRevenue;
    }

    // ✅ SETTERS (optional but recommended)
    public void setDoctorName(String doctorName) {
        this.doctorName = doctorName;
    }

    public void setBookedAppointments(long bookedAppointments) {
        this.bookedAppointments = bookedAppointments;
    }

    public void setCancelledAppointments(long cancelledAppointments) {
        this.cancelledAppointments = cancelledAppointments;
    }

    public void setCompletedAppointments(long completedAppointments) {
        this.completedAppointments = completedAppointments;
    }

    public void setLifetimeRevenue(Double lifetimeRevenue) {
        this.lifetimeRevenue = lifetimeRevenue;
    }
}