package com.yashwanth.doctor.service;

import com.yashwanth.doctor.dto.ReviewRequestDTO;
import com.yashwanth.doctor.entity.*;
import com.yashwanth.doctor.repository.*;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class DoctorReviewService {

    private final DoctorReviewRepository reviewRepository;
    private final AppointmentRepository appointmentRepository;
    private final DoctorRepository doctorRepository;

    public DoctorReviewService(
            DoctorReviewRepository reviewRepository,
            AppointmentRepository appointmentRepository,
            DoctorRepository doctorRepository) {

        this.reviewRepository = reviewRepository;
        this.appointmentRepository = appointmentRepository;
        this.doctorRepository = doctorRepository;
    }

    // =====================================================
    // SUBMIT REVIEW
    // =====================================================
    public String submitReview(ReviewRequestDTO dto,
                               String patientEmail) {

        Appointment appointment =
                appointmentRepository.findById(dto.getAppointmentId())
                        .orElseThrow(() ->
                                new ResponseStatusException(
                                        HttpStatus.NOT_FOUND,
                                        "Appointment not found"));

        if (!appointment.getPatientEmail().equals(patientEmail)) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Not your appointment");
        }

        if (appointment.getStatus() != AppointmentStatus.COMPLETED) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Appointment not completed yet");
        }

        if (reviewRepository.existsByAppointmentId(dto.getAppointmentId())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Review already submitted");
        }

        if (dto.getRating() < 1 || dto.getRating() > 5) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Rating must be between 1 and 5");
        }

        Doctor doctor = appointment.getDoctor();

        DoctorReview review = new DoctorReview(
                appointment.getId(),
                doctor,
                patientEmail,
                dto.getRating(),
                dto.getComment()
        );

        reviewRepository.save(review);

        updateDoctorRating(doctor.getId());

        return "Review submitted successfully";
    }

    // =====================================================
    // UPDATE DOCTOR RATING + PERFORMANCE INDEX
    // =====================================================
    private void updateDoctorRating(Long doctorId) {

        Doctor doctor = doctorRepository.findById(doctorId)
                .orElseThrow();

        List<DoctorReview> reviews =
                reviewRepository.findByDoctorId(doctorId);

        double total = reviews.stream()
                .mapToInt(DoctorReview::getRating)
                .sum();

        double avg = reviews.isEmpty()
                ? 0
                : total / reviews.size();

        doctor.setAverageRating(avg);
        doctor.setTotalReviews(reviews.size());

        // Success Rate
        double successRate =
                doctor.getTotalAppointments() == 0
                        ? 0
                        : (double) doctor.getCompletedAppointments()
                          / doctor.getTotalAppointments();

        // Performance Index Formula
        double performance =
                (0.5 * avg) +
                (0.3 * successRate * 5);

        doctor.setPerformanceIndex(performance);

        doctorRepository.save(doctor);
    }
}