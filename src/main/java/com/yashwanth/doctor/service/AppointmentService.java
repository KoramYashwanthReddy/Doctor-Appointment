
package com.yashwanth.doctor.service;

import com.yashwanth.doctor.dto.*;
import com.yashwanth.doctor.entity.*;
import com.yashwanth.doctor.repository.*;
import com.yashwanth.doctor.specification.AppointmentSpecification;
import org.springframework.dao.DataIntegrityViolationException;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import com.itextpdf.text.*;
import com.itextpdf.text.pdf.*;

import org.springframework.data.domain.*;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.io.ByteArrayOutputStream;
import java.time.*;
import java.util.ArrayList;
import java.util.List;

@Service
public class AppointmentService {

    private final AppointmentRepository appointmentRepository;
    private final DoctorScheduleBlockRepository blockRepository;
    private final RescheduleHistoryRepository historyRepository;
    private final AuditLogRepository auditRepository;
    private final DoctorScheduleRepository scheduleRepository;
    private final DoctorLeaveRepository leaveRepository;
    private final DoctorRepository doctorRepository;
    private final PricingService pricingService;
    private final EmailService emailService;

    public AppointmentService(AppointmentRepository appointmentRepository,
                              DoctorScheduleBlockRepository blockRepository,
                              RescheduleHistoryRepository historyRepository,
                              AuditLogRepository auditRepository,
                              DoctorScheduleRepository scheduleRepository,
                              DoctorLeaveRepository leaveRepository,
                              DoctorRepository doctorRepository,
                              PricingService pricingService,
                              EmailService emailService) {

        this.appointmentRepository = appointmentRepository;
        this.blockRepository = blockRepository;
        this.historyRepository = historyRepository;
        this.auditRepository = auditRepository;
        this.scheduleRepository = scheduleRepository;
        this.leaveRepository = leaveRepository;
        this.doctorRepository = doctorRepository;
        this.pricingService = pricingService;
        this.emailService = emailService;
    }

 // =====================================================
 // BOOK APPOINTMENT (PRODUCTION SAFE)
 // =====================================================
 @Transactional
 public Appointment bookAppointment(String patientEmail,
         String doctorName,
         LocalDateTime time,
         String patientName) {

     // ===============================
     // BASIC VALIDATIONS
     // ===============================
     if (patientEmail == null || patientEmail.isBlank()) {
         throw new ResponseStatusException(
                 HttpStatus.BAD_REQUEST,
                 "Patient email is required"
         );
     }

     if (doctorName == null || doctorName.isBlank()) {
         throw new ResponseStatusException(
                 HttpStatus.BAD_REQUEST,
                 "Doctor name is required"
         );
     }

     validateTime(time);
     validateBlocked(doctorName, time);

     // Normalize time (remove seconds & nanos)
     LocalDateTime normalizedTime =
             time.withSecond(0).withNano(0);

     // ===============================
     // FETCH DOCTOR
     // ===============================
     Doctor doctor = doctorRepository.findByName(doctorName)
             .orElseThrow(() ->
                     new ResponseStatusException(
                             HttpStatus.NOT_FOUND,
                             "Doctor not found"
                     ));

     // ===============================
     // FETCH SCHEDULE
     // ===============================
     DoctorSchedule schedule =
             scheduleRepository.findByDoctorAndDayOfWeek(
                     doctor,
                     normalizedTime.getDayOfWeek())
                     .orElseThrow(() ->
                             new ResponseStatusException(
                                     HttpStatus.BAD_REQUEST,
                                     "Schedule not set for this day"
                             ));

     if (!Boolean.TRUE.equals(schedule.getWorkingDay())) {
         throw new ResponseStatusException(
                 HttpStatus.BAD_REQUEST,
                 "Doctor is not working on this day"
         );
     }

     if (schedule.getSlotDurationMinutes() == null ||
         schedule.getSlotCapacity() == null) {

         throw new ResponseStatusException(
                 HttpStatus.BAD_REQUEST,
                 "Schedule slot configuration incomplete"
         );
     }

     // ===============================
     // CHECK DOCTOR LEAVE
     // ===============================
     boolean onLeave =
             leaveRepository.existsByDoctorNameAndStartDateLessThanEqualAndEndDateGreaterThanEqual(
                     doctorName,
                     normalizedTime.toLocalDate(),
                     normalizedTime.toLocalDate());

     if (onLeave) {
         throw new ResponseStatusException(
                 HttpStatus.BAD_REQUEST,
                 "Doctor is on leave"
         );
     }

     // ===============================
     // VERIFY SLOT IS VALID
     // ===============================
     List<LocalDateTime> availableSlots =
             getAvailableSlots(doctorName,
                     normalizedTime.toLocalDate().atStartOfDay());

     if (!availableSlots.contains(normalizedTime)) {
         throw new ResponseStatusException(
                 HttpStatus.BAD_REQUEST,
                 "Selected slot is not available"
         );
     }

  // ===============================
  // CHECK SLOT CAPACITY (SAFE VERSION)
  // ===============================

  // 🔒 Lock slot row for concurrency safety
  appointmentRepository.lockSlot(doctorName, normalizedTime);

  // Fetch all appointments for this slot
  List<Appointment> existingAppointments =
          appointmentRepository.findByDoctorNameAndAppointmentTime(
                  doctorName,
                  normalizedTime
          );

  int activeCount = 0;

  for (Appointment existing : existingAppointments) {

      // Confirmed bookings
      if (existing.getStatus() == AppointmentStatus.APPROVED ||
          existing.getStatus() == AppointmentStatus.COMPLETED) {

          activeCount++;
      }

      // Active payment locks only (ignore expired ones)
      if (existing.getStatus() == AppointmentStatus.PENDING_PAYMENT &&
          existing.getSlotLockedUntil() != null &&
          existing.getSlotLockedUntil().isAfter(LocalDateTime.now())) {

          activeCount++;
      }
  }

  if (activeCount >= schedule.getSlotCapacity()) {
      throw new ResponseStatusException(
              HttpStatus.CONFLICT,
              "Slot is full"
      );
  }
     // ===============================
     // CREATE APPOINTMENT
     // ===============================
     Appointment appointment = new Appointment(
             patientEmail,
             doctorName,
             normalizedTime,
             AppointmentStatus.BOOKED,
             doctor.getConsultationFee()
     );

     appointment.setDoctor(doctor);

     if (pricingService != null) {
         pricingService.applyDynamicPricing(appointment);
     }

     Appointment saved;

     try {
         saved = appointmentRepository.save(appointment);
     } catch (Exception ex) {
         throw new ResponseStatusException(
                 HttpStatus.CONFLICT,
                 "Slot already booked by another user"
         );
     }

     log("BOOKED APPOINTMENT " + saved.getId(),
             patientEmail,
             "PATIENT");

     notifySilently(() -> {
         emailService.sendAppointmentBookedEmail(
                 saved.getPatientEmail(),
                 patientName,
                 saved.getDoctorName(),
                 saved.getAppointmentTime(),
                 saved.getConsultationFee()
         );
         Doctor savedDoctor = saved.getDoctor();
         if (savedDoctor != null) {
             emailService.sendAppointmentBookedToDoctor(
                     savedDoctor.getEmail(),
                     savedDoctor.getName(),
                     saved.getPatientEmail(),
                     saved.getAppointmentTime()
             );
         }
     });

     return saved;
 }

    // =====================================================
    // BLOCK DOCTOR TIME
    // =====================================================
    public void blockDoctorTime(String doctorName,
                                LocalDateTime start,
                                LocalDateTime end) {

        if (start == null || end == null)
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST);

        if (end.isBefore(start))
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST);

        blockRepository.save(new DoctorScheduleBlock(doctorName, start, end));
        log("BLOCKED TIME", doctorName, "DOCTOR");
    }

 // =====================================================
 // GET AVAILABLE SLOTS
 // =====================================================
 public List<LocalDateTime> getAvailableSlots(String doctorName,
                                              LocalDateTime date) {

     Doctor doctor = doctorRepository.findByName(doctorName)
             .orElseThrow(() ->
                     new ResponseStatusException(HttpStatus.NOT_FOUND, "Doctor not found"));

     DoctorSchedule schedule =
             scheduleRepository.findByDoctorAndDayOfWeek(
                     doctor,
                     date.getDayOfWeek())
                     .orElseThrow(() ->
                             new ResponseStatusException(HttpStatus.NOT_FOUND, "Schedule not found"));

     // 🔥 Safe Boolean check (no NPE)
     if (!Boolean.TRUE.equals(schedule.getWorkingDay())) {
         return new ArrayList<>();
     }

     // 🔥 Validate required fields
     if (schedule.getSlotDurationMinutes() == null ||
         schedule.getSlotCapacity() == null) {

         throw new ResponseStatusException(
                 HttpStatus.BAD_REQUEST,
                 "Slot duration or capacity not configured for this schedule"
         );
     }

     List<LocalDateTime> availableSlots = new ArrayList<>();

     for (DoctorShift shift : schedule.getShifts()) {

         LocalDateTime slot =
                 date.withHour(shift.getShiftStart().getHour())
                         .withMinute(shift.getShiftStart().getMinute())
                         .withSecond(0);

         LocalDateTime shiftEnd =
                 date.withHour(shift.getShiftEnd().getHour())
                         .withMinute(shift.getShiftEnd().getMinute())
                         .withSecond(0);

         while (slot.isBefore(shiftEnd)) {

             boolean isBlocked =
                     blockRepository.existsByDoctorNameAndStartTimeLessThanEqualAndEndTimeGreaterThanEqual(
                             doctorName, slot, slot);

             long bookedCount =
                     appointmentRepository.countByDoctorNameAndAppointmentTimeAndStatusNot(
                             doctorName,
                             slot,
                             AppointmentStatus.CANCELLED);

             if (!isBlocked &&
                 bookedCount < schedule.getSlotCapacity()) {

                 availableSlots.add(slot);
             }

             // 🔥 Safe increment
             slot = slot.plusMinutes(schedule.getSlotDurationMinutes());
         }
     }

     return availableSlots;
 }

    // =====================================================
    // RESCHEDULE HISTORY
    // =====================================================
    public Page<RescheduleHistory> getRescheduleHistory(
            Long id,
            String userEmail,
            String role,
            int page,
            int size) {

        Pageable pageable =
                PageRequest.of(page, size,
                        Sort.by(Sort.Direction.DESC, "changedAt"));

        return historyRepository.findByAppointmentId(id, pageable);
    }

    // =====================================================
    // RESCHEDULE
    // =====================================================
    public Appointment rescheduleAppointment(Long id,
                                             String userEmail,
                                             LocalDateTime newTime,
                                             String role) {

        Appointment appointment = getAppointment(id);
        validateTime(newTime);

        LocalDateTime oldTime = appointment.getAppointmentTime();
        appointment.setAppointmentTime(newTime);

        historyRepository.save(new RescheduleHistory(
                id, oldTime, newTime,
                LocalDateTime.now(),
                userEmail, role));

        log("RESCHEDULED APPOINTMENT " + id, userEmail, role);

        notifySilently(() -> {
            emailService.sendAppointmentRescheduledEmail(
                    appointment.getPatientEmail(),
                    appointment.getPatientEmail(),
                    appointment.getDoctorName(),
                    oldTime,
                    newTime
            );
            Doctor doctor = appointment.getDoctor();
            if (doctor != null) {
                emailService.sendAppointmentUpdatedToDoctor(
                        doctor.getEmail(),
                        doctor.getName(),
                        appointment.getPatientEmail(),
                        oldTime,
                        newTime
                );
            }
        });

        return appointmentRepository.save(appointment);
    }

    // =====================================================
    // CANCEL
    // =====================================================
    public Appointment cancelAppointment(Long id, String patientEmail) {

        Appointment appointment = getAppointment(id);
        appointment.setStatus(AppointmentStatus.CANCELLED);
        appointment.setCancellationReason("CANCELLED_BY_PATIENT");
        appointment.setSlotLockedUntil(null);

        log("CANCELLED APPOINTMENT " + id, patientEmail, "PATIENT");

        notifySilently(() -> {
            emailService.sendAppointmentCancelledEmail(
                    appointment.getPatientEmail(),
                    appointment.getPatientEmail(),
                    appointment.getDoctorName(),
                    appointment.getAppointmentTime(),
                    appointment.getCancellationReason()
            );
        });

        return appointmentRepository.save(appointment);
    }

 // =====================================================
 // APPROVE / REJECT / COMPLETE  (UPDATED FOR ANALYTICS)
 // =====================================================

 @Transactional
 public Appointment approveAppointment(Long id, String doctorEmail) {

     Appointment appointment = getAppointment(id);

     if (appointment.getStatus() != AppointmentStatus.BOOKED &&
         appointment.getStatus() != AppointmentStatus.PENDING_PAYMENT) {

         throw new ResponseStatusException(
                 HttpStatus.BAD_REQUEST,
                 "Only booked appointments can be approved"
         );
     }

     appointment.setStatus(AppointmentStatus.APPROVED);

     Doctor doctor = appointment.getDoctor();

     // Increment total appointments only once when approved
     doctor.setTotalAppointments(
             doctor.getTotalAppointments() + 1
     );

     doctorRepository.save(doctor);

     log("APPROVED APPOINTMENT " + id, doctorEmail, "DOCTOR");

     notifySilently(() -> emailService.sendAppointmentApprovedEmail(
             appointment.getPatientEmail(),
             appointment.getPatientEmail(),
             appointment.getDoctorName(),
             appointment.getAppointmentTime()
     ));

     return appointmentRepository.save(appointment);
 }


 @Transactional
 public Appointment rejectAppointment(Long id, String doctorEmail) {

     Appointment appointment = getAppointment(id);

     if (appointment.getStatus() != AppointmentStatus.BOOKED &&
         appointment.getStatus() != AppointmentStatus.PENDING_PAYMENT) {

         throw new ResponseStatusException(
                 HttpStatus.BAD_REQUEST,
                 "Only booked appointments can be rejected"
         );
     }

     appointment.setStatus(AppointmentStatus.REJECTED);

     Doctor doctor = appointment.getDoctor();

     doctor.setCancelledAppointments(
             doctor.getCancelledAppointments() + 1
     );

     doctor.setTotalAppointments(
             doctor.getTotalAppointments() + 1
     );

     doctorRepository.save(doctor);

     log("REJECTED APPOINTMENT " + id, doctorEmail, "DOCTOR");

     notifySilently(() -> emailService.sendAppointmentRejectedEmail(
             appointment.getPatientEmail(),
             appointment.getPatientEmail(),
             appointment.getDoctorName(),
             appointment.getAppointmentTime()
     ));

     return appointmentRepository.save(appointment);
 }


 @Transactional
 public Appointment completeAppointment(Long id, String doctorEmail) {

     Appointment appointment = getAppointment(id);

     if (appointment.getStatus() != AppointmentStatus.APPROVED) {
         throw new ResponseStatusException(
                 HttpStatus.BAD_REQUEST,
                 "Appointment must be approved before completion"
         );
     }

     appointment.setStatus(AppointmentStatus.COMPLETED);

     Doctor doctor = appointment.getDoctor();

     doctor.setCompletedAppointments(
             doctor.getCompletedAppointments() + 1
     );

     doctorRepository.save(doctor);

     log("COMPLETED APPOINTMENT " + id, doctorEmail, "DOCTOR");

     notifySilently(() -> emailService.sendAppointmentCompletedEmail(
             appointment.getPatientEmail(),
             appointment.getPatientEmail(),
             appointment.getDoctorName(),
             appointment.getAppointmentTime()
     ));

     return appointmentRepository.save(appointment);
 }

    // =====================================================
    // DASHBOARD
    // =====================================================
    public DashboardResponseDTO getDashboard() {
        Double revenue = appointmentRepository.getTotalRevenue();
        if (revenue == null) revenue = 0.0;

        return new DashboardResponseDTO(
                appointmentRepository.count(),
                appointmentRepository.countByStatus(AppointmentStatus.BOOKED),
                appointmentRepository.countByStatus(AppointmentStatus.COMPLETED),
                revenue
        );
    }

    public AnalyticsDTO getAnalytics() {
        Double revenue = appointmentRepository.getTotalRevenue();
        if (revenue == null) revenue = 0.0;

        return new AnalyticsDTO(
                appointmentRepository.count(),
                appointmentRepository.countByStatus(AppointmentStatus.BOOKED),
                appointmentRepository.countByStatus(AppointmentStatus.APPROVED),
                appointmentRepository.countByStatus(AppointmentStatus.COMPLETED),
                appointmentRepository.countByStatus(AppointmentStatus.CANCELLED),
                revenue
        );
    }

    public Double getMonthlyRevenue(int year, int month) {
        LocalDateTime start = LocalDateTime.of(year, month, 1, 0, 0);
        LocalDateTime end = start.plusMonths(1).minusSeconds(1);
        Double revenue = appointmentRepository.getRevenueBetween(start, end);
        return revenue == null ? 0.0 : revenue;
    }

    // =====================================================
    // FILTER
    // =====================================================
    public Page<AppointmentResponseDTO> filterAppointments(
            int page,
            int size,
            String doctorName,
            String patientEmail,
            AppointmentStatus status,
            LocalDateTime startDate,
            LocalDateTime endDate,
            String sortField,
            String sortDirection) {

        Sort.Direction direction =
                sortDirection.equalsIgnoreCase("ASC")
                        ? Sort.Direction.ASC
                        : Sort.Direction.DESC;

        Pageable pageable =
                PageRequest.of(page, size, Sort.by(direction, sortField));

        var spec = AppointmentSpecification.filter(
                doctorName, patientEmail,
                status, startDate, endDate);

        return appointmentRepository.findAll(spec, pageable)
                .map(a -> new AppointmentResponseDTO(
                        a.getId(),
                        a.getPatientEmail(),
                        a.getDoctorName(),
                        a.getAppointmentTime(),
                        a.getStatus()
                ));
    }
    
 // =====================================================
 // EXPORT EXCEL
 // =====================================================
 public byte[] exportExcel() throws Exception {

     List<Appointment> appointments = appointmentRepository.findAll();

     Workbook workbook = new XSSFWorkbook();
     Sheet sheet = workbook.createSheet("Appointments");

     int rowNum = 0;

     // Header
     Row header = sheet.createRow(rowNum++);
     header.createCell(0).setCellValue("ID");
     header.createCell(1).setCellValue("Doctor");
     header.createCell(2).setCellValue("Patient");
     header.createCell(3).setCellValue("Time");
     header.createCell(4).setCellValue("Status");
     header.createCell(5).setCellValue("Fee");

     // Data
     for (Appointment a : appointments) {

         Row row = sheet.createRow(rowNum++);

         row.createCell(0).setCellValue(a.getId());
         row.createCell(1).setCellValue(a.getDoctorName());
         row.createCell(2).setCellValue(a.getPatientEmail());
         row.createCell(3).setCellValue(
                 a.getAppointmentTime() != null ?
                         a.getAppointmentTime().toString() : "");
         row.createCell(4).setCellValue(
                 a.getStatus() != null ?
                         a.getStatus().name() : "");
         row.createCell(5).setCellValue(a.getConsultationFee());
     }

     // Auto size columns
     for (int i = 0; i < 6; i++) {
         sheet.autoSizeColumn(i);
     }

     ByteArrayOutputStream out = new ByteArrayOutputStream();
     workbook.write(out);
     workbook.close();

     return out.toByteArray();
 }
 
 
 
//=====================================================
//EXPORT PDF (FIXED FONT ISSUE)
//=====================================================
public byte[] exportPdf() throws Exception {

  List<Appointment> appointments = appointmentRepository.findAll();

  com.itextpdf.text.Document document = new com.itextpdf.text.Document();
  ByteArrayOutputStream out = new ByteArrayOutputStream();

  PdfWriter.getInstance(document, out);
  document.open();

  // ✅ Use full package name to avoid ambiguity
  com.itextpdf.text.Font titleFont =
          new com.itextpdf.text.Font(
                  com.itextpdf.text.Font.FontFamily.HELVETICA,
                  16,
                  com.itextpdf.text.Font.BOLD);

  com.itextpdf.text.Font normalFont =
          new com.itextpdf.text.Font(
                  com.itextpdf.text.Font.FontFamily.HELVETICA,
                  10);

  document.add(new Paragraph("Doctor Appointment Report", titleFont));
  document.add(new Paragraph("Generated on: " + LocalDateTime.now(), normalFont));
  document.add(new Paragraph(" "));

  PdfPTable table = new PdfPTable(6);
  table.setWidthPercentage(100);

  table.addCell("ID");
  table.addCell("Doctor");
  table.addCell("Patient");
  table.addCell("Time");
  table.addCell("Status");
  table.addCell("Fee");

  for (Appointment a : appointments) {

      table.addCell(String.valueOf(a.getId()));
      table.addCell(a.getDoctorName());
      table.addCell(a.getPatientEmail());
      table.addCell(
              a.getAppointmentTime() != null ?
                      a.getAppointmentTime().toString() : "");
      table.addCell(
              a.getStatus() != null ?
                      a.getStatus().name() : "");
      table.addCell(String.valueOf(a.getConsultationFee()));
  }

  document.add(table);
  document.close();

  return out.toByteArray();
}



//=====================================================
//DOCTOR FULL EARNINGS
//=====================================================
public DoctorFullEarningsDTO getDoctorFullEarnings(String doctorName) {

 Double lifetimeRevenue =
         appointmentRepository.getDoctorLifetimeRevenue(doctorName);

 if (lifetimeRevenue == null)
     lifetimeRevenue = 0.0;

 long completedAppointments =
         appointmentRepository.countByDoctorNameAndStatus(
                 doctorName,
                 AppointmentStatus.COMPLETED);

 long bookedAppointments =
         appointmentRepository.countByDoctorNameAndStatus(
                 doctorName,
                 AppointmentStatus.BOOKED);

 long cancelledAppointments =
         appointmentRepository.countByDoctorNameAndStatus(
                 doctorName,
                 AppointmentStatus.CANCELLED);

 return new DoctorFullEarningsDTO(
         doctorName,
         bookedAppointments,
         cancelledAppointments,
         completedAppointments,
         lifetimeRevenue
 );
}
    

    // =====================================================
    // HELPERS
    // =====================================================
    private Appointment getAppointment(Long id) {
        return appointmentRepository.findById(id)
                .orElseThrow(() ->
                        new ResponseStatusException(HttpStatus.NOT_FOUND));
    }

    private void validateTime(LocalDateTime time) {

        if (time == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Appointment time is required"
            );
        }

        // Normalize seconds & nanos
        LocalDateTime normalizedTime = time.withSecond(0).withNano(0);
        LocalDateTime now = LocalDateTime.now().withSecond(0).withNano(0);

        if (normalizedTime.isBefore(now)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Cannot book appointment in the past"
            );
        }

        // Optional: Prevent booking within next 5 minutes
        if (normalizedTime.isBefore(now.plusMinutes(5))) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Appointment must be at least 5 minutes from now"
            );
        }
    }
    private void validateBlocked(String doctorName, LocalDateTime time) {

        if (doctorName == null || doctorName.isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Doctor name is required"
            );
        }

        boolean isBlocked = blockRepository
                .existsByDoctorNameAndStartTimeLessThanEqualAndEndTimeGreaterThanEqual(
                        doctorName, time, time);

        if (isBlocked) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Selected time slot is blocked by doctor"
            );
        }
    }

    private void log(String action, String user, String role) {
        auditRepository.save(new AuditLog(action, user, role));
    }

    private void notifySilently(NotificationTask task) {
        try {
            task.run();
        } catch (Exception ignored) {
            // Notifications must never block the main workflow.
        }
    }

    @FunctionalInterface
    private interface NotificationTask {
        void run() throws Exception;
    }
}
