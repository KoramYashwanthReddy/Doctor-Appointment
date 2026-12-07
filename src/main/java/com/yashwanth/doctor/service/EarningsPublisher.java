package com.yashwanth.doctor.service;

import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

@Service
public class EarningsPublisher {

    private final SimpMessagingTemplate messagingTemplate;

    public EarningsPublisher(SimpMessagingTemplate messagingTemplate) {
        this.messagingTemplate = messagingTemplate;
    }

    // Existing method (kept)
    public void pushDoctorEarnings(String doctorName, Double amount) {

        messagingTemplate.convertAndSend(
                "/topic/doctor-earnings/" + doctorName,
                amount
        );
    }

    // 🔥 NEW: push full earnings summary
    public void pushDoctorEarningsSummary(String doctorName,
                                          Double total,
                                          Double platform,
                                          Double hospital) {

        EarningsPayload payload =
                new EarningsPayload(total, platform, hospital);

        messagingTemplate.convertAndSend(
                "/topic/doctor-earnings/" + doctorName,
                payload
        );
    }

    // 🔥 Inner DTO
    static class EarningsPayload {
        private Double total;
        private Double platformShare;
        private Double hospitalShare;

        public EarningsPayload(Double total,
                               Double platformShare,
                               Double hospitalShare) {
            this.total = total;
            this.platformShare = platformShare;
            this.hospitalShare = hospitalShare;
        }

        public Double getTotal() { return total; }
        public Double getPlatformShare() { return platformShare; }
        public Double getHospitalShare() { return hospitalShare; }
    }
}