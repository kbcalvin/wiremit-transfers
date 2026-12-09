package com.wiremit.transfers.service;

import java.math.BigDecimal;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class FeeCalculatorTest {

    private final FeeCalculator feeCalculator =
            new FeeCalculator();

    @Test
    void shouldReturnMinimumFeeForTenDollars() {
        BigDecimal amount = new BigDecimal("10.00");
        BigDecimal expectedFee = new BigDecimal("2.00");

        BigDecimal actualFee = feeCalculator.calculateFee(amount);

        assertEquals(expectedFee, actualFee);
    }

    @Test
    void shouldReturnMinimumFeeForFiftyDollars() {
        BigDecimal amount = new BigDecimal("50.00");
        BigDecimal expectedFee = new BigDecimal("2.00");

        BigDecimal actualFee = feeCalculator.calculateFee(amount);

        assertEquals(expectedFee, actualFee);
    }

    @Test
    void shouldRoundFeeForSixtySixDollarsAndSixtySevenCents() {
        BigDecimal amount = new BigDecimal("66.67");
        BigDecimal expectedFee = new BigDecimal("2.00");

        BigDecimal actualFee = feeCalculator.calculateFee(amount);

        assertEquals(expectedFee, actualFee);
    }

    @Test
    void shouldReturnThreePercentForOneHundredDollars() {
        BigDecimal amount = new BigDecimal("100.00");
        BigDecimal expectedFee = new BigDecimal("3.00");

        BigDecimal actualFee = feeCalculator.calculateFee(amount);

        assertEquals(expectedFee, actualFee);
    }

    @Test
    void shouldCalculateFeeForMaximumTransferAmount() {
        BigDecimal amount = new BigDecimal("1000.00");
        BigDecimal expectedFee = new BigDecimal("30.00");

        BigDecimal actualFee = feeCalculator.calculateFee(amount);

        assertEquals(expectedFee, actualFee);
    }
    @Test
    void shouldRejectAmountBelowMinimum() {
        BigDecimal amount = new BigDecimal("9.99");

        assertThrows(IllegalArgumentException.class,
                () -> feeCalculator.calculateFee(amount));
    }

    @Test
    void shouldRejectAmountAboveMaximum() {
        BigDecimal amount = new BigDecimal("1000.01");

        assertThrows(IllegalArgumentException.class,
                () -> feeCalculator.calculateFee(amount));
    }

    @Test
    void shouldRejectNegativeAmount() {
        BigDecimal amount = new BigDecimal("-50.00");

        assertThrows(IllegalArgumentException.class,
                () -> feeCalculator.calculateFee(amount));
    }

    @Test
    void shouldRejectNullAmount() {
        assertThrows(IllegalArgumentException.class,
                () -> feeCalculator.calculateFee(null));
    }

    @Test
    void shouldRejectFractionalCentAmount() {
        BigDecimal amount = new BigDecimal("100.555");

        assertThrows(IllegalArgumentException.class,
                () -> feeCalculator.calculateFee(amount));
    }
    @Test
    void shouldRoundFeeUp() {
        BigDecimal amount = new BigDecimal("104.50");
        BigDecimal expectedFee = new BigDecimal("3.14");

        BigDecimal actualFee = feeCalculator.calculateFee(amount);

        assertEquals(expectedFee, actualFee);
    }

    @Test
    void shouldRoundFeeDown() {
        BigDecimal amount = new BigDecimal("104.10");
        BigDecimal expectedFee = new BigDecimal("3.12");

        BigDecimal actualFee = feeCalculator.calculateFee(amount);

        assertEquals(expectedFee, actualFee);
    }

    @Test
    void shouldCalculateFeeForDecimalAmount() {
        BigDecimal amount = new BigDecimal("177.00");
        BigDecimal expectedFee = new BigDecimal("5.31");

        BigDecimal actualFee = feeCalculator.calculateFee(amount);

        assertEquals(expectedFee, actualFee);
    }
}