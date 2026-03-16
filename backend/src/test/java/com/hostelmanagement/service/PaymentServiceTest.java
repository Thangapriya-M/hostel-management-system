package com.hostelmanagement.service;

import com.hostelmanagement.entity.Payment;
import com.hostelmanagement.entity.Resident;
import com.hostelmanagement.repository.PaymentRepository;
import com.hostelmanagement.repository.ResidentRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("PaymentService Unit Tests")
class PaymentServiceTest {

    @Mock  private PaymentRepository  paymentRepository;
    @Mock  private ResidentRepository residentRepository;
    @InjectMocks private PaymentService paymentService;

    private Resident resident;
    private Payment  payment;

    @BeforeEach
    void setUp() {
        resident = Resident.builder()
                .residentId(1L)
                .name("Priya Sharma")
                .email("priya@test.com")
                .phone("9123456789")
                .build();

        payment = Payment.builder()
                .paymentId(1L)
                .resident(resident)
                .amount(new BigDecimal("5000.00"))
                .paymentDate(LocalDate.now())
                .paymentStatus(Payment.PaymentStatus.PENDING)
                .build();
    }

    @Test
    @DisplayName("getAllPayments returns all from repository")
    void getAllPayments() {
        when(paymentRepository.findAll()).thenReturn(List.of(payment));
        assertThat(paymentService.getAllPayments()).hasSize(1);
    }

    @Test
    @DisplayName("createPayment assigns resident and saves")
    void createPayment_success() {
        Payment newPayment = Payment.builder()
                .amount(new BigDecimal("3000.00"))
                .paymentStatus(Payment.PaymentStatus.PENDING)
                .build();
        when(residentRepository.findById(1L)).thenReturn(Optional.of(resident));
        when(paymentRepository.save(any(Payment.class))).thenAnswer(inv -> inv.getArgument(0));

        Payment result = paymentService.createPayment(newPayment, 1L);

        assertThat(result.getResident()).isEqualTo(resident);
        assertThat(result.getPaymentDate()).isEqualTo(LocalDate.now());
        verify(paymentRepository).save(newPayment);
    }

    @Test
    @DisplayName("createPayment throws when resident not found")
    void createPayment_residentNotFound_throws() {
        when(residentRepository.findById(999L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> paymentService.createPayment(payment, 999L))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("not found");
    }

    @Test
    @DisplayName("updatePaymentStatus changes status correctly")
    void updatePaymentStatus_success() {
        when(paymentRepository.findById(1L)).thenReturn(Optional.of(payment));
        when(paymentRepository.save(any(Payment.class))).thenAnswer(inv -> inv.getArgument(0));

        Payment result = paymentService.updatePaymentStatus(1L, Payment.PaymentStatus.COMPLETED);

        assertThat(result.getPaymentStatus()).isEqualTo(Payment.PaymentStatus.COMPLETED);
    }

    @Test
    @DisplayName("getPaymentsByStatus filters correctly")
    void getPaymentsByStatus() {
        when(paymentRepository.findByPaymentStatus(Payment.PaymentStatus.PENDING))
                .thenReturn(List.of(payment));

        List<Payment> result = paymentService.getPaymentsByStatus(Payment.PaymentStatus.PENDING);

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getPaymentStatus()).isEqualTo(Payment.PaymentStatus.PENDING);
    }
}
