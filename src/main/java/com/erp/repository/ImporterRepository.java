package com.erp.repository;

import com.erp.entity.Importer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import java.util.List;

public interface ImporterRepository extends JpaRepository<Importer, Long> {
    List<Importer> findByIsActiveTrue();
    Page<Importer> findByIsActiveTrue(Pageable pageable);
    boolean existsByTaxNumber(String taxNumber);
}
