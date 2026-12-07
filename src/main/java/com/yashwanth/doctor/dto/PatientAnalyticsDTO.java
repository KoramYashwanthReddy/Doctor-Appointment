package com.yashwanth.doctor.dto;

public class PatientAnalyticsDTO {

    private String month;
    private Long appointmentCount;
    private Double totalSpent;

    public PatientAnalyticsDTO(String month, Long appointmentCount, Double totalSpent) {
        this.month = month;
        this.appointmentCount = appointmentCount;
        this.totalSpent = totalSpent;
    }

    public String getMonth() { return month; }
    public Long getAppointmentCount() { return appointmentCount; }
    public Double getTotalSpent() { return totalSpent; }
}