package com.erp.service;

import com.erp.entity.CheckRecord;
import com.erp.repository.CheckRecordRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class CheckService {

    private final CheckRecordRepository checkRecordRepository;
    private final TreasuryService treasuryService;
    private final ExchangeRateService exchangeRateService;

    private static final String UPLOAD_DIR = "uploads/checks/";

    public CheckRecord create(String ownerType, Long ownerId, Long supplierId,
                               String checkNumber, String direction,
                               BigDecimal amount, String currency,
                               LocalDate issueDate, LocalDate dueDate,
                               String transferNumber, String companyName, String companyCode,
                               String companyPhone, String notes) {

        BigDecimal exchangeRate = exchangeRateService.getLatestRate(currency, "EGP");
        BigDecimal amountEGP    = amount.multiply(exchangeRate);

        return checkRecordRepository.save(CheckRecord.builder()
                .ownerType(ownerType).ownerId(ownerId)
                .supplierId(supplierId)
                .checkNumber(checkNumber)
                .direction(direction)
                .amount(amount).currency(currency)
                .amountEGP(amountEGP).exchangeRate(exchangeRate)
                .issueDate(issueDate).dueDate(dueDate)
                .transferNumber(transferNumber)
                .companyName(companyName).companyCode(companyCode).companyPhone(companyPhone)
                .notes(notes)
                .build());
    }

    public CheckRecord uploadTransferImages(Long id, MultipartFile[] files) throws IOException {
        CheckRecord check = get(id);
        Path uploadPath = Paths.get(UPLOAD_DIR);
        Files.createDirectories(uploadPath);

        for (MultipartFile file : files) {
            String fileName = UUID.randomUUID() + "_" + file.getOriginalFilename();
            Files.copy(file.getInputStream(), uploadPath.resolve(fileName), StandardCopyOption.REPLACE_EXISTING);
            
            com.erp.entity.CheckImage img = com.erp.entity.CheckImage.builder()
                    .imagePath(UPLOAD_DIR + fileName)
                    .checkRecord(check)
                    .build();
            check.getImages().add(img);
        }
        return checkRecordRepository.save(check);
    }

    public CheckRecord updateStatus(Long id, String status) {
        CheckRecord check = get(id);
        String oldStatus = check.getStatus();
        check.setStatus(status);

        // If check is COLLECTED (incoming) → add to treasury
        if ("COLLECTED".equals(status) && "INCOMING".equals(check.getDirection()) && !"COLLECTED".equals(oldStatus)) {
            treasuryService.record(check.getOwnerType(), check.getOwnerId(), check.getCurrency(),
                    "CREDIT", "CHECK",
                    check.getAmount(), check.getAmountEGP(), check.getExchangeRate(),
                    check.getId(), "CHECK", LocalDate.now(), "Check collected: " + check.getCheckNumber());
        }

        // If check is PAID (outgoing) → deduct from treasury
        if ("COLLECTED".equals(status) && "OUTGOING".equals(check.getDirection()) && !"COLLECTED".equals(oldStatus)) {
            treasuryService.record(check.getOwnerType(), check.getOwnerId(), check.getCurrency(),
                    "DEBIT", "CHECK",
                    check.getAmount(), check.getAmountEGP(), check.getExchangeRate(),
                    check.getId(), "CHECK", LocalDate.now(), "Check paid: " + check.getCheckNumber());
        }

        return checkRecordRepository.save(check);
    }

    public List<CheckRecord> getByOwner(String ownerType, Long ownerId) {
        return checkRecordRepository.findByOwnerTypeAndOwnerId(ownerType, ownerId);
    }
    public Page<CheckRecord> getByOwner(String ownerType, Long ownerId, Pageable pageable) {
        return checkRecordRepository.findByOwnerTypeAndOwnerId(ownerType, ownerId, pageable);
    }

    public List<CheckRecord> getAll() {
        return checkRecordRepository.findAll();
    }
    public Page<CheckRecord> getAll(Pageable pageable) {
        return checkRecordRepository.findAll(pageable);
    }

    public List<CheckRecord> getBySupplier(Long supplierId) {
        return checkRecordRepository.findBySupplierId(supplierId);
    }
    public Page<CheckRecord> getBySupplier(Long supplierId, Pageable pageable) {
        return checkRecordRepository.findBySupplierId(supplierId, pageable);
    }

    public List<CheckRecord> getDueThisMonth() {
        LocalDate start = LocalDate.now().withDayOfMonth(1);
        LocalDate end   = start.plusMonths(1).minusDays(1);
        return checkRecordRepository.findByDueDateBetween(start, end);
    }
    public Page<CheckRecord> getDueThisMonth(Pageable pageable) {
        LocalDate start = LocalDate.now().withDayOfMonth(1);
        LocalDate end   = start.plusMonths(1).minusDays(1);
        return checkRecordRepository.findByDueDateBetween(start, end, pageable);
    }

    public CheckRecord get(Long id) {
        return checkRecordRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Check not found: " + id));
    }

    public void delete(Long id) {
        checkRecordRepository.deleteById(id);
    }
}
