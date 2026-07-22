package com.activity.activity.enums;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.assertj.core.api.Assertions.assertThat;

class PaymentStatusTest {

    @ParameterizedTest
    @CsvSource({
            "PENDING, PROCESSING, true",
            "PENDING, CANCELLED, true",
            "PENDING, PAID, false",
            "PROCESSING, PAID, true",
            "PROCESSING, FAILED, true",
            "PROCESSING, CANCELLED, true",
            "PROCESSING, EXPIRED, false",
            "PAID, REFUNDED, true",
            "PAID, PENDING, false",
            "FAILED, PENDING, true",
            "FAILED, PAID, false",
            "CANCELLED, PENDING, false",
            "REFUNDED, PENDING, false",
            "EXPIRED, PENDING, false"
    })
    void canTransitionTo_matchesExpectedStateMachine(PaymentStatus from, PaymentStatus to, boolean expected) {
        assertThat(from.canTransitionTo(to)).isEqualTo(expected);
    }
}
