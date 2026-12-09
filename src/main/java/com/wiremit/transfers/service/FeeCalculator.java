package com.wiremit.transfers.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import org.springframework.stereotype.Service;

@Service
public class FeeCalculator {

    private static final BigDecimal FEE_RATE =
            new BigDecimal("0.03");

    private static final BigDecimal MINIMUM_FEE =
            new BigDecimal("2.00");

    private static final BigDecimal MINIMUM_AMOUNT =
            new BigDecimal("10.00");

    private static final BigDecimal MAXIMUM_AMOUNT =
            new BigDecimal("1000.00");

    public BigDecimal calculateFee(BigDecimal amount) {

        if (amount == null) {
            throw new IllegalArgumentException(
                    "Transfer amount is required");
        }

        if (amount.compareTo(MINIMUM_AMOUNT) < 0
                || amount.compareTo(MAXIMUM_AMOUNT) > 0) {
            throw new IllegalArgumentException(
                    "Transfer amount must be between 10 and 1000");
        }

        if (amount.stripTrailingZeros().scale() > 2) {
            throw new IllegalArgumentException(
                    "Transfer amount must have at most two decimal places");
        }

        BigDecimal fee = amount.multiply(FEE_RATE);

        if (fee.compareTo(MINIMUM_FEE) < 0) {
            fee = MINIMUM_FEE;
        }

        return fee.setScale(2, RoundingMode.HALF_UP);
    }
}