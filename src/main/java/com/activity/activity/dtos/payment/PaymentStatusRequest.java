package com.activity.activity.dtos.payment;

import com.activity.activity.enums.PaymentStatus;
import lombok.Data;

@Data
public class PaymentStatusRequest {
    private String id;
    private String paymentStatus;
}
