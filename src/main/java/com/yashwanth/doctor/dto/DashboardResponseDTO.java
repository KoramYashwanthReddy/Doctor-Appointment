package com.yashwanth.doctor.dto;

public class DashboardResponseDTO {

    private long totalAppointments;
    private long totalBooked;
    private long totalCompleted;
    private double totalRevenue;

    public DashboardResponseDTO(long totalAppointments,
                                long totalBooked,
                                long totalCompleted,
                                double totalRevenue) {
        this.totalAppointments = totalAppointments;
        this.totalBooked = totalBooked;
        this.totalCompleted = totalCompleted;
        this.totalRevenue = totalRevenue;
    }

    public long getTotalAppointments() { return totalAppointments; }
    public long getTotalBooked() { return totalBooked; }
    public long getTotalCompleted() { return totalCompleted; }
    public double getTotalRevenue() { return totalRevenue; }
}
