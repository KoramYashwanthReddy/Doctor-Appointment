package com.yashwanth.doctor.service;

import com.yashwanth.doctor.entity.*;
import com.yashwanth.doctor.enums.PricingRuleType;
import com.yashwanth.doctor.repository.PricingRuleRepository;
import org.springframework.stereotype.Service;
import java.time.DayOfWeek;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class PricingService {

    private final PricingRuleRepository pricingRuleRepository;

    public PricingService(PricingRuleRepository pricingRuleRepository) {
        this.pricingRuleRepository = pricingRuleRepository;
    }

    public void applyDynamicPricing(Appointment appointment) {

        Doctor doctor = appointment.getDoctor();
        double baseFee = doctor.getConsultationFee();
        double finalFee = baseFee;

        appointment.setBaseFee(baseFee);

        LocalDateTime dateTime = appointment.getAppointmentTime();

        // PEAK
        List<PricingRule> peakRules =
                pricingRuleRepository.findByRuleTypeAndActiveTrue(PricingRuleType.PEAK);

        for (PricingRule rule : peakRules) {
            if (rule.getStartTime() != null && rule.getEndTime() != null) {
                if (!dateTime.toLocalTime().isBefore(rule.getStartTime())
                        && !dateTime.toLocalTime().isAfter(rule.getEndTime())) {
                    finalFee += baseFee * rule.getPercentageIncrease() / 100;
                }
            }
        }

        // WEEKEND
        if (dateTime.getDayOfWeek() == DayOfWeek.SATURDAY
                || dateTime.getDayOfWeek() == DayOfWeek.SUNDAY) {

            List<PricingRule> weekendRules =
                    pricingRuleRepository.findByRuleTypeAndActiveTrue(PricingRuleType.WEEKEND);

            for (PricingRule rule : weekendRules) {
                finalFee += baseFee * rule.getPercentageIncrease() / 100;
            }
        }

        // EMERGENCY
        if (Boolean.TRUE.equals(appointment.getEmergency())) {

            List<PricingRule> emergencyRules =
                    pricingRuleRepository.findByRuleTypeAndActiveTrue(PricingRuleType.EMERGENCY);

            for (PricingRule rule : emergencyRules) {
                finalFee += baseFee * rule.getPercentageIncrease() / 100;
            }
        }

        Double commissionPercent =
                doctor.getCommissionOverride() != null
                        ? doctor.getCommissionOverride()
                        : doctor.getHospital().getCommissionPercentage();

        double commissionAmount = finalFee * commissionPercent / 100;
        double doctorEarning = finalFee - commissionAmount;

        appointment.setFinalFee(finalFee);
        appointment.setCommissionAmount(commissionAmount);
        appointment.setDoctorEarning(doctorEarning);
    }
}