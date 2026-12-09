package com.wiremit.transfers.dto;

import com.wiremit.transfers.entity.Transfer;
import com.wiremit.transfers.entity.TransferStatus;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

public record TransferResponse(

        Long id,
        Long customerId,
        Long recipientId,
        BigDecimal amount,
        BigDecimal fee,
        BigDecimal total,
        TransferStatus status,
        OffsetDateTime createdAt

) {

    public static TransferResponse from(Transfer transfer) {

        return new TransferResponse(
                transfer.getId(),
                transfer.getCustomer().getId(),
                transfer.getRecipient().getId(),
                transfer.getAmount(),
                transfer.getFee(),
                transfer.getTotal(),
                transfer.getStatus(),
                transfer.getCreatedAt()
        );
    }
}