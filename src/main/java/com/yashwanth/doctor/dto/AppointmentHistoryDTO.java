package com.yashwanth.doctor.dto;

import java.time.LocalDate;
import java.time.LocalTime;

public class AppointmentHistoryDTO {

    private Long appointmentId;
    private String doctorName;
    private String specialization;
    private String hospitalName;
    private LocalDate appointmentDate;
    private LocalTime slotTime;
    private String status;
    private Double consultationFee;
    private String paymentStatus;

    public AppointmentHistoryDTO(Long appointmentId,
                                  String doctorName,
                                  String specialization,
                                  String hospitalName,
                                  LocalDate appointmentDate,
                                  LocalTime slotTime,
                                  String status,
                                  Double consultationFee,
                                  String paymentStatus) {
        this.appointmentId = appointmentId;
        this.doctorName = doctorName;
        this.specialization = specialization;
        this.hospitalName = hospitalName;
        this.appointmentDate = appointmentDate;
        this.slotTime = slotTime;
        this.status = status;
        this.consultationFee = consultationFee;
        this.paymentStatus = paymentStatus;
    }

    public Long getAppointmentId() { return appointmentId; }
    public String getDoctorName() { return doctorName; }
    public String getSpecialization() { return specialization; }
    public String getHospitalName() { return hospitalName; }
    public LocalDate getAppointmentDate() { return appointmentDate; }
    public LocalTime getSlotTime() { return slotTime; }
    public String getStatus() { return status; }
    public Double getConsultationFee() { return consultationFee; }
    public String getPaymentStatus() { return paymentStatus; }
}