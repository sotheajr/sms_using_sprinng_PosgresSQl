package com.school.finance;

import com.school.common.exception.BadRequestException;
import com.school.finance.dto.CreateFeeItemRequest;
import com.school.finance.dto.ExchangeRateDto;
import com.school.finance.dto.FeeItemDto;
import com.school.institution.level.GradeRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class FeeServiceTest {

    @Mock
    private ExchangeRateRepository exchangeRateRepository;
    @Mock
    private FeeItemRepository feeItemRepository;
    @Mock
    private DiscountRuleRepository discountRuleRepository;
    @Mock
    private GradeRepository gradeRepository;

    private FeeService feeService;

    @BeforeEach
    void setUp() {
        feeService = new FeeService(exchangeRateRepository, feeItemRepository, discountRuleRepository, gradeRepository);
    }

    @Test
    @DisplayName("បង្កើតថ្លៃសិក្សាថ្មីជោគជ័យ")
    void testCreateFeeItem_Success() {
        CreateFeeItemRequest req = new CreateFeeItemRequest();
        req.setCode("FEE-TUI-G8");
        req.setNameKm("ថ្លៃសិក្សាថ្នាក់ទី ៨");
        req.setFeeType("TUITION");
        req.setAmount(new BigDecimal("65.00"));
        req.setCurrency("USD");
        req.setFrequency("MONTHLY");

        when(feeItemRepository.findByCodeAndIsDeleted("FEE-TUI-G8", 0)).thenReturn(Optional.empty());
        when(feeItemRepository.save(any(FeeItem.class))).thenAnswer(invocation -> {
            FeeItem f = invocation.getArgument(0);
            f.setId(101L);
            return f;
        });

        FeeItemDto created = feeService.createFeeItem(req);
        assertNotNull(created);
        assertEquals("FEE-TUI-G8", created.getCode());
        assertEquals(new BigDecimal("65.00"), created.getAmount());
    }

    @Test
    @DisplayName("បង្កើតថ្លៃសិក្សាកូដស្ទួន ត្រូវបដិសេធជាមួយសារខ្មែរ")
    void testCreateFeeItem_DuplicateCode_ThrowsException() {
        CreateFeeItemRequest req = new CreateFeeItemRequest();
        req.setCode("FEE-TUI-G7");
        req.setNameKm("ថ្លៃសិក្សាថ្នាក់ទី ៧");
        req.setFeeType("TUITION");
        req.setAmount(new BigDecimal("60.00"));

        FeeItem existing = new FeeItem();
        existing.setId(1L);
        existing.setCode("FEE-TUI-G7");
        when(feeItemRepository.findByCodeAndIsDeleted("FEE-TUI-G7", 0)).thenReturn(Optional.of(existing));

        BadRequestException ex = assertThrows(BadRequestException.class, () -> feeService.createFeeItem(req));
        assertTrue(ex.getMessage().contains("មានក្នុងប្រព័ន្ធរួចហើយ"));
    }

    @Test
    @DisplayName("កែប្រែអត្រាប្តូរប្រាក់ជោគជ័យ")
    void testUpdateExchangeRate_Success() {
        LocalDate today = LocalDate.now();
        when(exchangeRateRepository.findByRateDateAndIsDeleted(today, 0)).thenReturn(Optional.empty());
        when(exchangeRateRepository.save(any(ExchangeRate.class))).thenAnswer(inv -> {
            ExchangeRate r = inv.getArgument(0);
            r.setId(1L);
            return r;
        });

        ExchangeRateDto dto = feeService.updateExchangeRate(new BigDecimal("4120.00"));
        assertNotNull(dto);
        assertEquals(new BigDecimal("4120.00"), dto.getUsdToKhr());
    }
}
