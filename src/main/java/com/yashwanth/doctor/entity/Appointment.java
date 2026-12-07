package com.yashwanth.doctor.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(
    name = "appointments",
    uniqueConstraints = @UniqueConstraint(
        columnNames = {"doctor_name", "appointment_time"}
    )
)
public class Appointment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String patientEmail;
    private String doctorName;

    @ManyToOne
    @JoinColumn(name = "doctor_id")
    private Doctor doctor;

    private LocalDateTime appointmentTime;

    @Column(nullable = false)
    private LocalDateTime createdAt;

    private LocalDateTime paymentInitiatedAt;
    private LocalDateTime slotLockedUntil;
    private String cancellationReason;

    @Enumerated(EnumType.STRING)
    private AppointmentStatus status;

    private Double consultationFee;

    // 🔥 NEW FIELDS FOR DYNAMIC PRICING
    private Double baseFee;
    private Double finalFee;
    private Double commissionAmount;
    private Double doctorEarning;
    private Boolean emergency = false;

    public Appointment() {}

    public Appointment(String patientEmail,
                       String doctorName,
                       LocalDateTime appointmentTime,
                       AppointmentStatus status,
                       Double consultationFee) {
        this.patientEmail = patientEmail;
        this.doctorName = doctorName;
        this.appointmentTime = appointmentTime;
        this.status = status;
        this.consultationFee = consultationFee;
    }

    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
    }

    // GETTERS & SETTERS

    public Long getId() { return id; }

    public String getPatientEmail() { return patientEmail; }
    public void setPatientEmail(String patientEmail) { this.patientEmail = patientEmail; }

    public String getDoctorName() { return doctorName; }
    public void setDoctorName(String doctorName) { this.doctorName = doctorName; }

    public Doctor getDoctor() { return doctor; }
    public void setDoctor(Doctor doctor) { this.doctor = doctor; }

    public LocalDateTime getAppointmentTime() { return appointmentTime; }
    public void setAppointmentTime(LocalDateTime appointmentTime) { this.appointmentTime = appointmentTime; }

    public AppointmentStatus getStatus() { return status; }
    public void setStatus(AppointmentStatus status) { this.status = status; }

    public Double getConsultationFee() { return consultationFee; }
    public void setConsultationFee(Double consultationFee) { this.consultationFee = consultationFee; }

    public LocalDateTime getCreatedAt() { return createdAt; }

    public LocalDateTime getPaymentInitiatedAt() { return paymentInitiatedAt; }
    public void setPaymentInitiatedAt(LocalDateTime paymentInitiatedAt) { this.paymentInitiatedAt = paymentInitiatedAt; }

    public LocalDateTime getSlotLockedUntil() { return slotLockedUntil; }
    public void setSlotLockedUntil(LocalDateTime slotLockedUntil) { this.slotLockedUntil = slotLockedUntil; }

    public String getCancellationReason() { return cancellationReason; }
    public void setCancellationReason(String cancellationReason) { this.cancellationReason = cancellationReason; }

    public Double getBaseFee() { return baseFee; }
    public void setBaseFee(Double baseFee) { this.baseFee = baseFee; }

    public Double getFinalFee() { return finalFee; }
    public void setFinalFee(Double finalFee) { this.finalFee = finalFee; }

    public Double getCommissionAmount() { return commissionAmount; }
    public void setCommissionAmount(Double commissionAmount) { this.commissionAmount = commissionAmount; }

    public Double getDoctorEarning() { return doctorEarning; }
    public void setDoctorEarning(Double doctorEarning) { this.doctorEarning = doctorEarning; }

    public Boolean getEmergency() { return emergency; }
    public void setEmergency(Boolean emergency) { this.emergency = emergency; }
}