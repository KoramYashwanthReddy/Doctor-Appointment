package com.yashwanth.doctor.dto;

import java.time.LocalDateTime;

public class AppointmentRequestDTO {

    private String doctorEmail;
    private LocalDateTime appointmentTime;

    public AppointmentRequestDTO() {}

    public String getDoctorEmail() {
        return doctorEmail;
    }

    public void setDoctorEmail(String doctorEmail) {
        this.doctorEmail = doctorEmail;
    }

    public LocalDateTime getAppointmentTime() {
        return appointmentTime;
    }

    public void setAppointmentTime(LocalDateTime appointmentTime) {
        this.appointmentTime = appointmentTime;
    }
}
