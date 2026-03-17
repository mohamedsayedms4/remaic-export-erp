package com.erp.repository;

import com.erp.entity.RetailStore;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface RetailStoreRepository extends JpaRepository<RetailStore, Long> {
    List<RetailStore> findByIsActiveTrue();
}
