package com.erp.repository.redis;

import com.erp.entity.Supplier;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface SupplierRedisRepository extends CrudRepository<Supplier, Long> {
}
