package com.wiremit.transfers.controller;

import com.wiremit.transfers.dto.TransferResponse;
import com.wiremit.transfers.entity.TransferStatus;
import com.wiremit.transfers.exception.GlobalExceptionHandler;
import com.wiremit.transfers.exception.ResourceNotFoundException;
import com.wiremit.transfers.service.TransferService;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class CustomerControllerTest {

    private TransferService transferService;
    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {

        transferService = mock(TransferService.class);

        CustomerController controller =
                new CustomerController(transferService);

        mockMvc = MockMvcBuilders
                .standaloneSetup(controller)
                .setControllerAdvice(
                        new GlobalExceptionHandler())
                .build();
    }

    private TransferResponse pendingTransfer() {

        return new TransferResponse(
                11L,
                1L,
                2L,
                new BigDecimal("177.00"),
                new BigDecimal("5.31"),
                new BigDecimal("182.31"),
                TransferStatus.PENDING,
                OffsetDateTime.parse(
                        "2026-12-09T12:48:54Z")
        );
    }

    private TransferResponse paidTransfer() {

        return new TransferResponse(
                1L,
                1L,
                1L,
                new BigDecimal("100.00"),
                new BigDecimal("3.00"),
                new BigDecimal("103.00"),
                TransferStatus.PAID,
                OffsetDateTime.parse(
                        "2026-12-07T12:48:30Z")
        );
    }

    // Test 1: Retrieve all customer transfers
    @Test
    void shouldRetrieveAllCustomerTransfers()
            throws Exception {

        when(transferService.getCustomerTransfers(1L, null))
                .thenReturn(List.of(
                        pendingTransfer(),
                        paidTransfer()));

        mockMvc.perform(get("/customers/1/transfers"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].id").value(11))
                .andExpect(jsonPath("$[1].id").value(1))
                .andExpect(jsonPath("$[0].status")
                        .value("PENDING"))
                .andExpect(jsonPath("$[1].status")
                        .value("PAID"));

        verify(transferService)
                .getCustomerTransfers(1L, null);
    }

    // Test 2: Filter transfers by status
    @Test
    void shouldFilterPendingTransfers()
            throws Exception {

        when(transferService.getCustomerTransfers(
                1L, TransferStatus.PENDING))
                .thenReturn(List.of(pendingTransfer()));

        mockMvc.perform(get("/customers/1/transfers")
                        .param("status", "PENDING"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].id").value(11))
                .andExpect(jsonPath("$[0].status")
                        .value("PENDING"));

        verify(transferService)
                .getCustomerTransfers(
                        1L, TransferStatus.PENDING);
    }

    // Test 3: Customer has no transfers
    @Test
    void shouldReturnEmptyListWhenCustomerHasNoTransfers()
            throws Exception {

        when(transferService.getCustomerTransfers(3L, null))
                .thenReturn(List.of());

        mockMvc.perform(get("/customers/3/transfers"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));

        verify(transferService)
                .getCustomerTransfers(3L, null);
    }

    // Test 4: Customer does not exist
    @Test
    void shouldReturn404ForMissingCustomer()
            throws Exception {

        when(transferService.getCustomerTransfers(
                999999L, null))
                .thenThrow(new ResourceNotFoundException(
                        "Customer not found with ID: 999999"));

        mockMvc.perform(
                        get("/customers/999999/transfers"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").value(
                        "Customer not found with ID: 999999"));
    }

    // Test 5: Invalid status filter
    @Test
    void shouldRejectInvalidStatus()
            throws Exception {

        mockMvc.perform(get("/customers/1/transfers")
                        .param("status", "INVALID"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").value(
                        "Invalid value for parameter: status"));

        verifyNoInteractions(transferService);
    }
}