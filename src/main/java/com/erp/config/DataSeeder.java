package com.erp.config;

import com.erp.dto.request.*;
import com.erp.entity.*;
import com.erp.repository.*;
import com.erp.service.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

/**
 * DataSeeder — injects realistic mock data for every entity on first start.
 * Runs after DataInitializer (Order 2).
 * Each section is guarded — runs only if the table is empty.
 *
 * Seed order:
 *  1. Exchange Rates (USD / RMB → EGP)
 *  2. Importers
 *  3. Warehouses
 *  4. RetailStores
 *  5. Suppliers (per Importer)
 *  6. Customers (per entity)
 *  7. Products (per entity)
 *  8. Inventory (per entity)
 *  9. Employees (per entity)
 * 10. Expenses (per entity)
 * 11. Treasury opening balances
 */
@Component
@Order(2)
@RequiredArgsConstructor
@Slf4j
public class DataSeeder implements CommandLineRunner {

    // ── Services ──────────────────────────────────────────────────────────
    private final EntityService       entityService;
    private final ExchangeRateService exchangeRateService;
    private final SupplierService     supplierService;
    private final CustomerService     customerService;
    private final ProductService      productService;
    private final InventoryService    inventoryService;
    private final EmployeeService     employeeService;
    private final ExpenseService      expenseService;
    private final TreasuryService     treasuryService;

    // ── Repositories (for count checks) ──────────────────────────────────
    private final ImporterRepository    importerRepository;
    private final WarehouseRepository   warehouseRepository;
    private final RetailStoreRepository retailStoreRepository;
    private final SupplierRepository    supplierRepository;
    private final CustomerRepository    customerRepository;
    private final ProductRepository     productRepository;
    private final EmployeeRepository    employeeRepository;
    private final ExchangeRateRepository exchangeRateRepository;
    private final InvoiceRepository      invoiceRepository;
    private final InvoiceService         invoiceService;
    
    private final UserRepository         userRepository;
    private final RoleRepository         roleRepository;
    private final UserRoleRepository     userRoleRepository;
    private final AuthService            authService;
    private final PermissionRepository   permissionRepository;

    @Override
    @Transactional
    public void run(String... args) {

        // Skip fully if all core tables already have data
        if (importerRepository.count() > 0
                && productRepository.count() > 0
                && employeeRepository.count() > 0
                && invoiceRepository.count() > 0) {
            log.info("✅ Data already seeded — skipping DataSeeder.");
            return;
        }

        log.info("🌱 Starting DataSeeder...");

        // ══════════════════════════════════════════════════
        // 1. EXCHANGE RATES
        // ══════════════════════════════════════════════════
        if (exchangeRateRepository.count() == 0) {
            LocalDate today = LocalDate.now();
            exchangeRateService.save("USD", "EGP", new BigDecimal("50.25"), today, "سعر افتتاح");
            exchangeRateService.save("RMB", "EGP", new BigDecimal("6.87"),  today, "سعر افتتاح");
            // Some historical rates
            exchangeRateService.save("USD", "EGP", new BigDecimal("49.80"), today.minusDays(7), "أسعار الأسبوع الماضي");
            exchangeRateService.save("RMB", "EGP", new BigDecimal("6.75"),  today.minusDays(7), "أسعار الأسبوع الماضي");
            log.info("  ✓ Exchange rates seeded");
        }

        // ══════════════════════════════════════════════════
        // 2. IMPORTERS (شركات الاستيراد)
        // ══════════════════════════════════════════════════
        if (importerRepository.count() == 0) {
            String[][] importerData = {
                {"شركة النيل للاستيراد",     "01000000001", "مصر",  "القاهرة، مدينة نصر",      "tax-001"}
            };
            for (String[] d : importerData) {
                ImporterRequest req = new ImporterRequest();
                req.setName(d[0]); req.setPhone(d[1]); req.setCountry(d[2]);
                req.setAddress(d[3]); req.setTaxNumber(d[4]);
                entityService.createImporter(req);
            }
            log.info("  ✓ {} importers seeded", importerData.length);
        }

        // ══════════════════════════════════════════════════
        // 3. WAREHOUSES (المخازن)
        // ══════════════════════════════════════════════════
        if (warehouseRepository.count() == 0) {
            String[][] warehouseData = {
                {"مخزن الطالبية الرئيسي",  "01100000001", "الجيزة، الطالبية", "warehouse@remarcgroup.com"}
            };
            for (String[] d : warehouseData) {
                WarehouseRequest req = new WarehouseRequest();
                req.setName(d[0]); req.setPhone(d[1]); req.setAddress(d[2]); req.setEmail(d[3]);
                entityService.createWarehouse(req);
            }
            log.info("  ✓ {} warehouses seeded", warehouseData.length);
        }

        // ══════════════════════════════════════════════════
        // 4. RETAIL STORES (محلات القطاعي)
        // ══════════════════════════════════════════════════
        if (retailStoreRepository.count() == 0) {
            String[][] retailData = {
                {"محل الحرمين للقطاعي",     "01200000001", "القاهرة، شارع الهرم", "store@remarcgroup.com"}
            };
            for (String[] d : retailData) {
                RetailStoreRequest req = new RetailStoreRequest();
                req.setName(d[0]); req.setPhone(d[1]); req.setAddress(d[2]); req.setEmail(d[3]);
                entityService.createRetailStore(req);
            }
            log.info("  ✓ {} retail stores seeded", retailData.length);
        }

        // Load all entities for linking
        List<Importer>    importers   = entityService.getAllImporters();
        List<Warehouse>   warehouses  = entityService.getAllWarehouses();
        List<RetailStore> retails     = entityService.getAllRetailStores();

        // ══════════════════════════════════════════════════
        // 4.5. ROLES & USERS FOR WAREHOUSES & RETAIL STORES
        // ══════════════════════════════════════════════════
        if (roleRepository.findByName("WAREHOUSE_MANAGER").isEmpty()) {
            Role whRole = roleRepository.save(Role.builder()
                .name("WAREHOUSE_MANAGER")
                .description("إدارة المخزن بالكامل")
                .scopeType("WAREHOUSE")
                .build());
            
            List<Permission> allPerms = permissionRepository.findAll();
            whRole.setRolePermissions(new java.util.ArrayList<>());
            for (Permission p : allPerms) {
                whRole.getRolePermissions().add(RolePermission.builder().role(whRole).permission(p).build());
            }
            roleRepository.save(whRole);
            
            var whUser = authService.registerUser("warehouse", "warehouse@remarcgroup.com", "warehouse123");
            
            userRoleRepository.save(UserRole.builder()
                .user(whUser)
                .role(whRole)
                .entityType("WAREHOUSE")
                .entityId(warehouses.get(0).getId())
                .build());
            log.info("  ✓ Warehouse role and user seeded");
        }

        if (roleRepository.findByName("RETAIL_MANAGER").isEmpty()) {
            Role rtRole = roleRepository.save(Role.builder()
                .name("RETAIL_MANAGER")
                .description("إدارة محل التجزئة بالكامل")
                .scopeType("RETAIL")
                .build());
            
            List<Permission> allPerms = permissionRepository.findAll();
            rtRole.setRolePermissions(new java.util.ArrayList<>());
            for (Permission p : allPerms) {
                rtRole.getRolePermissions().add(RolePermission.builder().role(rtRole).permission(p).build());
            }
            roleRepository.save(rtRole);
            
            var rtUser = authService.registerUser("store", "store@remarcgroup.com", "store123");
            
            userRoleRepository.save(UserRole.builder()
                .user(rtUser)
                .role(rtRole)
                .entityType("RETAIL")
                .entityId(retails.get(0).getId())
                .build());
            log.info("  ✓ Retail store role and user seeded");
        }

        // ══════════════════════════════════════════════════
        // 5. SUPPLIERS (الموردون) — linked to each importer
        // ══════════════════════════════════════════════════
        if (supplierRepository.count() == 0) {
            String[][] suppliersData = {
                {"شركة الدرة الصينية للتصدير",  "008610001", "الصين", "بكين، منطقة الأعمال"},
                {"مصنع غوانزو للمنسوجات",       "008610002", "الصين", "غوانزو، المنطقة الصناعية"},
                {"شركة هونغ كونغ للبضائع",      "008510003", "هونغ كونغ", "هونغ كونغ"},
                {"مورد شنغهاي للإلكترونيات",    "008610004", "الصين", "شنغهاي، بودونغ"},
                {"شركة ييوو للبضائع المتنوعة",  "008610005", "الصين", "ييوو، السوق الدولي"},
            };
            for (int i = 0; i < suppliersData.length; i++) {
                String[] d = suppliersData[i];
                SupplierRequest req = new SupplierRequest();
                req.setName(d[0]); req.setPhone(d[1]); req.setCountry(d[2]); req.setAddress(d[3]);
                req.setOwnerType("IMPORTER");
                // Distribute suppliers among importers
                req.setOwnerId(importers.get(i % importers.size()).getId());
                supplierService.create(req);
            }
            log.info("  ✓ {} suppliers seeded", suppliersData.length);
        }

        // ══════════════════════════════════════════════════
        // 6. CUSTOMERS (العملاء) — per entity
        // ══════════════════════════════════════════════════
        if (customerRepository.count() == 0) {
            // Importer customers (wholesale buyers)
            String[][] importerCustomers = {
                {"شركة توزيع القاهرة",  "01550000001", "IMPORTER"},
                {"مؤسسة شمال الدلتا",  "01550000002", "IMPORTER"},
                {"شركة الصعيد للتوزيع", "01550000003", "IMPORTER"},
            };
            for (String[] d : importerCustomers) {
                CustomerRequest cr = new CustomerRequest();
                cr.setName(d[0]); cr.setPhone(d[1]);
                cr.setOwnerType(d[2]); cr.setOwnerId(importers.get(0).getId());
                customerService.create(cr);
            }

            // Warehouse customers (distributors)
            String[][] warehouseCustomers = {
                {"تاجر جملة الجيزة 1",  "01660000001", "WAREHOUSE"},
                {"تاجر جملة الجيزة 2",  "01660000002", "WAREHOUSE"},
                {"موزع المنوفية",        "01660000003", "WAREHOUSE"},
            };
            for (String[] d : warehouseCustomers) {
                CustomerRequest cr = new CustomerRequest();
                cr.setName(d[0]); cr.setPhone(d[1]);
                cr.setOwnerType(d[2]); cr.setOwnerId(warehouses.get(0).getId());
                customerService.create(cr);
            }

            // Retail customers (end consumers)
            String[][] retailCustomers = {
                {"أحمد محمد علي",   "01770000001", "RETAIL"},
                {"محمود إبراهيم",   "01770000002", "RETAIL"},
                {"سمر خالد حسن",    "01770000003", "RETAIL"},
                {"عمرو عبد الله",   "01770000004", "RETAIL"},
            };
            for (String[] d : retailCustomers) {
                CustomerRequest cr = new CustomerRequest();
                cr.setName(d[0]); cr.setPhone(d[1]);
                cr.setOwnerType(d[2]); cr.setOwnerId(retails.get(0).getId());
                customerService.create(cr);
            }
            log.info("  ✓ Customers seeded (importer + warehouse + retail)");
        }

        // ══════════════════════════════════════════════════
        // 7. PRODUCTS — each entity has its own catalog
        // ══════════════════════════════════════════════════
        if (productRepository.count() == 0) {

            // --- Importer Products (imported goods - priced in RMB/USD) ---
            Object[][] importerProducts = {
                {"قماش بولي إستر",    "IMP-1001", "منسوجات", "EGP", 850.0,  17.0,  120.0, "متر"},
                {"قماش قطن صيني",     "IMP-1002", "منسوجات", "RMB", 950.0,  19.0,  138.0, "متر"},
                {"بلاستيك خام",       "IMP-1003", "مواد خام", "USD", 1200.0, 24.0,  175.0, "كيلو"},
                {"إلكترونيات صغيرة",  "IMP-1004", "إلكترونيات", "USD", 3000.0, 60.0, 435.0, "قطعة"},
                {"أدوات منزلية صينية","IMP-1005", "أدوات منزلية","RMB",500.0, 10.0,  72.0, "قطعة"},
            };
            for (Object[] d : importerProducts) {
                ProductRequest pr = new ProductRequest();
                pr.setOwnerType("IMPORTER"); pr.setOwnerId(importers.get(0).getId());
                pr.setName((String)d[0]); pr.setSku((String)d[1]); pr.setCategory((String)d[2]);
                pr.setPrimaryCurrency((String)d[3]);
                pr.setImportPriceEGP(BigDecimal.valueOf((Double)d[4]));
                pr.setImportPriceUSD(BigDecimal.valueOf((Double)d[5]));
                pr.setImportPriceRMB(BigDecimal.valueOf((Double)d[6]));
                pr.setUnit((String)d[7]);
                pr.setCarton("كرتونة تصدير");
                pr.setItemsPerCarton(50);
                pr.setTotalCartons(10);
                pr.setImage("https://ui-avatars.com/api/?name=" + pr.getSku() + "&background=random");
                productService.create(pr);
            }

            // --- Warehouse Products (distributed goods - priced in EGP) ---
            Object[][] warehouseProducts = {
                {"قماش بولي (جملة)",  "WH-2001", "منسوجات",   "EGP", 920.0, 18.4,  133.0, "متر"},
                {"بلاستيك (جملة)",   "WH-2002", "مواد خام",  "EGP", 1300.0, 26.0, 188.0, "كيلو"},
                {"أدوات منزلية",     "WH-2003", "أدوات منزلية","EGP",560.0, 11.2,  81.5, "قطعة"},
                {"مواد تنظيف",       "WH-2004", "تنظيف",     "EGP", 200.0,  4.0,   29.0, "كرتونة"},
                {"مستلزمات مطبخ",    "WH-2005", "مطبخ",      "EGP", 350.0,  7.0,   50.9, "قطعة"},
            };
            for (Object[] d : warehouseProducts) {
                ProductRequest pr = new ProductRequest();
                pr.setOwnerType("WAREHOUSE"); pr.setOwnerId(warehouses.get(0).getId());
                pr.setName((String)d[0]); pr.setSku((String)d[1]); pr.setCategory((String)d[2]);
                pr.setPrimaryCurrency((String)d[3]);
                pr.setImportPriceEGP(BigDecimal.valueOf((Double)d[4]));
                pr.setImportPriceUSD(BigDecimal.valueOf((Double)d[5]));
                pr.setImportPriceRMB(BigDecimal.valueOf((Double)d[6]));
                pr.setUnit((String)d[7]);
                pr.setCarton("صندوق توزيع");
                pr.setItemsPerCarton(20);
                pr.setTotalCartons(15);
                pr.setImage("https://ui-avatars.com/api/?name=" + pr.getSku() + "&background=random");
                productService.create(pr);
            }

            // --- Retail Products (end-consumer goods - priced in EGP) ---
            Object[][] retailProducts = {
                {"قماش مفرد",        "RT-3001", "منسوجات",    "EGP", 1050.0, 21.0,  152.0, "متر"},
                {"أدوات مطبخ",       "RT-3002", "مطبخ",       "EGP", 450.0,  9.0,   65.0,  "قطعة"},
                {"منتج تنظيف مفرد",  "RT-3003", "تنظيف",      "EGP", 55.0,   1.1,   8.0,   "قطعة"},
                {"إكسسوارات",        "RT-3004", "إكسسوارات",  "EGP", 120.0,  2.4,   17.5,  "قطعة"},
                {"ملابس أطفال",      "RT-3005", "ملابس",      "EGP", 250.0,  5.0,   36.3,  "قطعة"},
            };
            for (Object[] d : retailProducts) {
                ProductRequest pr = new ProductRequest();
                pr.setOwnerType("RETAIL"); pr.setOwnerId(retails.get(0).getId());
                pr.setName((String)d[0]); pr.setSku((String)d[1]); pr.setCategory((String)d[2]);
                pr.setPrimaryCurrency((String)d[3]);
                pr.setImportPriceEGP(BigDecimal.valueOf((Double)d[4]));
                pr.setImportPriceUSD(BigDecimal.valueOf((Double)d[5]));
                pr.setImportPriceRMB(BigDecimal.valueOf((Double)d[6]));
                pr.setUnit((String)d[7]);
                pr.setCarton("كرتونة محل");
                pr.setItemsPerCarton(10);
                pr.setTotalCartons(5);
                pr.setImage("https://ui-avatars.com/api/?name=" + pr.getSku() + "&background=random");
                productService.create(pr);
            }
            log.info("  ✓ Products seeded (5 importer + 5 warehouse + 5 retail)");
        }

        // ══════════════════════════════════════════════════
        // 8. INVENTORY — stock levels per entity
        // ══════════════════════════════════════════════════
        List<Product> importerProds   = productService.getByOwner("IMPORTER", importers.get(0).getId());
        List<Product> warehouseProds  = productService.getByOwner("WAREHOUSE", warehouses.get(0).getId());
        List<Product> retailProds     = productService.getByOwner("RETAIL", retails.get(0).getId());

        // Seed Importer inventory
        int[] importerQty = {500, 300, 1000, 200, 800};
        for (int i = 0; i < Math.min(importerProds.size(), importerQty.length); i++) {
            InventoryRequest inv = new InventoryRequest();
            inv.setProductId(importerProds.get(i).getId());
            inv.setOwnerType("IMPORTER"); inv.setOwnerId(importers.get(0).getId());
            inv.setQuantity(importerQty[i]); inv.setMinQuantity(50);
            inv.setSellingPrice(importerProds.get(i).getImportPriceEGP()
                    .multiply(new BigDecimal("1.15"))); // 15% markup
            inventoryService.addOrUpdate(inv);
        }

        // Seed Warehouse inventory
        int[] warehouseQty = {400, 700, 600, 1500, 300};
        for (int i = 0; i < Math.min(warehouseProds.size(), warehouseQty.length); i++) {
            InventoryRequest inv = new InventoryRequest();
            inv.setProductId(warehouseProds.get(i).getId());
            inv.setOwnerType("WAREHOUSE"); inv.setOwnerId(warehouses.get(0).getId());
            inv.setQuantity(warehouseQty[i]); inv.setMinQuantity(30);
            inv.setSellingPrice(warehouseProds.get(i).getImportPriceEGP()
                    .multiply(new BigDecimal("1.20")));
            inventoryService.addOrUpdate(inv);
        }

        // Seed Retail inventory
        int[] retailQty = {100, 200, 500, 300, 150};
        for (int i = 0; i < Math.min(retailProds.size(), retailQty.length); i++) {
            InventoryRequest inv = new InventoryRequest();
            inv.setProductId(retailProds.get(i).getId());
            inv.setOwnerType("RETAIL"); inv.setOwnerId(retails.get(0).getId());
            inv.setQuantity(retailQty[i]); inv.setMinQuantity(10);
            inv.setSellingPrice(retailProds.get(i).getImportPriceEGP()
                    .multiply(new BigDecimal("1.35")));
            inventoryService.addOrUpdate(inv);
        }
        log.info("  ✓ Inventory seeded for all entities");

        // ══════════════════════════════════════════════════
        // 9. EMPLOYEES — per entity
        // ══════════════════════════════════════════════════
        if (employeeRepository.count() == 0) {

            // Importer employees
            Object[][] importerEmps = {
                {"محمد أحمد إبراهيم",  "01011111001", "مدير استيراد",    "إدارة",      8000.0},
                {"سامي عبد العزيز",    "01011111002", "محاسب",           "محاسبة",     5500.0},
                {"رضا خليل منصور",    "01011111003", "مسؤول مشتريات",   "مشتريات",    4500.0},
                {"هاني جمال الدين",    "01011111004", "مسؤول مخزن",      "مخزن",       3800.0},
                {"نادية سعد عمر",      "01011111005", "سكرتيرة تنفيذية", "إدارة",      4200.0},
            };
            for (Object[] d : importerEmps) {
                EmployeeRequest er = new EmployeeRequest();
                er.setFullName((String)d[0]); er.setPhone((String)d[1]);
                er.setPosition((String)d[2]); er.setDepartment((String)d[3]);
                er.setBaseSalary(BigDecimal.valueOf((Double)d[4]));
                er.setOwnerType("IMPORTER"); er.setOwnerId(importers.get(0).getId());
                er.setHireDate(LocalDate.now().minusMonths(6));
                employeeService.create(er);
            }

            // Warehouse employees
            Object[][] warehouseEmps = {
                {"طارق محمود سالم",   "01022222001", "مسؤول مخزن",    "مخزن",   3500.0},
                {"عصام فتحي علي",    "01022222002", "عامل تحميل",    "عمليات", 2800.0},
                {"كريم وليد ناصر",   "01022222003", "سائق توصيل",    "توصيل",  3200.0},
                {"إسلام حسن دياب",   "01022222004", "مشرف مخزن",     "إشراف",  4000.0},
            };
            for (Object[] d : warehouseEmps) {
                EmployeeRequest er = new EmployeeRequest();
                er.setFullName((String)d[0]); er.setPhone((String)d[1]);
                er.setPosition((String)d[2]); er.setDepartment((String)d[3]);
                er.setBaseSalary(BigDecimal.valueOf((Double)d[4]));
                er.setOwnerType("WAREHOUSE"); er.setOwnerId(warehouses.get(0).getId());
                er.setHireDate(LocalDate.now().minusMonths(4));
                employeeService.create(er);
            }

            // Retail employees
            Object[][] retailEmps = {
                {"مريم أحمد رضا",    "01033333001", "بائعة",          "مبيعات", 2500.0},
                {"يوسف محمد عادل",   "01033333002", "كاشير",          "مبيعات", 2200.0},
                {"منى عبد الرحمن",   "01033333003", "مسؤولة مخزن",    "مخزن",   2800.0},
            };
            for (Object[] d : retailEmps) {
                EmployeeRequest er = new EmployeeRequest();
                er.setFullName((String)d[0]); er.setPhone((String)d[1]);
                er.setPosition((String)d[2]); er.setDepartment((String)d[3]);
                er.setBaseSalary(BigDecimal.valueOf((Double)d[4]));
                er.setOwnerType("RETAIL"); er.setOwnerId(retails.get(0).getId());
                er.setHireDate(LocalDate.now().minusMonths(3));
                employeeService.create(er);
            }
            log.info("  ✓ Employees seeded (5 importer + 4 warehouse + 3 retail)");
        }

        // ══════════════════════════════════════════════════
        // 10. TREASURY — opening balances
        // ══════════════════════════════════════════════════
        // Initialize treasuries with opening cash deposits
        try {
            // Importer treasury
            treasuryService.record("IMPORTER", importers.get(0).getId(), "EGP",
                "CREDIT", "OPENING", new BigDecimal("500000"), new BigDecimal("500000"),
                BigDecimal.ONE, null, "MANUAL", LocalDate.now(), "رصيد افتتاحي");
            treasuryService.record("IMPORTER", importers.get(0).getId(), "USD",
                "CREDIT", "OPENING", new BigDecimal("10000"), new BigDecimal("502500"),
                new BigDecimal("50.25"), null, "MANUAL", LocalDate.now(), "رصيد افتتاحي دولار");

            // Warehouse treasury
            treasuryService.record("WAREHOUSE", warehouses.get(0).getId(), "EGP",
                "CREDIT", "OPENING", new BigDecimal("200000"), new BigDecimal("200000"),
                BigDecimal.ONE, null, "MANUAL", LocalDate.now(), "رصيد افتتاحي");

            // Retail treasury
            treasuryService.record("RETAIL", retails.get(0).getId(), "EGP",
                "CREDIT", "OPENING", new BigDecimal("50000"), new BigDecimal("50000"),
                BigDecimal.ONE, null, "MANUAL", LocalDate.now(), "رصيد افتتاحي");
        } catch (Exception e) {
            log.warn("  ⚠ Treasury opening balances already exist or error: {}", e.getMessage());
        }
        log.info("  ✓ Treasury opening balances set");

        // ══════════════════════════════════════════════════
        // 11. EXPENSES — sample expenses per entity
        // ══════════════════════════════════════════════════
        try {
            // Importer expenses
            expenseService.create("IMPORTER", importers.get(0).getId(), null,
                "شحن", "رسوم شحن بضاعة من الصين",
                new BigDecimal("15000"), "EGP", LocalDate.now().minusDays(5), "شحن جوي");
            expenseService.create("IMPORTER", importers.get(0).getId(), null,
                "جمارك", "رسوم جمركية للبضاعة",
                new BigDecimal("8500"), "EGP", LocalDate.now().minusDays(3), "جمارك القاهرة");

            // Warehouse expenses
            expenseService.create("WAREHOUSE", warehouses.get(0).getId(), null,
                "إيجار", "إيجار المخزن الشهري",
                new BigDecimal("12000"), "EGP", LocalDate.now().minusDays(10), "إيجار شهر مارس");
            expenseService.create("WAREHOUSE", warehouses.get(0).getId(), null,
                "كهرباء", "فاتورة كهرباء المخزن",
                new BigDecimal("2500"), "EGP", LocalDate.now().minusDays(2), "فاتورة فبراير");

            // Retail expenses
            expenseService.create("RETAIL", retails.get(0).getId(), null,
                "إيجار", "إيجار المحل الشهري",
                new BigDecimal("5000"), "EGP", LocalDate.now().minusDays(8), "إيجار مارس");
            expenseService.create("RETAIL", retails.get(0).getId(), null,
                "ديكور", "تجديد واجهة المحل",
                new BigDecimal("3200"), "EGP", LocalDate.now().minusDays(15), "ديكور وإضاءة");
        } catch (Exception e) {
            log.warn("  ⚠ Expenses seeding error: {}", e.getMessage());
        }
        log.info("  ✓ Sample expenses seeded");

        // ══════════════════════════════════════════════════
        // 12. INVOICES — 20+ mock invoices across entities
        // ══════════════════════════════════════════════════
        if (invoiceRepository.count() == 0) {
            log.info("  🌱 Seeding 20+ invoices...");
            LocalDate now = LocalDate.now();
            List<Supplier> allSuppliers = supplierService.getAll();
            List<Customer> allCustomers = customerService.getAll();

            // Helpers to find customers for specific owners
            var impCust = allCustomers.stream().filter(c -> "IMPORTER".equals(c.getOwnerType())).toList();
            var whCust  = allCustomers.stream().filter(c -> "WAREHOUSE".equals(c.getOwnerType())).toList();
            var rtCust  = allCustomers.stream().filter(c -> "RETAIL".equals(c.getOwnerType())).toList();

            // --- A. Importer Sales (10 Invoices) ---
            for (int i = 1; i <= 10; i++) {
                String invNum = "INV-IMP-" + (1000 + i);
                Customer c = impCust.get(i % impCust.size());
                invoiceService.create(invNum, now.minusDays(i % 30), "SALE",
                        "IMPORTER", importers.get(0).getId(),
                        "CUSTOMER", c.getId(), null, c.getId(), null,
                        "EGP", "CASH", "Mock sale #" + i,
                        List.of(Map.of("productId", importerProds.get(i % importerProds.size()).getId(), "quantity", i * 2, "unitPrice", 1200 + (i * 50)))
                );
            }

            // --- B. Warehouse Sales (10 Invoices) ---
            for (int i = 1; i <= 10; i++) {
                String invNum = "INV-WH-" + (2000 + i);
                Customer c = whCust.get(i % whCust.size());
                invoiceService.create(invNum, now.minusDays((i + 5) % 30), "SALE",
                        "WAREHOUSE", warehouses.get(0).getId(),
                        "CUSTOMER", c.getId(), null, c.getId(), null,
                        "EGP", "CASH", "Warehouse sale #" + i,
                        List.of(Map.of("productId", warehouseProds.get(i % warehouseProds.size()).getId(), "quantity", i * 5, "unitPrice", 600 + (i * 30)))
                );
            }

            // --- C. Retail Sales (12 Invoices) ---
            for (int i = 1; i <= 12; i++) {
                String invNum = "INV-RT-" + (3000 + i);
                Customer c = rtCust.get(i % rtCust.size());
                invoiceService.create(invNum, now.minusDays(i % 15), "SALE",
                        "RETAIL", retails.get(0).getId(),
                        "CUSTOMER", c.getId(), null, c.getId(), null,
                        "EGP", "CASH", "Retail sale #" + i,
                        List.of(Map.of("productId", retailProds.get(i % retailProds.get(0).getId() > 0 ? (int)(i % retailProds.size()) : 0).getId(), "quantity", (i % 5) + 1, "unitPrice", 120 + (i * 10)))
                );
            }

            // --- D. Importer Purchases/Imports (5 Invoices) ---
            for (int i = 1; i <= 5; i++) {
                String invNum = "INV-PUR-" + (4000 + i);
                Supplier s = allSuppliers.get(i % allSuppliers.size());
                invoiceService.create(invNum, now.minusDays(i * 3), "PURCHASE",
                        null, null,
                        "IMPORTER", importers.get(0).getId(), s.getId(), null, null,
                        "USD", "CASH", "Import shipment #" + i,
                        List.of(Map.of("productId", importerProds.get(0).getId(), "quantity", 200, "unitPrice", 18 + i))
                );
            }

            // --- E. Return Invoices (8 Invoices) ---
            for (int i = 1; i <= 4; i++) {
                // Sale Return
                invoiceService.create("RET-SL-" + (5000 + i), now.minusDays(i * 2), "SALE_RETURN",
                        "CUSTOMER", impCust.get(0).getId(),
                        "IMPORTER", importers.get(0).getId(), null, impCust.get(0).getId(), null,
                        "EGP", "CASH", "Sale return #" + i,
                        List.of(Map.of("productId", importerProds.get(0).getId(), "quantity", 1, "unitPrice", 1250))
                );
                // Purchase Return
                invoiceService.create("RET-PR-" + (6000 + i), now.minusDays(i * 3), "PURCHASE_RETURN",
                        "IMPORTER", importers.get(0).getId(),
                        "SUPPLIER", null, allSuppliers.get(0).getId(), null, null,
                        "USD", "CASH", "Purchase return #" + i,
                        List.of(Map.of("productId", importerProds.get(0).getId(), "quantity", 3, "unitPrice", 19))
                );
            }
            log.info("  ✓ 45 Invoices seeded");
        }

        log.info("🎉 DataSeeder completed! All entities have been seeded with realistic mock data.");
    }
}
