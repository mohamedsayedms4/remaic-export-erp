package com.erp.service;

import com.erp.dto.request.CustomerRequest;
import com.erp.entity.Customer;
import com.erp.repository.CustomerRepository;
import com.erp.repository.redis.CustomerRedisRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class CustomerService {

    private final CustomerRepository customerRepository;
    private final CustomerRedisRepository customerRedisRepository;

    public Customer create(CustomerRequest req) {
        Customer c = customerRepository.save(Customer.builder()
                .ownerType(req.getOwnerType())
                .ownerId(req.getOwnerId())
                .name(req.getName())
                .code(req.getCode())
                .phone(req.getPhone())
                .phone2(req.getPhone2())
                .email(req.getEmail())
                .country(req.getCountry())
                .address(req.getAddress())
                .bankInfo(req.getBankInfo())
                .notes(req.getNotes())
                .isActive(true)
                .build());
        
        customerRedisRepository.save(c);
        return c;
    }

    public Customer update(Long id, CustomerRequest req) {
        Customer c = get(id);
        c.setName(req.getName());
        c.setCode(req.getCode());
        c.setPhone(req.getPhone());
        c.setPhone2(req.getPhone2());
        c.setEmail(req.getEmail());
        c.setCountry(req.getCountry());
        c.setAddress(req.getAddress());
        c.setBankInfo(req.getBankInfo());
        c.setNotes(req.getNotes());
        return customerRepository.save(c);
    }

    public Customer toggleActive(Long id) {
        Customer c = get(id);
        c.setIsActive(!c.getIsActive());
        Customer saved = customerRepository.save(c);
        customerRedisRepository.save(saved);
        return saved;
    }

    public void delete(Long id) {
        customerRepository.deleteById(id);
        customerRedisRepository.deleteById(id);
    }

    @Transactional(readOnly = true)
    public List<Customer> getByOwner(String ownerType, Long ownerId) {
        return customerRepository.findByOwnerTypeAndOwnerId(ownerType, ownerId);
    }

    @Transactional(readOnly = true)
    public Page<Customer> getByOwner(String ownerType, Long ownerId, Pageable pageable) {
        return customerRepository.findByOwnerTypeAndOwnerId(ownerType, ownerId, pageable);
    }

    @Transactional(readOnly = true)
    public Customer get(Long id) {
        return customerRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Customer not found: " + id));
    }

    @Transactional(readOnly = true)
    public List<Customer> getAll() {
        return customerRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Page<Customer> getAll(Pageable pageable) {
        return customerRepository.findAll(pageable);
    }
}
