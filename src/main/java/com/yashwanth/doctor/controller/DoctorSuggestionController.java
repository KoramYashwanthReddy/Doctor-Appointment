package com.yashwanth.doctor.controller;

import com.yashwanth.doctor.dto.DoctorSuggestionRequest;
import com.yashwanth.doctor.dto.DoctorSuggestionResponse;
import com.yashwanth.doctor.service.DoctorSuggestionService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/patient")
public class DoctorSuggestionController {

    @Autowired
    private DoctorSuggestionService service;

    @PostMapping("/suggest-doctors")
    public ResponseEntity<List<DoctorSuggestionResponse>> suggestDoctors(
            @RequestBody DoctorSuggestionRequest request) {

        List<DoctorSuggestionResponse> result = service.suggestDoctors(request);
        return ResponseEntity.ok(result);
    }
}