package com.yashwanth.doctor.controller;

import com.yashwanth.doctor.dto.ReviewRequestDTO;
import com.yashwanth.doctor.service.DoctorReviewService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
public class DoctorReviewController {

    private final DoctorReviewService reviewService;

    public DoctorReviewController(DoctorReviewService reviewService) {
        this.reviewService = reviewService;
    }

    // ======================================
    // PATIENT - SUBMIT REVIEW
    // ======================================
    @PostMapping("/patient/review")
    public ResponseEntity<String> submitReview(
            @RequestBody ReviewRequestDTO dto,
            @RequestHeader String patientEmail) {

        return ResponseEntity.ok(
                reviewService.submitReview(dto, patientEmail)
        );
    }
}