package com.activity.activity.validators;

import com.activity.activity.dtos.payment.PaymentRequest;
import com.activity.activity.dtos.payment.PaymentStatusRequest;
import com.activity.activity.enums.PaymentStatus;
import com.activity.activity.exceptions.ApiRequestException;
import com.activity.activity.model.Payment;
import com.activity.activity.utils.CustomValidators;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;

@Slf4j
public class PaymentValidator {
    public static void validateInsert(PaymentRequest paymentRequest){

        if (paymentRequest.getConcept() == null || paymentRequest.getConcept().isEmpty()){
            throw new ApiRequestException("Concept is not valid", HttpStatus.BAD_REQUEST);
        }

        if (paymentRequest.getDescription() == null ||  paymentRequest.getDescription().isEmpty()){
            throw new ApiRequestException("Description is not valid", HttpStatus.BAD_REQUEST);
        }

        if (paymentRequest.getTotalAmount() == null || !CustomValidators.bigDecimalValidate(paymentRequest.getTotalAmount())){
            throw new ApiRequestException("Amount should is not valid, should be > 0 and max 2 decimals", HttpStatus.BAD_REQUEST);
        }

        if (paymentRequest.getQuantity() == null || !CustomValidators.longValidate(paymentRequest.getQuantity())){
            throw new ApiRequestException("Quantity is not valid, should be >0 and < "+CustomValidators.MAX_LONG_LENGTH, HttpStatus.BAD_REQUEST);
        }

        if (paymentRequest.getOrigin() == null || paymentRequest.getOrigin().isEmpty()){
            throw new ApiRequestException("Origin is not valid", HttpStatus.BAD_REQUEST);
        }

        if (paymentRequest.getDestinatary() == null || paymentRequest.getDestinatary().isEmpty()){
            throw new ApiRequestException("Destinatary is not valid", HttpStatus.BAD_REQUEST);
        }

        if(paymentRequest.getPaymentStatus() == null || !CustomValidators.isPaymentStatusValidator(paymentRequest.getPaymentStatus())){
            throw new ApiRequestException("Status is not valid", HttpStatus.BAD_REQUEST);
        }
    }

    public static void validatePatch(PaymentStatusRequest paymentRequest){
        if (paymentRequest.getPaymentStatus() == null || !CustomValidators.isPaymentStatusValidator(paymentRequest.getPaymentStatus())){
            throw new ApiRequestException("Status is not valid", HttpStatus.BAD_REQUEST);
        }
    }

    public static void validateTransition(Payment p, PaymentStatusRequest paymentStatus){
        if(!p.getPaymentStatus().canTransitionTo(PaymentStatus.valueOf(paymentStatus.getPaymentStatus()))){
            throw new ApiRequestException("Invalid status transition", HttpStatus.BAD_REQUEST);
        }
    }
}
