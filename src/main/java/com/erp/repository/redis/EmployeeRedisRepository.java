package com.erp.repository.redis;

import com.erp.entity.Employee;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface EmployeeRedisRepository extends CrudRepository<Employee, Long> {
}
