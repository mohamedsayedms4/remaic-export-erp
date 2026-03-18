package com.erp.repository;

import com.erp.entity.RetailStore;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import java.util.List;

public interface RetailStoreRepository extends JpaRepository<RetailStore, Long> {
    List<RetailStore> findByIsActiveTrue();
    Page<RetailStore> findByIsActiveTrue(Pageable pageable);
}
