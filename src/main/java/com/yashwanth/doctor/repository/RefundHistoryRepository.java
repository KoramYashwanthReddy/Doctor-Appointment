package com.yashwanth.doctor.repository;

import com.yashwanth.doctor.entity.RefundHistory;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface RefundHistoryRepository
        extends JpaRepository<RefundHistory, Long> {

    List<RefundHistory> findByPayment_Id(Long paymentId);
}