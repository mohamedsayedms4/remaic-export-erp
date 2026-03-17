package com.erp.repository;

import com.erp.entity.Importer;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ImporterRepository extends JpaRepository<Importer, Long> {
    List<Importer> findByIsActiveTrue();
    boolean existsByTaxNumber(String taxNumber);
}
