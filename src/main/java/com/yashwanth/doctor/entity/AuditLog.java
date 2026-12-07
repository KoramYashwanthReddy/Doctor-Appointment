package com.yashwanth.doctor.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "audit_logs")
public class AuditLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String action;
    private String performedBy;
    private String role;

    private LocalDateTime timestamp;

    public AuditLog() {}

    public AuditLog(String action, String performedBy, String role) {
        this.action = action;
        this.performedBy = performedBy;
        this.role = role;
        this.timestamp = LocalDateTime.now();
    }

    public Long getId() { return id; }
    public String getAction() { return action; }
    public String getPerformedBy() { return performedBy; }
    public String getRole() { return role; }
    public LocalDateTime getTimestamp() { return timestamp; }
}
