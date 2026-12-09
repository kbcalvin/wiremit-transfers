package com.wiremit.transfers.controller;

import com.wiremit.transfers.dto.CreateTransferRequest;
import com.wiremit.transfers.dto.TransferResponse;
import com.wiremit.transfers.service.TransferService;
import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;

@RestController
@RequestMapping("/transfers")
public class TransferController {

    private final TransferService transferService;

    public TransferController(
            TransferService transferService) {

        this.transferService = transferService;
    }

    @PostMapping
    public ResponseEntity<TransferResponse> createTransfer(
            @Valid @RequestBody CreateTransferRequest request) {

        TransferResponse response =
                transferService.createTransfer(request);

        return ResponseEntity
                .created(URI.create("/transfers/" + response.id()))
                .body(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<TransferResponse> getTransfer(
            @PathVariable("id") Long id) {

        return ResponseEntity.ok(
                transferService.getTransfer(id));
    }

    @PatchMapping("/{id}/cancel")
    public ResponseEntity<TransferResponse> cancelTransfer(
            @PathVariable("id") Long id) {

        return ResponseEntity.ok(
                transferService.cancelTransfer(id));
    }
}