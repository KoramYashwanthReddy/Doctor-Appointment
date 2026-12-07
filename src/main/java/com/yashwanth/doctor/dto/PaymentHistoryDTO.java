package com.yashwanth.doctor.dto;

import java.time.LocalDateTime;

public class PaymentHistoryDTO {

    private Long paymentId;
    private Long appointmentId;
    private String doctorName;
    private Double amount;
    private String paymentMethod;
    private String paymentStatus;
    private LocalDateTime paymentDate;
    private String transactionId;

    public PaymentHistoryDTO(Long paymentId,
                             Long appointmentId,
                             String doctorName,
                             Double amount,
                             String paymentMethod,
                             String paymentStatus,
                             LocalDateTime paymentDate,
                             String transactionId) {
        this.paymentId = paymentId;
        this.appointmentId = appointmentId;
        this.doctorName = doctorName;
        this.amount = amount;
        this.paymentMethod = paymentMethod;
        this.paymentStatus = paymentStatus;
        this.paymentDate = paymentDate;
        this.transactionId = transactionId;
    }

    public Long getPaymentId() { return paymentId; }
    public Long getAppointmentId() { return appointmentId; }
    public String getDoctorName() { return doctorName; }
    public Double getAmount() { return amount; }
    public String getPaymentMethod() { return paymentMethod; }
    public String getPaymentStatus() { return paymentStatus; }
    public LocalDateTime getPaymentDate() { return paymentDate; }
    public String getTransactionId() { return transactionId; }
}