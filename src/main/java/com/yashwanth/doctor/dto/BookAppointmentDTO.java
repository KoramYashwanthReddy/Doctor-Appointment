package com.yashwanth.doctor.dto;

import java.time.LocalDateTime;

public class BookAppointmentDTO {

    private String email;
    private String doctorName;
    private LocalDateTime time;

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getDoctorName() { return doctorName; }
    public void setDoctorName(String doctorName) { this.doctorName = doctorName; }

    public LocalDateTime getTime() { return time; }
    public void setTime(LocalDateTime time) { this.time = time; }
}