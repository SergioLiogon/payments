package com.activity.activity.utils;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;

class ToCurrencyTest {

    @ParameterizedTest
    @CsvSource({
            "19.99, 1999",
            "100.50, 10050",
            "1.00, 100",
            "0.01, 1"
    })
    void toCurrency_convertsDecimalAmountToCents(String amount, long expectedCents) {
        Long cents = ToCurrency.toCurrency(new BigDecimal(amount));
        assertThat(cents).isEqualTo(expectedCents);
    }

    @Test
    void toCurrency_returnsZero_whenAmountIsNull() {
        assertThat(ToCurrency.toCurrency(null)).isEqualTo(0L);
    }

    @Test
    void toCurrency_throws_whenAmountHasMoreThanTwoDecimals() {
        assertThatExceptionOfType(ArithmeticException.class)
                .isThrownBy(() -> ToCurrency.toCurrency(new BigDecimal("19.999")));
    }

    @ParameterizedTest
    @CsvSource({
            "1999, 19.99",
            "10050, 100.50",
            "100, 1.00",
            "1, 0.01"
    })
    void toCurrencyResponse_convertsCentsBackToDecimalAmount(long cents, String expectedAmount) {
        BigDecimal amount = ToCurrency.toCurrencyResponse(cents);
        assertThat(amount).isEqualByComparingTo(new BigDecimal(expectedAmount));
    }

    @Test
    void toCurrencyResponse_returnsZero_whenCentsIsNull() {
        assertThat(ToCurrency.toCurrencyResponse(null)).isEqualByComparingTo(BigDecimal.ZERO);
    }

    @Test
    void toCurrencyResponse_returnsZero_whenCentsIsZero() {
        assertThat(ToCurrency.toCurrencyResponse(0L)).isEqualByComparingTo(BigDecimal.ZERO);
    }
}
