package com.wiremit.transfers.dto;

import java.math.BigDecimal;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.DecimalMax;

public record CreateTransferRequest(

        @NotNull(message = "Customer ID is required")
        @Positive(message = "Customer ID must be positive")
        Long customerId,

        @NotNull(message = "Recipient ID is required")
        @Positive(message = "Recipient ID must be positive")
        Long recipientId,

        @NotNull(message = "Transfer amount is required")
        @DecimalMin(value = "10.00",
                message = "Minimum transfer amount is 10.00")
        @DecimalMax(value = "1000.00",
                message = "Maximum transfer amount is 1000.00")
        BigDecimal amount

) {
}