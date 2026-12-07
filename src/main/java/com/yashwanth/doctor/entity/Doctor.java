package com.yashwanth.doctor.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import com.fasterxml.jackson.annotation.JsonBackReference;
import com.fasterxml.jackson.annotation.JsonIgnore;

@Entity
@Table(name = "doctors")
public class Doctor {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;
    private String specialization;

    private Integer experience;
    private Double consultationFee;
    private String email;
    private Boolean active = true;
    private LocalDateTime createdAt = LocalDateTime.now();
    private Double commissionOverride;

    @JsonIgnore
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", unique = true)
    private User user;

    // =========================
    // ⭐ NEW RATING FIELDS
    // =========================
    private Double averageRating = 0.0;
    private Integer totalReviews = 0;

    private Integer totalAppointments = 0;
    private Integer completedAppointments = 0;
    private Integer cancelledAppointments = 0;

    private Double performanceIndex = 0.0;
    private Double avgResponseMinutes = 0.0;

    @ManyToOne
    @JoinColumn(name = "hospital_id")
    @JsonBackReference
    private Hospital hospital;

    public Doctor() {}

    // =========================
    // GETTERS & SETTERS
    // =========================

    public Long getId() { return id; }
    public String getName() { return name; }
    public String getSpecialization() { return specialization; }
    public Integer getExperience() { return experience; }
    public Double getConsultationFee() { return consultationFee; }
    public String getEmail() { return email; }
    public Boolean getActive() { return active; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public Hospital getHospital() { return hospital; }
    public Double getCommissionOverride() { return commissionOverride; }

    public Double getAverageRating() { return averageRating; }
    public Integer getTotalReviews() { return totalReviews; }
    public Integer getTotalAppointments() { return totalAppointments; }
    public Integer getCompletedAppointments() { return completedAppointments; }
    public Integer getCancelledAppointments() { return cancelledAppointments; }
    public Double getPerformanceIndex() { return performanceIndex; }
    public Double getAvgResponseMinutes() { return avgResponseMinutes; }
    public User getUser() { return user; }

    public void setAverageRating(Double averageRating) { this.averageRating = averageRating; }
    public void setTotalReviews(Integer totalReviews) { this.totalReviews = totalReviews; }
    public void setTotalAppointments(Integer totalAppointments) { this.totalAppointments = totalAppointments; }
    public void setCompletedAppointments(Integer completedAppointments) { this.completedAppointments = completedAppointments; }
    public void setCancelledAppointments(Integer cancelledAppointments) { this.cancelledAppointments = cancelledAppointments; }
    public void setPerformanceIndex(Double performanceIndex) { this.performanceIndex = performanceIndex; }
    public void setUser(User user) { this.user = user; }
}
