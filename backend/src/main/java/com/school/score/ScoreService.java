package com.school.score;

import com.school.attendance.AttendanceRepository;
import com.school.classroom.schoolclass.ClassSubjectTeacher;
import com.school.classroom.schoolclass.ClassSubjectTeacherRepository;
import com.school.classroom.schoolclass.SchoolClass;
import com.school.classroom.schoolclass.SchoolClassRepository;
import com.school.classroom.subject.Subject;
import com.school.classroom.subject.SubjectGrade;
import com.school.classroom.subject.SubjectGradeRepository;
import com.school.classroom.subject.SubjectRepository;
import com.school.common.audit.AuditLogService;
import com.school.common.exception.BadRequestException;
import com.school.common.exception.ResourceNotFoundException;
import com.school.institution.academicyear.AcademicYear;
import com.school.institution.academicyear.AcademicYearRepository;
import com.school.institution.academicyear.Term;
import com.school.institution.academicyear.TermRepository;
import com.school.institution.schoolinfo.SchoolInfo;
import com.school.institution.schoolinfo.SchoolInfoRepository;
import com.school.score.dto.*;
import com.school.student.Enrollment;
import com.school.student.EnrollmentRepository;
import com.school.student.Student;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
@Transactional
public class ScoreService {

    private static final Logger log = LoggerFactory.getLogger(ScoreService.class);

    private final ExamRepository examRepository;
    private final GradingScaleRepository gradingScaleRepository;
    private final ScoreRepository scoreRepository;
    private final ScoreLockRepository scoreLockRepository;
    private final ResultSummaryRepository resultSummaryRepository;
    private final HonorRollRepository honorRollRepository;
    private final AcademicYearRepository academicYearRepository;
    private final TermRepository termRepository;
    private final SchoolClassRepository schoolClassRepository;
    private final SubjectRepository subjectRepository;
    private final ClassSubjectTeacherRepository classSubjectTeacherRepository;
    private final SubjectGradeRepository subjectGradeRepository;
    private final EnrollmentRepository enrollmentRepository;
    private final SchoolInfoRepository schoolInfoRepository;
    private final AttendanceRepository attendanceRepository;
    private final AuditLogService auditLogService;

    public ScoreService(ExamRepository examRepository,
                        GradingScaleRepository gradingScaleRepository,
                        ScoreRepository scoreRepository,
                        ScoreLockRepository scoreLockRepository,
                        ResultSummaryRepository resultSummaryRepository,
                        HonorRollRepository honorRollRepository,
                        AcademicYearRepository academicYearRepository,
                        TermRepository termRepository,
                        SchoolClassRepository schoolClassRepository,
                        SubjectRepository subjectRepository,
                        ClassSubjectTeacherRepository classSubjectTeacherRepository,
                        SubjectGradeRepository subjectGradeRepository,
                        EnrollmentRepository enrollmentRepository,
                        SchoolInfoRepository schoolInfoRepository,
                        AttendanceRepository attendanceRepository,
                        AuditLogService auditLogService) {
        this.examRepository = examRepository;
        this.gradingScaleRepository = gradingScaleRepository;
        this.scoreRepository = scoreRepository;
        this.scoreLockRepository = scoreLockRepository;
        this.resultSummaryRepository = resultSummaryRepository;
        this.honorRollRepository = honorRollRepository;
        this.academicYearRepository = academicYearRepository;
        this.termRepository = termRepository;
        this.schoolClassRepository = schoolClassRepository;
        this.subjectRepository = subjectRepository;
        this.classSubjectTeacherRepository = classSubjectTeacherRepository;
        this.subjectGradeRepository = subjectGradeRepository;
        this.enrollmentRepository = enrollmentRepository;
        this.schoolInfoRepository = schoolInfoRepository;
        this.attendanceRepository = attendanceRepository;
        this.auditLogService = auditLogService;
    }

    // =========================================================================
    // ១. ការគ្រប់គ្រងការប្រឡង (Exams)
    // =========================================================================

    @Transactional(readOnly = true)
    public List<ExamDto> getExams(Long academicYearId) {
        List<Exam> exams;
        if (academicYearId != null) {
            exams = examRepository.findByAcademicYearIdAndIsDeletedOrderByIdDesc(academicYearId, 0);
        } else {
            exams = examRepository.findByIsDeletedOrderByIdDesc(0);
        }
        return exams.stream().map(this::mapToExamDto).collect(Collectors.toList());
    }

    public ExamDto createExam(CreateExamRequest req, String currentUsername) {
        AcademicYear academicYear = academicYearRepository.findByIdAndIsDeleted(req.getAcademicYearId(), 0)
                .orElseThrow(() -> new ResourceNotFoundException("រកមិនឃើញឆ្នាំសិក្សា ID: " + req.getAcademicYearId()));

        Term term = null;
        if (req.getTermId() != null) {
            term = termRepository.findByIdAndIsDeleted(req.getTermId(), 0)
                    .orElseThrow(() -> new ResourceNotFoundException("រកមិនឃើញឆមាស ID: " + req.getTermId()));
        }

        Exam exam = new Exam();
        exam.setName(req.getName());
        exam.setExamType(req.getExamType());
        exam.setAcademicYear(academicYear);
        exam.setTerm(term);
        exam.setExamMonth(req.getExamMonth());
        exam.setStartDate(req.getStartDate());
        exam.setEndDate(req.getEndDate());
        exam.setDescription(req.getDescription());
        exam.setIsActive(1);
        exam.setCreatedBy(currentUsername != null ? currentUsername : "SYSTEM");
        exam.setUpdatedBy(exam.getCreatedBy());

        Exam saved = examRepository.save(exam);
        auditLogService.record("CREATE", "EXAM", String.valueOf(saved.getId()),
                "បង្កើតការប្រឡងថ្មី៖ " + saved.getName(), null, saved.getName(), currentUsername, null, 1L);
        return mapToExamDto(saved);
    }

    private ExamDto mapToExamDto(Exam exam) {
        ExamDto dto = new ExamDto();
        dto.setId(exam.getId());
        dto.setName(exam.getName());
        dto.setExamType(exam.getExamType());
        if (exam.getAcademicYear() != null) {
            dto.setAcademicYearId(exam.getAcademicYear().getId());
            dto.setAcademicYearName(exam.getAcademicYear().getName());
        }
        if (exam.getTerm() != null) {
            dto.setTermId(exam.getTerm().getId());
            dto.setTermName(exam.getTerm().getName());
        }
        dto.setExamMonth(exam.getExamMonth());
        dto.setStartDate(exam.getStartDate());
        dto.setEndDate(exam.getEndDate());
        dto.setDescription(exam.getDescription());
        dto.setIsActive(exam.getIsActive());
        return dto;
    }

    // =========================================================================
    // ២. កម្រិតពិន្ទុ និងនិទ្ទេស (Grading Scales)
    // =========================================================================

    @Transactional(readOnly = true)
    public List<GradingScaleDto> getGradingScales() {
        return gradingScaleRepository.findByIsDeletedOrderBySortOrderAsc(0).stream()
                .map(gs -> {
                    GradingScaleDto dto = new GradingScaleDto();
                    dto.setId(gs.getId());
                    dto.setMinScore(gs.getMinScore());
                    dto.setMaxScore(gs.getMaxScore());
                    dto.setGradeLetter(gs.getGradeLetter());
                    dto.setDescriptionKm(gs.getDescriptionKm());
                    dto.setGpaValue(gs.getGpaValue());
                    dto.setSortOrder(gs.getSortOrder());
                    return dto;
                }).collect(Collectors.toList());
    }

    public GradingScale determineGrade(BigDecimal score) {
        if (score == null) return null;
        List<GradingScale> scales = gradingScaleRepository.findByIsDeletedOrderBySortOrderAsc(0);
        for (GradingScale scale : scales) {
            if (score.compareTo(scale.getMinScore()) >= 0 && score.compareTo(scale.getMaxScore()) <= 0) {
                return scale;
            }
        }
        return scales.isEmpty() ? null : scales.get(scales.size() - 1);
    }

    // =========================================================================
    // ៣. ក្រឡាបញ្ជូលពិន្ទុ (Score Entry Grid) & រក្សាទុកពិន្ទុ
    // =========================================================================

    @Transactional(readOnly = true)
    public ScoreGridDto getScoreGrid(Long examId, Long classId, Long subjectId) {
        Exam exam = examRepository.findByIdAndIsDeleted(examId, 0)
                .orElseThrow(() -> new ResourceNotFoundException("រកមិនឃើញការប្រឡង ID: " + examId));
        SchoolClass schoolClass = schoolClassRepository.findByIdAndIsDeleted(classId, 0)
                .orElseThrow(() -> new ResourceNotFoundException("រកមិនឃើញថ្នាក់រៀន ID: " + classId));
        Subject subject = subjectRepository.findByIdAndIsDeleted(subjectId, 0)
                .orElseThrow(() -> new ResourceNotFoundException("រកមិនឃើញមុខវិជ្ជា ID: " + subjectId));

        ScoreGridDto grid = new ScoreGridDto();
        grid.setExamId(exam.getId());
        grid.setExamName(exam.getName());
        grid.setClassId(schoolClass.getId());
        grid.setClassName(schoolClass.getName());
        grid.setSubjectId(subject.getId());
        grid.setSubjectNameKm(subject.getNameKm());
        grid.setSubjectCode(subject.getCode());
        grid.setMaxScore(subject.getMaxScore());
        grid.setCoefficient(subject.getCoefficient());

        // ត្រួតពិនិត្យការចាក់សោ (Score Lock Status)
        Optional<ScoreLock> lockOpt = scoreLockRepository.findByExamIdAndSchoolClassIdAndIsDeleted(examId, classId, 0);
        if (lockOpt.isPresent() && lockOpt.get().getIsLocked() == 1) {
            grid.setLocked(true);
            grid.setLockedBy(lockOpt.get().getLockedBy());
            grid.setLockedAt(lockOpt.get().getLockedAt());
        } else {
            grid.setLocked(false);
        }

        // សិស្សសកម្មទាំងអស់ក្នុងថ្នាក់
        List<Enrollment> enrollments = enrollmentRepository.findAllBySchoolClassIdAndStatusAndIsDeleted(classId, "ACTIVE", 0);
        enrollments.sort(Comparator.comparing(e -> e.getStudent().getNameKm()));

        // ពិន្ទុដែលមានស្រាប់
        List<Score> existingScores = scoreRepository.findByExamIdAndSubjectIdAndClassId(examId, subjectId, classId);
        Map<Long, Score> scoreMap = existingScores.stream()
                .collect(Collectors.toMap(s -> s.getEnrollment().getId(), s -> s, (s1, s2) -> s1));

        List<ScoreEntryItemDto> items = new ArrayList<>();
        for (Enrollment enroll : enrollments) {
            Student stu = enroll.getStudent();
            ScoreEntryItemDto item = new ScoreEntryItemDto();
            item.setEnrollmentId(enroll.getId());
            item.setStudentId(stu.getId());
            item.setStudentCode(stu.getCode());
            item.setStudentNameKm(stu.getNameKm());
            item.setStudentNameEn(stu.getNameEn());
            item.setGender(stu.getGender());
            item.setPhotoUrl(stu.getPhoto());

            Score s = scoreMap.get(enroll.getId());
            if (s != null) {
                item.setScoreValue(s.getScoreValue());
                item.setNotes(s.getNotes());
            }
            items.add(item);
        }
        grid.setStudents(items);
        return grid;
    }

    public void saveScores(SaveScoresRequest req, String currentUsername) {
        Long examId = req.getExamId();
        Long classId = req.getClassId();
        Long subjectId = req.getSubjectId();

        // វិធាន ១៖ ប្រសិនបើពិន្ទុត្រូវបានចាក់សោរ មិនអនុញ្ញាតឱ្យកែប្រែឡើយ (Lock rule)
        boolean isLocked = scoreLockRepository.existsByExamIdAndSchoolClassIdAndIsLockedAndIsDeleted(examId, classId, 1, 0);
        if (isLocked) {
            throw new BadRequestException("ពិន្ទុសម្រាប់ថ្នាក់រៀន និងការប្រឡងនេះត្រូវបានចាក់សោរួចហើយ មិនអាចកែប្រែបានឡើយ!");
        }

        Exam exam = examRepository.findByIdAndIsDeleted(examId, 0)
                .orElseThrow(() -> new ResourceNotFoundException("រកមិនឃើញការប្រឡង ID: " + examId));
        SchoolClass schoolClass = schoolClassRepository.findByIdAndIsDeleted(classId, 0)
                .orElseThrow(() -> new ResourceNotFoundException("រកមិនឃើញថ្នាក់រៀន ID: " + classId));
        Subject subject = subjectRepository.findByIdAndIsDeleted(subjectId, 0)
                .orElseThrow(() -> new ResourceNotFoundException("រកមិនឃើញមុខវិជ្ជា ID: " + subjectId));

        BigDecimal maxScore = subject.getMaxScore();

        // វិធាន ២៖ ផ្ទៀងផ្ទាត់ពិន្ទុ 0 <= score <= subject.max_score (Checklist rule: បញ្ចូលពិន្ទុ លើសអតិបរមា → ត្រូវបដិសេធ)
        for (SaveScoresRequest.ScoreInputItem item : req.getItems()) {
            BigDecimal scoreVal = item.getScoreValue();
            if (scoreVal != null) {
                if (scoreVal.compareTo(BigDecimal.ZERO) < 0 || scoreVal.compareTo(maxScore) > 0) {
                    throw new BadRequestException("ពិន្ទុមិនត្រឹមត្រូវ! ពិន្ទុត្រូវតែនៅចន្លោះ ០ ដល់ " + maxScore
                            + " សម្រាប់មុខវិជ្ជា '" + subject.getNameKm() + "' (ពិន្ទុបញ្ចូល៖ " + scoreVal + ")!");
                }
            }
        }

        for (SaveScoresRequest.ScoreInputItem item : req.getItems()) {
            if (item.getEnrollmentId() == null) continue;
            Enrollment enrollment = enrollmentRepository.findByIdAndIsDeleted(item.getEnrollmentId(), 0)
                    .orElse(null);
            if (enrollment == null) continue;

            Optional<Score> existingOpt = scoreRepository.findByExamIdAndEnrollmentIdAndSubjectIdAndIsDeleted(
                    examId, item.getEnrollmentId(), subjectId, 0);

            if (item.getScoreValue() != null) {
                Score score;
                if (existingOpt.isPresent()) {
                    score = existingOpt.get();
                    score.setScoreValue(item.getScoreValue());
                    score.setNotes(item.getNotes());
                    score.setUpdatedBy(currentUsername != null ? currentUsername : "SYSTEM");
                } else {
                    score = new Score(exam, enrollment, subject, item.getScoreValue());
                    score.setNotes(item.getNotes());
                    score.setCreatedBy(currentUsername != null ? currentUsername : "SYSTEM");
                    score.setUpdatedBy(score.getCreatedBy());
                }
                scoreRepository.save(score);
            } else if (existingOpt.isPresent()) {
                // If set to null, soft-delete
                Score score = existingOpt.get();
                score.setIsDeleted(1);
                score.setUpdatedBy(currentUsername != null ? currentUsername : "SYSTEM");
                scoreRepository.save(score);
            }
        }

        auditLogService.record("SAVE_SCORES", "SCORE", "EXAM:" + examId + "-CLASS:" + classId + "-SUBJ:" + subjectId,
                "រក្សាទុកពិន្ទុមុខវិជ្ជា '" + subject.getNameKm() + "' សម្រាប់ថ្នាក់ '" + schoolClass.getName() + "'",
                null, null, currentUsername, null, 1L);
    }

    // =========================================================================
    // ៤. ការចាក់សោ & ដោះសោពិន្ទុ (Score Lock & Unlock)
    // =========================================================================

    @Transactional(readOnly = true)
    public LockStatusDto getLockStatus(Long examId, Long classId) {
        Optional<ScoreLock> lockOpt = scoreLockRepository.findByExamIdAndSchoolClassIdAndIsDeleted(examId, classId, 0);
        if (lockOpt.isPresent()) {
            ScoreLock lock = lockOpt.get();
            return new LockStatusDto(lock.getIsLocked() == 1, lock.getLockedBy(), lock.getLockedAt(),
                    lock.getUnlockedBy(), lock.getUnlockedAt(), lock.getUnlockReason());
        }
        return new LockStatusDto(false, null, null, null, null, null);
    }

    public void lockScores(Long examId, Long classId, String currentUsername, boolean hasApprovalPrivilege) {
        if (!hasApprovalPrivilege) {
            throw new BadRequestException("មានតែនាយកសាលា ឬរដ្ឋបាលសិក្សាទេដែលអាចចាក់សោពិន្ទុបាន!");
        }

        Exam exam = examRepository.findByIdAndIsDeleted(examId, 0)
                .orElseThrow(() -> new ResourceNotFoundException("រកមិនឃើញការប្រឡង ID: " + examId));
        SchoolClass schoolClass = schoolClassRepository.findByIdAndIsDeleted(classId, 0)
                .orElseThrow(() -> new ResourceNotFoundException("រកមិនឃើញថ្នាក់រៀន ID: " + classId));

        ScoreLock scoreLock = scoreLockRepository.findByExamIdAndSchoolClassIdAndIsDeleted(examId, classId, 0)
                .orElseGet(() -> new ScoreLock(exam, schoolClass, currentUsername));

        scoreLock.setIsLocked(1);
        scoreLock.setLockedBy(currentUsername != null ? currentUsername : "SYSTEM");
        scoreLock.setLockedAt(LocalDateTime.now());
        scoreLock.setUpdatedBy(scoreLock.getLockedBy());
        ScoreLock saved = scoreLockRepository.save(scoreLock);

        auditLogService.record("LOCK_SCORES", "SCORE_LOCK", String.valueOf(saved.getId()),
                "ចាក់សោពិន្ទុសម្រាប់ការប្រឡង '" + exam.getName() + "' ថ្នាក់ '" + schoolClass.getName() + "'",
                "UNLOCKED", "LOCKED", currentUsername, null, 1L);
    }

    public void unlockScores(Long examId, Long classId, String reason, String currentUsername, boolean hasApprovalPrivilege) {
        if (!hasApprovalPrivilege) {
            throw new BadRequestException("មានតែនាយកសាលា ឬរដ្ឋបាលសិក្សាទេដែលអាចដោះសោពិន្ទុបាន!");
        }
        if (reason == null || reason.trim().isEmpty()) {
            throw new BadRequestException("សូមបញ្ចូលមូលហេតុនៃការដោះសោពិន្ទុ!");
        }

        Exam exam = examRepository.findByIdAndIsDeleted(examId, 0)
                .orElseThrow(() -> new ResourceNotFoundException("រកមិនឃើញការប្រឡង ID: " + examId));
        SchoolClass schoolClass = schoolClassRepository.findByIdAndIsDeleted(classId, 0)
                .orElseThrow(() -> new ResourceNotFoundException("រកមិនឃើញថ្នាក់រៀន ID: " + classId));

        ScoreLock scoreLock = scoreLockRepository.findByExamIdAndSchoolClassIdAndIsDeleted(examId, classId, 0)
                .orElseThrow(() -> new BadRequestException("ពិន្ទុសម្រាប់ថ្នាក់នេះមិនទាន់ត្រូវបានចាក់សោរនៅឡើយទេ!"));

        scoreLock.setIsLocked(0);
        scoreLock.setUnlockedBy(currentUsername != null ? currentUsername : "SYSTEM");
        scoreLock.setUnlockedAt(LocalDateTime.now());
        scoreLock.setUnlockReason(reason.trim());
        scoreLock.setUpdatedBy(scoreLock.getUnlockedBy());
        scoreLockRepository.save(scoreLock);

        // កត់ត្រាសវនកម្ម (Audit Entry) ជាមួយមូលហេតុជាក់លាក់តាម Rule
        auditLogService.record("UNLOCK_SCORES", "SCORE_LOCK", String.valueOf(scoreLock.getId()),
                "ដោះសោពិន្ទុសម្រាប់ការប្រឡង '" + exam.getName() + "' ថ្នាក់ '" + schoolClass.getName()
                        + "' ដោយមូលហេតុ៖ " + reason.trim(),
                "LOCKED", "UNLOCKED: " + reason.trim(), currentUsername, null, 1L);
    }

    // =========================================================================
    // ៥. គណនាលទ្ធផល សរុប មធ្យមភាគ និងចំណាត់ថ្នាក់ (Compute Results & Ranking)
    // =========================================================================

    public ClassResultSheetDto computeResults(Long examId, Long classId, String currentUsername) {
        Exam exam = examRepository.findByIdAndIsDeleted(examId, 0)
                .orElseThrow(() -> new ResourceNotFoundException("រកមិនឃើញការប្រឡង ID: " + examId));
        SchoolClass schoolClass = schoolClassRepository.findByIdAndIsDeleted(classId, 0)
                .orElseThrow(() -> new ResourceNotFoundException("រកមិនឃើញថ្នាក់រៀន ID: " + classId));

        // មុខវិជ្ជាទាំងអស់ដែលបានចាត់ចែងក្នុងថ្នាក់
        List<ClassSubjectTeacher> cstList = classSubjectTeacherRepository.findAllBySchoolClassIdAndIsDeleted(classId, 0);
        List<Subject> subjects = new ArrayList<>();
        if (!cstList.isEmpty()) {
            subjects = cstList.stream().map(ClassSubjectTeacher::getSubject).distinct().collect(Collectors.toList());
        } else if (schoolClass.getGrade() != null) {
            // Fallback to subjects defined for grade
            List<SubjectGrade> sgList = subjectGradeRepository.findAllByGradeIdAndIsDeleted(schoolClass.getGrade().getId(), 0);
            subjects = sgList.stream().map(SubjectGrade::getSubject).distinct().collect(Collectors.toList());
        }

        if (subjects.isEmpty()) {
            throw new BadRequestException("ថ្នាក់រៀននេះមិនទាន់មានមុខវិជ្ជាត្រូវបានចាត់ចែងនៅឡើយទេ!");
        }

        // សិស្សទាំងអស់ក្នុងថ្នាក់
        List<Enrollment> enrollments = enrollmentRepository.findAllBySchoolClassIdAndStatusAndIsDeleted(classId, "ACTIVE", 0);
        if (enrollments.isEmpty()) {
            throw new BadRequestException("ថ្នាក់រៀននេះមិនទាន់មានសិស្សចុះឈ្មោះចូលរៀននៅឡើយទេ!");
        }

        // ពិន្ទុទាំងអស់
        List<Score> scores = scoreRepository.findByExamIdAndClassId(examId, classId);
        Map<Long, Map<Long, BigDecimal>> studentSubjectScores = new HashMap<>();
        for (Score s : scores) {
            studentSubjectScores.computeIfAbsent(s.getEnrollment().getId(), k -> new HashMap<>())
                    .put(s.getSubject().getId(), s.getScoreValue());
        }

        // គណនាពិន្ទុសរុប និងមធ្យមភាគសម្រាប់សិស្សម្នាក់ៗ
        class TempResult {
            Enrollment enrollment;
            BigDecimal totalScore = BigDecimal.ZERO;
            BigDecimal totalCoeff = BigDecimal.ZERO;
            BigDecimal average = BigDecimal.ZERO;
            int rank = 1;
            String letter = "F";
            int passed = 0;
            Map<Long, BigDecimal> scoresMap = new HashMap<>();
        }

        List<TempResult> results = new ArrayList<>();
        for (Enrollment enroll : enrollments) {
            TempResult tr = new TempResult();
            tr.enrollment = enroll;
            Map<Long, BigDecimal> sMap = studentSubjectScores.getOrDefault(enroll.getId(), Collections.emptyMap());
            tr.scoresMap = sMap;

            BigDecimal weightedTotal = BigDecimal.ZERO;
            BigDecimal coeffSum = BigDecimal.ZERO;

            for (Subject subj : subjects) {
                BigDecimal scoreVal = sMap.get(subj.getId());
                if (scoreVal != null) {
                    BigDecimal coeff = subj.getCoefficient() != null ? subj.getCoefficient() : BigDecimal.ONE;
                    weightedTotal = weightedTotal.add(scoreVal.multiply(coeff));
                    coeffSum = coeffSum.add(coeff);
                }
            }

            tr.totalScore = weightedTotal.setScale(2, RoundingMode.HALF_UP);
            tr.totalCoeff = coeffSum.setScale(2, RoundingMode.HALF_UP);
            if (coeffSum.compareTo(BigDecimal.ZERO) > 0) {
                tr.average = weightedTotal.divide(coeffSum, 2, RoundingMode.HALF_UP);
            } else {
                tr.average = BigDecimal.ZERO;
            }

            GradingScale scale = determineGrade(tr.average);
            tr.letter = scale != null ? scale.getGradeLetter() : "F";
            tr.passed = tr.average.compareTo(BigDecimal.valueOf(50)) >= 0 ? 1 : 0;
            results.add(tr);
        }

        // =====================================================================
        // វិធានចំណាត់ថ្នាក់៖ ពិន្ទុស្មើ = ចំណាត់ថ្នាក់ដូចគ្នា (Equal totals get the same rank!)
        // =====================================================================
        results.sort((a, b) -> b.totalScore.compareTo(a.totalScore));

        for (int i = 0; i < results.size(); i++) {
            if (i == 0) {
                results.get(i).rank = 1;
            } else {
                TempResult prev = results.get(i - 1);
                TempResult curr = results.get(i);
                if (curr.totalScore.compareTo(prev.totalScore) == 0) {
                    curr.rank = prev.rank; // ស្មើពិន្ទុ = ចំណាត់ថ្នាក់ដូចគ្នា
                } else {
                    curr.rank = i + 1; // Standard competition ranking
                }
            }
        }

        // រក្សាទុក ឬធ្វើបច្ចុប្បន្នភាពលទ្ធផលក្នុង RESULT_SUMMARY (Upsert ដើម្បីជៀសវាងបញ្ហា Unique Constraint)
        for (TempResult tr : results) {
            Optional<ResultSummary> existingOpt = resultSummaryRepository
                    .findByExamIdAndEnrollmentIdAndIsDeleted(examId, tr.enrollment.getId(), 0);
            ResultSummary summary;
            if (existingOpt.isPresent()) {
                summary = existingOpt.get();
                summary.setTotalScore(tr.totalScore);
                summary.setTotalCoefficient(tr.totalCoeff);
                summary.setAverageScore(tr.average);
                summary.setRankPosition(tr.rank);
                summary.setGradeLetter(tr.letter);
                summary.setPassed(tr.passed);
                summary.setComputedAt(LocalDateTime.now());
                summary.setComputedBy(currentUsername != null ? currentUsername : "SYSTEM");
            } else {
                summary = new ResultSummary(
                        exam, tr.enrollment, schoolClass,
                        tr.totalScore, tr.totalCoeff, tr.average,
                        tr.rank, tr.letter, tr.passed, currentUsername
                );
            }
            resultSummaryRepository.save(summary);
        }

        // =====================================================================
        // បច្ចុប្បន្នភាពតារាងកិត្តិយស (HONOR_ROLL Update)
        // សិស្សដែលមានចំណាត់ថ្នាក់កំពូល (Rank 1 ដល់ 3) ត្រូវបញ្ចូលទៅក្នុង Honor Roll
        // =====================================================================
        List<HonorRoll> existingHonorList = honorRollRepository
                .findByExamIdAndSchoolClassIdAndIsDeletedOrderByRankPositionAsc(examId, classId, 0);
        Map<Long, HonorRoll> honorMap = existingHonorList.stream()
                .collect(Collectors.toMap(h -> h.getEnrollment().getId(), h -> h, (h1, h2) -> h1));

        Set<Long> qualifiedEnrollmentIds = new HashSet<>();
        AcademicYear acadYear = exam.getAcademicYear();

        for (TempResult tr : results) {
            if (tr.rank <= 3) {
                qualifiedEnrollmentIds.add(tr.enrollment.getId());
                String honorTitle = "សិស្សពូកែ ចំណាត់ថ្នាក់លេខ " + tr.rank;
                HonorRoll hr = honorMap.get(tr.enrollment.getId());
                if (hr != null) {
                    hr.setRankPosition(tr.rank);
                    hr.setTotalScore(tr.totalScore);
                    hr.setAverageScore(tr.average);
                    hr.setGradeLetter(tr.letter);
                    hr.setHonorTitleKm(honorTitle);
                    hr.setUpdatedBy(currentUsername != null ? currentUsername : "SYSTEM");
                } else {
                    hr = new HonorRoll(
                            exam, schoolClass, tr.enrollment, acadYear,
                            tr.rank, tr.totalScore, tr.average, tr.letter,
                            honorTitle, "CLASS_TOP"
                    );
                    hr.setCreatedBy(currentUsername != null ? currentUsername : "SYSTEM");
                    hr.setUpdatedBy(hr.getCreatedBy());
                }
                honorRollRepository.save(hr);
            }
        }

        for (HonorRoll oldHr : existingHonorList) {
            if (!qualifiedEnrollmentIds.contains(oldHr.getEnrollment().getId())) {
                oldHr.setIsDeleted(1);
                honorRollRepository.save(oldHr);
            }
        }

        auditLogService.record("COMPUTE_RESULTS", "RESULT_SUMMARY", "EXAM:" + examId + "-CLASS:" + classId,
                "គណនាចំណាត់ថ្នាក់ និងលទ្ធផលប្រឡង '" + exam.getName() + "' ថ្នាក់ '" + schoolClass.getName() + "'",
                null, null, currentUsername, null, 1L);

        return getClassResultSheet(examId, classId);
    }

    // =========================================================================
    // ៦. តារាងពិន្ទុរួមប្រចាំថ្នាក់ (Class Result Sheet)
    // =========================================================================

    @Transactional(readOnly = true)
    public ClassResultSheetDto getClassResultSheet(Long examId, Long classId) {
        Exam exam = examRepository.findByIdAndIsDeleted(examId, 0)
                .orElseThrow(() -> new ResourceNotFoundException("រកមិនឃើញការប្រឡង ID: " + examId));
        SchoolClass schoolClass = schoolClassRepository.findByIdAndIsDeleted(classId, 0)
                .orElseThrow(() -> new ResourceNotFoundException("រកមិនឃើញថ្នាក់រៀន ID: " + classId));

        ClassResultSheetDto sheet = new ClassResultSheetDto();
        sheet.setExamId(exam.getId());
        sheet.setExamName(exam.getName());
        sheet.setExamType(exam.getExamType());
        sheet.setClassId(schoolClass.getId());
        sheet.setClassName(schoolClass.getName());
        if (exam.getAcademicYear() != null) {
            sheet.setAcademicYearName(exam.getAcademicYear().getName());
        }
        if (exam.getTerm() != null) {
            sheet.setTermName(exam.getTerm().getName());
        }

        boolean isLocked = scoreLockRepository.existsByExamIdAndSchoolClassIdAndIsLockedAndIsDeleted(examId, classId, 1, 0);
        sheet.setLocked(isLocked);

        // Subjects list
        List<ClassSubjectTeacher> cstList = classSubjectTeacherRepository.findAllBySchoolClassIdAndIsDeleted(classId, 0);
        List<Subject> subjects = new ArrayList<>();
        if (!cstList.isEmpty()) {
            subjects = cstList.stream().map(ClassSubjectTeacher::getSubject).distinct().collect(Collectors.toList());
        } else if (schoolClass.getGrade() != null) {
            List<SubjectGrade> sgList = subjectGradeRepository.findAllByGradeIdAndIsDeleted(schoolClass.getGrade().getId(), 0);
            subjects = sgList.stream().map(SubjectGrade::getSubject).distinct().collect(Collectors.toList());
        }

        sheet.setSubjects(subjects.stream().map(s -> new ClassResultSheetDto.SubjectHeaderDto(
                s.getId(), s.getCode(), s.getNameKm(), s.getCoefficient(), s.getMaxScore()
        )).collect(Collectors.toList()));

        // Scores map
        List<Score> scores = scoreRepository.findByExamIdAndClassId(examId, classId);
        Map<Long, Map<Long, BigDecimal>> studentSubjectScores = new HashMap<>();
        for (Score s : scores) {
            studentSubjectScores.computeIfAbsent(s.getEnrollment().getId(), k -> new HashMap<>())
                    .put(s.getSubject().getId(), s.getScoreValue());
        }

        // Result summaries
        List<ResultSummary> summaries = resultSummaryRepository
                .findByExamIdAndSchoolClassIdAndIsDeletedOrderByRankPositionAsc(examId, classId, 0);
        Map<Long, ResultSummary> summaryMap = summaries.stream()
                .collect(Collectors.toMap(r -> r.getEnrollment().getId(), r -> r, (r1, r2) -> r1));

        List<Enrollment> enrollments = enrollmentRepository.findAllBySchoolClassIdAndStatusAndIsDeleted(classId, "ACTIVE", 0);

        List<ClassResultSheetDto.StudentResultRowDto> rows = new ArrayList<>();
        for (Enrollment enroll : enrollments) {
            Student stu = enroll.getStudent();
            ClassResultSheetDto.StudentResultRowDto row = new ClassResultSheetDto.StudentResultRowDto();
            row.setEnrollmentId(enroll.getId());
            row.setStudentId(stu.getId());
            row.setStudentCode(stu.getCode());
            row.setStudentNameKm(stu.getNameKm());
            row.setStudentNameEn(stu.getNameEn());
            row.setGender(stu.getGender());
            row.setPhotoUrl(stu.getPhoto());
            row.setSubjectScores(studentSubjectScores.getOrDefault(enroll.getId(), new HashMap<>()));

            ResultSummary rs = summaryMap.get(enroll.getId());
            if (rs != null) {
                row.setTotalScore(rs.getTotalScore());
                row.setTotalCoefficient(rs.getTotalCoefficient());
                row.setAverageScore(rs.getAverageScore());
                row.setRankPosition(rs.getRankPosition());
                row.setGradeLetter(rs.getGradeLetter());
                row.setPassed(rs.getPassed() == 1);
            }
            rows.add(row);
        }

        // Order rows by rank position ASC (or by name if no rank yet)
        rows.sort((a, b) -> {
            if (a.getRankPosition() != null && b.getRankPosition() != null) {
                return a.getRankPosition().compareTo(b.getRankPosition());
            } else if (a.getRankPosition() != null) {
                return -1;
            } else if (b.getRankPosition() != null) {
                return 1;
            }
            return a.getStudentNameKm().compareTo(b.getStudentNameKm());
        });

        sheet.setRows(rows);
        return sheet;
    }

    // =========================================================================
    // ៧. តារាងកិត្តិយស (Honor Roll)
    // =========================================================================

    @Transactional(readOnly = true)
    public List<HonorRollItemDto> getHonorRoll(Long examId, Long classId, Long academicYearId, Integer topN) {
        List<HonorRoll> list;
        if (examId != null && classId != null) {
            list = honorRollRepository.findByExamIdAndSchoolClassIdAndIsDeletedOrderByRankPositionAsc(examId, classId, 0);
        } else if (examId != null) {
            list = honorRollRepository.findByExamIdAndIsDeletedOrderByRankPositionAsc(examId, 0);
        } else if (academicYearId != null) {
            list = honorRollRepository.findByAcademicYearIdAndHonorTypeAndIsDeletedOrderByRankPositionAsc(academicYearId, "CLASS_TOP", 0);
        } else {
            list = honorRollRepository.findAll().stream()
                    .filter(h -> h.getIsDeleted() == 0)
                    .sorted(Comparator.comparing(HonorRoll::getRankPosition))
                    .collect(Collectors.toList());
        }

        List<HonorRollItemDto> dtoList = list.stream().map(h -> {
            HonorRollItemDto dto = new HonorRollItemDto();
            dto.setId(h.getId());
            dto.setExamId(h.getExam().getId());
            dto.setExamName(h.getExam().getName());
            dto.setClassId(h.getSchoolClass().getId());
            dto.setClassName(h.getSchoolClass().getName());
            dto.setEnrollmentId(h.getEnrollment().getId());
            Student s = h.getEnrollment().getStudent();
            dto.setStudentId(s.getId());
            dto.setStudentCode(s.getCode());
            dto.setStudentNameKm(s.getNameKm());
            dto.setStudentNameEn(s.getNameEn());
            dto.setGender(s.getGender());
            dto.setPhotoUrl(s.getPhoto());
            dto.setRankPosition(h.getRankPosition());
            dto.setTotalScore(h.getTotalScore());
            dto.setAverageScore(h.getAverageScore());
            dto.setGradeLetter(h.getGradeLetter());
            dto.setHonorTitleKm(h.getHonorTitleKm());
            dto.setHonorType(h.getHonorType());
            return dto;
        }).collect(Collectors.toList());

        if (topN != null && topN > 0) {
            return dtoList.stream().limit(topN).collect(Collectors.toList());
        }
        return dtoList;
    }

    // =========================================================================
    // ៨. ព្រឹត្តិបត្រពិន្ទុ / សន្លឹកពិន្ទុផ្លូវការ (Printable Khmer Report Card)
    // =========================================================================

    @Transactional(readOnly = true)
    public ReportCardDto getReportCard(Long examId, Long enrollmentId) {
        Exam exam = examRepository.findByIdAndIsDeleted(examId, 0)
                .orElseThrow(() -> new ResourceNotFoundException("រកមិនឃើញការប្រឡង ID: " + examId));
        Enrollment enrollment = enrollmentRepository.findByIdAndIsDeleted(enrollmentId, 0)
                .orElseThrow(() -> new ResourceNotFoundException("រកមិនឃើញការចុះឈ្មោះ ID: " + enrollmentId));

        Student student = enrollment.getStudent();
        SchoolClass schoolClass = enrollment.getSchoolClass();

        ReportCardDto card = new ReportCardDto();

        // ព័ត៌មានគ្រឹះស្ថាន
        Optional<SchoolInfo> schoolInfoOpt = schoolInfoRepository.findFirstByIsDeletedOrderByIdAsc(0);
        if (schoolInfoOpt.isPresent()) {
            SchoolInfo info = schoolInfoOpt.get();
            card.setSchoolNameKm(info.getNameKm());
            card.setSchoolNameEn(info.getNameEn());
            card.setAddress(info.getAddress());
            card.setPhone(info.getPhone());
            card.setDirectorName(info.getDirectorName());
            card.setLogoUrl(info.getLogo());
            card.setStampUrl(info.getStampImage());
            card.setSignatureUrl(info.getSignatureImage());
        }

        // ព័ត៌មានសិស្ស & ថ្នាក់រៀន
        card.setStudentId(student.getId());
        card.setEnrollmentId(enrollment.getId());
        card.setStudentCode(student.getCode());
        card.setStudentNameKm(student.getNameKm());
        card.setStudentNameEn(student.getNameEn());
        card.setGender(student.getGender());
        card.setDob(student.getDob());
        card.setClassName(schoolClass.getName());
        if (schoolClass.getGrade() != null) {
            card.setGradeNameKm(schoolClass.getGrade().getNameKm());
        }
        if (exam.getAcademicYear() != null) {
            card.setAcademicYearName(exam.getAcademicYear().getName());
        }
        if (exam.getTerm() != null) {
            card.setTermName(exam.getTerm().getName());
        }
        card.setExamName(exam.getName());
        if (schoolClass.getHomeroomTeacher() != null) {
            card.setHomeroomTeacherName(schoolClass.getHomeroomTeacher().getNameKm());
        }

        // ចំនួនសិស្សសរុបក្នុងថ្នាក់
        long totalStudents = enrollmentRepository.countBySchoolClassIdAndStatusAndIsDeleted(schoolClass.getId(), "ACTIVE", 0);
        card.setTotalStudentsInClass((int) totalStudents);

        // មុខវិជ្ជា និងពិន្ទុ
        List<ClassSubjectTeacher> cstList = classSubjectTeacherRepository.findAllBySchoolClassIdAndIsDeleted(schoolClass.getId(), 0);
        Map<Long, String> teacherMap = cstList.stream().collect(Collectors.toMap(
                c -> c.getSubject().getId(),
                c -> c.getTeacher() != null ? c.getTeacher().getNameKm() : "",
                (t1, t2) -> t1
        ));

        List<Subject> subjects = new ArrayList<>();
        if (!cstList.isEmpty()) {
            subjects = cstList.stream().map(ClassSubjectTeacher::getSubject).distinct().collect(Collectors.toList());
        } else if (schoolClass.getGrade() != null) {
            List<SubjectGrade> sgList = subjectGradeRepository.findAllByGradeIdAndIsDeleted(schoolClass.getGrade().getId(), 0);
            subjects = sgList.stream().map(SubjectGrade::getSubject).distinct().collect(Collectors.toList());
        }

        List<Score> studentScores = scoreRepository.findByExamIdAndEnrollmentIdAndIsDeleted(examId, enrollmentId, 0);
        Map<Long, Score> scoreMap = studentScores.stream().collect(Collectors.toMap(s -> s.getSubject().getId(), s -> s, (s1, s2) -> s1));

        List<ReportCardDto.SubjectScoreLineDto> lines = new ArrayList<>();
        BigDecimal totalScore = BigDecimal.ZERO;
        BigDecimal totalCoeff = BigDecimal.ZERO;

        for (Subject subj : subjects) {
            ReportCardDto.SubjectScoreLineDto line = new ReportCardDto.SubjectScoreLineDto();
            line.setSubjectId(subj.getId());
            line.setSubjectNameKm(subj.getNameKm());
            line.setCoefficient(subj.getCoefficient());
            line.setMaxScore(subj.getMaxScore());
            line.setTeacherName(teacherMap.getOrDefault(subj.getId(), ""));

            Score s = scoreMap.get(subj.getId());
            if (s != null) {
                line.setScoreValue(s.getScoreValue());
                BigDecimal coeff = subj.getCoefficient() != null ? subj.getCoefficient() : BigDecimal.ONE;
                BigDecimal weighted = s.getScoreValue().multiply(coeff).setScale(2, RoundingMode.HALF_UP);
                line.setWeightedScore(weighted);
                totalScore = totalScore.add(weighted);
                totalCoeff = totalCoeff.add(coeff);

                GradingScale gs = determineGrade(s.getScoreValue());
                line.setGradeLetter(gs != null ? gs.getGradeLetter() : "-");
            }
            lines.add(line);
        }
        card.setSubjects(lines);

        // លទ្ធផលសរុប (Result Summary)
        Optional<ResultSummary> rsOpt = resultSummaryRepository.findByExamIdAndEnrollmentIdAndIsDeleted(examId, enrollmentId, 0);
        if (rsOpt.isPresent()) {
            ResultSummary rs = rsOpt.get();
            card.setTotalScore(rs.getTotalScore());
            card.setTotalCoefficient(rs.getTotalCoefficient());
            card.setAverageScore(rs.getAverageScore());
            card.setRankPosition(rs.getRankPosition());
            card.setGradeLetter(rs.getGradeLetter());
            card.setPassed(rs.getPassed() == 1);
            GradingScale gs = determineGrade(rs.getAverageScore());
            if (gs != null) card.setDescriptionKm(gs.getDescriptionKm());
        } else {
            card.setTotalScore(totalScore);
            card.setTotalCoefficient(totalCoeff);
            if (totalCoeff.compareTo(BigDecimal.ZERO) > 0) {
                BigDecimal avg = totalScore.divide(totalCoeff, 2, RoundingMode.HALF_UP);
                card.setAverageScore(avg);
                GradingScale gs = determineGrade(avg);
                if (gs != null) {
                    card.setGradeLetter(gs.getGradeLetter());
                    card.setDescriptionKm(gs.getDescriptionKm());
                }
                card.setPassed(avg.compareTo(BigDecimal.valueOf(50)) >= 0);
            }
            card.setRankPosition(1);
        }

        // ស្ថិតិវត្តមានសិស្ស
        long present = attendanceRepository.countByEnrollmentIdAndStatusAndIsDeleted(enrollmentId, "PRESENT", 0);
        long absent = attendanceRepository.countByEnrollmentIdAndStatusAndIsDeleted(enrollmentId, "ABSENT", 0);
        long permission = attendanceRepository.countByEnrollmentIdAndStatusAndIsDeleted(enrollmentId, "PERMISSION", 0);
        long late = attendanceRepository.countByEnrollmentIdAndStatusAndIsDeleted(enrollmentId, "LATE", 0);
        card.setAttendancePresentCount((int) present);
        card.setAttendanceAbsentCount((int) absent);
        card.setAttendancePermissionCount((int) permission);
        card.setAttendanceLateCount((int) late);

        return card;
    }

    // =========================================================================
    // ៩. នាំចេញ & នាំចូល Excel (Excel Import & Export)
    // =========================================================================

    @Transactional(readOnly = true)
    public byte[] exportScoreTemplateToExcel(Long examId, Long classId, Long subjectId) {
        ScoreGridDto grid = getScoreGrid(examId, classId, subjectId);

        try (Workbook workbook = new XSSFWorkbook(); ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            Sheet sheet = workbook.createSheet("ScoreEntry");

            // Title row
            Row titleRow = sheet.createRow(0);
            titleRow.createCell(0).setCellValue("តារាងបញ្ចូលពិន្ទុ៖ " + grid.getExamName() + " - " + grid.getClassName() + " - " + grid.getSubjectNameKm());

            // Header row
            Row headerRow = sheet.createRow(2);
            String[] headers = {"ល.រ", "អត្តលេខ", "ឈ្មោះសិស្ស (ខ្មែរ)", "ឈ្មោះឡាតាំង", "ភេទ", "ពិន្ទុ (អតិបរមា: " + grid.getMaxScore() + ")", "កំណត់សម្គាល់"};
            for (int i = 0; i < headers.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(headers[i]);
            }

            int rowIdx = 3;
            int seq = 1;
            for (ScoreEntryItemDto stu : grid.getStudents()) {
                Row row = sheet.createRow(rowIdx++);
                row.createCell(0).setCellValue(seq++);
                row.createCell(1).setCellValue(stu.getStudentCode());
                row.createCell(2).setCellValue(stu.getStudentNameKm());
                row.createCell(3).setCellValue(stu.getStudentNameEn() != null ? stu.getStudentNameEn() : "");
                row.createCell(4).setCellValue(stu.getGender());
                if (stu.getScoreValue() != null) {
                    row.createCell(5).setCellValue(stu.getScoreValue().doubleValue());
                }
                row.createCell(6).setCellValue(stu.getNotes() != null ? stu.getNotes() : "");
            }

            for (int i = 0; i < headers.length; i++) {
                sheet.autoSizeColumn(i);
            }

            workbook.write(out);
            return out.toByteArray();
        } catch (IOException e) {
            throw new RuntimeException("បរាជ័យក្នុងការបង្កើតឯកសារ Excel: " + e.getMessage(), e);
        }
    }

    public Map<String, Object> importScoresFromExcel(Long examId, Long classId, Long subjectId, MultipartFile file, String currentUsername) {
        // ពិនិត្យការចាក់សោ
        boolean isLocked = scoreLockRepository.existsByExamIdAndSchoolClassIdAndIsLockedAndIsDeleted(examId, classId, 1, 0);
        if (isLocked) {
            throw new BadRequestException("ពិន្ទុសម្រាប់ថ្នាក់រៀន និងការប្រឡងនេះត្រូវបានចាក់សោរួចហើយ មិនអាចកែប្រែបានឡើយ!");
        }

        Subject subject = subjectRepository.findByIdAndIsDeleted(subjectId, 0)
                .orElseThrow(() -> new ResourceNotFoundException("រកមិនឃើញមុខវិជ្ជា ID: " + subjectId));
        BigDecimal maxScore = subject.getMaxScore();

        List<Enrollment> enrollments = enrollmentRepository.findAllBySchoolClassIdAndStatusAndIsDeleted(classId, "ACTIVE", 0);
        Map<String, Enrollment> enrollMap = enrollments.stream()
                .collect(Collectors.toMap(e -> e.getStudent().getCode(), e -> e, (e1, e2) -> e1));

        List<String> errors = new ArrayList<>();
        List<SaveScoresRequest.ScoreInputItem> itemsToSave = new ArrayList<>();

        try (InputStream is = file.getInputStream(); Workbook workbook = new XSSFWorkbook(is)) {
            Sheet sheet = workbook.getSheetAt(0);
            for (int r = 3; r <= sheet.getLastRowNum(); r++) {
                Row row = sheet.getRow(r);
                if (row == null) continue;

                Cell codeCell = row.getCell(1);
                if (codeCell == null) continue;
                String code = codeCell.getCellType() == CellType.STRING ? codeCell.getStringCellValue().trim() : String.valueOf((long) codeCell.getNumericCellValue());
                if (code.isEmpty()) continue;

                Enrollment enroll = enrollMap.get(code);
                if (enroll == null) {
                    errors.add("ជួរដេកទី " + (r + 1) + ": រកមិនឃើញអត្តលេខសិស្ស '" + code + "' ក្នុងថ្នាក់នេះឡើយ");
                    continue;
                }

                Cell scoreCell = row.getCell(5);
                if (scoreCell != null && scoreCell.getCellType() != CellType.BLANK) {
                    BigDecimal scoreVal;
                    if (scoreCell.getCellType() == CellType.NUMERIC) {
                        scoreVal = BigDecimal.valueOf(scoreCell.getNumericCellValue()).setScale(2, RoundingMode.HALF_UP);
                    } else {
                        try {
                            scoreVal = new BigDecimal(scoreCell.getStringCellValue().trim());
                        } catch (Exception ex) {
                            errors.add("ជួរដេកទី " + (r + 1) + ": ទម្រង់ពិន្ទុមិនត្រឹមត្រូវសម្រាប់សិស្ស " + code);
                            continue;
                        }
                    }

                    if (scoreVal.compareTo(BigDecimal.ZERO) < 0 || scoreVal.compareTo(maxScore) > 0) {
                        errors.add("ជួរដេកទី " + (r + 1) + ": សិស្ស '" + code + "' មានពិន្ទុ " + scoreVal + " លើសពីពិន្ទុអតិបរមា " + maxScore);
                        continue;
                    }

                    String note = null;
                    Cell noteCell = row.getCell(6);
                    if (noteCell != null && noteCell.getCellType() == CellType.STRING) {
                        note = noteCell.getStringCellValue().trim();
                    }

                    SaveScoresRequest.ScoreInputItem item = new SaveScoresRequest.ScoreInputItem();
                    item.setEnrollmentId(enroll.getId());
                    item.setScoreValue(scoreVal);
                    item.setNotes(note);
                    itemsToSave.add(item);
                }
            }
        } catch (IOException e) {
            throw new BadRequestException("បរាជ័យក្នុងការអានឯកសារ Excel: " + e.getMessage());
        }

        if (!errors.isEmpty()) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("errors", errors);
            response.put("importedCount", 0);
            return response;
        }

        SaveScoresRequest req = new SaveScoresRequest();
        req.setExamId(examId);
        req.setClassId(classId);
        req.setSubjectId(subjectId);
        req.setItems(itemsToSave);
        saveScores(req, currentUsername);

        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("importedCount", itemsToSave.size());
        response.put("message", "នាំចូលពិន្ទុសិស្សចំនួន " + itemsToSave.size() + " នាក់ដោយជោគជ័យ!");
        return response;
    }

    @Transactional(readOnly = true)
    public byte[] exportClassResultSheetToExcel(Long examId, Long classId) {
        ClassResultSheetDto sheetData = getClassResultSheet(examId, classId);

        try (Workbook workbook = new XSSFWorkbook(); ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            Sheet sheet = workbook.createSheet("ResultSheet");

            Row titleRow = sheet.createRow(0);
            titleRow.createCell(0).setCellValue("តារាងពិន្ទុរួម៖ " + sheetData.getExamName() + " - " + sheetData.getClassName());

            Row headerRow = sheet.createRow(2);
            headerRow.createCell(0).setCellValue("ចំណាត់ថ្នាក់");
            headerRow.createCell(1).setCellValue("អត្តលេខ");
            headerRow.createCell(2).setCellValue("ឈ្មោះសិស្ស");
            headerRow.createCell(3).setCellValue("ភេទ");

            int colIdx = 4;
            for (ClassResultSheetDto.SubjectHeaderDto subj : sheetData.getSubjects()) {
                headerRow.createCell(colIdx++).setCellValue(subj.getNameKm() + " (x" + subj.getCoefficient() + ")");
            }
            headerRow.createCell(colIdx++).setCellValue("សរុប");
            headerRow.createCell(colIdx++).setCellValue("មធ្យមភាគ");
            headerRow.createCell(colIdx++).setCellValue("និទ្ទេស");
            headerRow.createCell(colIdx).setCellValue("លទ្ធផល");

            int rowIdx = 3;
            for (ClassResultSheetDto.StudentResultRowDto row : sheetData.getRows()) {
                Row r = sheet.createRow(rowIdx++);
                r.createCell(0).setCellValue(row.getRankPosition() != null ? String.valueOf(row.getRankPosition()) : "-");
                r.createCell(1).setCellValue(row.getStudentCode());
                r.createCell(2).setCellValue(row.getStudentNameKm());
                r.createCell(3).setCellValue(row.getGender());

                int cIdx = 4;
                for (ClassResultSheetDto.SubjectHeaderDto subj : sheetData.getSubjects()) {
                    BigDecimal sVal = row.getSubjectScores().get(subj.getSubjectId());
                    if (sVal != null) {
                        r.createCell(cIdx++).setCellValue(sVal.doubleValue());
                    } else {
                        r.createCell(cIdx++).setCellValue("-");
                    }
                }
                r.createCell(cIdx++).setCellValue(row.getTotalScore() != null ? row.getTotalScore().doubleValue() : 0);
                r.createCell(cIdx++).setCellValue(row.getAverageScore() != null ? row.getAverageScore().doubleValue() : 0);
                r.createCell(cIdx++).setCellValue(row.getGradeLetter() != null ? row.getGradeLetter() : "-");
                r.createCell(cIdx).setCellValue(row.isPassed() ? "ជាប់" : "ធ្លាក់");
            }

            for (int i = 0; i <= colIdx; i++) {
                sheet.autoSizeColumn(i);
            }

            workbook.write(out);
            return out.toByteArray();
        } catch (IOException e) {
            throw new RuntimeException("បរាជ័យក្នុងការបង្កើតឯកសារ Excel: " + e.getMessage(), e);
        }
    }
}
