package com.wiremit.transfers.repository;

import com.wiremit.transfers.entity.Recipient;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface RecipientRepository
        extends JpaRepository<Recipient, Long> {

    Optional<Recipient> findByIdAndCustomer_Id(
            Long id, Long customerId);

}