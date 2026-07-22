package com.activity.activity.service.implementation;

import com.activity.activity.dtos.genericResponse.GenericResponse;
import com.activity.activity.dtos.payment.PaymentRequest;
import com.activity.activity.dtos.payment.PaymentResponse;
import com.activity.activity.dtos.payment.PaymentStatusRequest;
import com.activity.activity.enums.PaymentStatus;
import com.activity.activity.exceptions.ApiRequestException;
import com.activity.activity.model.Payment;
import com.activity.activity.repository.PaymentRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PaymentServiceTest {

    @Mock
    private PaymentRepository paymentRepository;

    @Mock
    private MessageService messageService;

    private PaymentService paymentService;

    @BeforeEach
    void setUp() {
        paymentService = new PaymentService(paymentRepository, messageService);
    }

    private PaymentRequest validPaymentRequest() {
        PaymentRequest request = new PaymentRequest();
        request.setConcept("Servicio de consultoria");
        request.setDescription("Pago mensual");
        request.setTotalAmount(new BigDecimal("150.00"));
        request.setQuantity(1L);
        request.setOrigin("Sergio");
        request.setDestinatary("Proveedor X");
        request.setPaymentStatus("PENDING");
        return request;
    }

    private Payment existingPayment(String id, PaymentStatus status) {
        return Payment.builder()
                .id(id)
                .version(0L)
                .concept("Servicio de consultoria")
                .description("Pago mensual")
                .totalAmount(15000L)
                .quantity(1L)
                .origin("Sergio")
                .destinatary("Proveedor X")
                .paymentStatus(status)
                .build();
    }

    @Test
    void save_persistsPaymentAndReturnsResponseWithId() {
        when(paymentRepository.save(any(Payment.class)))
                .thenAnswer(invocation -> {
                    Payment p = invocation.getArgument(0);
                    p.setId("generated-id");
                    return p;
                });

        PaymentResponse response = paymentService.save(validPaymentRequest());

        assertThat(response.getId()).isEqualTo("generated-id");
        assertThat(response.getPaymentStatus()).isEqualTo(PaymentStatus.PENDING);
        assertThat(response.getTotalAmount()).isEqualByComparingTo(new BigDecimal("150.00"));
        verify(paymentRepository).save(any(Payment.class));
    }

    @Test
    void save_throws400_andNeverCallsRepository_whenRequestIsInvalid() {
        PaymentRequest invalidRequest = validPaymentRequest();
        invalidRequest.setConcept("");

        assertThatExceptionOfType(ApiRequestException.class)
                .isThrownBy(() -> paymentService.save(invalidRequest));

        verifyNoInteractions(paymentRepository);
    }

    @Test
    void findById_returnsPayment_whenItExists() {
        Payment payment = existingPayment("abc123", PaymentStatus.PENDING);
        when(paymentRepository.findById("abc123")).thenReturn(Optional.of(payment));

        PaymentResponse response = paymentService.findById("abc123");

        assertThat(response.getId()).isEqualTo("abc123");
    }

    @Test
    void findById_throws404_whenPaymentDoesNotExist() {
        when(paymentRepository.findById("missing")).thenReturn(Optional.empty());

        ApiRequestException exception = assertThatExceptionOfType(ApiRequestException.class)
                .isThrownBy(() -> paymentService.findById("missing"))
                .actual();

        assertThat(exception.getStatus()).isEqualTo(HttpStatus.NOT_FOUND);
    }

    @Test
    void updatePayment_savesNewStatusAndPublishesMessage_whenTransitionIsValid() {
        Payment payment = existingPayment("abc123", PaymentStatus.PENDING);
        when(paymentRepository.findById("abc123")).thenReturn(Optional.of(payment));
        when(paymentRepository.save(any(Payment.class))).thenAnswer(invocation -> invocation.getArgument(0));

        PaymentStatusRequest request = new PaymentStatusRequest();
        request.setPaymentStatus("PROCESSING");

        PaymentResponse response = paymentService.updatePayment("abc123", request);

        assertThat(response.getPaymentStatus()).isEqualTo(PaymentStatus.PROCESSING);

        ArgumentCaptor<Payment> savedPayment = ArgumentCaptor.forClass(Payment.class);
        verify(paymentRepository).save(savedPayment.capture());
        assertThat(savedPayment.getValue().getPaymentStatus()).isEqualTo(PaymentStatus.PROCESSING);

        verify(messageService).publishMessage(any(PaymentResponse.class));
    }

    @Test
    void updatePayment_throws404_andNeverPublishes_whenPaymentDoesNotExist() {
        when(paymentRepository.findById("missing")).thenReturn(Optional.empty());

        PaymentStatusRequest request = new PaymentStatusRequest();
        request.setPaymentStatus("PROCESSING");

        assertThatExceptionOfType(ApiRequestException.class)
                .isThrownBy(() -> paymentService.updatePayment("missing", request));

        verifyNoInteractions(messageService);
        verify(paymentRepository, never()).save(any());
    }

    @Test
    void updatePayment_throws400_andNeverSaves_whenTransitionIsNotAllowed() {
        Payment payment = existingPayment("abc123", PaymentStatus.PAID);
        when(paymentRepository.findById("abc123")).thenReturn(Optional.of(payment));

        PaymentStatusRequest request = new PaymentStatusRequest();
        request.setPaymentStatus("PENDING");

        ApiRequestException exception = assertThatExceptionOfType(ApiRequestException.class)
                .isThrownBy(() -> paymentService.updatePayment("abc123", request))
                .actual();

        assertThat(exception.getStatus()).isEqualTo(HttpStatus.BAD_REQUEST);
        verify(paymentRepository, never()).save(any());
        verifyNoInteractions(messageService);
    }

    @Test
    void updatePayment_translatesOptimisticLockingFailureInto409() {
        Payment payment = existingPayment("abc123", PaymentStatus.PENDING);
        when(paymentRepository.findById("abc123")).thenReturn(Optional.of(payment));
        when(paymentRepository.save(any(Payment.class)))
                .thenThrow(new OptimisticLockingFailureException("stale version"));

        PaymentStatusRequest request = new PaymentStatusRequest();
        request.setPaymentStatus("PROCESSING");

        ApiRequestException exception = assertThatExceptionOfType(ApiRequestException.class)
                .isThrownBy(() -> paymentService.updatePayment("abc123", request))
                .actual();

        assertThat(exception.getStatus()).isEqualTo(HttpStatus.CONFLICT);
        verifyNoInteractions(messageService);
    }

    @Test
    void findAll_wrapsRepositoryPageIntoGenericResponse() {
        Payment payment = existingPayment("abc123", PaymentStatus.PENDING);
        Pageable pageable = PageRequest.of(0, 10);
        Page<Payment> page = new PageImpl<>(List.of(payment), pageable, 1);
        when(paymentRepository.findAll(pageable)).thenReturn(page);

        GenericResponse<PaymentResponse> response = paymentService.findAll(pageable);

        assertThat(response.getResults()).hasSize(1);
        assertThat(response.getTotal()).isEqualTo(1L);
        assertThat(response.getResults().get(0).getId()).isEqualTo("abc123");
    }
}
