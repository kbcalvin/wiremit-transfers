package com.wiremit.transfers.controller;

import com.wiremit.transfers.dto.TransferResponse;
import com.wiremit.transfers.entity.TransferStatus;
import com.wiremit.transfers.service.TransferService;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/customers")
public class CustomerController {

    private final TransferService transferService;

    public CustomerController(
            TransferService transferService) {

        this.transferService = transferService;
    }

    @GetMapping("/{id}/transfers")
    public ResponseEntity<List<TransferResponse>>
    getCustomerTransfers(

            @PathVariable("id") Long id,

            @RequestParam(name = "status",
                    required = false)
            TransferStatus status) {

        List<TransferResponse> transfers =
                transferService.getCustomerTransfers(
                        id, status);

        return ResponseEntity.ok(transfers);
    }
}