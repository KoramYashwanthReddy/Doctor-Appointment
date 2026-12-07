package com.yashwanth.doctor.dto;

public class RefundSummaryDTO {

    private Double totalRefunded;
    private Long totalRefundCount;
    private Double remainingAmount;

    public RefundSummaryDTO(Double totalRefunded,
                            Long totalRefundCount,
                            Double remainingAmount) {
        this.totalRefunded = totalRefunded;
        this.totalRefundCount = totalRefundCount;
        this.remainingAmount = remainingAmount;
    }

    public Double getTotalRefunded() { return totalRefunded; }
    public Long getTotalRefundCount() { return totalRefundCount; }
    public Double getRemainingAmount() { return remainingAmount; }
}