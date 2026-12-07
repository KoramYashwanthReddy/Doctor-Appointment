package com.yashwanth.doctor.service;

import com.yashwanth.doctor.dto.*;
import com.yashwanth.doctor.entity.Payment;
import com.yashwanth.doctor.repository.PaymentRepository;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class CommissionAnalyticsService {

    private final PaymentRepository paymentRepository;

    public CommissionAnalyticsService(PaymentRepository paymentRepository) {
        this.paymentRepository = paymentRepository;
    }

    // EXISTING METHOD KEPT
    public CommissionAnalyticsDTO getAnalytics() {

        List<Payment> payments = paymentRepository.findAll();

        double total = payments.stream()
                .mapToDouble(Payment::getAmount)
                .sum();

        double platform = payments.stream()
                .mapToDouble(Payment::getPlatformFee)
                .sum();

        double doctor = payments.stream()
                .mapToDouble(Payment::getDoctorEarning)
                .sum();

        return new CommissionAnalyticsDTO(total, platform, doctor);
    }

    // 🔥 HOSPITAL GROUPED ANALYTICS (FIXED)
    public List<HospitalCommissionDTO> hospitalGroupedAnalytics() {

        List<Payment> payments = paymentRepository.findAll();

        Map<String, List<Payment>> grouped =
                payments.stream()
                        .filter(p ->
                                p.getAppointment() != null &&
                                p.getAppointment().getDoctor() != null &&
                                p.getAppointment().getDoctor().getHospital() != null
                        )
                        .collect(Collectors.groupingBy(
                                p -> p.getAppointment()
                                      .getDoctor()
                                      .getHospital()
                                      .getName(),
                                Collectors.toList()
                        ));

        List<HospitalCommissionDTO> result = new ArrayList<>();

        for (Map.Entry<String, List<Payment>> entry : grouped.entrySet()) {

            String hospitalName = entry.getKey();
            List<Payment> hospitalPayments = entry.getValue();

            double total = hospitalPayments.stream()
                    .mapToDouble(Payment::getAmount)
                    .sum();

            double platform = hospitalPayments.stream()
                    .mapToDouble(Payment::getPlatformFee)
                    .sum();

            double doctor = hospitalPayments.stream()
                    .mapToDouble(Payment::getDoctorEarning)
                    .sum();

            result.add(new HospitalCommissionDTO(
                    hospitalName,
                    total,
                    platform,
                    doctor
            ));
        }

        return result;
    }

    // 🔥 MONTHLY REVENUE API (UNCHANGED BUT SAFE)
    public List<MonthlyRevenueDTO> monthlyRevenue(int year) {

        List<Payment> payments = paymentRepository.findAll();

        Map<Integer, Double> monthly =
                payments.stream()
                        .filter(p -> p.getCreatedAt() != null &&
                                     p.getCreatedAt().getYear() == year)
                        .collect(Collectors.groupingBy(
                                p -> p.getCreatedAt().getMonthValue(),
                                Collectors.summingDouble(Payment::getAmount)
                        ));

        List<MonthlyRevenueDTO> result = new ArrayList<>();

        for (int i = 1; i <= 12; i++) {
            result.add(new MonthlyRevenueDTO(
                    String.valueOf(i),
                    monthly.getOrDefault(i, 0.0)
            ));
        }

        return result;
    }
}