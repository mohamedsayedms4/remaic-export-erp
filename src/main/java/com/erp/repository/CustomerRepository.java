package com.erp.repository;

import com.erp.entity.Customer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

@Repository
public interface CustomerRepository extends JpaRepository<Customer, Long> {
    List<Customer> findByOwnerTypeAndOwnerId(String ownerType, Long ownerId);
    Page<Customer> findByOwnerTypeAndOwnerId(String ownerType, Long ownerId, Pageable pageable);
}
