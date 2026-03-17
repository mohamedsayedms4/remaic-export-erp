package com.erp.service;

import com.erp.dto.request.ProductRequest;
import com.erp.entity.Product;
import com.erp.repository.ProductRepository;
import com.erp.repository.redis.ProductRedisRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class ProductService {

    private final ProductRepository productRepository;
    private final ProductRedisRepository productRedisRepository;

    // ─── Create ───────────────────────────────────────────────────

    @CacheEvict(value = "products", allEntries = true)
    public Product create(ProductRequest req) {
        Product product = productRepository.save(Product.builder()
                .ownerType(req.getOwnerType())
                .ownerId(req.getOwnerId())
                .name(req.getName())
                .sku(req.getSku())
                .category(req.getCategory())
                .description(req.getDescription())
                .importPriceEGP(req.getImportPriceEGP())
                .importPriceUSD(req.getImportPriceUSD())
                .importPriceRMB(req.getImportPriceRMB())
                .primaryCurrency(req.getPrimaryCurrency() != null ? req.getPrimaryCurrency() : "EGP")
                .unit(req.getUnit())
                .notes(req.getNotes())
                .build());
        
        // Sync to Redis
        productRedisRepository.save(product);
        return product;
    }

    // ─── Update ───────────────────────────────────────────────────

    @CacheEvict(value = "products", allEntries = true)
    public Product update(Long id, ProductRequest req) {
        Product p = get(id);
        p.setName(req.getName());
        p.setSku(req.getSku());
        p.setCategory(req.getCategory());
        p.setDescription(req.getDescription());
        p.setImportPriceEGP(req.getImportPriceEGP());
        p.setImportPriceUSD(req.getImportPriceUSD());
        p.setImportPriceRMB(req.getImportPriceRMB());
        p.setPrimaryCurrency(req.getPrimaryCurrency());
        p.setUnit(req.getUnit());
        Product saved = productRepository.save(p);
        productRedisRepository.save(saved);
        return saved;
    }

    // ─── Toggle Active ────────────────────────────────────────────

    @CacheEvict(value = "products", allEntries = true)
    public Product toggleActive(Long id) {
        Product p = get(id);
        p.setIsActive(!p.getIsActive());
        Product saved = productRepository.save(p);
        productRedisRepository.save(saved);
        return saved;
    }

    // ─── Delete ───────────────────────────────────────────────────

    @CacheEvict(value = "products", allEntries = true)
    public void delete(Long id) {
        productRepository.deleteById(id);
        productRedisRepository.deleteById(id);
    }

    // ─── Queries ──────────────────────────────────────────────────

    @Cacheable(value = "products")
    public List<Product> getAll() {
        return productRepository.findAll();
    }

    /**
     * Get all products for a specific entity (IMPORTER/WAREHOUSE/RETAIL).
     * This is the primary lookup used by all entity types.
     */
    public List<Product> getByOwner(String ownerType, Long ownerId) {
        return productRepository.findByOwnerTypeAndOwnerId(ownerType, ownerId);
    }

    public List<Product> getActiveByOwner(String ownerType, Long ownerId) {
        return productRepository.findByOwnerTypeAndOwnerIdAndIsActiveTrue(ownerType, ownerId);
    }

    public List<Product> getByOwnerAndCategory(String ownerType, Long ownerId, String category) {
        return productRepository.findByOwnerTypeAndOwnerIdAndCategoryAndIsActiveTrue(
                ownerType, ownerId, category);
    }

    /** Get all products across all entities of a given type (e.g. all WAREHOUSE products) */
    public List<Product> getAllByOwnerType(String ownerType) {
        return productRepository.findByOwnerType(ownerType);
    }

    public List<Product> getByCategory(String category) {
        return productRepository.findByCategory(category);
    }

    public Product get(Long id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Product not found: " + id));
    }

    public Product getBySku(String sku) {
        return productRepository.findBySku(sku)
                .orElseThrow(() -> new RuntimeException("Product not found with SKU: " + sku));
    }

    public Product getByOwnerAndSku(String ownerType, Long ownerId, String sku) {
        return productRepository.findByOwnerTypeAndOwnerIdAndSku(ownerType, ownerId, sku)
                .orElseThrow(() -> new RuntimeException(
                    "Product with SKU '" + sku + "' not found for " + ownerType + " #" + ownerId));
    }
}

