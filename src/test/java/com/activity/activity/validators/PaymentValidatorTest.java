package com.activity.activity.validators;

import com.activity.activity.dtos.payment.PaymentRequest;
import com.activity.activity.dtos.payment.PaymentStatusRequest;
import com.activity.activity.enums.PaymentStatus;
import com.activity.activity.exceptions.ApiRequestException;
import com.activity.activity.model.Payment;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;

class PaymentValidatorTest {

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

    @Test
    void validateInsert_doesNotThrow_whenRequestIsValid() {
        assertThatCode(() -> PaymentValidator.validateInsert(validPaymentRequest()))
                .doesNotThrowAnyException();
    }

    @Test
    void validateInsert_throws400_whenConceptIsMissing() {
        PaymentRequest request = validPaymentRequest();
        request.setConcept(null);

        ApiRequestException exception = assertThatExceptionOfType(ApiRequestException.class)
                .isThrownBy(() -> PaymentValidator.validateInsert(request))
                .actual();

        assertThat(exception.getStatus()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(exception.getMessage()).isEqualTo("Concept is not valid");
    }

    @Test
    void validateInsert_throws400_whenConceptIsEmpty() {
        PaymentRequest request = validPaymentRequest();
        request.setConcept("");

        assertThatExceptionOfType(ApiRequestException.class)
                .isThrownBy(() -> PaymentValidator.validateInsert(request));
    }

    @Test
    void validateInsert_throws400_whenTotalAmountIsZero() {
        PaymentRequest request = validPaymentRequest();
        request.setTotalAmount(BigDecimal.ZERO);

        assertThatExceptionOfType(ApiRequestException.class)
                .isThrownBy(() -> PaymentValidator.validateInsert(request));
    }

    @Test
    void validateInsert_throws400_whenQuantityIsNegative() {
        PaymentRequest request = validPaymentRequest();
        request.setQuantity(-1L);

        assertThatExceptionOfType(ApiRequestException.class)
                .isThrownBy(() -> PaymentValidator.validateInsert(request));
    }

    @Test
    void validateInsert_throws400_whenPaymentStatusIsNotARealEnumValue() {
        PaymentRequest request = validPaymentRequest();
        request.setPaymentStatus("BANANA");

        assertThatExceptionOfType(ApiRequestException.class)
                .isThrownBy(() -> PaymentValidator.validateInsert(request));
    }

    @Test
    void validatePatch_doesNotThrow_whenStatusIsValid() {
        PaymentStatusRequest request = new PaymentStatusRequest();
        request.setPaymentStatus("PAID");

        assertThatCode(() -> PaymentValidator.validatePatch(request)).doesNotThrowAnyException();
    }

    @Test
    void validatePatch_throws400_whenStatusIsNull() {
        PaymentStatusRequest request = new PaymentStatusRequest();

        assertThatExceptionOfType(ApiRequestException.class)
                .isThrownBy(() -> PaymentValidator.validatePatch(request));
    }

    @Test
    void validateTransition_doesNotThrow_whenTransitionIsAllowed() {
        Payment payment = Payment.builder().paymentStatus(PaymentStatus.PENDING).build();
        PaymentStatusRequest request = new PaymentStatusRequest();
        request.setPaymentStatus("PROCESSING");

        assertThatCode(() -> PaymentValidator.validateTransition(payment, request)).doesNotThrowAnyException();
    }

    @Test
    void validateTransition_throws400_whenTransitionIsNotAllowed() {
        Payment payment = Payment.builder().paymentStatus(PaymentStatus.PAID).build();
        PaymentStatusRequest request = new PaymentStatusRequest();
        request.setPaymentStatus("PENDING");

        ApiRequestException exception = assertThatExceptionOfType(ApiRequestException.class)
                .isThrownBy(() -> PaymentValidator.validateTransition(payment, request))
                .actual();

        assertThat(exception.getStatus()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(exception.getMessage()).isEqualTo("Invalid status transition");
    }
}
