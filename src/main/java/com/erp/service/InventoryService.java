package com.erp.service;

import com.erp.dto.request.InventoryRequest;
import com.erp.entity.Inventory;
import com.erp.entity.Product;
import com.erp.repository.InventoryRepository;
import com.erp.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class InventoryService {

    private final InventoryRepository inventoryRepository;
    private final ProductRepository productRepository;

    public Inventory addOrUpdate(InventoryRequest req) {
        Product product = productRepository.findById(req.getProductId())
                .orElseThrow(() -> new RuntimeException("Product not found: " + req.getProductId()));

        Inventory inv = inventoryRepository
                .findByProductIdAndOwnerTypeAndOwnerId(req.getProductId(), req.getOwnerType(), req.getOwnerId())
                .orElse(Inventory.builder()
                        .product(product)
                        .ownerType(req.getOwnerType())
                        .ownerId(req.getOwnerId())
                        .quantity(0)
                        .build());

        if (req.getQuantity() != null) inv.setQuantity(req.getQuantity());
        if (req.getMinQuantity() != null) inv.setMinQuantity(req.getMinQuantity());
        if (req.getSellingPrice() != null) inv.setSellingPrice(req.getSellingPrice());
        if (req.getNotes() != null) inv.setNotes(req.getNotes());

        return inventoryRepository.save(inv);
    }

    /**
     * Adjust stock — positive = add, negative = deduct
     */
    public Inventory adjustQuantity(Long inventoryId, int delta) {
        Inventory inv = get(inventoryId);
        int newQty = inv.getQuantity() + delta;
        if (newQty < 0) throw new RuntimeException("Insufficient stock. Available: " + inv.getQuantity());
        inv.setQuantity(newQty);
        return inventoryRepository.save(inv);
    }

    /**
     * Transfer stock between entities (e.g. Importer → Warehouse)
     */
    public void transfer(Long fromInventoryId, Long toInventoryId, int quantity) {
        adjustQuantity(fromInventoryId, -quantity);  // deduct from source
        adjustQuantity(toInventoryId, +quantity);    // add to destination
    }

    public List<Inventory> getByOwner(String ownerType, Long ownerId) {
        return inventoryRepository.findByOwnerTypeAndOwnerId(ownerType, ownerId);
    }

    public List<Inventory> getByProduct(Long productId) {
        return inventoryRepository.findByProductId(productId);
    }

    public List<Inventory> getLowStock(String ownerType, Long ownerId) {
        return inventoryRepository.findLowStock(ownerType, ownerId);
    }

    public Inventory get(Long id) {
        return inventoryRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Inventory record not found: " + id));
    }

    public void delete(Long id) {
        inventoryRepository.deleteById(id);
    }
}
