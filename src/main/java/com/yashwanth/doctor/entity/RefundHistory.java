package com.yashwanth.doctor.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
public class RefundHistory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String refundId;
    private double refundAmount;
    private String refundedBy; // PATIENT / ADMIN / SYSTEM
    private LocalDateTime refundedAt;

    @ManyToOne
    private Payment payment;

    public RefundHistory() {}

    public RefundHistory(String refundId,
                         double refundAmount,
                         String refundedBy,
                         LocalDateTime refundedAt,
                         Payment payment) {

        this.refundId = refundId;
        this.refundAmount = refundAmount;
        this.refundedBy = refundedBy;
        this.refundedAt = refundedAt;
        this.payment = payment;
    }

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public String getRefundId() {
		return refundId;
	}

	public void setRefundId(String refundId) {
		this.refundId = refundId;
	}

	public double getRefundAmount() {
		return refundAmount;
	}

	public void setRefundAmount(double refundAmount) {
		this.refundAmount = refundAmount;
	}

	public String getRefundedBy() {
		return refundedBy;
	}

	public void setRefundedBy(String refundedBy) {
		this.refundedBy = refundedBy;
	}

	public LocalDateTime getRefundedAt() {
		return refundedAt;
	}

	public void setRefundedAt(LocalDateTime refundedAt) {
		this.refundedAt = refundedAt;
	}

	public Payment getPayment() {
		return payment;
	}

	public void setPayment(Payment payment) {
		this.payment = payment;
	}

    // getters only
}