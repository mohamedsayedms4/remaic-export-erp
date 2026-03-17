package com.erp.repository.redis;

import com.erp.entity.Customer;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface CustomerRedisRepository extends CrudRepository<Customer, Long> {
}
