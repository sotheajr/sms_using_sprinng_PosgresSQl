package com.school.promotion;

import com.school.classroom.schoolclass.CopyClassesRequest;
import com.school.classroom.schoolclass.SchoolClass;
import com.school.classroom.schoolclass.SchoolClassRepository;
import com.school.classroom.schoolclass.SchoolClassService;
import com.school.common.exception.BadRequestException;
import com.school.common.exception.ResourceNotFoundException;
import com.school.institution.academicyear.AcademicYear;
import com.school.institution.academicyear.AcademicYearRepository;
import com.school.institution.level.Grade;
import com.school.institution.level.GradeRepository;
import com.school.score.ResultSummary;
import com.school.score.ResultSummaryRepository;
import com.school.student.Enrollment;
import com.school.student.EnrollmentRepository;
import com.school.student.Student;
import com.school.student.StudentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class PromotionService {

    private final PromotionBatchRepository promotionBatchRepository;
    private final PromotionItemRepository promotionItemRepository;
    private final AcademicYearRepository academicYearRepository;
    private final SchoolClassRepository schoolClassRepository;
    private final SchoolClassService schoolClassService;
    private final EnrollmentRepository enrollmentRepository;
    private final StudentRepository studentRepository;
    private final ResultSummaryRepository resultSummaryRepository;
    private final GradeRepository gradeRepository;

    public PromotionService(PromotionBatchRepository promotionBatchRepository,
                            PromotionItemRepository promotionItemRepository,
                            AcademicYearRepository academicYearRepository,
                            SchoolClassRepository schoolClassRepository,
                            SchoolClassService schoolClassService,
                            EnrollmentRepository enrollmentRepository,
                            StudentRepository studentRepository,
                            ResultSummaryRepository resultSummaryRepository,
                            GradeRepository gradeRepository) {
        this.promotionBatchRepository = promotionBatchRepository;
        this.promotionItemRepository = promotionItemRepository;
        this.academicYearRepository = academicYearRepository;
        this.schoolClassRepository = schoolClassRepository;
        this.schoolClassService = schoolClassService;
        this.enrollmentRepository = enrollmentRepository;
        this.studentRepository = studentRepository;
        this.resultSummaryRepository = resultSummaryRepository;
        this.gradeRepository = gradeRepository;
    }

    @Transactional(readOnly = true)
    public List<PromotionBatchDto> getAllBatches(Long branchId) {
        Long branch = branchId != null ? branchId : 1L;
        return promotionBatchRepository.findAllByBranchIdAndIsDeletedOrderByIdDesc(branch, 0)
                .stream()
                .map(this::mapBatchToDto)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public PromotionBatchDto getBatchById(Long id) {
        PromotionBatch batch = promotionBatchRepository.findByIdAndIsDeleted(id, 0)
                .orElseThrow(() -> new ResourceNotFoundException("រកមិនឃើញដំណើរការឡើងថ្នាក់ដែលមានលេខសម្គាល់ " + id));
        PromotionBatchDto dto = mapBatchToDto(batch);
        List<PromotionItem> items = promotionItemRepository.findAllByBatchIdAndIsDeletedOrderByIdAsc(id, 0);
        dto.setItems(items.stream().map(this::mapItemToDto).collect(Collectors.toList()));
        return dto;
    }

    /**
     * Preview តាមថ្នាក់សម្រាប់ Promotion Wizard
     */
    @Transactional(readOnly = true)
    public List<ClassPromotionGroupDto> getBatchPreviewGroupedByClass(Long batchId) {
        PromotionBatch batch = promotionBatchRepository.findByIdAndIsDeleted(batchId, 0)
                .orElseThrow(() -> new ResourceNotFoundException("រកមិនឃើញដំណើរការឡើងថ្នាក់ដែលមានលេខសម្គាល់ " + batchId));

        List<PromotionItem> items = promotionItemRepository.findAllByBatchIdAndIsDeletedOrderByIdAsc(batch.getId(), 0);

        Map<Long, List<PromotionItem>> grouped = items.stream()
                .collect(Collectors.groupingBy(item -> item.getFromClass().getId(), LinkedHashMap::new, Collectors.toList()));

        List<ClassPromotionGroupDto> result = new ArrayList<>();
        for (Map.Entry<Long, List<PromotionItem>> entry : grouped.entrySet()) {
            List<PromotionItem> classItems = entry.getValue();
            if (classItems.isEmpty()) continue;

            SchoolClass fromClass = classItems.get(0).getFromClass();
            ClassPromotionGroupDto group = new ClassPromotionGroupDto();
            group.setClassId(fromClass.getId());
            group.setClassName(fromClass.getName());

            if (fromClass.getGrade() != null) {
                group.setGradeId(fromClass.getGrade().getId());
                group.setGradeName(fromClass.getGrade().getNameKm());
                group.setNextGradeId(fromClass.getGrade().getNextGradeId());
            }

            List<PromotionItemDto> itemDtos = classItems.stream().map(this::mapItemToDto).collect(Collectors.toList());
            group.setTotalStudents(classItems.size());
            group.setPromoteCount((int) classItems.stream().filter(i -> "PROMOTE".equals(i.getDecision())).count());
            group.setRetainCount((int) classItems.stream().filter(i -> "RETAIN".equals(i.getDecision())).count());
            group.setGraduateCount((int) classItems.stream().filter(i -> "GRADUATE".equals(i.getDecision())).count());
            group.setItems(itemDtos);
            result.add(group);
        }

        return result;
    }

    /**
     * បង្កើតបាច់ឡើងថ្នាក់ថ្មី (DRAFT) ជាមួយការគណនាស្វ័យប្រវត្តិតាមមធ្យមភាគប្រចាំឆ្នាំ
     */
    @Transactional
    public PromotionBatchDto createOrGetDraftBatch(CreatePromotionBatchRequest req, String username) {
        if (req.getFromYearId().equals(req.getToYearId())) {
            throw new BadRequestException("ឆ្នាំសិក្សាប្រភព និងគោលដៅមិនអាចដូចគ្នាឡើយ");
        }

        AcademicYear fromYear = academicYearRepository.findByIdAndIsDeleted(req.getFromYearId(), 0)
                .orElseThrow(() -> new ResourceNotFoundException("រកមិនឃើញឆ្នាំសិក្សាប្រភព " + req.getFromYearId()));

        AcademicYear toYear = academicYearRepository.findByIdAndIsDeleted(req.getToYearId(), 0)
                .orElseThrow(() -> new ResourceNotFoundException("រកមិនឃើញឆ្នាំសិក្សាគោលដៅ " + req.getToYearId()));

        BigDecimal passMark = req.getPassMark() != null && req.getPassMark().compareTo(BigDecimal.ZERO) > 0
                ? req.getPassMark()
                : new BigDecimal("5.00");

        // 1. Check if target year has classes; if none, auto-copy from fromYear
        List<SchoolClass> toClasses = schoolClassRepository.findAllByAcademicYearIdAndIsDeleted(toYear.getId(), 0);
        if (toClasses.isEmpty()) {
            CopyClassesRequest copyReq = new CopyClassesRequest();
            copyReq.setSourceAcademicYearId(fromYear.getId());
            copyReq.setTargetAcademicYearId(toYear.getId());
            copyReq.setCopyRooms(true);
            copyReq.setCopyTeachers(true);
            schoolClassService.copyClassesFromPreviousYear(copyReq);
            toClasses = schoolClassRepository.findAllByAcademicYearIdAndIsDeleted(toYear.getId(), 0);
        }

        // 2. Reuse existing draft batch if present, otherwise create new
        Optional<PromotionBatch> existingOpt = promotionBatchRepository
                .findFirstByFromYearIdAndToYearIdAndStatusAndIsDeleted(fromYear.getId(), toYear.getId(), "DRAFT", 0);

        PromotionBatch batch;
        if (existingOpt.isPresent()) {
            batch = existingOpt.get();
            batch.setPassMark(passMark);
            batch.setNotes(req.getNotes());
            // Clear existing items to recompute
            promotionItemRepository.deleteAllByBatchId(batch.getId());
        } else {
            batch = new PromotionBatch();
            batch.setFromYear(fromYear);
            batch.setToYear(toYear);
            batch.setPassMark(passMark);
            batch.setStatus("DRAFT");
            batch.setNotes(req.getNotes() != null ? req.getNotes() : "ដំណើរការឡើងថ្នាក់ពី " + fromYear.getName() + " ទៅ " + toYear.getName());
            batch.setBranchId(req.getBranchId() != null ? req.getBranchId() : 1L);
            batch.setCreatedBy(username != null ? username : "SYSTEM");
        }
        batch = promotionBatchRepository.save(batch);

        // Map target classes by gradeId for quick matching
        Map<Long, List<SchoolClass>> targetClassesByGrade = new HashMap<>();
        for (SchoolClass c : toClasses) {
            if (c.getGrade() != null) {
                targetClassesByGrade.computeIfAbsent(c.getGrade().getId(), k -> new ArrayList<>()).add(c);
            }
        }

        // 3. Load active enrollments in fromYear
        List<Enrollment> fromEnrollments = enrollmentRepository.findAllByAcademicYearIdAndStatusAndIsDeleted(fromYear.getId(), "ACTIVE", 0);

        List<PromotionItem> itemsToSave = new ArrayList<>();

        for (Enrollment enroll : fromEnrollments) {
            SchoolClass fromClass = enroll.getSchoolClass();
            Grade grade = fromClass != null ? fromClass.getGrade() : null;
            Long nextGradeId = grade != null ? grade.getNextGradeId() : null;

            // Compute yearly average score from Step 8 ResultSummary
            List<ResultSummary> summaries = resultSummaryRepository.findByEnrollmentIdAndIsDeleted(enroll.getId(), 0);
            BigDecimal yearlyAvg = BigDecimal.ZERO;
            Integer yearlyRank = null;

            if (!summaries.isEmpty()) {
                BigDecimal sum = BigDecimal.ZERO;
                for (ResultSummary rs : summaries) {
                    sum = sum.add(rs.getAverageScore() != null ? rs.getAverageScore() : BigDecimal.ZERO);
                    if (rs.getRankPosition() != null) {
                        yearlyRank = rs.getRankPosition();
                    }
                }
                yearlyAvg = sum.divide(BigDecimal.valueOf(summaries.size()), 2, RoundingMode.HALF_UP);
            } else {
                // If scores are not entered yet, default to pass mark (5.00) so that student defaults to PROMOTE
                yearlyAvg = passMark;
            }

            // Determine Decision
            String decision;
            SchoolClass targetClass = null;

            if (yearlyAvg.compareTo(passMark) >= 0) {
                if (nextGradeId == null) {
                    decision = "GRADUATE";
                    targetClass = null;
                } else {
                    decision = "PROMOTE";
                    // Find class in next grade
                    List<SchoolClass> nextGradeClasses = targetClassesByGrade.computeIfAbsent(nextGradeId, k -> new ArrayList<>());
                    if (nextGradeClasses.isEmpty()) {
                        Grade nextGrade = gradeRepository.findByIdAndIsDeleted(nextGradeId, 0).orElse(null);
                        if (nextGrade != null) {
                            String suffix = extractSectionSuffix(fromClass.getName());
                            SchoolClass createdClass = new SchoolClass();
                            createdClass.setName(nextGrade.getNameKm() + (suffix.isEmpty() ? " ក" : " " + suffix));
                            createdClass.setGrade(nextGrade);
                            createdClass.setAcademicYear(toYear);
                            createdClass.setBranchId(fromClass.getBranchId());
                            createdClass.setShift(fromClass.getShift() != null ? fromClass.getShift() : "FULL_DAY");
                            createdClass.setCapacity(40);
                            createdClass.setCreatedBy(username != null ? username : "SYSTEM");
                            createdClass = schoolClassRepository.save(createdClass);
                            nextGradeClasses.add(createdClass);
                        }
                    }
                    targetClass = findMatchingTargetClass(fromClass, nextGradeClasses);
                }
            } else {
                decision = "RETAIN";
                // Same grade in new year
                Long currentGradeId = grade != null ? grade.getId() : null;
                List<SchoolClass> sameGradeClasses = currentGradeId != null
                        ? targetClassesByGrade.computeIfAbsent(currentGradeId, k -> new ArrayList<>())
                        : Collections.emptyList();
                if (sameGradeClasses.isEmpty() && grade != null) {
                    String suffix = extractSectionSuffix(fromClass.getName());
                    SchoolClass createdClass = new SchoolClass();
                    createdClass.setName(grade.getNameKm() + (suffix.isEmpty() ? " ក" : " " + suffix));
                    createdClass.setGrade(grade);
                    createdClass.setAcademicYear(toYear);
                    createdClass.setBranchId(fromClass.getBranchId());
                    createdClass.setShift(fromClass.getShift() != null ? fromClass.getShift() : "FULL_DAY");
                    createdClass.setCapacity(40);
                    createdClass.setCreatedBy(username != null ? username : "SYSTEM");
                    createdClass = schoolClassRepository.save(createdClass);
                    sameGradeClasses = new ArrayList<>();
                    sameGradeClasses.add(createdClass);
                    targetClassesByGrade.put(currentGradeId, sameGradeClasses);
                }
                targetClass = findMatchingTargetClass(fromClass, sameGradeClasses);
            }

            PromotionItem item = new PromotionItem();
            item.setBatch(batch);
            item.setEnrollment(enroll);
            item.setStudent(enroll.getStudent());
            item.setFromClass(fromClass);
            item.setYearlyAverage(yearlyAvg);
            item.setYearlyRank(yearlyRank);
            item.setDecision(decision);
            item.setTargetClass(targetClass);
            item.setBranchId(batch.getBranchId());
            item.setCreatedBy(username != null ? username : "SYSTEM");

            itemsToSave.add(item);
        }

        promotionItemRepository.saveAll(itemsToSave);

        PromotionBatchDto dto = mapBatchToDto(batch);
        dto.setItems(itemsToSave.stream().map(this::mapItemToDto).collect(Collectors.toList()));
        return dto;
    }

    /**
     * កែសម្រួលសេចក្តីសម្រេចឡើងថ្នាក់សម្រាប់សិស្សម្នាក់ៗ
     */
    @Transactional
    public PromotionItemDto updatePromotionItem(Long itemId, UpdatePromotionItemRequest req, String username) {
        PromotionItem item = promotionItemRepository.findByIdAndIsDeleted(itemId, 0)
                .orElseThrow(() -> new ResourceNotFoundException("រកមិនឃើញទិន្នន័យឡើងថ្នាក់ " + itemId));

        if (!"DRAFT".equals(item.getBatch().getStatus())) {
            throw new BadRequestException("មិនអាចកែប្រែបានទេ ព្រោះបាច់ឡើងថ្នាក់នេះមានស្ថានភាព " + item.getBatch().getStatus());
        }

        String decision = req.getDecision().trim().toUpperCase();
        if (!List.of("PROMOTE", "RETAIN", "GRADUATE").contains(decision)) {
            throw new BadRequestException("សេចក្តីសម្រេចមិនត្រឹមត្រូវ៖ " + decision);
        }

        item.setDecision(decision);

        if ("GRADUATE".equals(decision)) {
            item.setTargetClass(null);
        } else if (req.getTargetClassId() != null) {
            SchoolClass target = schoolClassRepository.findByIdAndIsDeleted(req.getTargetClassId(), 0)
                    .orElseThrow(() -> new ResourceNotFoundException("រកមិនឃើញថ្នាក់គោលដៅ " + req.getTargetClassId()));
            item.setTargetClass(target);
        } else {
            // If targetClassId was omitted or null, auto-pick appropriate target class for the decision
            Grade grade = item.getFromClass() != null ? item.getFromClass().getGrade() : null;
            Long targetGradeId = "PROMOTE".equals(decision) && grade != null ? grade.getNextGradeId() : (grade != null ? grade.getId() : null);
            if (targetGradeId != null) {
                List<SchoolClass> toClasses = schoolClassRepository.findAllByAcademicYearIdAndIsDeleted(item.getBatch().getToYear().getId(), 0);
                SchoolClass matched = toClasses.stream()
                        .filter(c -> c.getGrade() != null && c.getGrade().getId().equals(targetGradeId))
                        .findFirst()
                        .orElse(null);
                if (matched != null) {
                    item.setTargetClass(matched);
                }
            }
        }

        if (req.getNotes() != null) {
            item.setNotes(req.getNotes().trim());
        }

        item.setUpdatedBy(username != null ? username : "SYSTEM");
        item.setUpdatedAt(LocalDateTime.now());

        PromotionItem saved = promotionItemRepository.save(item);
        return mapItemToDto(saved);
    }

    /**
     * អនុម័តបាច់ឡើងថ្នាក់ (SCHOOL_DIRECTOR Approves)
     * បង្កើត ENROLLMENT ថ្មីក្នុងឆ្នាំថ្មី ហើយរក្សាប្រវត្តិចាស់នៅដដែល
     */
    @Transactional
    public PromotionBatchDto approveBatch(Long batchId, String username) {
        PromotionBatch batch = promotionBatchRepository.findByIdAndIsDeleted(batchId, 0)
                .orElseThrow(() -> new ResourceNotFoundException("រកមិនឃើញដំណើរការឡើងថ្នាក់ " + batchId));

        if (!"DRAFT".equals(batch.getStatus())) {
            throw new BadRequestException("បាច់ឡើងថ្នាក់នេះមិនស្ថិតក្នុងស្ថានភាព DRAFT ឡើយ (ស្ថានភាពបច្ចុប្បន្ន: " + batch.getStatus() + ")");
        }

        List<PromotionItem> items = promotionItemRepository.findAllByBatchIdAndIsDeletedOrderByIdAsc(batch.getId(), 0);
        if (items.isEmpty()) {
            throw new BadRequestException("ពុំមានទិន្នន័យសិស្សសម្រាប់អនុម័តឡើងថ្នាក់ឡើយ");
        }

        AcademicYear toYear = batch.getToYear();
        LocalDate now = LocalDate.now();

        for (PromotionItem item : items) {
            Student student = item.getStudent();
            String decision = item.getDecision();

            if ("PROMOTE".equals(decision) || "RETAIN".equals(decision)) {
                SchoolClass targetClass = item.getTargetClass();
                if (targetClass == null) {
                    // Try to auto-resolve target class in toYear for student
                    Grade grade = item.getFromClass() != null ? item.getFromClass().getGrade() : null;
                    Long targetGradeId = "PROMOTE".equals(decision) && grade != null ? grade.getNextGradeId() : (grade != null ? grade.getId() : null);
                    if (targetGradeId != null) {
                        List<SchoolClass> candidates = schoolClassRepository.findAllByAcademicYearIdAndIsDeleted(toYear.getId(), 0);
                        targetClass = candidates.stream()
                                .filter(c -> c.getGrade() != null && c.getGrade().getId().equals(targetGradeId))
                                .findFirst()
                                .orElse(null);
                        item.setTargetClass(targetClass);
                    }
                }
                if (targetClass == null) {
                    throw new BadRequestException("សិស្ស " + student.getNameKm() + " (" + student.getCode() + ") មិនទាន់មានថ្នាក់គោលដៅនៅឡើយទេ");
                }

                // Check if already enrolled in toYear (avoid duplicate)
                boolean alreadyEnrolled = enrollmentRepository.existsByStudentIdAndAcademicYearIdAndStatusAndIsDeleted(
                        student.getId(), toYear.getId(), "ACTIVE", 0
                );

                if (!alreadyEnrolled) {
                    Enrollment newEnrollment = new Enrollment();
                    newEnrollment.setStudent(student);
                    newEnrollment.setSchoolClass(targetClass);
                    newEnrollment.setAcademicYear(toYear);
                    newEnrollment.setEnrolledDate(now);
                    newEnrollment.setStatus("ACTIVE");
                    newEnrollment.setNotes("ឡើងថ្នាក់ពី " + item.getFromClass().getName() + " (" + decision + ")");
                    newEnrollment.setBranchId(batch.getBranchId());
                    newEnrollment.setCreatedBy(username != null ? username : "SYSTEM");

                    enrollmentRepository.save(newEnrollment);
                }
            } else if ("GRADUATE".equals(decision)) {
                student.setStatus("GRADUATED");
                student.setUpdatedBy(username != null ? username : "SYSTEM");
                student.setUpdatedAt(LocalDateTime.now());
                studentRepository.save(student);
            }
        }

        batch.setStatus("APPROVED");
        batch.setApprovedBy(username != null ? username : "SCHOOL_DIRECTOR");
        batch.setApprovedAt(LocalDateTime.now());
        batch.setUpdatedBy(username);
        batch.setUpdatedAt(LocalDateTime.now());

        PromotionBatch saved = promotionBatchRepository.save(batch);
        PromotionBatchDto dto = mapBatchToDto(saved);
        dto.setItems(items.stream().map(this::mapItemToDto).collect(Collectors.toList()));
        return dto;
    }

    /**
     * បោះបង់បាច់ឡើងថ្នាក់ DRAFT (A DRAFT batch can be cancelled without changing any data)
     */
    @Transactional
    public PromotionBatchDto cancelBatch(Long batchId, String username) {
        PromotionBatch batch = promotionBatchRepository.findByIdAndIsDeleted(batchId, 0)
                .orElseThrow(() -> new ResourceNotFoundException("រកមិនឃើញដំណើរការឡើងថ្នាក់ " + batchId));

        if (!"DRAFT".equals(batch.getStatus())) {
            throw new BadRequestException("មិនអាចបោះបង់បាច់នេះបានទេ ព្រោះស្ថានភាពបច្ចុប្បន្នគឺ " + batch.getStatus());
        }

        batch.setStatus("CANCELLED");
        batch.setUpdatedBy(username != null ? username : "SYSTEM");
        batch.setUpdatedAt(LocalDateTime.now());

        PromotionBatch saved = promotionBatchRepository.save(batch);
        return mapBatchToDto(saved);
    }

    private SchoolClass findMatchingTargetClass(SchoolClass fromClass, List<SchoolClass> candidateClasses) {
        if (candidateClasses == null || candidateClasses.isEmpty()) {
            return null;
        }

        // Try exact section or letter match (e.g. if fromClass is "11A", match "12A")
        String fromName = fromClass != null ? fromClass.getName() : "";
        String fromSuffix = extractSectionSuffix(fromName);

        for (SchoolClass c : candidateClasses) {
            if (c == null) continue;
            String candidateSuffix = extractSectionSuffix(c.getName());
            if (!fromSuffix.isEmpty() && fromSuffix.equalsIgnoreCase(candidateSuffix)) {
                return c;
            }
        }

        // Fallback to first non-null class in grade
        return candidateClasses.stream().filter(Objects::nonNull).findFirst().orElse(null);
    }

    private String extractSectionSuffix(String className) {
        if (className == null) return "";
        int len = className.length();
        if (len > 0) {
            char lastChar = className.charAt(len - 1);
            if (Character.isLetter(lastChar)) {
                return String.valueOf(lastChar).toUpperCase();
            }
        }
        return "";
    }

    private PromotionBatchDto mapBatchToDto(PromotionBatch batch) {
        PromotionBatchDto dto = new PromotionBatchDto();
        dto.setId(batch.getId());
        dto.setPassMark(batch.getPassMark());
        dto.setStatus(batch.getStatus());
        dto.setApprovedBy(batch.getApprovedBy());
        dto.setApprovedAt(batch.getApprovedAt());
        dto.setNotes(batch.getNotes());
        dto.setBranchId(batch.getBranchId());
        dto.setCreatedAt(batch.getCreatedAt());
        dto.setCreatedBy(batch.getCreatedBy());

        if (batch.getFromYear() != null) {
            dto.setFromYearId(batch.getFromYear().getId());
            dto.setFromYearName(batch.getFromYear().getName());
        }
        if (batch.getToYear() != null) {
            dto.setToYearId(batch.getToYear().getId());
            dto.setToYearName(batch.getToYear().getName());
        }

        List<PromotionItem> items = promotionItemRepository.findAllByBatchIdAndIsDeletedOrderByIdAsc(batch.getId(), 0);
        dto.setTotalStudents(items.size());
        dto.setPromoteCount((int) items.stream().filter(i -> "PROMOTE".equals(i.getDecision())).count());
        dto.setRetainCount((int) items.stream().filter(i -> "RETAIN".equals(i.getDecision())).count());
        dto.setGraduateCount((int) items.stream().filter(i -> "GRADUATE".equals(i.getDecision())).count());

        return dto;
    }

    private PromotionItemDto mapItemToDto(PromotionItem item) {
        PromotionItemDto dto = new PromotionItemDto();
        dto.setId(item.getId());
        if (item.getBatch() != null) {
            dto.setBatchId(item.getBatch().getId());
        }
        if (item.getEnrollment() != null) {
            dto.setEnrollmentId(item.getEnrollment().getId());
        }
        dto.setYearlyAverage(item.getYearlyAverage());
        dto.setYearlyRank(item.getYearlyRank());
        dto.setDecision(item.getDecision());
        dto.setNotes(item.getNotes());

        if (item.getStudent() != null) {
            dto.setStudentId(item.getStudent().getId());
            dto.setStudentCode(item.getStudent().getCode());
            dto.setStudentNameKm(item.getStudent().getNameKm());
            dto.setStudentNameEn(item.getStudent().getNameEn());
            dto.setGender(item.getStudent().getGender());
        }

        if (item.getFromClass() != null) {
            dto.setFromClassId(item.getFromClass().getId());
            dto.setFromClassName(item.getFromClass().getName());
        }

        if (item.getTargetClass() != null) {
            dto.setTargetClassId(item.getTargetClass().getId());
            dto.setTargetClassName(item.getTargetClass().getName());
        }

        return dto;
    }
}
