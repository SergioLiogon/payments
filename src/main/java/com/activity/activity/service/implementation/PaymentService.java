package com.activity.activity.service.implementation;

import com.activity.activity.dtos.genericResponse.GenericResponse;
import com.activity.activity.dtos.payment.PaymentRequest;
import com.activity.activity.dtos.payment.PaymentResponse;
import com.activity.activity.dtos.payment.PaymentStatusRequest;
import com.activity.activity.enums.PaymentStatus;
import com.activity.activity.exceptions.ApiRequestException;
import com.activity.activity.model.Payment;
import com.activity.activity.repository.PaymentRepository;
import com.activity.activity.service.interfaces.IPaymentService;
import com.activity.activity.validators.PaymentValidator;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Slf4j
@Service
public class PaymentService implements IPaymentService {

    private final PaymentRepository paymentRepository;
    private final MessageService messageService;
    public PaymentService(PaymentRepository paymentRepository, MessageService messageService){
        this.paymentRepository = paymentRepository;
        this.messageService = messageService;
    }

    @Override
    public GenericResponse<PaymentResponse> findAll(Pageable pageable) {
        return PaymentResponse.toPaymentResponseList(paymentRepository.findAll(pageable));
    }

    @Override
    public PaymentResponse save(PaymentRequest paymentRequest) {
        log.info("Creating payment: {}", paymentRequest);
        PaymentValidator.validateInsert(paymentRequest);
        Payment p = paymentRepository.save(paymentRequest.toPaymentRequest());
        return PaymentResponse.toPaymentResponse(p);
    }

    @Override
    public PaymentResponse findById(String id){
        log.info("Fetch by id {}", id);
        Payment p = paymentRepository.findById(id).orElse(null);
        if(p == null) throw new ApiRequestException("Payment Not Found", HttpStatus.NOT_FOUND);
        return PaymentResponse.toPaymentResponse(p);
    }

    @Override
    public PaymentResponse updatePayment(String id, PaymentStatusRequest paymentStatus) {
        PaymentValidator.validatePatch(paymentStatus);
        Payment p = paymentRepository.findById(id).orElse(null);
        if(p == null) throw new ApiRequestException("Payment Not Found", HttpStatus.NOT_FOUND);
        PaymentValidator.validateTransition(p, paymentStatus);
        p.setPaymentStatus(PaymentStatus.valueOf(paymentStatus.getPaymentStatus()));
        p.setUpdated(LocalDateTime.now());

        try{
            PaymentResponse response = PaymentResponse.toPaymentResponse(paymentRepository.save(p));
            messageService.publishMessage(response);
            return response;
        }catch (OptimisticLockingFailureException e){
            throw new  ApiRequestException(e.getMessage(), HttpStatus.CONFLICT);
        }
    }

}
