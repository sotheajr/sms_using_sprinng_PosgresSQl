package com.school.pos;

import com.school.common.exception.BadRequestException;
import com.school.common.exception.ResourceNotFoundException;
import com.school.pos.dto.CashShiftDto;
import com.school.pos.dto.CloseCashShiftRequest;
import com.school.pos.dto.OpenCashShiftRequest;
import com.school.user.SysUser;
import com.school.user.SysUserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class CashShiftService {

    private final CashShiftRepository shiftRepository;
    private final PosSaleRepository posSaleRepository;
    private final SysUserRepository userRepository;

    public CashShiftService(CashShiftRepository shiftRepository,
                            PosSaleRepository posSaleRepository,
                            SysUserRepository userRepository) {
        this.shiftRepository = shiftRepository;
        this.posSaleRepository = posSaleRepository;
        this.userRepository = userRepository;
    }

    @Transactional(readOnly = true)
    public Optional<CashShiftDto> getCurrentOpenShift(Long cashierId) {
        return shiftRepository.findCurrentOpenShiftByCashier(cashierId)
                .map(this::toDto);
    }

    @Transactional(readOnly = true)
    public List<CashShiftDto> getAllShifts(Long branchId) {
        Long bId = branchId != null ? branchId : 1L;
        return shiftRepository.findByBranchIdAndIsDeletedOrderByOpenedAtDesc(bId, 0)
                .stream().map(this::toDto).collect(Collectors.toList());
    }

    @Transactional
    public CashShiftDto openShift(OpenCashShiftRequest req, Long cashierId, Long branchId) {
        Long bId = branchId != null ? branchId : 1L;

        // Check if cashier already has an open shift
        Optional<CashShift> existing = shiftRepository.findCurrentOpenShiftByCashier(cashierId);
        if (existing.isPresent()) {
            throw new BadRequestException("អ្នកមានវេនគិតលុយកំពុងដំណើរការរួចហើយ (Shift ID: " + existing.get().getId() + ")! សូមបិទវេនចាស់ជាមុនសិន។");
        }

        SysUser cashier = userRepository.findById(cashierId)
                .orElseThrow(() -> new ResourceNotFoundException("រកមិនឃើញគណនីអ្នកគិតលុយ ID: " + cashierId));

        CashShift shift = new CashShift();
        shift.setCashier(cashier);
        shift.setOpenedAt(LocalDateTime.now());
        shift.setOpeningCash(req.getOpeningCash() != null ? req.getOpeningCash() : BigDecimal.ZERO);
        shift.setCashSales(BigDecimal.ZERO);
        shift.setShiftStatus("OPEN");
        shift.setNote(req.getNote());
        shift.setBranchId(bId);

        return toDto(shiftRepository.save(shift));
    }

    @Transactional
    public CashShiftDto closeShift(Long shiftId, CloseCashShiftRequest req, Long cashierId) {
        CashShift shift = shiftRepository.findById(shiftId)
                .filter(s -> s.getIsDeleted() == 0)
                .orElseThrow(() -> new ResourceNotFoundException("រកមិនឃើញវេនគិតលុយ ID: " + shiftId));

        if (!"OPEN".equals(shift.getShiftStatus())) {
            throw new BadRequestException("វេនគិតលុយនេះត្រូវបានបិទរួចហើយ!");
        }

        // Calculate cash sales from completed sales linked to this shift
        List<PosSale> shiftSales = posSaleRepository.findByShiftId(shiftId);
        BigDecimal totalCashSales = shiftSales.stream()
                .filter(s -> "COMPLETED".equals(s.getSaleStatus()) && "CASH".equalsIgnoreCase(s.getPaymentMethod()))
                .map(s -> s.getTotal())
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal expectedCash = shift.getOpeningCash().add(totalCashSales);
        BigDecimal countedCash = req.getCountedCash();
        BigDecimal difference = countedCash.subtract(expectedCash);

        shift.setCashSales(totalCashSales);
        shift.setExpectedCash(expectedCash);
        shift.setCountedCash(countedCash);
        shift.setDifferenceAmount(difference);
        shift.setClosedAt(LocalDateTime.now());
        shift.setShiftStatus("CLOSED");
        if (req.getNote() != null && !req.getNote().trim().isEmpty()) {
            shift.setNote(req.getNote().trim());
        }

        return toDto(shiftRepository.save(shift));
    }

    public CashShiftDto toDto(CashShift shift) {
        CashShiftDto dto = new CashShiftDto();
        dto.setId(shift.getId());
        dto.setCashierId(shift.getCashier() != null ? shift.getCashier().getId() : null);
        dto.setCashierName(shift.getCashier() != null ? shift.getCashier().getFullNameKh() : null);
        dto.setOpenedAt(shift.getOpenedAt());
        dto.setOpeningCash(shift.getOpeningCash());
        dto.setClosedAt(shift.getClosedAt());
        dto.setCountedCash(shift.getCountedCash());
        dto.setExpectedCash(shift.getExpectedCash());
        dto.setCashSales(shift.getCashSales());
        dto.setDifferenceAmount(shift.getDifferenceAmount());
        dto.setShiftStatus(shift.getShiftStatus());
        dto.setNote(shift.getNote());
        return dto;
    }
}
