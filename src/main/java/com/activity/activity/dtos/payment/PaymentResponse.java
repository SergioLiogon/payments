package com.activity.activity.dtos.payment;

import com.activity.activity.dtos.genericResponse.GenericResponse;
import com.activity.activity.enums.PaymentStatus;
import com.activity.activity.model.Payment;
import com.activity.activity.utils.ToCurrency;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.domain.Page;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class PaymentResponse {
    private String id;
    private String concept;
    private String description;
    private Long quantity;
    private BigDecimal totalAmount;
    private String origin;
    private String destinatary;
    private PaymentStatus paymentStatus;
    private LocalDateTime created;

    public static PaymentResponse toPaymentResponse(Payment payment){
        return PaymentResponse.builder()
                .id(payment.getId())
                .concept(payment.getConcept())
                .description(payment.getDescription())
                .quantity(payment.getQuantity())
                .totalAmount(ToCurrency.toCurrencyResponse(payment.getTotalAmount()))
                .origin(payment.getOrigin())
                .destinatary(payment.getDestinatary())
                .paymentStatus(payment.getPaymentStatus())
                .created(payment.getCreated())
                .build();
    }

    public static GenericResponse<PaymentResponse> toPaymentResponseList(Page<Payment> paymentList){
        List<PaymentResponse> response = paymentList.stream().map(PaymentResponse::toPaymentResponse).toList();
        return GenericResponse.createResponse(response, paymentList);
    }
}

