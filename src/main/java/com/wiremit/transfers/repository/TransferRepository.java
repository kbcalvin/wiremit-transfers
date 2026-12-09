package com.wiremit.transfers.repository;

import com.wiremit.transfers.entity.Transfer;
import com.wiremit.transfers.entity.TransferStatus;

import jakarta.persistence.LockModeType;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface TransferRepository
        extends JpaRepository<Transfer, Long> {

    List<Transfer> findByCustomer_IdOrderByCreatedAtDesc(
            Long customerId);

    List<Transfer> findByCustomer_IdAndStatusOrderByCreatedAtDesc(
            Long customerId, TransferStatus status);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT t FROM Transfer t WHERE t.id = :id")
    Optional<Transfer> findByIdForUpdate(
            @Param("id") Long id);
}