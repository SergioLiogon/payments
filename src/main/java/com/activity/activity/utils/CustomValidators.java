package com.activity.activity.utils;

import com.activity.activity.enums.PaymentStatus;

import java.math.BigDecimal;
import java.util.Arrays;

public class CustomValidators {
    public static final Long MAX_LONG_LENGTH = 999999L;
    public static boolean bigDecimalValidate(BigDecimal data){
       return data != null && data.compareTo(BigDecimal.ZERO) > 0 && data.scale() <= 2;
    }

    public static boolean longValidate(Long data){
        return data != null && data > 0 && data <= MAX_LONG_LENGTH;
    }

    public static boolean isPaymentStatusValidator(String paymentStatus){
        return Arrays.stream(PaymentStatus.values())
                .anyMatch(s -> s.name().equals(paymentStatus));
    }
}
