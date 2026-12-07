package com.yashwanth.doctor.repository;

import com.yashwanth.doctor.entity.Appointment;
import com.yashwanth.doctor.entity.AppointmentStatus;

import jakarta.persistence.LockModeType;

import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDateTime;
import java.util.List;

public interface AppointmentRepository
        extends JpaRepository<Appointment, Long>,
                JpaSpecificationExecutor<Appointment> {

    // =====================================================
    // DOUBLE BOOKING CHECK
    // =====================================================
    boolean existsByDoctorNameAndAppointmentTimeAndStatusNot(
            String doctorName,
            LocalDateTime appointmentTime,
            AppointmentStatus status
    );

    long countByDoctorNameAndAppointmentTimeAndStatusNot(
            String doctorName,
            LocalDateTime appointmentTime,
            AppointmentStatus status
    );

    // =====================================================
    // SIMPLE FILTERS
    // =====================================================
    Page<Appointment> findByStatus(AppointmentStatus status, Pageable pageable);

    Page<Appointment> findByDoctorName(String doctorName, Pageable pageable);

    Page<Appointment> findByPatientEmail(String patientEmail, Pageable pageable);

    List<Appointment> findByDoctorName(String doctorName);

    List<Appointment> findByPatientEmail(String patientEmail);

    // =====================================================
    // DATE RANGE FILTER
    // =====================================================
    Page<Appointment> findByAppointmentTimeBetween(
            LocalDateTime start,
            LocalDateTime end,
            Pageable pageable
    );

    long countByAppointmentTimeBetween(
            LocalDateTime start,
            LocalDateTime end
    );

    List<Appointment> findByDoctorNameAndAppointmentTimeBetween(
            String doctorName,
            LocalDateTime start,
            LocalDateTime end
    );
    
    
    ////////////////////////////
    List<Appointment> findByStatusAndCreatedAtBefore(
            AppointmentStatus status,
            LocalDateTime time);
    
    List<Appointment> findByStatusAndSlotLockedUntilBefore(
            AppointmentStatus status,
            LocalDateTime time);
    
    
    
    List<Appointment> findByDoctorNameAndAppointmentTime(
            String doctorName,
            LocalDateTime appointmentTime
    );
    
    
    
    
    
    
 // =====================================================
 // DOCTOR REVENUE FILTERED
 // =====================================================

 @Query("""
     SELECT COALESCE(SUM(a.consultationFee),0)
     FROM Appointment a
     WHERE a.status = com.yashwanth.doctor.entity.AppointmentStatus.COMPLETED
     AND a.doctorName = :doctorName
     AND a.appointmentTime BETWEEN :start AND :end
 """)
 Double getDoctorRevenueBetween(
         @Param("doctorName") String doctorName,
         @Param("start") LocalDateTime start,
         @Param("end") LocalDateTime end
 );

 @Query("""
     SELECT COALESCE(SUM(a.consultationFee),0)
     FROM Appointment a
     WHERE a.status = com.yashwanth.doctor.entity.AppointmentStatus.COMPLETED
     AND a.doctorName = :doctorName
 """)
 Double getDoctorLifetimeRevenue(@Param("doctorName") String doctorName);

 long countByDoctorNameAndStatus(String doctorName, AppointmentStatus status);
    
    
    
    
    
    
    
    


    // =====================================================
    // STATUS COUNT
    // =====================================================
    long countByStatus(AppointmentStatus status);

    // =====================================================
    // TOTAL REVENUE
    // =====================================================
    @Query("""
        SELECT COALESCE(SUM(a.consultationFee),0)
        FROM Appointment a
        WHERE a.status = com.yashwanth.doctor.entity.AppointmentStatus.COMPLETED
    """)
    Double getTotalRevenue();

    // =====================================================
    // MONTHLY REVENUE
    // =====================================================
    @Query("""
        SELECT COALESCE(SUM(a.consultationFee),0)
        FROM Appointment a
        WHERE a.status = com.yashwanth.doctor.entity.AppointmentStatus.COMPLETED
        AND a.appointmentTime BETWEEN :start AND :end
    """)
    Double getRevenueBetween(
            @Param("start") LocalDateTime start,
            @Param("end") LocalDateTime end
    );

    // =====================================================
    // CONCURRENCY LOCK
    // =====================================================
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
        SELECT a FROM Appointment a
        WHERE a.doctorName = :doctorName
        AND a.appointmentTime = :time
    """)
    List<Appointment> lockSlot(
            @Param("doctorName") String doctorName,
            @Param("time") LocalDateTime time
    );
    
    
 // =====================================================
 // PATIENT APPOINTMENT HISTORY (FILTER SUPPORT)
 // =====================================================

 Page<Appointment> findByPatientEmailAndAppointmentTimeBetweenAndStatus(
         String patientEmail,
         LocalDateTime start,
         LocalDateTime end,
         AppointmentStatus status,
         Pageable pageable
 );

 Page<Appointment> findByPatientEmailAndAppointmentTimeBetween(
         String patientEmail,
         LocalDateTime start,
         LocalDateTime end,
         Pageable pageable
 );

 Page<Appointment> findByPatientEmailAndStatus(
         String patientEmail,
         AppointmentStatus status,
         Pageable pageable
 );
 
 
 
 @Query("""
		    SELECT FUNCTION('DATE_FORMAT', a.appointmentTime, '%Y-%m') as month,
		           COUNT(a)
		    FROM Appointment a
		    WHERE a.patientEmail = :email
		    GROUP BY FUNCTION('DATE_FORMAT', a.appointmentTime, '%Y-%m')
		    ORDER BY month
		""")
		List<Object[]> getMonthlyAppointmentAnalytics(@Param("email") String email);
    
    
    
}
