package com.activity.activity.service.interfaces;

import com.activity.activity.dtos.genericResponse.GenericResponse;
import com.activity.activity.dtos.payment.PaymentRequest;
import com.activity.activity.dtos.payment.PaymentResponse;
import com.activity.activity.dtos.payment.PaymentStatusRequest;
import org.springframework.data.domain.Pageable;

public interface IPaymentService {
    GenericResponse<PaymentResponse> findAll(Pageable pageable);
    PaymentResponse save(PaymentRequest paymentRequest);
    PaymentResponse findById(String id);
    PaymentResponse updatePayment(String id, PaymentStatusRequest paymentStatus);
}
