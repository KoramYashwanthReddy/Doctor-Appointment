package com.yashwanth.doctor.dto;

public class DoctorSuggestionResponse {

    private Long doctorId;
    private String doctorName;
    private String specialization;
    private String hospitalName;
    private Double consultationFee;
    private Double averageRating;
    private Integer experience;

    private Double score;

    // 🔥 Intelligence Fields
    private Double successRate;
    private String reliabilityBadge;
    private Boolean availableOnPreferredDate;

    public DoctorSuggestionResponse() {}

    public Long getDoctorId() { return doctorId; }
    public void setDoctorId(Long doctorId) { this.doctorId = doctorId; }

    public String getDoctorName() { return doctorName; }
    public void setDoctorName(String doctorName) { this.doctorName = doctorName; }

    public String getSpecialization() { return specialization; }
    public void setSpecialization(String specialization) { this.specialization = specialization; }

    public String getHospitalName() { return hospitalName; }
    public void setHospitalName(String hospitalName) { this.hospitalName = hospitalName; }

    public Double getConsultationFee() { return consultationFee; }
    public void setConsultationFee(Double consultationFee) { this.consultationFee = consultationFee; }

    public Double getAverageRating() { return averageRating; }
    public void setAverageRating(Double averageRating) { this.averageRating = averageRating; }

    public Integer getExperience() { return experience; }
    public void setExperience(Integer experience) { this.experience = experience; }

    public Double getScore() { return score; }
    public void setScore(Double score) { this.score = score; }

    public Double getSuccessRate() { return successRate; }
    public void setSuccessRate(Double successRate) { this.successRate = successRate; }

    public String getReliabilityBadge() { return reliabilityBadge; }
    public void setReliabilityBadge(String reliabilityBadge) { this.reliabilityBadge = reliabilityBadge; }

    public Boolean getAvailableOnPreferredDate() { return availableOnPreferredDate; }
    public void setAvailableOnPreferredDate(Boolean availableOnPreferredDate) {
        this.availableOnPreferredDate = availableOnPreferredDate;
    }
}