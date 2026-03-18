package com.erp.service;

import com.erp.dto.request.ImporterRequest;
import com.erp.dto.request.WarehouseRequest;
import com.erp.dto.request.RetailStoreRequest;
import com.erp.entity.Importer;
import com.erp.entity.Warehouse;
import com.erp.entity.RetailStore;
import com.erp.repository.ImporterRepository;
import com.erp.repository.WarehouseRepository;
import com.erp.repository.RetailStoreRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class EntityService {

    private final ImporterRepository importerRepository;
    private final WarehouseRepository warehouseRepository;
    private final RetailStoreRepository retailStoreRepository;

    // ─────────────────── IMPORTER ────────────────────────────────────────

    public Importer createImporter(ImporterRequest req) {
        return importerRepository.save(Importer.builder()
                .name(req.getName())
                .taxNumber(req.getTaxNumber())
                .country(req.getCountry())
                .phone(req.getPhone())
                .email(req.getEmail())
                .address(req.getAddress())
                .notes(req.getNotes())
                .build());
    }

    public Importer updateImporter(Long id, ImporterRequest req) {
        Importer imp = getImporter(id);
        imp.setName(req.getName());
        imp.setTaxNumber(req.getTaxNumber());
        imp.setCountry(req.getCountry());
        imp.setPhone(req.getPhone());
        imp.setEmail(req.getEmail());
        imp.setAddress(req.getAddress());
        imp.setNotes(req.getNotes());
        return importerRepository.save(imp);
    }

    public Importer toggleImporterActive(Long id) {
        Importer imp = getImporter(id);
        imp.setIsActive(!imp.getIsActive());
        return importerRepository.save(imp);
    }

    public void deleteImporter(Long id) {
        importerRepository.deleteById(id);
    }

    public List<Importer> getAllImporters() {
        return importerRepository.findAll();
    }
    public Page<Importer> getAllImporters(Pageable pageable) {
        return importerRepository.findAll(pageable);
    }

    public Importer getImporter(Long id) {
        return importerRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Importer not found: " + id));
    }

    // ─────────────────── WAREHOUSE ───────────────────────────────────────

    public Warehouse createWarehouse(WarehouseRequest req) {
        return warehouseRepository.save(Warehouse.builder()
                .name(req.getName())
                .address(req.getAddress())
                .phone(req.getPhone())
                .email(req.getEmail())
                .notes(req.getNotes())
                .build());
    }

    public Warehouse updateWarehouse(Long id, WarehouseRequest req) {
        Warehouse wh = getWarehouse(id);
        wh.setName(req.getName());
        wh.setAddress(req.getAddress());
        wh.setPhone(req.getPhone());
        wh.setEmail(req.getEmail());
        wh.setNotes(req.getNotes());
        return warehouseRepository.save(wh);
    }

    public Warehouse toggleWarehouseActive(Long id) {
        Warehouse wh = getWarehouse(id);
        wh.setIsActive(!wh.getIsActive());
        return warehouseRepository.save(wh);
    }

    public void deleteWarehouse(Long id) {
        warehouseRepository.deleteById(id);
    }

    public List<Warehouse> getAllWarehouses() {
        return warehouseRepository.findAll();
    }
    public Page<Warehouse> getAllWarehouses(Pageable pageable) {
        return warehouseRepository.findAll(pageable);
    }

    public Warehouse getWarehouse(Long id) {
        return warehouseRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Warehouse not found: " + id));
    }

    // ─────────────────── RETAIL STORE ────────────────────────────────────

    public RetailStore createRetailStore(RetailStoreRequest req) {
        return retailStoreRepository.save(RetailStore.builder()
                .name(req.getName())
                .address(req.getAddress())
                .phone(req.getPhone())
                .email(req.getEmail())
                .notes(req.getNotes())
                .build());
    }

    public RetailStore updateRetailStore(Long id, RetailStoreRequest req) {
        RetailStore rs = getRetailStore(id);
        rs.setName(req.getName());
        rs.setAddress(req.getAddress());
        rs.setPhone(req.getPhone());
        rs.setEmail(req.getEmail());
        rs.setNotes(req.getNotes());
        return retailStoreRepository.save(rs);
    }

    public RetailStore toggleRetailStoreActive(Long id) {
        RetailStore rs = getRetailStore(id);
        rs.setIsActive(!rs.getIsActive());
        return retailStoreRepository.save(rs);
    }

    public void deleteRetailStore(Long id) {
        retailStoreRepository.deleteById(id);
    }

    public List<RetailStore> getAllRetailStores() {
        return retailStoreRepository.findAll();
    }
    public Page<RetailStore> getAllRetailStores(Pageable pageable) {
        return retailStoreRepository.findAll(pageable);
    }

    public RetailStore getRetailStore(Long id) {
        return retailStoreRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Retail store not found: " + id));
    }
}
