package com.school.finance;

import com.school.common.exception.BadRequestException;
import com.school.common.exception.ResourceNotFoundException;
import com.school.finance.dto.*;
import com.school.institution.level.Grade;
import com.school.institution.level.GradeRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class FeeService {

    private final ExchangeRateRepository exchangeRateRepository;
    private final FeeItemRepository feeItemRepository;
    private final DiscountRuleRepository discountRuleRepository;
    private final GradeRepository gradeRepository;

    public FeeService(
            ExchangeRateRepository exchangeRateRepository,
            FeeItemRepository feeItemRepository,
            DiscountRuleRepository discountRuleRepository,
            GradeRepository gradeRepository
    ) {
        this.exchangeRateRepository = exchangeRateRepository;
        this.feeItemRepository = feeItemRepository;
        this.discountRuleRepository = discountRuleRepository;
        this.gradeRepository = gradeRepository;
    }

    // ==========================================
    // អត្រាប្តូរប្រាក់ (Exchange Rate)
    // ==========================================

    @Transactional(readOnly = true)
    public ExchangeRateDto getCurrentExchangeRate() {
        ExchangeRate rate = exchangeRateRepository.findFirstByIsDeletedOrderByRateDateDesc(0)
                .orElseGet(() -> new ExchangeRate(LocalDate.now(), new BigDecimal("4100.00")));
        return new ExchangeRateDto(rate.getId(), rate.getRateDate(), rate.getUsdToKhr());
    }

    public ExchangeRateDto updateExchangeRate(BigDecimal usdToKhr) {
        if (usdToKhr == null || usdToKhr.compareTo(BigDecimal.ZERO) <= 0) {
            throw new BadRequestException("អត្រាប្តូរប្រាក់ត្រូវតែធំជាង ០!");
        }
        LocalDate today = LocalDate.now();
        ExchangeRate rate = exchangeRateRepository.findByRateDateAndIsDeleted(today, 0)
                .orElse(new ExchangeRate(today, usdToKhr));
        rate.setUsdToKhr(usdToKhr);
        rate = exchangeRateRepository.save(rate);
        return new ExchangeRateDto(rate.getId(), rate.getRateDate(), rate.getUsdToKhr());
    }

    // ==========================================
    // ប្រភេទថ្លៃសិក្សា & សេវាកម្ម (Fee Items)
    // ==========================================

    @Transactional(readOnly = true)
    public List<FeeItemDto> getAllFeeItems(Boolean activeOnly) {
        List<FeeItem> items = Boolean.TRUE.equals(activeOnly)
                ? feeItemRepository.findByIsDeletedAndIsActiveOrderByCodeAsc(0, 1)
                : feeItemRepository.findByIsDeletedOrderByCodeAsc(0);
        return items.stream().map(this::toFeeItemDto).collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<FeeItemDto> getApplicableFeesForGrade(Long gradeId) {
        if (gradeId == null) {
            return getAllFeeItems(true);
        }
        return feeItemRepository.findApplicableFeesForGrade(gradeId)
                .stream().map(this::toFeeItemDto).collect(Collectors.toList());
    }

    public FeeItemDto createFeeItem(CreateFeeItemRequest req) {
        if (feeItemRepository.findByCodeAndIsDeleted(req.getCode().trim(), 0).isPresent()) {
            throw new BadRequestException("កូដថ្លៃសិក្សា '" + req.getCode() + "' មានក្នុងប្រព័ន្ធរួចហើយ!");
        }

        FeeItem item = new FeeItem();
        item.setCode(req.getCode().trim().toUpperCase());
        item.setNameKm(req.getNameKm().trim());
        item.setNameEn(req.getNameEn());
        item.setFeeType(req.getFeeType().trim().toUpperCase());
        item.setAmount(req.getAmount());
        item.setCurrency(req.getCurrency() != null ? req.getCurrency().trim().toUpperCase() : "USD");
        item.setFrequency(req.getFrequency() != null ? req.getFrequency().trim().toUpperCase() : "MONTHLY");
        item.setIsActive(req.getIsActive() != null ? req.getIsActive() : 1);

        if (req.getGradeId() != null) {
            Grade grade = gradeRepository.findByIdAndIsDeleted(req.getGradeId(), 0)
                    .orElseThrow(() -> new ResourceNotFoundException("រកមិនឃើញកម្រិតថ្នាក់ ID " + req.getGradeId()));
            item.setGrade(grade);
        }

        item = feeItemRepository.save(item);
        return toFeeItemDto(item);
    }

    public FeeItemDto updateFeeItem(Long id, CreateFeeItemRequest req) {
        FeeItem item = feeItemRepository.findById(id)
                .filter(f -> f.getIsDeleted() == 0)
                .orElseThrow(() -> new ResourceNotFoundException("រកមិនឃើញថ្លៃសិក្សា ID " + id));

        if (!item.getCode().equalsIgnoreCase(req.getCode().trim())) {
            feeItemRepository.findByCodeAndIsDeleted(req.getCode().trim(), 0).ifPresent(existing -> {
                if (!existing.getId().equals(id)) {
                    throw new BadRequestException("កូដថ្លៃសិក្សា '" + req.getCode() + "' មានរួចហើយ!");
                }
            });
            item.setCode(req.getCode().trim().toUpperCase());
        }

        item.setNameKm(req.getNameKm().trim());
        item.setNameEn(req.getNameEn());
        item.setFeeType(req.getFeeType().trim().toUpperCase());
        item.setAmount(req.getAmount());
        item.setCurrency(req.getCurrency() != null ? req.getCurrency().trim().toUpperCase() : "USD");
        item.setFrequency(req.getFrequency() != null ? req.getFrequency().trim().toUpperCase() : "MONTHLY");
        item.setIsActive(req.getIsActive() != null ? req.getIsActive() : 1);

        if (req.getGradeId() != null) {
            Grade grade = gradeRepository.findByIdAndIsDeleted(req.getGradeId(), 0)
                    .orElseThrow(() -> new ResourceNotFoundException("រកមិនឃើញកម្រិតថ្នាក់ ID " + req.getGradeId()));
            item.setGrade(grade);
        } else {
            item.setGrade(null);
        }

        item = feeItemRepository.save(item);
        return toFeeItemDto(item);
    }

    public void deleteFeeItem(Long id) {
        FeeItem item = feeItemRepository.findById(id)
                .filter(f -> f.getIsDeleted() == 0)
                .orElseThrow(() -> new ResourceNotFoundException("រកមិនឃើញថ្លៃសិក្សា ID " + id));
        item.setIsDeleted(1);
        feeItemRepository.save(item);
    }

    // ==========================================
    // ច្បាប់បញ្ចុះតម្លៃ (Discount Rules)
    // ==========================================

    @Transactional(readOnly = true)
    public List<DiscountRuleDto> getAllDiscountRules(Boolean activeOnly) {
        List<DiscountRule> rules = Boolean.TRUE.equals(activeOnly)
                ? discountRuleRepository.findByIsDeletedAndIsActiveOrderByCodeAsc(0, 1)
                : discountRuleRepository.findByIsDeletedOrderByCodeAsc(0);
        return rules.stream().map(this::toDiscountRuleDto).collect(Collectors.toList());
    }

    public DiscountRuleDto createDiscountRule(CreateDiscountRuleRequest req) {
        if (discountRuleRepository.findByCodeAndIsDeleted(req.getCode().trim(), 0).isPresent()) {
            throw new BadRequestException("កូដបញ្ចុះតម្លៃ '" + req.getCode() + "' មានក្នុងប្រព័ន្ធរួចហើយ!");
        }

        DiscountRule rule = new DiscountRule();
        rule.setCode(req.getCode().trim().toUpperCase());
        rule.setName(req.getName().trim());
        rule.setDiscountType(req.getDiscountType().trim().toUpperCase());
        rule.setDiscountValue(req.getDiscountValue());
        rule.setCurrency(req.getCurrency() != null ? req.getCurrency().trim().toUpperCase() : "USD");
        rule.setDescription(req.getDescription());
        rule.setIsActive(req.getIsActive() != null ? req.getIsActive() : 1);

        rule = discountRuleRepository.save(rule);
        return toDiscountRuleDto(rule);
    }

    public DiscountRuleDto updateDiscountRule(Long id, CreateDiscountRuleRequest req) {
        DiscountRule rule = discountRuleRepository.findById(id)
                .filter(r -> r.getIsDeleted() == 0)
                .orElseThrow(() -> new ResourceNotFoundException("រកមិនឃើញច្បាប់បញ្ចុះតម្លៃ ID " + id));

        if (!rule.getCode().equalsIgnoreCase(req.getCode().trim())) {
            discountRuleRepository.findByCodeAndIsDeleted(req.getCode().trim(), 0).ifPresent(existing -> {
                if (!existing.getId().equals(id)) {
                    throw new BadRequestException("កូដបញ្ចុះតម្លៃ '" + req.getCode() + "' មានរួចហើយ!");
                }
            });
            rule.setCode(req.getCode().trim().toUpperCase());
        }

        rule.setName(req.getName().trim());
        rule.setDiscountType(req.getDiscountType().trim().toUpperCase());
        rule.setDiscountValue(req.getDiscountValue());
        rule.setCurrency(req.getCurrency() != null ? req.getCurrency().trim().toUpperCase() : "USD");
        rule.setDescription(req.getDescription());
        rule.setIsActive(req.getIsActive() != null ? req.getIsActive() : 1);

        rule = discountRuleRepository.save(rule);
        return toDiscountRuleDto(rule);
    }

    public void deleteDiscountRule(Long id) {
        DiscountRule rule = discountRuleRepository.findById(id)
                .filter(r -> r.getIsDeleted() == 0)
                .orElseThrow(() -> new ResourceNotFoundException("រកមិនឃើញច្បាប់បញ្ចុះតម្លៃ ID " + id));
        rule.setIsDeleted(1);
        discountRuleRepository.save(rule);
    }

    // Helper Mappings
    public FeeItemDto toFeeItemDto(FeeItem f) {
        FeeItemDto dto = new FeeItemDto();
        dto.setId(f.getId());
        dto.setCode(f.getCode());
        dto.setNameKm(f.getNameKm());
        dto.setNameEn(f.getNameEn());
        dto.setFeeType(f.getFeeType());
        dto.setAmount(f.getAmount());
        dto.setCurrency(f.getCurrency());
        if (f.getGrade() != null) {
            dto.setGradeId(f.getGrade().getId());
            dto.setGradeName(f.getGrade().getNameKm());
        }
        dto.setFrequency(f.getFrequency());
        dto.setIsActive(f.getIsActive());
        return dto;
    }

    public DiscountRuleDto toDiscountRuleDto(DiscountRule r) {
        DiscountRuleDto dto = new DiscountRuleDto();
        dto.setId(r.getId());
        dto.setCode(r.getCode());
        dto.setName(r.getName());
        dto.setDiscountType(r.getDiscountType());
        dto.setDiscountValue(r.getDiscountValue());
        dto.setCurrency(r.getCurrency());
        dto.setDescription(r.getDescription());
        dto.setIsActive(r.getIsActive());
        return dto;
    }
}
