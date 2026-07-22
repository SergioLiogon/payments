package com.activity.activity.utils;

import java.math.BigDecimal;
import java.math.RoundingMode;

public class ToCurrency {
    private static final BigDecimal multiply = new BigDecimal(100);

    public static Long toCurrency(BigDecimal val){
        if(val == null) return 0L;
        return val.multiply(multiply).longValueExact();
    }

    public static BigDecimal toCurrencyResponse(Long val){
        if(val == null || val == 0) return new BigDecimal("0.0");
        BigDecimal bigDecimal = new BigDecimal(val);
        return bigDecimal.divide(multiply, 2, RoundingMode.UNNECESSARY);
    }
}
