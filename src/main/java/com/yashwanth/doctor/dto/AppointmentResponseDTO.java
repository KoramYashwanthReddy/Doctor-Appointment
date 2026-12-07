package com.yashwanth.doctor.dto;

import com.yashwanth.doctor.entity.AppointmentStatus;

import java.time.LocalDateTime;

public class AppointmentResponseDTO {

    private Long id;
    private String patientEmail;
    private String doctorName;
    private LocalDateTime appointmentTime;
    private AppointmentStatus status;

    public AppointmentResponseDTO(Long id,
                                  String patientEmail,
                                  String doctorName,
                                  LocalDateTime appointmentTime,
                                  AppointmentStatus status) {
        this.id = id;
        this.patientEmail = patientEmail;
        this.doctorName = doctorName;
        this.appointmentTime = appointmentTime;
        this.status = status;
    }

    public Long getId() { return id; }
    public String getPatientEmail() { return patientEmail; }
    public String getDoctorName() { return doctorName; }
    public LocalDateTime getAppointmentTime() { return appointmentTime; }
    public AppointmentStatus getStatus() { return status; }
}
