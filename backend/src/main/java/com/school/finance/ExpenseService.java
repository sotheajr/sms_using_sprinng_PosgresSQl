package com.school.finance;

import com.school.common.exception.ResourceNotFoundException;
import com.school.finance.dto.CreateExpenseRequest;
import com.school.finance.dto.ExpenseDto;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class ExpenseService {

    private final ExpenseRepository expenseRepository;

    public ExpenseService(ExpenseRepository expenseRepository) {
        this.expenseRepository = expenseRepository;
    }

    @Transactional(readOnly = true)
    public List<ExpenseDto> getAllExpenses(Long branchId) {
        Long bId = branchId != null ? branchId : 1L;
        return expenseRepository.findByBranchIdAndIsDeletedOrderByExpenseDateDesc(bId, 0)
                .stream().map(this::toDto).collect(Collectors.toList());
    }

    @Transactional
    public ExpenseDto createExpense(CreateExpenseRequest req, Long branchId, String username) {
        Long bId = branchId != null ? branchId : 1L;

        Long seqVal = expenseRepository.getNextExpenseSeq();
        String monthStr = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMM"));
        String expenseNo = String.format("EXP-%s-%04d", monthStr, seqVal % 10000 == 0 ? 10000 : seqVal % 10000);

        Expense exp = new Expense();
        exp.setExpenseNo(expenseNo);
        exp.setCategory(req.getCategory().toUpperCase());
        exp.setAmount(req.getAmount());
        exp.setCurrency(req.getCurrency() != null ? req.getCurrency() : "USD");
        exp.setExpenseDate(req.getExpenseDate());
        exp.setDescription(req.getDescription().trim());
        exp.setAttachment(req.getAttachment());
        exp.setApprovedBy(req.getApprovedBy() != null ? req.getApprovedBy().trim() : username);
        exp.setBranchId(bId);

        return toDto(expenseRepository.save(exp));
    }

    @Transactional
    public void deleteExpense(Long id) {
        Expense exp = expenseRepository.findById(id)
                .filter(e -> e.getIsDeleted() == 0)
                .orElseThrow(() -> new ResourceNotFoundException("រកមិនឃើញចំណាយ ID: " + id));
        exp.setIsDeleted(1);
        expenseRepository.save(exp);
    }

    public ExpenseDto toDto(Expense exp) {
        ExpenseDto dto = new ExpenseDto();
        dto.setId(exp.getId());
        dto.setExpenseNo(exp.getExpenseNo());
        dto.setCategory(exp.getCategory());
        dto.setCategoryNameKm(getCategoryKhmerName(exp.getCategory()));
        dto.setAmount(exp.getAmount());
        dto.setCurrency(exp.getCurrency());
        dto.setExpenseDate(exp.getExpenseDate());
        dto.setDescription(exp.getDescription());
        dto.setAttachment(exp.getAttachment());
        dto.setApprovedBy(exp.getApprovedBy());
        return dto;
    }

    public static String getCategoryKhmerName(String category) {
        if (category == null) return "ផ្សេងៗ";
        return switch (category.toUpperCase()) {
            case "UTILITY" -> "ទឹក ភ្លើង & អ៊ីនធឺណិត (Utility)";
            case "MAINTENANCE" -> "ជួសជុល & ថែទាំ (Maintenance)";
            case "OFFICE_SUPPLIES" -> "សម្ភារៈការិយាល័យ (Office Supplies)";
            case "SALARY" -> "ប្រាក់បៀវត្ស & ប្រាក់ឧបត្ថម្ភ (Salary)";
            case "EVENT" -> "កម្មវិធី & ពិធីបុណ្យសាលា (School Events)";
            case "TRANSPORT" -> "ប្រេងឥន្ធនៈ & យានយន្ត (Transport)";
            default -> "ចំណាយទូទៅផ្សេងៗ (Other)";
        };
    }
}
