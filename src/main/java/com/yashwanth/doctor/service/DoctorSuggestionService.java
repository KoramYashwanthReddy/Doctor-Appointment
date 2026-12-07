package com.yashwanth.doctor.service;

import com.yashwanth.doctor.dto.*;
import com.yashwanth.doctor.entity.Doctor;
import com.yashwanth.doctor.repository.DoctorRepository;
import com.yashwanth.doctor.util.SymptomSpecializationMapper;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class DoctorSuggestionService {

    @Autowired
    private DoctorRepository doctorRepository;

    @Autowired
    private SymptomSpecializationMapper mapper;

    public List<DoctorSuggestionResponse> suggestDoctors(DoctorSuggestionRequest request) {

        String specialization = mapper.mapSymptomToSpecialization(request.getSymptoms());

        List<Doctor> doctors;

        if (request.getHospitalName() != null && !request.getHospitalName().trim().isEmpty()) {
            doctors = doctorRepository
                    .findBySpecializationIgnoreCaseAndHospital_NameIgnoreCaseAndActiveTrue(
                            specialization,
                            request.getHospitalName());
        } else {
            doctors = doctorRepository
                    .findBySpecializationIgnoreCaseAndActiveTrue(specialization);
        }

        List<DoctorSuggestionResponse> responseList = new ArrayList<>();

        for (Doctor doctor : doctors) {

            if (!isExperienceValid(doctor, request.getMinExperience())) continue;
            if (!isFeeValid(doctor, request.getMaxFee())) continue;

            responseList.add(buildResponse(doctor, request));
        }

        responseList.sort(Comparator.comparingDouble(DoctorSuggestionResponse::getScore).reversed());

        return responseList.size() > 5 ? responseList.subList(0, 5) : responseList;
    }

    private DoctorSuggestionResponse buildResponse(Doctor doctor,
                                                   DoctorSuggestionRequest request) {

        DoctorSuggestionResponse response = new DoctorSuggestionResponse();

        response.setDoctorId(doctor.getId());
        response.setDoctorName(doctor.getName());
        response.setSpecialization(doctor.getSpecialization());
        response.setHospitalName(
                doctor.getHospital() != null ? doctor.getHospital().getName() : null
        );
        response.setConsultationFee(doctor.getConsultationFee());
        response.setAverageRating(doctor.getAverageRating());
        response.setExperience(doctor.getExperience());

        double successRate = calculateSuccessRate(doctor);
        response.setSuccessRate(successRate);

        String badge = determineBadge(successRate);
        response.setReliabilityBadge(badge);

        boolean available = checkAvailability(doctor, request.getPreferredDate());
        response.setAvailableOnPreferredDate(available);

        double score = calculateScore(doctor, request, successRate, badge, available);
        response.setScore(score);

        return response;
    }

    private boolean isExperienceValid(Doctor doctor, Integer minExperience) {
        if (minExperience == null) return true;
        return doctor.getExperience() != null && doctor.getExperience() >= minExperience;
    }

    private boolean isFeeValid(Doctor doctor, Double maxFee) {
        if (maxFee == null) return true;
        return doctor.getConsultationFee() != null &&
                doctor.getConsultationFee() <= maxFee;
    }

    private double calculateSuccessRate(Doctor doctor) {

        if (doctor.getTotalAppointments() == null ||
                doctor.getTotalAppointments() == 0) {
            return 0.0;
        }

        double completed = doctor.getCompletedAppointments() != null
                ? doctor.getCompletedAppointments() : 0;

        double rate = (completed / doctor.getTotalAppointments()) * 100;

        return Math.round(rate * 100.0) / 100.0;
    }

    private String determineBadge(double successRate) {

        if (successRate >= 95) return "PLATINUM";
        if (successRate >= 90) return "GOLD";
        if (successRate >= 75) return "SILVER";
        if (successRate >= 60) return "BRONZE";
        return "RISK";
    }

    private boolean checkAvailability(Doctor doctor, String preferredDate) {

        if (preferredDate == null || preferredDate.isEmpty()) {
            return true;
        }

        return doctor.getActive() != null && doctor.getActive();
    }

    private double calculateScore(Doctor doctor,
                                  DoctorSuggestionRequest request,
                                  double successRate,
                                  String badge,
                                  boolean available) {

        double score = 40;

        if (doctor.getAverageRating() != null)
            score += doctor.getAverageRating() * 4;

        if (doctor.getExperience() != null)
            score += doctor.getExperience() * 1.5;

        score += successRate * 0.3;

        if (successRate > 85) score += 15;
        if (successRate < 50) score -= 15;

        if (doctor.getPerformanceIndex() != null)
            score += doctor.getPerformanceIndex();

        // 🔥 Badge impact
        if ("PLATINUM".equals(badge)) score += 25;
        else if ("GOLD".equals(badge)) score += 20;
        else if ("SILVER".equals(badge)) score += 10;
        else if ("BRONZE".equals(badge)) score += 5;
        else if ("RISK".equals(badge)) score -= 10;

        if (available) score += 10;

        if (request.getMaxFee() != null &&
                doctor.getConsultationFee() != null &&
                doctor.getConsultationFee() <= request.getMaxFee())
            score += 10;

        if ("PREMIUM".equalsIgnoreCase(request.getPatientType())) {
            if (doctor.getAverageRating() != null)
                score += doctor.getAverageRating() * 2;
        }

        return Math.round(score * 100.0) / 100.0;
    }
}