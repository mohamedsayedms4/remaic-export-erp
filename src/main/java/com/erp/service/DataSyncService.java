package com.erp.service;

import com.erp.repository.*;
import com.erp.repository.redis.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j
public class DataSyncService {

    private final ProductRepository productRepo;
    private final ProductRedisRepository productRedisRepo;

    private final SupplierRepository supplierRepo;
    private final SupplierRedisRepository supplierRedisRepo;

    private final CustomerRepository customerRepo;
    private final CustomerRedisRepository customerRedisRepo;

    private final EmployeeRepository employeeRepo;
    private final EmployeeRedisRepository employeeRedisRepo;

    private final InvoiceRepository invoiceRepo;
    private final InvoiceRedisRepository invoiceRedisRepo;

    private final ExpenseRepository expenseRepo;
    private final ExpenseRedisRepository expenseRedisRepo;

    @Transactional(readOnly = true)
    @EventListener(ApplicationReadyEvent.class)
    public void syncAllData() {
        log.info("🚀 Starting data synchronization to Redis...");

        try {
            log.info("📡 Verifying Redis Connectivity on 127.0.0.1:6379...");
            long count = productRedisRepo.count();
            log.info("🔗 Redis Connection Verified. Found {} existing items in Product index.", count);

            log.info("⏳ Syncing Products...");
            productRedisRepo.saveAll(productRepo.findAll());
            log.info("✅ Products synchronized.");

            log.info("⏳ Syncing Suppliers...");
            supplierRedisRepo.saveAll(supplierRepo.findAll());
            log.info("✅ Suppliers synchronized.");

            log.info("⏳ Syncing Customers...");
            customerRedisRepo.saveAll(customerRepo.findAll());
            log.info("✅ Customers synchronized.");

            log.info("⏳ Syncing Employees...");
            employeeRedisRepo.saveAll(employeeRepo.findAll());
            log.info("✅ Employees synchronized.");

            // Invoices: clear items to avoid circular reference in Redis serialization
            log.info("⏳ Syncing Invoices...");
            var invoices = invoiceRepo.findAll();
            invoices.forEach(inv -> inv.setItems(new java.util.ArrayList<>()));
            invoiceRedisRepo.saveAll(invoices);
            log.info("✅ Invoices synchronized.");

            log.info("⏳ Syncing Expenses...");
            expenseRedisRepo.saveAll(expenseRepo.findAll());
            log.info("✅ Expenses synchronized.");

            log.info("✨ SUCCESS: All entities synchronized to Redis.");
        } catch (Exception e) {
            log.error("❌ CRITICAL: Redis Synchronization Failed.");
            log.error("   Reason: {}", e.getMessage());
            log.error("   Check: 1. Is 'redis-server' running? 2. Is it listening on 127.0.0.1:6379?");
        }
    }
}
