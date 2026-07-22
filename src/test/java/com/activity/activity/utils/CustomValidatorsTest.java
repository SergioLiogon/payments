package com.activity.activity.utils;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

class CustomValidatorsTest {

    @Test
    void bigDecimalValidate_true_forPositiveAmountWithUpToTwoDecimals() {
        assertThat(CustomValidators.bigDecimalValidate(new BigDecimal("19.99"))).isTrue();
        assertThat(CustomValidators.bigDecimalValidate(new BigDecimal("10"))).isTrue();
    }

    @Test
    void bigDecimalValidate_false_whenNull() {
        assertThat(CustomValidators.bigDecimalValidate(null)).isFalse();
    }

    @Test
    void bigDecimalValidate_false_whenZeroOrNegative() {
        assertThat(CustomValidators.bigDecimalValidate(BigDecimal.ZERO)).isFalse();
        assertThat(CustomValidators.bigDecimalValidate(new BigDecimal("-5.00"))).isFalse();
    }

    @Test
    void bigDecimalValidate_false_whenMoreThanTwoDecimals() {
        assertThat(CustomValidators.bigDecimalValidate(new BigDecimal("19.999"))).isFalse();
    }

    @Test
    void longValidate_true_forPositiveValueWithinRange() {
        assertThat(CustomValidators.longValidate(5L)).isTrue();
        assertThat(CustomValidators.longValidate(CustomValidators.MAX_LONG_LENGTH)).isTrue();
    }

    @Test
    void longValidate_false_whenNull() {
        assertThat(CustomValidators.longValidate(null)).isFalse();
    }

    @Test
    void longValidate_false_whenZeroOrNegative() {
        assertThat(CustomValidators.longValidate(0L)).isFalse();
        assertThat(CustomValidators.longValidate(-1L)).isFalse();
    }

    @Test
    void longValidate_false_whenAboveMax() {
        assertThat(CustomValidators.longValidate(CustomValidators.MAX_LONG_LENGTH + 1)).isFalse();
    }

    @ParameterizedTest
    @ValueSource(strings = {"PENDING", "PROCESSING", "PAID", "FAILED", "CANCELLED", "REFUNDED", "EXPIRED"})
    void isPaymentStatusValidator_true_forEveryEnumName(String status) {
        assertThat(CustomValidators.isPaymentStatusValidator(status)).isTrue();
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"BANANA", "pending"})
    void isPaymentStatusValidator_false_forInvalidValues(String status) {
        assertThat(CustomValidators.isPaymentStatusValidator(status)).isFalse();
    }
}
