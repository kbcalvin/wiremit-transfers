package com.wiremit.transfers.controller;

import com.wiremit.transfers.dto.CreateTransferRequest;
import com.wiremit.transfers.dto.TransferResponse;
import com.wiremit.transfers.entity.TransferStatus;
import com.wiremit.transfers.exception.GlobalExceptionHandler;
import com.wiremit.transfers.exception.ResourceNotFoundException;
import com.wiremit.transfers.exception.TransferConflictException;
import com.wiremit.transfers.service.TransferService;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class TransferControllerTest {

    private TransferService transferService;
    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {

        transferService = mock(TransferService.class);

        TransferController controller =
                new TransferController(transferService);

        mockMvc = MockMvcBuilders
                .standaloneSetup(controller)
                .setControllerAdvice(
                        new GlobalExceptionHandler())
                .build();
    }

    private TransferResponse sampleTransfer(
            TransferStatus status) {

        return new TransferResponse(
                18L,
                1L,
                2L,
                new BigDecimal("104.50"),
                new BigDecimal("3.14"),
                new BigDecimal("107.64"),
                status,
                OffsetDateTime.parse(
                        "2026-12-09T18:44:50+02:00")
        );
    }

    // Test 1: Create a valid transfer
    @Test
    void shouldCreateValidTransfer() throws Exception {

        when(transferService.createTransfer(
                any(CreateTransferRequest.class)))
                .thenReturn(sampleTransfer(
                        TransferStatus.PENDING));

        mockMvc.perform(post("/transfers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "customerId": 1,
                                    "recipientId": 2,
                                    "amount": 104.50
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(header().string(
                        "Location", "/transfers/18"))
                .andExpect(jsonPath("$.id").value(18))
                .andExpect(jsonPath("$.amount").value(104.50))
                .andExpect(jsonPath("$.fee").value(3.14))
                .andExpect(jsonPath("$.total").value(107.64))
                .andExpect(jsonPath("$.status").value("PENDING"));

        verify(transferService)
                .createTransfer(any(CreateTransferRequest.class));
    }

    // Test 2: Reject an invalid amount
    @Test
    void shouldRejectAmountBelowMinimum() throws Exception {

        mockMvc.perform(post("/transfers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "customerId": 1,
                                    "recipientId": 2,
                                    "amount": 5.00
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").isNotEmpty());

        verifyNoInteractions(transferService);
    }

    // Test 3: Reject incorrect recipient ownership
    @Test
    void shouldRejectIncorrectRecipient()
            throws Exception {

        when(transferService.createTransfer(
                any(CreateTransferRequest.class)))
                .thenThrow(new IllegalArgumentException(
                        "Recipient does not exist or does not belong to this customer"));

        mockMvc.perform(post("/transfers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "customerId": 1,
                                    "recipientId": 3,
                                    "amount": 100.00
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value(
                        "Recipient does not exist or does not belong to this customer"));
    }

    // Test 4: Retrieve an existing transfer
    @Test
    void shouldRetrieveExistingTransfer() throws Exception {

        when(transferService.getTransfer(18L))
                .thenReturn(sampleTransfer(
                        TransferStatus.PENDING));

        mockMvc.perform(get("/transfers/18"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(18))
                .andExpect(jsonPath("$.customerId").value(1))
                .andExpect(jsonPath("$.status").value("PENDING"));
    }

    // Test 5: Retrieve a non-existent transfer
    @Test
    void shouldReturn404ForMissingTransfer()
            throws Exception {

        when(transferService.getTransfer(999999L))
                .thenThrow(new ResourceNotFoundException(
                        "Transfer not found with ID: 999999"));

        mockMvc.perform(get("/transfers/999999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").value(
                        "Transfer not found with ID: 999999"));
    }

    // Test 6: Cancel a pending transfer
    @Test
    void shouldCancelPendingTransfer() throws Exception {

        when(transferService.cancelTransfer(18L))
                .thenReturn(sampleTransfer(
                        TransferStatus.CANCELLED));

        mockMvc.perform(patch("/transfers/18/cancel"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(18))
                .andExpect(jsonPath("$.status").value("CANCELLED"));

        verify(transferService).cancelTransfer(18L);
    }

    // Test 7: Reject cancellation of a paid transfer
    @Test
    void shouldRejectCancellationOfPaidTransfer()
            throws Exception {

        when(transferService.cancelTransfer(1L))
                .thenThrow(new TransferConflictException(
                        "Only PENDING transfers can be cancelled. Current status: PAID"));

        mockMvc.perform(patch("/transfers/1/cancel"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.message").value(
                        "Only PENDING transfers can be cancelled. Current status: PAID"));
    }
}