package com.yashwanth.doctor.scheduler;

import com.yashwanth.doctor.repository.PendingRegistrationRepository;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Component
public class PendingRegistrationCleanupScheduler {

    private final PendingRegistrationRepository pendingRegistrationRepository;

    public PendingRegistrationCleanupScheduler(PendingRegistrationRepository pendingRegistrationRepository) {
        this.pendingRegistrationRepository = pendingRegistrationRepository;
    }

    @Scheduled(fixedRate = 300000)
    @Transactional
    public void removeExpiredOtpRequests() {
        pendingRegistrationRepository.deleteByOtpExpiresAtBefore(LocalDateTime.now());
    }
}
