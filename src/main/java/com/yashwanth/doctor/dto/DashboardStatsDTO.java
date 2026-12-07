package com.yashwanth.doctor.dto;

public class DashboardStatsDTO {

    private long totalAppointments;
    private long booked;
    private long approved;
    private long completed;
    private long cancelled;
    private double totalRevenue;

    public DashboardStatsDTO(long totalAppointments,
                             long booked,
                             long approved,
                             long completed,
                             long cancelled,
                             double totalRevenue) {
        this.totalAppointments = totalAppointments;
        this.booked = booked;
        this.approved = approved;
        this.completed = completed;
        this.cancelled = cancelled;
        this.totalRevenue = totalRevenue;
    }

    public long getTotalAppointments() { return totalAppointments; }
    public long getBooked() { return booked; }
    public long getApproved() { return approved; }
    public long getCompleted() { return completed; }
    public long getCancelled() { return cancelled; }
    public double getTotalRevenue() { return totalRevenue; }
}
