package com.erp.service;

import com.erp.dto.request.SupplierRequest;
import com.erp.entity.Supplier;
import com.erp.repository.SupplierRepository;
import com.erp.repository.redis.SupplierRedisRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class SupplierService {

    private final SupplierRepository supplierRepository;
    private final SupplierRedisRepository supplierRedisRepository;

    @CacheEvict(value = "suppliers", allEntries = true)
    public Supplier create(SupplierRequest req) {
        if (req.getCode() != null && supplierRepository.existsByCode(req.getCode()))
            throw new RuntimeException("Supplier code already exists: " + req.getCode());

        Supplier supplier = supplierRepository.save(Supplier.builder()
                .name(req.getName())
                .code(req.getCode())
                .phone(req.getPhone())
                .phone2(req.getPhone2())
                .email(req.getEmail())
                .country(req.getCountry())
                .address(req.getAddress())
                .bankInfo(req.getBankInfo())
                .ownerType(req.getOwnerType())
                .ownerId(req.getOwnerId())
                .notes(req.getNotes())
                .build());
        
        supplierRedisRepository.save(supplier);
        return supplier;
    }

    @CacheEvict(value = "suppliers", allEntries = true)
    public Supplier update(Long id, SupplierRequest req) {
        Supplier s = get(id);
        s.setName(req.getName());
        s.setCode(req.getCode());
        s.setPhone(req.getPhone());
        s.setPhone2(req.getPhone2());
        s.setEmail(req.getEmail());
        s.setCountry(req.getCountry());
        s.setAddress(req.getAddress());
        s.setBankInfo(req.getBankInfo());
        s.setNotes(req.getNotes());
        Supplier saved = supplierRepository.save(s);
        supplierRedisRepository.save(saved);
        return saved;
    }

    @CacheEvict(value = "suppliers", allEntries = true)
    public Supplier toggleActive(Long id) {
        Supplier s = get(id);
        s.setIsActive(!s.getIsActive());
        Supplier saved = supplierRepository.save(s);
        supplierRedisRepository.save(saved);
        return saved;
    }

    @CacheEvict(value = "suppliers", allEntries = true)
    public void delete(Long id) {
        supplierRepository.deleteById(id);
        supplierRedisRepository.deleteById(id);
    }

    public List<Supplier> getByOwner(String ownerType, Long ownerId) {
        return supplierRepository.findByOwnerTypeAndOwnerId(ownerType, ownerId);
    }
    public Page<Supplier> getByOwner(String ownerType, Long ownerId, Pageable pageable) {
        return supplierRepository.findByOwnerTypeAndOwnerId(ownerType, ownerId, pageable);
    }

    public Supplier get(Long id) {
        return supplierRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Supplier not found: " + id));
    }

    public Supplier getByCode(String code) {
        return supplierRepository.findByCode(code)
                .orElseThrow(() -> new RuntimeException("Supplier not found with code: " + code));
    }

    @Cacheable(value = "suppliers")
    public List<Supplier> getAll() {
        return supplierRepository.findAll();
    }
    public Page<Supplier> getAll(Pageable pageable) {
        return supplierRepository.findAll(pageable);
    }
}
