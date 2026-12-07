package com.yashwanth.doctor.dto;

public class HospitalCommissionDTO {

    private String hospitalName;
    private Double totalRevenue;
    private Double platformRevenue;
    private Double doctorRevenue;

    public HospitalCommissionDTO(String hospitalName,
                                 Double totalRevenue,
                                 Double platformRevenue,
                                 Double doctorRevenue) {

        this.hospitalName = hospitalName;
        this.totalRevenue = totalRevenue;
        this.platformRevenue = platformRevenue;
        this.doctorRevenue = doctorRevenue;
    }

	public String getHospitalName() {
		return hospitalName;
	}

	public void setHospitalName(String hospitalName) {
		this.hospitalName = hospitalName;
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