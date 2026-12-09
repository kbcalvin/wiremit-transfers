package com.wiremit.transfers.dto;

import java.time.OffsetDateTime;

public record ErrorResponse(

        int status,
        String message,
        OffsetDateTime timestamp

) {
}