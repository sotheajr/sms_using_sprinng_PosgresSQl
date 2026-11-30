package com.school.institution.academicyear;

import com.school.common.audit.AuditLogService;
import com.school.common.dto.PageResponse;
import com.school.common.exception.BadRequestException;
import com.school.common.exception.ResourceNotFoundException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

/**
 * សេវាកម្មគ្រប់គ្រងឆ្នាំសិក្សា និងឆមាសសិក្សា (Academic Year & Term Service)
 */
@Service
public class AcademicYearService {

    private final AcademicYearRepository academicYearRepository;
    private final TermRepository termRepository;
    private final AuditLogService auditLogService;

    public AcademicYearService(
            AcademicYearRepository academicYearRepository,
            TermRepository termRepository,
            AuditLogService auditLogService
    ) {
        this.academicYearRepository = academicYearRepository;
        this.termRepository = termRepository;
        this.auditLogService = auditLogService;
    }

    /**
     * ស្វែងរក និងទាញយកបញ្ជីឆ្នាំសិក្សាទាំងអស់
     */
    @Transactional(readOnly = true)
    public PageResponse<AcademicYearDto> searchAcademicYears(
            String keyword,
            int page,
            int size,
            String sortBy,
            String sortDir
    ) {
        Sort.Direction direction = "desc".equalsIgnoreCase(sortDir) ? Sort.Direction.DESC : Sort.Direction.ASC;
        String sortProperty = (sortBy == null || sortBy.trim().isEmpty()) ? "startDate" : sortBy;
        Pageable pageable = PageRequest.of(page, size, Sort.by(direction, sortProperty));

        Page<AcademicYear> yearPage = academicYearRepository.searchAcademicYears(keyword, pageable);
        List<AcademicYearDto> dtoList = yearPage.getContent().stream()
                .map(AcademicYearDto::fromEntity)
                .toList();

        return PageResponse.of(dtoList, yearPage);
    }

    /**
     * ទាញយកឆ្នាំសិក្សាតាម ID
     */
    @Transactional(readOnly = true)
    public AcademicYearDto getAcademicYearById(Long id) {
        AcademicYear year = findYearOrThrow(id);
        return AcademicYearDto.fromEntity(year);
    }

    /**
     * ទាញយកឆ្នាំសិក្សាបច្ចុប្បន្ន (Current Academic Year)
     */
    @Transactional(readOnly = true)
    public AcademicYearDto getCurrentAcademicYear() {
        AcademicYear currentYear = academicYearRepository.findFirstByIsCurrentAndIsDeleted(1, 0)
                .orElseThrow(() -> new ResourceNotFoundException("មិនទាន់មានឆ្នាំសិក្សាបច្ចុប្បន្នកំពុងដំណើរការឡើយ"));
        return AcademicYearDto.fromEntity(currentYear);
    }

    /**
     * បង្កើតឆ្នាំសិក្សាថ្មី
     */
    @Transactional
    public AcademicYearDto createAcademicYear(CreateAcademicYearRequest request, String performedBy, String clientIp) {
        validateDateRange(request.startDate(), request.endDate(), "ឆ្នាំសិក្សា");

        boolean isCurrent = request.isCurrent() != null && request.isCurrent() == 1;
        if (isCurrent) {
            academicYearRepository.clearCurrentAcademicYear();
        }

        AcademicYear year = new AcademicYear();
        year.setName(request.name().trim());
        year.setStartDate(request.startDate());
        year.setEndDate(request.endDate());
        year.setIsCurrent(isCurrent ? 1 : 0);
        year.setCreatedBy(performedBy);
        year.setUpdatedBy(performedBy);

        AcademicYear saved = academicYearRepository.save(year);

        auditLogService.record(
                "CREATE_ACADEMIC_YEAR",
                "ACADEMIC_YEAR",
                String.valueOf(saved.getId()),
                "បានបង្កើតឆ្នាំសិក្សាថ្មី៖ " + saved.getName() + " (" + saved.getStartDate() + " ដល់ " + saved.getEndDate() + ")",
                null,
                "Name: " + saved.getName() + ", Current: " + saved.getIsCurrent(),
                performedBy,
                clientIp,
                saved.getBranchId()
        );

        return AcademicYearDto.fromEntity(saved);
    }

    /**
     * កែប្រែឆ្នាំសិក្សា
     */
    @Transactional
    public AcademicYearDto updateAcademicYear(Long id, UpdateAcademicYearRequest request, String performedBy, String clientIp) {
        AcademicYear year = findYearOrThrow(id);
        validateDateRange(request.startDate(), request.endDate(), "ឆ្នាំសិក្សា");

        // ត្រួតពិនិត្យប្រសិនបើមានឆមាសដែលធ្លាក់ចេញក្រៅចន្លោះកាលបរិច្ឆេទថ្មី
        List<Term> existingTerms = termRepository.findAllByAcademicYearIdAndIsDeletedOrderByTermOrderAsc(id, 0);
        for (Term term : existingTerms) {
            if (term.getStartDate().isBefore(request.startDate()) || term.getEndDate().isAfter(request.endDate())) {
                throw new BadRequestException("មិនអាចកែប្រែកាលបរិច្ឆេទឆ្នាំសិក្សាបានទេ ព្រោះមានឆមាស '" +
                        term.getName() + "' (" + term.getStartDate() + " ដល់ " + term.getEndDate() +
                        ") ស្ថិតនៅក្រៅចន្លោះកាលបរិច្ឆេទថ្មីនៃឆ្នាំសិក្សា (" + request.startDate() + " ដល់ " + request.endDate() + ")");
            }
        }

        boolean willBeCurrent = request.isCurrent() != null && request.isCurrent() == 1;
        if (willBeCurrent && year.getIsCurrent() == 0) {
            academicYearRepository.clearCurrentAcademicYear();
        }

        String oldDetails = "Name: " + year.getName() + ", Range: " + year.getStartDate() + " -> " + year.getEndDate() + ", Current: " + year.getIsCurrent();

        year.setName(request.name().trim());
        year.setStartDate(request.startDate());
        year.setEndDate(request.endDate());
        if (request.isCurrent() != null) {
            year.setIsCurrent(request.isCurrent());
        }
        year.setUpdatedBy(performedBy);

        AcademicYear saved = academicYearRepository.save(year);
        String newDetails = "Name: " + saved.getName() + ", Range: " + saved.getStartDate() + " -> " + saved.getEndDate() + ", Current: " + saved.getIsCurrent();

        auditLogService.record(
                "UPDATE_ACADEMIC_YEAR",
                "ACADEMIC_YEAR",
                String.valueOf(saved.getId()),
                "បានកែប្រែឆ្នាំសិក្សា៖ " + saved.getName(),
                oldDetails,
                newDetails,
                performedBy,
                clientIp,
                saved.getBranchId()
        );

        return AcademicYearDto.fromEntity(saved);
    }

    /**
     * កំណត់ជាឆ្នាំសិក្សាបច្ចុប្បន្ន (Set As Current Academic Year)
     */
    @Transactional
    public AcademicYearDto setCurrentAcademicYear(Long id, String performedBy, String clientIp) {
        AcademicYear year = findYearOrThrow(id);

        if (year.getIsCurrent() == 1) {
            return AcademicYearDto.fromEntity(year);
        }

        academicYearRepository.clearCurrentAcademicYear();
        year.setIsCurrent(1);
        year.setUpdatedBy(performedBy);
        AcademicYear saved = academicYearRepository.save(year);

        auditLogService.record(
                "SET_CURRENT_ACADEMIC_YEAR",
                "ACADEMIC_YEAR",
                String.valueOf(saved.getId()),
                "បានកំណត់ឆ្នាំសិក្សា '" + saved.getName() + "' ជាឆ្នាំសិក្សាបច្ចុប្បន្នកំពុងដំណើរការ",
                null,
                "is_current: 1",
                performedBy,
                clientIp,
                saved.getBranchId()
        );

        return AcademicYearDto.fromEntity(saved);
    }

    /**
     * លុបឆ្នាំសិក្សា (Soft Delete)
     */
    @Transactional
    public void deleteAcademicYear(Long id, String performedBy, String clientIp) {
        AcademicYear year = findYearOrThrow(id);

        if (year.getIsCurrent() == 1) {
            throw new BadRequestException("មិនអាចលុបឆ្នាំសិក្សាដែលកំពុងដំណើរការបច្ចុប្បន្ន (Current Year) បានឡើយ");
        }

        year.setIsDeleted(1);
        year.setUpdatedBy(performedBy);

        // Soft delete ឆមាសទាំងអស់របស់ឆ្នាំសិក្សានេះ
        List<Term> terms = termRepository.findAllByAcademicYearIdAndIsDeletedOrderByTermOrderAsc(id, 0);
        for (Term t : terms) {
            t.setIsDeleted(1);
            t.setUpdatedBy(performedBy);
        }
        termRepository.saveAll(terms);
        academicYearRepository.save(year);

        auditLogService.record(
                "DELETE_ACADEMIC_YEAR",
                "ACADEMIC_YEAR",
                String.valueOf(year.getId()),
                "បានលុបឆ្នាំសិក្សា៖ " + year.getName(),
                "Name: " + year.getName(),
                "DELETED",
                performedBy,
                clientIp,
                year.getBranchId()
        );
    }

    // =========================================================================
    // ផ្នែកគ្រប់គ្រងឆមាសសិក្សា (TERM MANAGEMENT)
    // =========================================================================

    /**
     * ទាញយកបញ្ជីឆមាសនៃឆ្នាំសិក្សាមួយ
     */
    @Transactional(readOnly = true)
    public List<TermDto> getTermsByAcademicYear(Long yearId) {
        findYearOrThrow(yearId);
        return termRepository.findAllByAcademicYearIdAndIsDeletedOrderByTermOrderAsc(yearId, 0).stream()
                .map(TermDto::fromEntity)
                .toList();
    }

    /**
     * បង្កើតឆមាសសិក្សាថ្មី
     */
    @Transactional
    public TermDto createTerm(Long yearId, CreateTermRequest request, String performedBy, String clientIp) {
        AcademicYear year = findYearOrThrow(yearId);
        validateDateRange(request.startDate(), request.endDate(), "ឆមាសសិក្សា");
        validateTermInsideYear(year, request.startDate(), request.endDate());
        validateTermNoOverlap(yearId, null, request.startDate(), request.endDate());

        Term term = new Term();
        term.setAcademicYear(year);
        term.setName(request.name().trim());
        term.setStartDate(request.startDate());
        term.setEndDate(request.endDate());
        term.setTermOrder(request.termOrder() != null ? request.termOrder() : 1);
        term.setCreatedBy(performedBy);
        term.setUpdatedBy(performedBy);

        Term saved = termRepository.save(term);

        auditLogService.record(
                "CREATE_TERM",
                "TERM",
                String.valueOf(saved.getId()),
                "បានបង្កើតឆមាស '" + saved.getName() + "' សម្រាប់ " + year.getName(),
                null,
                "Name: " + saved.getName() + ", Order: " + saved.getTermOrder(),
                performedBy,
                clientIp,
                saved.getBranchId()
        );

        return TermDto.fromEntity(saved);
    }

    /**
     * កែប្រែព័ត៌មានឆមាសសិក្សា
     */
    @Transactional
    public TermDto updateTerm(Long yearId, Long termId, UpdateTermRequest request, String performedBy, String clientIp) {
        AcademicYear year = findYearOrThrow(yearId);
        Term term = findTermOrThrow(termId);

        if (!term.getAcademicYear().getId().equals(yearId)) {
            throw new BadRequestException("ឆមាសនេះមិនស្ថិតនៅក្នុងឆ្នាំសិក្សាដែលបានបញ្ជាក់ឡើយ");
        }

        validateDateRange(request.startDate(), request.endDate(), "ឆមាសសិក្សា");
        validateTermInsideYear(year, request.startDate(), request.endDate());
        validateTermNoOverlap(yearId, termId, request.startDate(), request.endDate());

        String oldDetails = "Name: " + term.getName() + ", Dates: " + term.getStartDate() + " -> " + term.getEndDate();

        term.setName(request.name().trim());
        term.setStartDate(request.startDate());
        term.setEndDate(request.endDate());
        if (request.termOrder() != null) {
            term.setTermOrder(request.termOrder());
        }
        term.setUpdatedBy(performedBy);

        Term saved = termRepository.save(term);
        String newDetails = "Name: " + saved.getName() + ", Dates: " + saved.getStartDate() + " -> " + saved.getEndDate();

        auditLogService.record(
                "UPDATE_TERM",
                "TERM",
                String.valueOf(saved.getId()),
                "បានកែប្រែឆមាស '" + saved.getName() + "' សម្រាប់ " + year.getName(),
                oldDetails,
                newDetails,
                performedBy,
                clientIp,
                saved.getBranchId()
        );

        return TermDto.fromEntity(saved);
    }

    /**
     * លុបឆមាសសិក្សា (Soft Delete)
     */
    @Transactional
    public void deleteTerm(Long yearId, Long termId, String performedBy, String clientIp) {
        findYearOrThrow(yearId);
        Term term = findTermOrThrow(termId);

        if (!term.getAcademicYear().getId().equals(yearId)) {
            throw new BadRequestException("ឆមាសនេះមិនស្ថិតនៅក្នុងឆ្នាំសិក្សាដែលបានបញ្ជាក់ឡើយ");
        }

        term.setIsDeleted(1);
        term.setUpdatedBy(performedBy);
        termRepository.save(term);

        auditLogService.record(
                "DELETE_TERM",
                "TERM",
                String.valueOf(term.getId()),
                "បានលុបឆមាស '" + term.getName() + "'",
                "Name: " + term.getName(),
                "DELETED",
                performedBy,
                clientIp,
                term.getBranchId()
        );
    }

    // =========================================================================
    // ជំនួយការត្រួតពិនិត្យវិធានអាជីវកម្ម (Business Validation Helpers)
    // =========================================================================

    private void validateDateRange(LocalDate start, LocalDate end, String entityLabel) {
        if (start == null || end == null) {
            throw new BadRequestException("សូមបញ្ជាក់កាលបរិច្ឆេទចាប់ផ្តើម និងបញ្ចប់នៃ" + entityLabel);
        }
        if (start.isAfter(end)) {
            throw new BadRequestException("កាលបរិច្ឆេទចាប់ផ្តើមមិនអាចក្រោយកាលបរិច្ឆេទបញ្ចប់នៃ" + entityLabel + "បានឡើយ");
        }
    }

    private void validateTermInsideYear(AcademicYear year, LocalDate termStart, LocalDate termEnd) {
        if (termStart.isBefore(year.getStartDate()) || termEnd.isAfter(year.getEndDate())) {
            throw new BadRequestException("កាលបរិច្ឆេទឆមាសត្រូវតែស្ថិតនៅក្នុងចន្លោះកាលបរិច្ឆេទនៃឆ្នាំសិក្សា (" +
                    year.getStartDate() + " ដល់ " + year.getEndDate() + ")");
        }
    }

    private void validateTermNoOverlap(Long yearId, Long excludeTermId, LocalDate newStart, LocalDate newEnd) {
        List<Term> existingTerms = termRepository.findAllByAcademicYearIdAndIsDeletedOrderByTermOrderAsc(yearId, 0);

        for (Term existing : existingTerms) {
            if (excludeTermId != null && existing.getId().equals(excludeTermId)) {
                continue;
            }

            // ត្រួតពិនិត្យថាតើកាលបរិច្ឆេទជាន់គ្នាឬទេ៖
            // ចន្លោះពីរ [S1, E1] និង [S2, E2] ជាន់គ្នាប្រសិនបើ S1 <= E2 && S2 <= E1
            boolean overlaps = !newStart.isAfter(existing.getEndDate()) && !existing.getStartDate().isAfter(newEnd);
            if (overlaps) {
                throw new BadRequestException("កាលបរិច្ឆេទឆមាសនេះជាន់គ្នាជាមួយឆមាស '" +
                        existing.getName() + "' (" + existing.getStartDate() + " ដល់ " + existing.getEndDate() + ")");
            }
        }
    }

    private AcademicYear findYearOrThrow(Long id) {
        return academicYearRepository.findByIdAndIsDeleted(id, 0)
                .orElseThrow(() -> new ResourceNotFoundException("រកមិនឃើញឆ្នាំសិក្សាដែលមានលេខសម្គាល់ " + id + " ឡើយ"));
    }

    private Term findTermOrThrow(Long id) {
        return termRepository.findByIdAndIsDeleted(id, 0)
                .orElseThrow(() -> new ResourceNotFoundException("រកមិនឃើញឆមាសដែលមានលេខសម្គាល់ " + id + " ឡើយ"));
    }
}
