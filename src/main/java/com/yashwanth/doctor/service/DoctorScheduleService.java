package com.yashwanth.doctor.service;

import com.yashwanth.doctor.dto.DoctorScheduleDTO;
import com.yashwanth.doctor.entity.*;
import com.yashwanth.doctor.repository.*;

import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;

@Service
public class DoctorScheduleService {

    private final DoctorScheduleRepository scheduleRepository;
    private final DoctorShiftRepository shiftRepository;
    private final DoctorBreakRepository breakRepository;
    private final DoctorRepository doctorRepository;   // 🔥 ADDED

    public DoctorScheduleService(
            DoctorScheduleRepository scheduleRepository,
            DoctorShiftRepository shiftRepository,
            DoctorBreakRepository breakRepository,
            DoctorRepository doctorRepository) {

        this.scheduleRepository = scheduleRepository;
        this.shiftRepository = shiftRepository;
        this.breakRepository = breakRepository;
        this.doctorRepository = doctorRepository;
    }

 // ============================
 // CREATE WEEKLY SCHEDULE (DTO VERSION)
 // ============================
 public DoctorSchedule createSchedule(DoctorScheduleDTO dto) {

     if (dto.getDoctorId() == null) {
         throw new ResponseStatusException(
                 HttpStatus.BAD_REQUEST,
                 "Doctor ID is required"
         );
     }

     if (dto.getDayOfWeek() == null) {
         throw new ResponseStatusException(
                 HttpStatus.BAD_REQUEST,
                 "Day of week is required"
         );
     }

     Doctor doctor = doctorRepository.findById(dto.getDoctorId())
             .orElseThrow(() ->
                     new ResponseStatusException(
                             HttpStatus.NOT_FOUND,
                             "Doctor not found"
                     ));

     // 🔥 Prevent duplicate schedule per doctor per day
     scheduleRepository
             .findByDoctorAndDayOfWeek(doctor, dto.getDayOfWeek())
             .ifPresent(s -> {
                 throw new ResponseStatusException(
                         HttpStatus.BAD_REQUEST,
                         "Schedule already exists for this day"
                 );
             });

     // 🔥 Create new schedule entity
     DoctorSchedule schedule = new DoctorSchedule();

     schedule.setDoctor(doctor);
     schedule.setDayOfWeek(dto.getDayOfWeek());
     schedule.setWorkingDay(dto.getWorkingDay());
     schedule.setSlotDurationMinutes(dto.getSlotDurationMinutes());
     schedule.setSlotCapacity(dto.getSlotCapacity());

     return scheduleRepository.save(schedule);
 }

    // ============================
    // ADD SHIFT
    // ============================
    public DoctorShift addShift(Long scheduleId, DoctorShift shift) {

        DoctorSchedule schedule =
                scheduleRepository.findById(scheduleId)
                        .orElseThrow(() ->
                                new ResponseStatusException(
                                        HttpStatus.NOT_FOUND,
                                        "Schedule not found"));

        shift.setDoctorSchedule(schedule);

        return shiftRepository.save(shift);
    }

    // ============================
    // ADD BREAK
    // ============================
    public DoctorBreak addBreak(Long scheduleId, DoctorBreak doctorBreak) {

        DoctorSchedule schedule =
                scheduleRepository.findById(scheduleId)
                        .orElseThrow(() ->
                                new ResponseStatusException(
                                        HttpStatus.NOT_FOUND,
                                        "Schedule not found"));

        doctorBreak.setDoctorSchedule(schedule);

        return breakRepository.save(doctorBreak);
    }
}