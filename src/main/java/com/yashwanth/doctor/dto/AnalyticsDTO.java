package com.yashwanth.doctor.dto;

public class AnalyticsDTO {

    private long total;
    private long booked;
    private long approved;
    private long completed;
    private long cancelled;
    private double revenue;

    public AnalyticsDTO() {
    }

    public AnalyticsDTO(long total,
                        long booked,
                        long approved,
                        long completed,
                        long cancelled,
                        double revenue) {
        this.total = total;
        this.booked = booked;
        this.approved = approved;
        this.completed = completed;
        this.cancelled = cancelled;
        this.revenue = revenue;
    }

    public long getTotal() {
        return total;
    }

    public long getBooked() {
        return booked;
    }

    public long getApproved() {
        return approved;
    }

    public long getCompleted() {
        return completed;
    }

    public long getCancelled() {
        return cancelled;
    }

    public double getRevenue() {
        return revenue;
    }

    public void setTotal(long total) {
        this.total = total;
    }

    public void setBooked(long booked) {
        this.booked = booked;
    }

    public void setApproved(long approved) {
        this.approved = approved;
    }

    public void setCompleted(long completed) {
        this.completed = completed;
    }

    public void setCancelled(long cancelled) {
        this.cancelled = cancelled;
    }

    public void setRevenue(double revenue) {
        this.revenue = revenue;
    }
}
