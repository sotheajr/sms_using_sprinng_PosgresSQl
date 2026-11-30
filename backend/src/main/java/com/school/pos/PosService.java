package com.school.pos;

import com.school.common.audit.AuditLogService;
import com.school.common.exception.BadRequestException;
import com.school.common.exception.ResourceNotFoundException;
import com.school.institution.schoolinfo.SchoolInfo;
import com.school.institution.schoolinfo.SchoolInfoRepository;
import com.school.inventory.Item;
import com.school.inventory.ItemRepository;
import com.school.inventory.StockMovement;
import com.school.inventory.StockMovementRepository;
import com.school.pos.dto.*;
import com.school.student.Student;
import com.school.student.StudentRepository;
import com.school.user.SysUser;
import com.school.user.SysUserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class PosService {

    private final PosSaleRepository posSaleRepository;
    private final PosSaleLineRepository posSaleLineRepository;
    private final ItemRepository itemRepository;
    private final StockMovementRepository stockMovementRepository;
    private final CashShiftRepository shiftRepository;
    private final SysUserRepository userRepository;
    private final StudentRepository studentRepository;
    private final SchoolInfoRepository schoolInfoRepository;
    private final AuditLogService auditLogService;

    public PosService(PosSaleRepository posSaleRepository,
                      PosSaleLineRepository posSaleLineRepository,
                      ItemRepository itemRepository,
                      StockMovementRepository stockMovementRepository,
                      CashShiftRepository shiftRepository,
                      SysUserRepository userRepository,
                      StudentRepository studentRepository,
                      SchoolInfoRepository schoolInfoRepository,
                      AuditLogService auditLogService) {
        this.posSaleRepository = posSaleRepository;
        this.posSaleLineRepository = posSaleLineRepository;
        this.itemRepository = itemRepository;
        this.stockMovementRepository = stockMovementRepository;
        this.shiftRepository = shiftRepository;
        this.userRepository = userRepository;
        this.studentRepository = studentRepository;
        this.schoolInfoRepository = schoolInfoRepository;
        this.auditLogService = auditLogService;
    }

    // ==========================================
    // 1. បង្កើតការលក់ POS (CREATE SALE - ONE TRANSACTION)
    // ==========================================
    @Transactional
    public PosSaleDto createSale(CreatePosSaleRequest req, Long cashierId, Long branchId) {
        Long bId = branchId != null ? branchId : 1L;

        SysUser cashier = userRepository.findById(cashierId)
                .orElseThrow(() -> new ResourceNotFoundException("រកមិនឃើញគណនីអ្នកគិតលុយ ID: " + cashierId));

        CashShift shift = null;
        if (req.getShiftId() != null) {
            shift = shiftRepository.findById(req.getShiftId()).orElse(null);
        } else {
            // Auto-detect open shift for this cashier
            shift = shiftRepository.findCurrentOpenShiftByCashier(cashierId).orElse(null);
        }

        Student student = null;
        if (req.getStudentId() != null) {
            student = studentRepository.findById(req.getStudentId()).orElse(null);
        }

        // Generate sequential Sale No: POS-YYYYMMDD-XXXX
        Long seqVal = posSaleRepository.getNextSaleSeq();
        String dateStr = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        String saleNo = String.format("POS-%s-%04d", dateStr, seqVal % 10000 == 0 ? 10000 : seqVal % 10000);

        PosSale sale = new PosSale();
        sale.setSaleNo(saleNo);
        sale.setCashier(cashier);
        sale.setShift(shift);
        sale.setStudent(student);
        sale.setPaymentMethod(req.getPaymentMethod() != null ? req.getPaymentMethod().toUpperCase() : "CASH");
        sale.setSaleStatus("COMPLETED");
        sale.setNotes(req.getNotes());
        sale.setBranchId(bId);

        BigDecimal subtotal = BigDecimal.ZERO;
        BigDecimal totalLineDiscount = BigDecimal.ZERO;

        // Process lines and deduct stock in ONE transaction
        for (CreatePosSaleLineRequest lineReq : req.getItems()) {
            Item item = itemRepository.findById(lineReq.getItemId())
                    .filter(i -> i.getIsDeleted() == 0)
                    .orElseThrow(() -> new ResourceNotFoundException("រកមិនឃើញទំនិញ ID: " + lineReq.getItemId()));

            // Stock can NEVER go negative rule
            if (item.getStockQty() < lineReq.getQty()) {
                throw new BadRequestException("ស្តុកទំនិញ '" + item.getNameKm() + "' មិនគ្រប់គ្រាន់ទេ! (មានក្នុងស្តុក: "
                        + item.getStockQty() + " " + item.getUnit() + ", ត្រូវការ: " + lineReq.getQty() + ")");
            }

            // Deduct stock
            item.setStockQty(item.getStockQty() - lineReq.getQty());
            itemRepository.save(item);

            // Record stock movement (POS_SALE)
            StockMovement sm = new StockMovement();
            sm.setItem(item);
            sm.setMovementType("POS_SALE");
            sm.setQty(lineReq.getQty());
            sm.setRefNo(saleNo);
            sm.setMovedAt(LocalDateTime.now());
            sm.setMovedBy(cashier.getUsername());
            sm.setNote("លក់ទំនិញតាម POS វិក្កយបត្រ " + saleNo);
            sm.setBranchId(bId);
            stockMovementRepository.save(sm);

            BigDecimal linePrice = item.getPrice();
            BigDecimal lineQty = BigDecimal.valueOf(lineReq.getQty());
            BigDecimal lineSubtotal = linePrice.multiply(lineQty);
            BigDecimal lineDiscount = lineReq.getDiscount() != null ? lineReq.getDiscount() : BigDecimal.ZERO;
            BigDecimal lineTotal = lineSubtotal.subtract(lineDiscount);
            if (lineTotal.compareTo(BigDecimal.ZERO) < 0) {
                lineTotal = BigDecimal.ZERO;
            }

            PosSaleLine line = new PosSaleLine();
            line.setItem(item);
            line.setItemName(item.getNameKm());
            line.setUnitPrice(linePrice);
            line.setQty(lineReq.getQty());
            line.setSubtotal(lineSubtotal);
            line.setDiscount(lineDiscount);
            line.setTotal(lineTotal);
            line.setBranchId(bId);

            sale.addLine(line);

            subtotal = subtotal.add(lineSubtotal);
            totalLineDiscount = totalLineDiscount.add(lineDiscount);
        }

        BigDecimal extraDiscount = req.getDiscount() != null ? req.getDiscount() : BigDecimal.ZERO;
        BigDecimal totalDiscount = totalLineDiscount.add(extraDiscount);
        BigDecimal totalAmount = subtotal.subtract(totalDiscount);
        if (totalAmount.compareTo(BigDecimal.ZERO) < 0) {
            totalAmount = BigDecimal.ZERO;
        }

        BigDecimal paid = req.getPaid() != null ? req.getPaid() : totalAmount;
        if (paid.compareTo(totalAmount) < 0) {
            throw new BadRequestException("ចំនួនទឹកប្រាក់បង់ ($" + paid + ") មិនគ្រប់គ្រាន់នឹងតម្លៃសរុប ($" + totalAmount + ") ឡើយ!");
        }
        BigDecimal change = paid.subtract(totalAmount);

        sale.setSubtotal(subtotal);
        sale.setDiscount(totalDiscount);
        sale.setTotal(totalAmount);
        sale.setPaid(paid);
        sale.setChangeAmount(change);

        PosSale savedSale = posSaleRepository.save(sale);

        // Update shift cash sales if CASH
        if (shift != null && "CASH".equalsIgnoreCase(savedSale.getPaymentMethod())) {
            BigDecimal currentCashSales = shift.getCashSales() != null ? shift.getCashSales() : BigDecimal.ZERO;
            shift.setCashSales(currentCashSales.add(totalAmount));
            shiftRepository.save(shift);
        }

        return toDto(savedSale);
    }

    // ==========================================
    // 2. VOID SALE & RESTORE STOCK & AUDIT LOG
    // ==========================================
    @Transactional
    public PosSaleDto voidSale(Long saleId, VoidSaleRequest req, Long currentUserId, String currentUsername) {
        PosSale sale = posSaleRepository.findById(saleId)
                .filter(s -> s.getIsDeleted() == 0)
                .orElseThrow(() -> new ResourceNotFoundException("រកមិនឃើញវិក្កយបត្រលក់ ID: " + saleId));

        if ("VOIDED".equalsIgnoreCase(sale.getSaleStatus())) {
            throw new BadRequestException("វិក្កយបត្រ " + sale.getSaleNo() + " ត្រូវបានលុបចោល (Void) រួចហើយ!");
        }

        sale.setSaleStatus("VOIDED");
        sale.setVoidReason(req.getReason().trim());
        sale.setVoidedBy(currentUserId);
        sale.setVoidedAt(LocalDateTime.now());

        // Restore stock for all items in the sale
        for (PosSaleLine line : sale.getLines()) {
            Item item = line.getItem();
            item.setStockQty(item.getStockQty() + line.getQty());
            itemRepository.save(item);

            // Record stock movement (VOID)
            StockMovement sm = new StockMovement();
            sm.setItem(item);
            sm.setMovementType("VOID");
            sm.setQty(line.getQty());
            sm.setRefNo(sale.getSaleNo());
            sm.setMovedAt(LocalDateTime.now());
            sm.setMovedBy(currentUsername != null ? currentUsername : "SYSTEM");
            sm.setNote("សងស្តុកត្រឡប់វិញពីការ Void វិក្កយបត្រ " + sale.getSaleNo() + " (មូលហេតុ: " + req.getReason() + ")");
            sm.setBranchId(sale.getBranchId());
            stockMovementRepository.save(sm);
        }

        PosSale updated = posSaleRepository.save(sale);

        // Adjust shift cash sales if shift is still open and payment was CASH
        if (sale.getShift() != null && "OPEN".equalsIgnoreCase(sale.getShift().getShiftStatus())
                && "CASH".equalsIgnoreCase(sale.getPaymentMethod())) {
            CashShift shift = sale.getShift();
            BigDecimal newCashSales = shift.getCashSales().subtract(sale.getTotal());
            if (newCashSales.compareTo(BigDecimal.ZERO) < 0) newCashSales = BigDecimal.ZERO;
            shift.setCashSales(newCashSales);
            shiftRepository.save(shift);
        }

        // Record Audit Log entry
        auditLogService.record(
                "VOID_SALE",
                "POS_SALE",
                sale.getId() != null ? sale.getId().toString() : saleId.toString(),
                "លុបចោលវិក្កយបត្រលក់ " + sale.getSaleNo() + " (ទឹកប្រាក់ $" + sale.getTotal() + ") និងសងស្តុកត្រឡប់មកវិញ",
                "COMPLETED",
                "VOIDED",
                currentUsername != null ? currentUsername : "SYSTEM",
                "127.0.0.1",
                sale.getBranchId()
        );

        return toDto(updated);
    }

    // ==========================================
    // 3. READ QUERIES & RECEIPT
    // ==========================================
    @Transactional(readOnly = true)
    public List<PosSaleDto> getAllSales(Long branchId) {
        Long bId = branchId != null ? branchId : 1L;
        return posSaleRepository.findByBranchIdAndIsDeletedOrderByCreatedAtDesc(bId, 0)
                .stream().map(this::toDto).collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public PosSaleDto getSaleById(Long id) {
        PosSale sale = posSaleRepository.findById(id)
                .filter(s -> s.getIsDeleted() == 0)
                .orElseThrow(() -> new ResourceNotFoundException("រកមិនឃើញវិក្កយបត្រលក់ ID: " + id));
        return toDto(sale);
    }

    @Transactional(readOnly = true)
    public PosReceiptDto getReceipt(Long id) {
        PosSale sale = posSaleRepository.findById(id)
                .filter(s -> s.getIsDeleted() == 0)
                .orElseThrow(() -> new ResourceNotFoundException("រកមិនឃើញវិក្កយបត្រលក់ ID: " + id));

        SchoolInfo info = schoolInfoRepository.findFirstByIsDeletedOrderByIdAsc(0).orElse(null);

        PosReceiptDto receipt = new PosReceiptDto();
        receipt.setSchoolNameKm(info != null ? info.getNameKm() : "សាលារៀន ជំនាន់ថ្មី");
        receipt.setSchoolNameEn(info != null ? info.getNameEn() : "New Generation School");
        receipt.setSchoolAddress(info != null ? info.getAddress() : "រាជធានីភ្នំពេញ");
        receipt.setSchoolPhone(info != null ? info.getPhone() : "012 345 678");

        receipt.setSaleNo(sale.getSaleNo());
        receipt.setCashierName(sale.getCashier() != null ? sale.getCashier().getFullNameKh() : "អ្នកគិតលុយ");
        receipt.setStudentCode(sale.getStudent() != null ? sale.getStudent().getCode() : null);
        receipt.setStudentNameKm(sale.getStudent() != null ? sale.getStudent().getNameKm() : null);
        receipt.setSaleDate(sale.getCreatedAt());
        receipt.setPaymentMethod(sale.getPaymentMethod());

        receipt.setItems(sale.getLines().stream().map(this::toLineDto).collect(Collectors.toList()));
        receipt.setSubtotal(sale.getSubtotal());
        receipt.setDiscount(sale.getDiscount());
        receipt.setTotal(sale.getTotal());
        receipt.setPaid(sale.getPaid());
        receipt.setChangeAmount(sale.getChangeAmount());

        // Total in KHR @ 4100
        BigDecimal khrRate = new BigDecimal("4100.00");
        receipt.setTotalKhr(sale.getTotal().multiply(khrRate).setScale(0, RoundingMode.HALF_UP));

        return receipt;
    }

    // ==========================================
    // MAPPERS
    // ==========================================
    private PosSaleDto toDto(PosSale sale) {
        PosSaleDto dto = new PosSaleDto();
        dto.setId(sale.getId());
        dto.setSaleNo(sale.getSaleNo());
        dto.setCashierId(sale.getCashier() != null ? sale.getCashier().getId() : null);
        dto.setCashierName(sale.getCashier() != null ? sale.getCashier().getFullNameKh() : null);
        dto.setShiftId(sale.getShift() != null ? sale.getShift().getId() : null);
        dto.setStudentId(sale.getStudent() != null ? sale.getStudent().getId() : null);
        dto.setStudentCode(sale.getStudent() != null ? sale.getStudent().getCode() : null);
        dto.setStudentNameKm(sale.getStudent() != null ? sale.getStudent().getNameKm() : null);
        dto.setSubtotal(sale.getSubtotal());
        dto.setDiscount(sale.getDiscount());
        dto.setTotal(sale.getTotal());
        dto.setPaid(sale.getPaid());
        dto.setChangeAmount(sale.getChangeAmount());
        dto.setPaymentMethod(sale.getPaymentMethod());
        dto.setSaleStatus(sale.getSaleStatus());
        dto.setVoidReason(sale.getVoidReason());
        dto.setCreatedAt(sale.getCreatedAt());
        dto.setNotes(sale.getNotes());
        dto.setLines(sale.getLines().stream().map(this::toLineDto).collect(Collectors.toList()));
        return dto;
    }

    private PosSaleLineDto toLineDto(PosSaleLine line) {
        PosSaleLineDto dto = new PosSaleLineDto();
        dto.setId(line.getId());
        dto.setItemId(line.getItem() != null ? line.getItem().getId() : null);
        dto.setItemSku(line.getItem() != null ? line.getItem().getSku() : null);
        dto.setItemName(line.getItemName());
        dto.setUnitPrice(line.getUnitPrice());
        dto.setQty(line.getQty());
        dto.setSubtotal(line.getSubtotal());
        dto.setDiscount(line.getDiscount());
        dto.setTotal(line.getTotal());
        return dto;
    }
}
