package com.activity.activity.dtos.payment;

import com.activity.activity.enums.PaymentStatus;
import com.activity.activity.model.Payment;
import com.activity.activity.utils.ToCurrency;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class PaymentRequest {
    private String id;
    private String concept;
    private String description;
    private BigDecimal totalAmount;
    private Long quantity;
    private String origin;
    private String destinatary;
    private String paymentStatus;

    public Payment toPaymentRequest(){
        return Payment.builder()
                .concept(this.concept)
                .description(this.description)
                .totalAmount(ToCurrency.toCurrency(totalAmount))
                .origin(this.origin)
                .quantity(this.quantity)
                .destinatary(this.destinatary)
                .paymentStatus(PaymentStatus.valueOf(this.paymentStatus))
                .created(LocalDateTime.now())
                .build();
    }
}
