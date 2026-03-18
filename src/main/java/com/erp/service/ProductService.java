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

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import java.math.BigDecimal;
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
                .image(req.getImage())
                .carton(req.getCarton())
                .itemsPerCarton(req.getItemsPerCarton())
                .totalCartons(req.getTotalCartons())
                .build());
        
        calculateTotals(product);
        Product saved = productRepository.save(product);
        
        // Sync to Redis
        productRedisRepository.save(saved);
        return saved;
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
        p.setImage(req.getImage());
        p.setCarton(req.getCarton());
        p.setItemsPerCarton(req.getItemsPerCarton());
        p.setTotalCartons(req.getTotalCartons());
        
        calculateTotals(p);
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
    public Page<Product> getAll(Pageable pageable) {
        return productRepository.findAll(pageable);
    }

    /**
     * Get all products for a specific entity (IMPORTER/WAREHOUSE/RETAIL).
     * This is the primary lookup used by all entity types.
     */
    public List<Product> getByOwner(String ownerType, Long ownerId) {
        return productRepository.findByOwnerTypeAndOwnerId(ownerType, ownerId);
    }
    public Page<Product> getByOwner(String ownerType, Long ownerId, Pageable pageable) {
        return productRepository.findByOwnerTypeAndOwnerId(ownerType, ownerId, pageable);
    }

    public List<Product> getActiveByOwner(String ownerType, Long ownerId) {
        return productRepository.findByOwnerTypeAndOwnerIdAndIsActiveTrue(ownerType, ownerId);
    }
    public Page<Product> getActiveByOwner(String ownerType, Long ownerId, Pageable pageable) {
        return productRepository.findByOwnerTypeAndOwnerIdAndIsActiveTrue(ownerType, ownerId, pageable);
    }

    public List<Product> getByOwnerAndCategory(String ownerType, Long ownerId, String category) {
        return productRepository.findByOwnerTypeAndOwnerIdAndCategoryAndIsActiveTrue(
                ownerType, ownerId, category);
    }
    public Page<Product> getByOwnerAndCategory(String ownerType, Long ownerId, String category, Pageable pageable) {
        return productRepository.findByOwnerTypeAndOwnerIdAndCategoryAndIsActiveTrue(
                ownerType, ownerId, category, pageable);
    }

    /** Get all products across all entities of a given type (e.g. all WAREHOUSE products) */
    public List<Product> getAllByOwnerType(String ownerType) {
        return productRepository.findByOwnerType(ownerType);
    }
    public Page<Product> getAllByOwnerType(String ownerType, Pageable pageable) {
        return productRepository.findByOwnerType(ownerType, pageable);
    }

    public List<Product> getByCategory(String category) {
        return productRepository.findByCategory(category);
    }
    public Page<Product> getByCategory(String category, Pageable pageable) {
        return productRepository.findByCategory(category, pageable);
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

    @CacheEvict(value = "products", allEntries = true)
    public void calculateTotals(Product p) {
        BigDecimal qty = BigDecimal.valueOf(
                (p.getItemsPerCarton() != null ? p.getItemsPerCarton() : 0) * 
                (p.getTotalCartons() != null ? p.getTotalCartons() : 0)
        );
        if (qty.compareTo(BigDecimal.ZERO) > 0) {
            p.setTotalPriceEGP(p.getImportPriceEGP() != null ? p.getImportPriceEGP().multiply(qty) : BigDecimal.ZERO);
            p.setTotalPriceUSD(p.getImportPriceUSD() != null ? p.getImportPriceUSD().multiply(qty) : BigDecimal.ZERO);
            p.setTotalPriceRMB(p.getImportPriceRMB() != null ? p.getImportPriceRMB().multiply(qty) : BigDecimal.ZERO);
        } else {
            p.setTotalPriceEGP(BigDecimal.ZERO);
            p.setTotalPriceUSD(BigDecimal.ZERO);
            p.setTotalPriceRMB(BigDecimal.ZERO);
        }
    }

    public String uploadImage(Long id, org.springframework.web.multipart.MultipartFile file) {
        Product p = get(id);
        String fileName = "prod_" + id + "_" + System.currentTimeMillis() + ".jpg";
        try {
            java.nio.file.Path path = java.nio.file.Paths.get("uploads/products");
            if (!java.nio.file.Files.exists(path)) java.nio.file.Files.createDirectories(path);
            java.nio.file.Files.copy(file.getInputStream(), path.resolve(fileName));
            
            p.setImage("/uploads/products/" + fileName);
            productRepository.save(p);
            productRedisRepository.save(p);
            return p.getImage();
        } catch (Exception e) {
            throw new RuntimeException("Failed to upload product image", e);
        }
    }
}

