package com.yashwanth.doctor.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "medical_records")
public class MedicalRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long appointmentId;

    private Long doctorId;

    private Long patientId;

    private String fileName;

    private String fileType;

    private String encryptedFilePath;

    private String uploadedBy;

    private LocalDateTime createdAt;

    public MedicalRecord() {}

    // ================= GETTERS =================

    public Long getId() { return id; }

    public Long getAppointmentId() { return appointmentId; }

    public Long getDoctorId() { return doctorId; }

    public Long getPatientId() { return patientId; }

    public String getFileName() { return fileName; }

    public String getFileType() { return fileType; }

    public String getEncryptedFilePath() { return encryptedFilePath; }

    public String getUploadedBy() { return uploadedBy; }

    public LocalDateTime getCreatedAt() { return createdAt; }

    // ================= SETTERS =================

    public void setAppointmentId(Long appointmentId) {
        this.appointmentId = appointmentId;
    }

    public void setDoctorId(Long doctorId) {
        this.doctorId = doctorId;
    }

    public void setPatientId(Long patientId) {
        this.patientId = patientId;
    }

    public void setFileName(String fileName) {
        this.fileName = fileName;
    }

    public void setFileType(String fileType) {
        this.fileType = fileType;
    }

    public void setEncryptedFilePath(String encryptedFilePath) {
        this.encryptedFilePath = encryptedFilePath;
    }

    public void setUploadedBy(String uploadedBy) {
        this.uploadedBy = uploadedBy;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}