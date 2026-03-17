package com.erp.repository;

import com.erp.entity.MasterTreasury;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface MasterTreasuryRepository extends JpaRepository<MasterTreasury, Long> {
    Optional<MasterTreasury> findByCurrency(String currency);
}
