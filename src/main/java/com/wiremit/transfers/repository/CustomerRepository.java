package com.wiremit.transfers.repository;

import com.wiremit.transfers.entity.Customer;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CustomerRepository
        extends JpaRepository<Customer, Long> {

}