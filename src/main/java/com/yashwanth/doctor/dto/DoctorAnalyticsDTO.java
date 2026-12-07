package com.yashwanth.doctor.dto;

public class DoctorAnalyticsDTO {

    private Double averageRating;
    private Integer totalReviews;
    private Integer totalAppointments;
    private Integer completedAppointments;
    private Integer cancelledAppointments;
    private Double performanceIndex;

    public DoctorAnalyticsDTO(Double averageRating,
                              Integer totalReviews,
                              Integer totalAppointments,
                              Integer completedAppointments,
                              Integer cancelledAppointments,
                              Double performanceIndex) {
        this.averageRating = averageRating;
        this.totalReviews = totalReviews;
        this.totalAppointments = totalAppointments;
        this.completedAppointments = completedAppointments;
        this.cancelledAppointments = cancelledAppointments;
        this.performanceIndex = performanceIndex;
    }

    public Double getAverageRating() { return averageRating; }
    public Integer getTotalReviews() { return totalReviews; }
    public Integer getTotalAppointments() { return totalAppointments; }
    public Integer getCompletedAppointments() { return completedAppointments; }
    public Integer getCancelledAppointments() { return cancelledAppointments; }
    public Double getPerformanceIndex() { return performanceIndex; }
}