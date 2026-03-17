package com.erp.repository.redis;

import com.erp.entity.Invoice;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface InvoiceRedisRepository extends CrudRepository<Invoice, Long> {
}
