package com.school.pos;

import com.school.common.audit.AuditLogService;
import com.school.common.exception.BadRequestException;
import com.school.institution.schoolinfo.SchoolInfoRepository;
import com.school.inventory.Item;
import com.school.inventory.ItemRepository;
import com.school.inventory.StockMovement;
import com.school.inventory.StockMovementRepository;
import com.school.pos.dto.CreatePosSaleLineRequest;
import com.school.pos.dto.CreatePosSaleRequest;
import com.school.pos.dto.PosSaleDto;
import com.school.pos.dto.VoidSaleRequest;
import com.school.student.StudentRepository;
import com.school.user.SysUser;
import com.school.user.SysUserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PosServiceTest {

    @Mock
    private PosSaleRepository posSaleRepository;
    @Mock
    private PosSaleLineRepository posSaleLineRepository;
    @Mock
    private ItemRepository itemRepository;
    @Mock
    private StockMovementRepository stockMovementRepository;
    @Mock
    private CashShiftRepository shiftRepository;
    @Mock
    private SysUserRepository userRepository;
    @Mock
    private StudentRepository studentRepository;
    @Mock
    private SchoolInfoRepository schoolInfoRepository;
    @Mock
    private AuditLogService auditLogService;

    private PosService posService;

    @BeforeEach
    void setUp() {
        posService = new PosService(
                posSaleRepository,
                posSaleLineRepository,
                itemRepository,
                stockMovementRepository,
                shiftRepository,
                userRepository,
                studentRepository,
                schoolInfoRepository,
                auditLogService
        );
    }

    @Test
    @DisplayName("លក់ទំនិញ → ស្តុកថយដោយស្វ័យប្រវត្តិក្នង Transaction តែមួយ")
    void createSale_success_deductsStock() {
        SysUser cashier = new SysUser();
        cashier.setUsername("cashier");
        cashier.setFullNameKh("កែវ សុខា");
        when(userRepository.findById(1L)).thenReturn(Optional.of(cashier));

        Item item = new Item();
        item.setSku("SKU-UNI-001");
        item.setNameKm("ឯកសណ្ឋានសិស្ស");
        item.setPrice(new BigDecimal("15.00"));
        item.setStockQty(20);
        item.setUnit("កំប្លេ");
        when(itemRepository.findById(10L)).thenReturn(Optional.of(item));

        when(posSaleRepository.getNextSaleSeq()).thenReturn(1L);
        when(posSaleRepository.save(any(PosSale.class))).thenAnswer(inv -> {
            PosSale s = inv.getArgument(0);
            return s;
        });

        CreatePosSaleRequest req = new CreatePosSaleRequest();
        req.setPaymentMethod("CASH");
        req.setPaid(new BigDecimal("30.00"));

        CreatePosSaleLineRequest line = new CreatePosSaleLineRequest();
        line.setItemId(10L);
        line.setQty(2); // Buy 2 uniforms
        req.setItems(List.of(line));

        PosSaleDto result = posService.createSale(req, 1L, 1L);

        assertNotNull(result);
        assertEquals("COMPLETED", result.getSaleStatus());
        assertEquals(new BigDecimal("30.00"), result.getTotal());
        assertEquals(new BigDecimal("0.00"), result.getChangeAmount());

        // Verify stock deducted from 20 to 18
        assertEquals(18, item.getStockQty());
        verify(itemRepository).save(item);

        // Verify stock movement recorded
        verify(stockMovementRepository).save(any(StockMovement.class));
    }

    @Test
    @DisplayName("លក់លើសស្តុក → ត្រូវបដិសេធ (BadRequestException)")
    void createSale_insufficientStock_throwsBadRequest() {
        SysUser cashier = new SysUser();
        cashier.setUsername("cashier");
        when(userRepository.findById(1L)).thenReturn(Optional.of(cashier));

        Item item = new Item();
        item.setSku("SKU-PEN-001");
        item.setNameKm("ប៊ិចសរសេរ");
        item.setPrice(new BigDecimal("3.00"));
        item.setStockQty(3); // Only 3 in stock
        item.setUnit("ប្រអប់");
        when(itemRepository.findById(12L)).thenReturn(Optional.of(item));

        when(posSaleRepository.getNextSaleSeq()).thenReturn(2L);

        CreatePosSaleRequest req = new CreatePosSaleRequest();
        CreatePosSaleLineRequest line = new CreatePosSaleLineRequest();
        line.setItemId(12L);
        line.setQty(5); // Requesting 5 > 3
        req.setItems(List.of(line));
        req.setPaid(new BigDecimal("15.00"));

        BadRequestException ex = assertThrows(BadRequestException.class, () ->
                posService.createSale(req, 1L, 1L)
        );

        assertTrue(ex.getMessage().contains("មិនគ្រប់គ្រាន់ទេ"));
        // Stock should not be modified
        assertEquals(3, item.getStockQty());
        verify(posSaleRepository, never()).save(any(PosSale.class));
    }

    @Test
    @DisplayName("Void ការលក់ → ស្តុកត្រឡប់មកវិញ និងកត់ត្រាចូល Audit Log")
    void voidSale_success_restoresStockAndAudit() {
        Item item = new Item();
        item.setSku("SKU-UNI-001");
        item.setNameKm("ឯកសណ្ឋានសិស្ស");
        item.setStockQty(18); // Current stock before void

        PosSale sale = new PosSale();
        sale.setId(100L);
        sale.setSaleNo("POS-20261125-0001");
        sale.setSaleStatus("COMPLETED");
        sale.setTotal(new BigDecimal("30.00"));
        sale.setPaymentMethod("CASH");
        sale.setBranchId(1L);

        PosSaleLine line = new PosSaleLine();
        line.setItem(item);
        line.setItemName(item.getNameKm());
        line.setQty(2);
        line.setTotal(new BigDecimal("30.00"));

        sale.setLines(new ArrayList<>(List.of(line)));

        when(posSaleRepository.findById(100L)).thenReturn(Optional.of(sale));
        when(posSaleRepository.save(any(PosSale.class))).thenAnswer(inv -> inv.getArgument(0));

        VoidSaleRequest voidReq = new VoidSaleRequest();
        voidReq.setReason("អតិថិជនសុំប្តូរទំហំអាវ និងសុំលុបវិក្កយបត្រ");

        PosSaleDto result = posService.voidSale(100L, voidReq, 1L, "developer");

        assertNotNull(result);
        assertEquals("VOIDED", result.getSaleStatus());
        assertEquals("អតិថិជនសុំប្តូរទំហំអាវ និងសុំលុបវិក្កយបត្រ", result.getVoidReason());

        // Verify stock restored from 18 to 20
        assertEquals(20, item.getStockQty());
        verify(itemRepository).save(item);

        // Verify VOID stock movement saved
        verify(stockMovementRepository).save(any(StockMovement.class));

        // Verify audit log recorded
        verify(auditLogService).record(
                eq("VOID_SALE"),
                eq("POS_SALE"),
                eq("100"),
                any(),
                eq("COMPLETED"),
                eq("VOIDED"),
                eq("developer"),
                any(),
                eq(1L)
        );
    }
}
