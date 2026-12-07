package com.yashwanth.doctor.dto;

public class ReviewRequestDTO {

    private Long appointmentId;
    private Integer rating;
    private String comment;

    public Long getAppointmentId() { return appointmentId; }
    public Integer getRating() { return rating; }
    public String getComment() { return comment; }
}