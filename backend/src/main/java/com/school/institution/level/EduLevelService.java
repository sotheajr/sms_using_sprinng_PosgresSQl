package com.school.institution.level;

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

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * សេវាកម្មគ្រប់គ្រងកម្រិតសិក្សា និងថ្នាក់រៀន (EduLevel & Grade Service)
 */
@Service
public class EduLevelService {

    private final EduLevelRepository eduLevelRepository;
    private final GradeRepository gradeRepository;
    private final AuditLogService auditLogService;

    public EduLevelService(
            EduLevelRepository eduLevelRepository,
            GradeRepository gradeRepository,
            AuditLogService auditLogService
    ) {
        this.eduLevelRepository = eduLevelRepository;
        this.gradeRepository = gradeRepository;
        this.auditLogService = auditLogService;
    }

    /**
     * ទាញយកបញ្ជីកម្រិតសិក្សាទាំងអស់ (តម្រៀបតាម Sort Order)
     */
    @Transactional(readOnly = true)
    public List<EduLevelDto> getAllLevels() {
        List<EduLevel> levels = eduLevelRepository.findAllByIsDeletedOrderBySortOrderAsc(0);
        List<Grade> allGrades = gradeRepository.findAllByIsDeletedOrderBySortOrderAsc(0);

        Map<Long, String> gradeNameMap = allGrades.stream()
                .collect(Collectors.toMap(Grade::getId, Grade::getNameKm));

        Map<Long, List<GradeDto>> gradesByLevelId = allGrades.stream()
                .map(g -> GradeDto.fromEntity(g, g.getNextGradeId() != null ? gradeNameMap.get(g.getNextGradeId()) : null))
                .collect(Collectors.groupingBy(GradeDto::eduLevelId));

        return levels.stream()
                .map(level -> EduLevelDto.fromEntity(level, gradesByLevelId.getOrDefault(level.getId(), List.of())))
                .toList();
    }

    /**
     * ស្វែងរក និងទាញយកបញ្ជីកម្រិតសិក្សាជាមួយ Pagination
     */
    @Transactional(readOnly = true)
    public PageResponse<EduLevelDto> searchLevels(
            String keyword,
            int page,
            int size,
            String sortBy,
            String sortDir
    ) {
        Sort.Direction direction = "desc".equalsIgnoreCase(sortDir) ? Sort.Direction.DESC : Sort.Direction.ASC;
        String sortProperty = (sortBy == null || sortBy.trim().isEmpty()) ? "sortOrder" : sortBy;
        Pageable pageable = PageRequest.of(page, size, Sort.by(direction, sortProperty));

        Page<EduLevel> levelPage = eduLevelRepository.searchEduLevels(keyword, pageable);
        List<Grade> allGrades = gradeRepository.findAllByIsDeletedOrderBySortOrderAsc(0);
        Map<Long, String> gradeNameMap = allGrades.stream()
                .collect(Collectors.toMap(Grade::getId, Grade::getNameKm));

        Map<Long, List<GradeDto>> gradesByLevelId = allGrades.stream()
                .map(g -> GradeDto.fromEntity(g, g.getNextGradeId() != null ? gradeNameMap.get(g.getNextGradeId()) : null))
                .collect(Collectors.groupingBy(GradeDto::eduLevelId));

        List<EduLevelDto> dtoList = levelPage.getContent().stream()
                .map(level -> EduLevelDto.fromEntity(level, gradesByLevelId.getOrDefault(level.getId(), List.of())))
                .toList();

        return PageResponse.of(dtoList, levelPage);
    }

    /**
     * ទាញយកកម្រិតសិក្សាតាម ID
     */
    @Transactional(readOnly = true)
    public EduLevelDto getLevelById(Long id) {
        EduLevel level = findLevelOrThrow(id);
        List<Grade> grades = gradeRepository.findAllByEduLevelIdAndIsDeletedOrderBySortOrderAsc(id, 0);

        List<Grade> allGrades = gradeRepository.findAllByIsDeletedOrderBySortOrderAsc(0);
        Map<Long, String> gradeNameMap = allGrades.stream()
                .collect(Collectors.toMap(Grade::getId, Grade::getNameKm));

        List<GradeDto> gradeDtos = grades.stream()
                .map(g -> GradeDto.fromEntity(g, g.getNextGradeId() != null ? gradeNameMap.get(g.getNextGradeId()) : null))
                .toList();

        return EduLevelDto.fromEntity(level, gradeDtos);
    }

    /**
     * បង្កើតកម្រិតសិក្សាថ្មី
     */
    @Transactional
    public EduLevelDto createLevel(CreateEduLevelRequest request, String performedBy, String clientIp) {
        EduLevel level = new EduLevel();
        level.setNameKm(request.nameKm().trim());
        level.setNameEn(request.nameEn() != null ? request.nameEn().trim() : null);
        level.setSortOrder(request.sortOrder() != null ? request.sortOrder() : 1);
        level.setCreatedBy(performedBy);
        level.setUpdatedBy(performedBy);

        EduLevel saved = eduLevelRepository.save(level);

        auditLogService.record(
                "CREATE_EDU_LEVEL",
                "EDU_LEVEL",
                String.valueOf(saved.getId()),
                "បានបង្កើតកម្រិតសិក្សាថ្មី៖ " + saved.getNameKm(),
                null,
                "Name: " + saved.getNameKm() + ", Sort: " + saved.getSortOrder(),
                performedBy,
                clientIp,
                saved.getBranchId()
        );

        return EduLevelDto.fromEntity(saved, List.of());
    }

    /**
     * កែប្រែកម្រិតសិក្សា
     */
    @Transactional
    public EduLevelDto updateLevel(Long id, UpdateEduLevelRequest request, String performedBy, String clientIp) {
        EduLevel level = findLevelOrThrow(id);

        String oldDetails = "Name: " + level.getNameKm() + ", Sort: " + level.getSortOrder();

        level.setNameKm(request.nameKm().trim());
        level.setNameEn(request.nameEn() != null ? request.nameEn().trim() : null);
        level.setSortOrder(request.sortOrder());
        level.setUpdatedBy(performedBy);

        EduLevel saved = eduLevelRepository.save(level);
        String newDetails = "Name: " + saved.getNameKm() + ", Sort: " + saved.getSortOrder();

        auditLogService.record(
                "UPDATE_EDU_LEVEL",
                "EDU_LEVEL",
                String.valueOf(saved.getId()),
                "បានកែប្រែកម្រិតសិក្សា៖ " + saved.getNameKm(),
                oldDetails,
                newDetails,
                performedBy,
                clientIp,
                saved.getBranchId()
        );

        return getLevelById(saved.getId());
    }

    /**
     * លុបកម្រិតសិក្សា (Soft Delete)
     * វិធាន៖ កម្រិតដែលមានថ្នាក់រៀនកំពុងប្រើប្រាស់ មិនអាចលុបបានឡើយ
     */
    @Transactional
    public void deleteLevel(Long id, String performedBy, String clientIp) {
        EduLevel level = findLevelOrThrow(id);

        long gradeCount = gradeRepository.countByEduLevelIdAndIsDeleted(id, 0);
        if (gradeCount > 0) {
            throw new BadRequestException("មិនអាចលុបកម្រិតសិក្សានេះបានទេ ព្រោះមានថ្នាក់រៀនចំនួន " + gradeCount + " កំពុងប្រើប្រាស់ក្នុងកម្រិតនេះ។ សូមលុប ឬផ្លាស់ប្តូរថ្នាក់រៀនជាមុនសិន។");
        }

        level.setIsDeleted(1);
        level.setUpdatedBy(performedBy);
        eduLevelRepository.save(level);

        auditLogService.record(
                "DELETE_EDU_LEVEL",
                "EDU_LEVEL",
                String.valueOf(level.getId()),
                "បានលុបកម្រិតសិក្សា៖ " + level.getNameKm(),
                "Name: " + level.getNameKm(),
                "DELETED",
                performedBy,
                clientIp,
                level.getBranchId()
        );
    }

    // =========================================================================
    // ផ្នែកគ្រប់គ្រងថ្នាក់រៀន (GRADE MANAGEMENT)
    // =========================================================================

    /**
     * ទាញយកថ្នាក់រៀនទាំងអស់ក្នុងប្រព័ន្ធ (សម្រាប់ទម្លាក់ជម្រើស Next Grade)
     */
    @Transactional(readOnly = true)
    public List<GradeDto> getAllGrades() {
        List<Grade> allGrades = gradeRepository.findAllByIsDeletedOrderBySortOrderAsc(0);
        Map<Long, String> gradeNameMap = allGrades.stream()
                .collect(Collectors.toMap(Grade::getId, Grade::getNameKm));

        return allGrades.stream()
                .map(g -> GradeDto.fromEntity(g, g.getNextGradeId() != null ? gradeNameMap.get(g.getNextGradeId()) : null))
                .toList();
    }

    /**
     * ទាញយកថ្នាក់រៀនក្នុងកម្រិតសិក្សាមួយ
     */
    @Transactional(readOnly = true)
    public List<GradeDto> getGradesByLevel(Long levelId) {
        findLevelOrThrow(levelId);
        List<Grade> grades = gradeRepository.findAllByEduLevelIdAndIsDeletedOrderBySortOrderAsc(levelId, 0);

        List<Grade> allGrades = gradeRepository.findAllByIsDeletedOrderBySortOrderAsc(0);
        Map<Long, String> gradeNameMap = allGrades.stream()
                .collect(Collectors.toMap(Grade::getId, Grade::getNameKm));

        return grades.stream()
                .map(g -> GradeDto.fromEntity(g, g.getNextGradeId() != null ? gradeNameMap.get(g.getNextGradeId()) : null))
                .toList();
    }

    /**
     * បង្កើតថ្នាក់រៀនថ្មីក្រោមចំណុះកម្រិតសិក្សា
     */
    @Transactional
    public GradeDto createGrade(Long levelId, CreateGradeRequest request, String performedBy, String clientIp) {
        EduLevel level = findLevelOrThrow(levelId);

        if (request.nextGradeId() != null) {
            findGradeOrThrow(request.nextGradeId());
        }

        Grade grade = new Grade();
        grade.setEduLevel(level);
        grade.setNameKm(request.nameKm().trim());
        grade.setSortOrder(request.sortOrder() != null ? request.sortOrder() : 1);
        grade.setNextGradeId(request.nextGradeId());
        grade.setCreatedBy(performedBy);
        grade.setUpdatedBy(performedBy);

        Grade saved = gradeRepository.save(grade);

        auditLogService.record(
                "CREATE_GRADE",
                "GRADE",
                String.valueOf(saved.getId()),
                "បានបង្កើតថ្នាក់រៀនថ្មី '" + saved.getNameKm() + "' ក្នុងកម្រិត " + level.getNameKm(),
                null,
                "Name: " + saved.getNameKm() + ", Sort: " + saved.getSortOrder() + ", NextGrade: " + saved.getNextGradeId(),
                performedBy,
                clientIp,
                saved.getBranchId()
        );

        String nextGradeName = null;
        if (saved.getNextGradeId() != null) {
            nextGradeName = gradeRepository.findByIdAndIsDeleted(saved.getNextGradeId(), 0)
                    .map(Grade::getNameKm)
                    .orElse(null);
        }

        return GradeDto.fromEntity(saved, nextGradeName);
    }

    /**
     * កែប្រែព័ត៌មានថ្នាក់រៀន
     */
    @Transactional
    public GradeDto updateGrade(Long levelId, Long gradeId, UpdateGradeRequest request, String performedBy, String clientIp) {
        EduLevel level = findLevelOrThrow(levelId);
        Grade grade = findGradeOrThrow(gradeId);

        if (!grade.getEduLevel().getId().equals(levelId)) {
            throw new BadRequestException("ថ្នាក់រៀននេះមិនស្ថិតនៅក្នុងកម្រិតសិក្សាដែលបានបញ្ជាក់ឡើយ");
        }

        if (request.nextGradeId() != null) {
            if (request.nextGradeId().equals(gradeId)) {
                throw new BadRequestException("ថ្នាក់រៀនមិនអាចជ្រើសរើសខ្លួនឯងជាថ្នាក់បន្ទាប់ (Next Grade) បានឡើយ");
            }
            findGradeOrThrow(request.nextGradeId());
        }

        String oldDetails = "Name: " + grade.getNameKm() + ", Sort: " + grade.getSortOrder() + ", NextGrade: " + grade.getNextGradeId();

        grade.setNameKm(request.nameKm().trim());
        grade.setSortOrder(request.sortOrder());
        grade.setNextGradeId(request.nextGradeId());
        grade.setUpdatedBy(performedBy);

        Grade saved = gradeRepository.save(grade);
        String newDetails = "Name: " + saved.getNameKm() + ", Sort: " + saved.getSortOrder() + ", NextGrade: " + saved.getNextGradeId();

        auditLogService.record(
                "UPDATE_GRADE",
                "GRADE",
                String.valueOf(saved.getId()),
                "បានកែប្រែថ្នាក់រៀន '" + saved.getNameKm() + "' ក្នុងកម្រិត " + level.getNameKm(),
                oldDetails,
                newDetails,
                performedBy,
                clientIp,
                saved.getBranchId()
        );

        String nextGradeName = null;
        if (saved.getNextGradeId() != null) {
            nextGradeName = gradeRepository.findByIdAndIsDeleted(saved.getNextGradeId(), 0)
                    .map(Grade::getNameKm)
                    .orElse(null);
        }

        return GradeDto.fromEntity(saved, nextGradeName);
    }

    /**
     * លុបថ្នាក់រៀន (Soft Delete)
     */
    @Transactional
    public void deleteGrade(Long levelId, Long gradeId, String performedBy, String clientIp) {
        findLevelOrThrow(levelId);
        Grade grade = findGradeOrThrow(gradeId);

        if (!grade.getEduLevel().getId().equals(levelId)) {
            throw new BadRequestException("ថ្នាក់រៀននេះមិនស្ថិតនៅក្នុងកម្រិតសិក្សាដែលបានបញ្ជាក់ឡើយ");
        }

        // ដោះលែងថ្នាក់រៀនផ្សេងៗដែលចង្អុលមកថ្នាក់នេះជា next_grade_id
        List<Grade> referringGrades = gradeRepository.findAllByIsDeletedOrderBySortOrderAsc(0).stream()
                .filter(g -> gradeId.equals(g.getNextGradeId()))
                .toList();
        for (Grade r : referringGrades) {
            r.setNextGradeId(grade.getNextGradeId()); // skip over to the next
            r.setUpdatedBy(performedBy);
        }
        if (!referringGrades.isEmpty()) {
            gradeRepository.saveAll(referringGrades);
        }

        grade.setIsDeleted(1);
        grade.setUpdatedBy(performedBy);
        gradeRepository.save(grade);

        auditLogService.record(
                "DELETE_GRADE",
                "GRADE",
                String.valueOf(grade.getId()),
                "បានលុបថ្នាក់រៀន '" + grade.getNameKm() + "'",
                "Name: " + grade.getNameKm(),
                "DELETED",
                performedBy,
                clientIp,
                grade.getBranchId()
        );
    }

    private EduLevel findLevelOrThrow(Long id) {
        return eduLevelRepository.findByIdAndIsDeleted(id, 0)
                .orElseThrow(() -> new ResourceNotFoundException("រកមិនឃើញកម្រិតសិក្សាដែលមានលេខសម្គាល់ " + id + " ឡើយ"));
    }

    private Grade findGradeOrThrow(Long id) {
        return gradeRepository.findByIdAndIsDeleted(id, 0)
                .orElseThrow(() -> new ResourceNotFoundException("រកមិនឃើញថ្នាក់រៀនដែលមានលេខសម្គាល់ " + id + " ឡើយ"));
    }
}
