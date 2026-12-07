package com.yashwanth.doctor.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.List;

@Entity
public class Payment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String razorpayOrderId;
    private String razorpayPaymentId;

    private Double amount;
    private Double paidAmount;
    private Double remainingAmount;

    // 🔥 Commission System
    private Double platformFee;
    private Double doctorEarning;
    private Double hospitalShare;

    // 🔥 Invoice Support
    private String invoiceNumber;

    @Transient
    private String razorpayKeyId;

    @Transient
    private Long amountInPaise;

    // 🔥 Settlement Tracking
    private boolean settled = false;
    private LocalDateTime settledAt;

    // 🔥 Refund Tracking
    private Double totalRefunded = 0.0;

    private String currency;

    @Enumerated(EnumType.STRING)
    private PaymentStatus status;

    @OneToOne
    private Appointment appointment;

    @OneToMany(mappedBy = "payment", cascade = CascadeType.ALL)
    private List<RefundHistory> refunds;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    // ==========================
    // GETTERS & SETTERS
    // ==========================

    public Long getId() { return id; }

    public String getRazorpayOrderId() { return razorpayOrderId; }
    public void setRazorpayOrderId(String razorpayOrderId) { this.razorpayOrderId = razorpayOrderId; }

    public String getRazorpayPaymentId() { return razorpayPaymentId; }
    public void setRazorpayPaymentId(String razorpayPaymentId) { this.razorpayPaymentId = razorpayPaymentId; }

    public Double getAmount() { return amount; }
    public void setAmount(Double amount) { this.amount = amount; }

    public Double getPaidAmount() { return paidAmount; }
    public void setPaidAmount(Double paidAmount) { this.paidAmount = paidAmount; }

    public Double getRemainingAmount() { return remainingAmount; }
    public void setRemainingAmount(Double remainingAmount) { this.remainingAmount = remainingAmount; }

    public Double getPlatformFee() { return platformFee; }
    public void setPlatformFee(Double platformFee) { this.platformFee = platformFee; }

    public Double getDoctorEarning() { return doctorEarning; }
    public void setDoctorEarning(Double doctorEarning) { this.doctorEarning = doctorEarning; }

    public Double getHospitalShare() { return hospitalShare; }
    public void setHospitalShare(Double hospitalShare) { this.hospitalShare = hospitalShare; }

    public String getInvoiceNumber() { return invoiceNumber; }
    public void setInvoiceNumber(String invoiceNumber) { this.invoiceNumber = invoiceNumber; }

    public String getRazorpayKeyId() { return razorpayKeyId; }
    public void setRazorpayKeyId(String razorpayKeyId) { this.razorpayKeyId = razorpayKeyId; }

    public Long getAmountInPaise() { return amountInPaise; }
    public void setAmountInPaise(Long amountInPaise) { this.amountInPaise = amountInPaise; }

    public boolean isSettled() { return settled; }
    public void setSettled(boolean settled) { this.settled = settled; }

    public LocalDateTime getSettledAt() { return settledAt; }
    public void setSettledAt(LocalDateTime settledAt) { this.settledAt = settledAt; }

    public Double getTotalRefunded() { return totalRefunded; }
    public void setTotalRefunded(Double totalRefunded) { this.totalRefunded = totalRefunded; }

    public String getCurrency() { return currency; }
    public void setCurrency(String currency) { this.currency = currency; }

    public PaymentStatus getStatus() { return status; }
    public void setStatus(PaymentStatus status) { this.status = status; }

    public Appointment getAppointment() { return appointment; }
    public void setAppointment(Appointment appointment) { this.appointment = appointment; }

    public List<RefundHistory> getRefunds() { return refunds; }
    public void setRefunds(List<RefundHistory> refunds) { this.refunds = refunds; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}
