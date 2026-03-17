package com.erp.repository.redis;

import com.erp.entity.Expense;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ExpenseRedisRepository extends CrudRepository<Expense, Long> {
}
