package com.wiremit.transfers.service;

import com.wiremit.transfers.dto.CreateTransferRequest;
import com.wiremit.transfers.dto.TransferResponse;

import com.wiremit.transfers.entity.Customer;
import com.wiremit.transfers.entity.Recipient;
import com.wiremit.transfers.entity.Transfer;
import com.wiremit.transfers.entity.TransferStatus;

import com.wiremit.transfers.exception.ResourceNotFoundException;
import com.wiremit.transfers.exception.TransferConflictException;

import com.wiremit.transfers.repository.CustomerRepository;
import com.wiremit.transfers.repository.RecipientRepository;
import com.wiremit.transfers.repository.TransferRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
public class TransferService {

    private final CustomerRepository customerRepository;
    private final RecipientRepository recipientRepository;
    private final TransferRepository transferRepository;
    private final FeeCalculator feeCalculator;

    public TransferService(
            CustomerRepository customerRepository,
            RecipientRepository recipientRepository,
            TransferRepository transferRepository,
            FeeCalculator feeCalculator) {

        this.customerRepository = customerRepository;
        this.recipientRepository = recipientRepository;
        this.transferRepository = transferRepository;
        this.feeCalculator = feeCalculator;
    }

    // 1. Create a new transfer
    @Transactional
    public TransferResponse createTransfer(
            CreateTransferRequest request) {

        Customer customer = customerRepository
                .findById(request.customerId())
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Customer does not exist"));

        Recipient recipient = recipientRepository
                .findByIdAndCustomer_Id(
                        request.recipientId(),
                        request.customerId())
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Recipient does not exist or does not belong to this customer"));

        BigDecimal fee = feeCalculator
                .calculateFee(request.amount());

        Transfer transfer = new Transfer(
                customer,
                recipient,
                request.amount(),
                fee
        );

        Transfer savedTransfer =
                transferRepository.save(transfer);

        return TransferResponse.from(savedTransfer);
    }

    // 2. Retrieve a transfer by ID
    @Transactional(readOnly = true)
    public TransferResponse getTransfer(Long id) {

        Transfer transfer = transferRepository
                .findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Transfer not found with ID: " + id));

        return TransferResponse.from(transfer);
    }

    // 3. Cancel a pending transfer
    @Transactional
    public TransferResponse cancelTransfer(Long id) {

        Transfer transfer = transferRepository
                .findByIdForUpdate(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Transfer not found with ID: " + id));

        if (transfer.getStatus() != TransferStatus.PENDING) {

            throw new TransferConflictException(
                    "Only PENDING transfers can be cancelled. "
                            + "Current status: "
                            + transfer.getStatus());
        }

        transfer.setStatus(TransferStatus.CANCELLED);

        return TransferResponse.from(transfer);
    }

    // 4. Retrieve customer transfer history
    @Transactional(readOnly = true)
    public List<TransferResponse> getCustomerTransfers(
            Long customerId, TransferStatus status) {

        if (!customerRepository.existsById(customerId)) {

            throw new ResourceNotFoundException(
                    "Customer not found with ID: " + customerId);
        }

        List<Transfer> transfers;

        if (status == null) {

            transfers = transferRepository
                    .findByCustomer_IdOrderByCreatedAtDesc(
                            customerId);

        } else {

            transfers = transferRepository
                    .findByCustomer_IdAndStatusOrderByCreatedAtDesc(
                            customerId, status);
        }

        return transfers.stream()
                .map(TransferResponse::from)
                .toList();
    }
}