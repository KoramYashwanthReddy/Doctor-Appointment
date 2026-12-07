package com.yashwanth.doctor.entity;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
public class DoctorLeave {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String doctorName;

    private LocalDate startDate;
    private LocalDate endDate;

    private String reason;

    public DoctorLeave() {}

    public DoctorLeave(String doctorName,
                       LocalDate startDate,
                       LocalDate endDate,
                       String reason) {
        this.doctorName = doctorName;
        this.startDate = startDate;
        this.endDate = endDate;
        this.reason = reason;
    }

    public Long getId() { return id; }

    public String getDoctorName() { return doctorName; }
    public void setDoctorName(String doctorName) { this.doctorName = doctorName; }

    public LocalDate getStartDate() { return startDate; }
    public void setStartDate(LocalDate startDate) { this.startDate = startDate; }

    public LocalDate getEndDate() { return endDate; }
    public void setEndDate(LocalDate endDate) { this.endDate = endDate; }

    public String getReason() { return reason; }
    public void setReason(String reason) { this.reason = reason; }
}
