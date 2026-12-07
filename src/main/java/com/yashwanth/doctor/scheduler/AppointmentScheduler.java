package com.yashwanth.doctor.scheduler;

import com.yashwanth.doctor.entity.Appointment;
import com.yashwanth.doctor.entity.AppointmentStatus;
import com.yashwanth.doctor.repository.AppointmentRepository;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Component
public class AppointmentScheduler {

    private final AppointmentRepository appointmentRepository;

    public AppointmentScheduler(AppointmentRepository appointmentRepository) {
        this.appointmentRepository = appointmentRepository;
    }

    // Runs every 60 seconds
    @Scheduled(fixedRate = 60000)
    @Transactional
    public void releaseExpiredPaymentLocks() {

        LocalDateTime now = LocalDateTime.now();
        LocalDateTime createdCutoff = now.minusMinutes(10);

        List<Appointment> expiredByLock =
                appointmentRepository.findByStatusAndSlotLockedUntilBefore(
                        AppointmentStatus.PENDING_PAYMENT,
                        now
                );

        List<Appointment> staleByCreation =
                appointmentRepository.findByStatusAndCreatedAtBefore(
                        AppointmentStatus.PENDING_PAYMENT,
                        createdCutoff
                );

        Map<Long, Appointment> expired = new LinkedHashMap<>();

        for (Appointment appointment : expiredByLock) {
            expired.put(appointment.getId(), appointment);
        }

        for (Appointment appointment : staleByCreation) {
            expired.put(appointment.getId(), appointment);
        }

        for (Appointment appointment : expired.values()) {

            appointment.setStatus(AppointmentStatus.CANCELLED);
            appointment.setSlotLockedUntil(null);
            appointment.setPaymentInitiatedAt(null);
            appointment.setCancellationReason("PAYMENT_TIMEOUT");
        }

        appointmentRepository.saveAll(expired.values());
    }
}
