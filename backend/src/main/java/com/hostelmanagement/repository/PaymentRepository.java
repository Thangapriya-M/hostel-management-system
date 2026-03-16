package com.hostelmanagement.repository;

import com.hostelmanagement.entity.Payment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface PaymentRepository extends JpaRepository<Payment, Long> {

    List<Payment> findByResident_ResidentId(Long residentId);

    List<Payment> findByPaymentStatus(Payment.PaymentStatus status);

    List<Payment> findByPaymentDateBetween(LocalDate startDate, LocalDate endDate);

    List<Payment> findByResident_ResidentIdAndPaymentStatus(Long residentId, Payment.PaymentStatus status);
}
