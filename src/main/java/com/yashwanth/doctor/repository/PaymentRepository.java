package com.yashwanth.doctor.repository;

import com.yashwanth.doctor.entity.Payment;
import com.yashwanth.doctor.entity.PaymentStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import java.time.LocalDateTime;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface PaymentRepository extends JpaRepository<Payment, Long> {

    // ===============================
    // BASIC FINDERS
    // ===============================
    Optional<Payment> findByRazorpayOrderId(String orderId);

    Optional<Payment> findByRazorpayPaymentId(String paymentId);

    boolean existsByRazorpayPaymentId(String razorpayPaymentId);

    // ===============================
    // 🔥 FIXED: Correct way to query by Appointment ID
    // ===============================
    Optional<Payment> findByAppointment_IdAndStatus(
            Long appointmentId,
            PaymentStatus status
    );

    // ===============================
    // HISTORY SUPPORT
    // ===============================
    List<Payment> findByAppointment_PatientEmail(String email);

    List<Payment> findByAppointment_DoctorName(String doctorName);
    
    
    
 // =====================================================
 // PATIENT PAYMENT HISTORY (FILTER SUPPORT)
 // =====================================================

 Page<Payment> findByAppointment_PatientEmailAndCreatedAtBetweenAndStatus(
         String patientEmail,
         LocalDateTime start,
         LocalDateTime end,
         PaymentStatus status,
         Pageable pageable
 );

 Page<Payment> findByAppointment_PatientEmailAndCreatedAtBetween(
         String patientEmail,
         LocalDateTime start,
         LocalDateTime end,
         Pageable pageable
 );

 Page<Payment> findByAppointment_PatientEmailAndStatus(
         String patientEmail,
         PaymentStatus status,
         Pageable pageable
 );
    
 @Query("""
		    SELECT FUNCTION('DATE_FORMAT', p.createdAt, '%Y-%m') as month,
		           COALESCE(SUM(p.paidAmount),0)
		    FROM Payment p
		    WHERE p.appointment.patientEmail = :email
		      AND p.status = com.yashwanth.doctor.entity.PaymentStatus.SUCCESS
		    GROUP BY FUNCTION('DATE_FORMAT', p.createdAt, '%Y-%m')
		    ORDER BY month
		""")
		List<Object[]> getMonthlySpendingAnalytics(@Param("email") String email);
		
		@Query("""
			    SELECT COALESCE(SUM(p.totalRefunded),0),
			           COUNT(p),
			           COALESCE(SUM(p.remainingAmount),0)
			    FROM Payment p
			    WHERE p.appointment.patientEmail = :email
			""")
			Object[] getRefundSummary(@Param("email") String email);
    
    
}