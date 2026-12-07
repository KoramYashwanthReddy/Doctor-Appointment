package com.yashwanth.doctor.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "doctor_reviews")
public class DoctorReview {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long appointmentId;

    @ManyToOne
    @JoinColumn(name = "doctor_id")
    private Doctor doctor;

    private String patientEmail;

    private Integer rating; // 1-5
    private String comment;

    private LocalDateTime createdAt = LocalDateTime.now();

    public DoctorReview() {}

    public DoctorReview(Long appointmentId, Doctor doctor,
                        String patientEmail,
                        Integer rating,
                        String comment) {
        this.appointmentId = appointmentId;
        this.doctor = doctor;
        this.patientEmail = patientEmail;
        this.rating = rating;
        this.comment = comment;
    }

    public Integer getRating() { return rating; }
}