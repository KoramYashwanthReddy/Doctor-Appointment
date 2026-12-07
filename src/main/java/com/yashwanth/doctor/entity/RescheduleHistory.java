package com.yashwanth.doctor.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
public class RescheduleHistory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long appointmentId;

    private LocalDateTime oldTime;
    private LocalDateTime newTime;

    private LocalDateTime changedAt;

    private String changedBy;
    private String role;

    public RescheduleHistory() {}

    public RescheduleHistory(Long appointmentId,
                             LocalDateTime oldTime,
                             LocalDateTime newTime,
                             LocalDateTime changedAt,
                             String changedBy,
                             String role) {
        this.appointmentId = appointmentId;
        this.oldTime = oldTime;
        this.newTime = newTime;
        this.changedAt = changedAt;
        this.changedBy = changedBy;
        this.role = role;
    }

    // Getters
    public Long getId() { return id; }
    public Long getAppointmentId() { return appointmentId; }
    public LocalDateTime getOldTime() { return oldTime; }
    public LocalDateTime getNewTime() { return newTime; }
    public LocalDateTime getChangedAt() { return changedAt; }
    public String getChangedBy() { return changedBy; }
    public String getRole() { return role; }
}
