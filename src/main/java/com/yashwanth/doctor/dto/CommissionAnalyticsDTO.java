package com.yashwanth.doctor.dto;

public class CommissionAnalyticsDTO {

    private Double totalRevenue;
    private Double platformRevenue;
    private Double doctorRevenue;

    public CommissionAnalyticsDTO(Double totalRevenue,
                                   Double platformRevenue,
                                   Double doctorRevenue) {
        this.totalRevenue = totalRevenue;
        this.platformRevenue = platformRevenue;
        this.doctorRevenue = doctorRevenue;
    }

	public Double getTotalRevenue() {
		return totalRevenue;
	}

	public void setTotalRevenue(Double totalRevenue) {
		this.totalRevenue = totalRevenue;
	}

	public Double getPlatformRevenue() {
		return platformRevenue;
	}

	public void setPlatformRevenue(Double platformRevenue) {
		this.platformRevenue = platformRevenue;
	}

	public Double getDoctorRevenue() {
		return doctorRevenue;
	}

	public void setDoctorRevenue(Double doctorRevenue) {
		this.doctorRevenue = doctorRevenue;
	}

    // getters
}