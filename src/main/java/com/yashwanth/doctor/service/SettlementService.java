package com.yashwanth.doctor.service;

import com.yashwanth.doctor.entity.*;
import com.yashwanth.doctor.repository.*;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class SettlementService {

    private final PaymentRepository paymentRepository;
    private final DoctorPayoutRepository payoutRepository;

    public SettlementService(PaymentRepository paymentRepository,
                             DoctorPayoutRepository payoutRepository) {
        this.paymentRepository = paymentRepository;
        this.payoutRepository = payoutRepository;
    }

    public DoctorPayout settleDoctor(String doctorName) {

        List<Payment> payments =
                paymentRepository.findByAppointment_DoctorName(doctorName);

        double total = 0.0;

        for (Payment p : payments) {

            if (!p.isSettled()
                    && p.getStatus() == PaymentStatus.SUCCESS) {

                total += p.getDoctorEarning();
                p.setSettled(true);
                p.setSettledAt(LocalDateTime.now());
                paymentRepository.save(p);
            }
        }

        DoctorPayout payout = new DoctorPayout();
        payout.setDoctorName(doctorName);
        payout.setTotalAmount(total);
        payout.setPayoutDate(LocalDateTime.now());
        payout.setStatus("PAID");

        return payoutRepository.save(payout);
    }
}