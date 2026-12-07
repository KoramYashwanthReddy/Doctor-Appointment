package com.yashwanth.doctor.specification;

import com.yashwanth.doctor.entity.*;
import org.springframework.data.jpa.domain.Specification;

import java.time.LocalDateTime;

public class AppointmentSpecification {

    public static Specification<Appointment> filter(
            String doctorName,
            String patientEmail,
            AppointmentStatus status,
            LocalDateTime startDate,
            LocalDateTime endDate) {

        return (root, query, cb) -> {

            var predicates = cb.conjunction();

            if (doctorName != null)
                predicates = cb.and(predicates,
                        cb.equal(root.get("doctorName"), doctorName));

            if (patientEmail != null)
                predicates = cb.and(predicates,
                        cb.equal(root.get("patientEmail"), patientEmail));

            if (status != null)
                predicates = cb.and(predicates,
                        cb.equal(root.get("status"), status));

            if (startDate != null)
                predicates = cb.and(predicates,
                        cb.greaterThanOrEqualTo(root.get("appointmentTime"), startDate));

            if (endDate != null)
                predicates = cb.and(predicates,
                        cb.lessThanOrEqualTo(root.get("appointmentTime"), endDate));

            return predicates;
        };
    }
}
