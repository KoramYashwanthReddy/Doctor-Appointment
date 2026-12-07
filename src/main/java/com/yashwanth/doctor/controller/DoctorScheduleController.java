package com.yashwanth.doctor.controller;

import com.yashwanth.doctor.dto.DoctorScheduleDTO;
import com.yashwanth.doctor.entity.*;
import com.yashwanth.doctor.service.DoctorScheduleService;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin/doctor")
public class DoctorScheduleController {

    private final DoctorScheduleService scheduleService;

    public DoctorScheduleController(DoctorScheduleService scheduleService) {
        this.scheduleService = scheduleService;
    }

 // ============================
 // CREATE WEEKLY SCHEDULE
 // ============================
 @PostMapping("/schedule")
 public ResponseEntity<DoctorSchedule> createSchedule(
         @RequestBody DoctorScheduleDTO dto) {

     return ResponseEntity.ok(
             scheduleService.createSchedule(dto)
     );
 }

    // ============================
    // ADD SHIFT
    // ============================
    @PostMapping("/shift/{scheduleId}")
    public ResponseEntity<DoctorShift> addShift(
            @PathVariable Long scheduleId,
            @RequestBody DoctorShift shift) {

        return ResponseEntity.ok(
                scheduleService.addShift(scheduleId, shift)
        );
    }

    // ============================
    // ADD BREAK
    // ============================
    @PostMapping("/break/{scheduleId}")
    public ResponseEntity<DoctorBreak> addBreak(
            @PathVariable Long scheduleId,
            @RequestBody DoctorBreak doctorBreak) {

        return ResponseEntity.ok(
                scheduleService.addBreak(scheduleId, doctorBreak)
        );
    }
}