package com.school.tracking;

import com.school.attendance.Attendance;
import com.school.attendance.AttendanceRepository;
import com.school.classroom.schoolclass.SchoolClass;
import com.school.classroom.schoolclass.SchoolClassRepository;
import com.school.common.audit.AuditLogService;
import com.school.common.exception.ResourceNotFoundException;
import com.school.institution.schoolinfo.SchoolInfo;
import com.school.institution.schoolinfo.SchoolInfoRepository;
import com.school.score.*;
import com.school.student.Enrollment;
import com.school.student.EnrollmentRepository;
import com.school.tracking.dto.ClassTrackingListDto;
import com.school.tracking.dto.SaveStudyTrackingRequest;
import com.school.tracking.dto.StudyTrackingDto;
import com.school.tracking.dto.SubjectScoreItemDto;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * សេវាកម្មគ្រប់គ្រងសៀវភៅតាមដានការសិក្សាប្រចាំខែ (Study Tracking Service)
 * វិធាន៖ ទាញយកស្ថិតិវត្តមាន (Step 7) និងពិន្ទុ/ចំណាត់ថ្នាក់ (Step 8) ដោយស្វ័យប្រវត្តិ មិនបាច់វាយម្តងទៀត
 */
@Service
public class StudyTrackingService {

    private final StudyTrackingRepository studyTrackingRepository;
    private final EnrollmentRepository enrollmentRepository;
    private final AttendanceRepository attendanceRepository;
    private final ExamRepository examRepository;
    private final ScoreRepository scoreRepository;
    private final ResultSummaryRepository resultSummaryRepository;
    private final SchoolClassRepository schoolClassRepository;
    private final SchoolInfoRepository schoolInfoRepository;
    private final AuditLogService auditLogService;

    public StudyTrackingService(
            StudyTrackingRepository studyTrackingRepository,
            EnrollmentRepository enrollmentRepository,
            AttendanceRepository attendanceRepository,
            ExamRepository examRepository,
            ScoreRepository scoreRepository,
            ResultSummaryRepository resultSummaryRepository,
            SchoolClassRepository schoolClassRepository,
            SchoolInfoRepository schoolInfoRepository,
            AuditLogService auditLogService
    ) {
        this.studyTrackingRepository = studyTrackingRepository;
        this.enrollmentRepository = enrollmentRepository;
        this.attendanceRepository = attendanceRepository;
        this.examRepository = examRepository;
        this.scoreRepository = scoreRepository;
        this.resultSummaryRepository = resultSummaryRepository;
        this.schoolClassRepository = schoolClassRepository;
        this.schoolInfoRepository = schoolInfoRepository;
        this.auditLogService = auditLogService;
    }

    /**
     * ទាញយកទិន្នន័យសៀវភៅតាមដានការសិក្សារបស់សិស្សប្រចាំខែ (Pull Attendance & Scores Automatically)
     */
    @Transactional(readOnly = true)
    public StudyTrackingDto getStudentTracking(Long enrollmentId, String trackingMonth) {
        Enrollment enrollment = enrollmentRepository.findByIdAndIsDeleted(enrollmentId, 0)
                .orElseThrow(() -> new ResourceNotFoundException("រកមិនឃើញការចុះឈ្មោះលេខ ID: " + enrollmentId));

        StudyTrackingDto dto = new StudyTrackingDto();
        dto.setEnrollmentId(enrollment.getId());
        dto.setStudentId(enrollment.getStudent().getId());
        dto.setStudentCode(enrollment.getStudent().getCode());
        dto.setStudentNameKm(enrollment.getStudent().getNameKm());
        dto.setStudentNameEn(enrollment.getStudent().getNameEn());
        dto.setGender(enrollment.getStudent().getGender());
        dto.setPhoto(enrollment.getStudent().getPhoto());
        dto.setClassId(enrollment.getSchoolClass().getId());
        dto.setClassName(enrollment.getSchoolClass().getName());
        dto.setAcademicYearName(enrollment.getAcademicYear().getName());
        dto.setTrackingMonth(trackingMonth);

        // ព័ត៌មានសាលារៀន
        Optional<SchoolInfo> schoolInfoOpt = schoolInfoRepository.findFirstByIsDeletedOrderByIdAsc(0);
        if (schoolInfoOpt.isPresent()) {
            SchoolInfo info = schoolInfoOpt.get();
            dto.setSchoolNameKm(info.getNameKm());
            dto.setSchoolNameEn(info.getNameEn());
            dto.setSchoolLogo(info.getLogo());
            dto.setDirectorName(info.getDirectorName());
        }

        // ១. ទាញយកស្ថិតិវត្តមានដោយស្វ័យប្រវត្តិ (Step 7 Attendance Integration)
        int year = 2026;
        int month = 11;
        try {
            String[] parts = trackingMonth.split("-");
            if (parts.length >= 2) {
                year = Integer.parseInt(parts[0]);
                month = Integer.parseInt(parts[1]);
            }
        } catch (Exception ignored) {}

        LocalDate startDate = LocalDate.of(year, month, 1);
        LocalDate endDate = startDate.plusMonths(1).minusDays(1);

        List<Attendance> attendances = attendanceRepository.findAllByEnrollmentIdAndDateRange(enrollmentId, startDate, endDate);
        long daysPresent = attendances.stream().filter(a -> "PRESENT".equalsIgnoreCase(a.getStatus())).count();
        long daysAbsent = attendances.stream().filter(a -> "ABSENT".equalsIgnoreCase(a.getStatus())).count();
        long daysPermission = attendances.stream().filter(a -> "PERMISSION".equalsIgnoreCase(a.getStatus())).count();
        long daysLate = attendances.stream().filter(a -> "LATE".equalsIgnoreCase(a.getStatus())).count();
        long totalDays = daysPresent + daysAbsent + daysPermission + daysLate;
        double percentage = totalDays > 0
                ? Math.round(((double) daysPresent / totalDays) * 1000.0) / 10.0
                : 100.0;

        dto.setDaysPresent(daysPresent);
        dto.setDaysAbsent(daysAbsent);
        dto.setDaysPermission(daysPermission);
        dto.setDaysLate(daysLate);
        dto.setTotalSchoolDays(totalDays);
        dto.setAttendancePercentage(percentage);

        // ២. ទាញយកពិន្ទុ និងចំណាត់ថ្នាក់ដោយស្វ័យប្រវត្តិ (Step 8 Scores/Rank Integration)
        Long acadYearId = enrollment.getAcademicYear() != null ? enrollment.getAcademicYear().getId() : null;
        Optional<Exam> examOpt = Optional.empty();
        if (acadYearId != null) {
            examOpt = examRepository.findFirstByAcademicYearIdAndExamMonthAndIsDeleted(acadYearId, month, 0);
        }
        if (examOpt.isEmpty()) {
            List<Exam> monthExams = examRepository.findByExamMonthAndIsDeleted(month, 0);
            if (!monthExams.isEmpty()) {
                examOpt = Optional.of(monthExams.get(0));
            }
        }

        if (examOpt.isPresent()) {
            Exam exam = examOpt.get();
            dto.setExamId(exam.getId());
            dto.setExamName(exam.getName());

            // ទាញយកលទ្ធផលសរុប និងចំណាត់ថ្នាក់ពី RESULT_SUMMARY
            Optional<ResultSummary> summaryOpt = resultSummaryRepository.findByExamIdAndEnrollmentIdAndIsDeleted(exam.getId(), enrollmentId, 0);
            if (summaryOpt.isPresent()) {
                ResultSummary summary = summaryOpt.get();
                dto.setTotalScore(summary.getTotalScore());
                dto.setAverageScore(summary.getAverageScore());
                dto.setRankPosition(summary.getRankPosition());
                dto.setGradeLetter(summary.getGradeLetter());
                dto.setPassed(summary.getPassed() != null && summary.getPassed() == 1);
            }

            // ទាញយកពិន្ទុលម្អិតតាមមុខវិជ្ជានីមួយៗពី SCORE
            List<Score> scores = scoreRepository.findByExamIdAndEnrollmentIdAndIsDeleted(exam.getId(), enrollmentId, 0);
            List<SubjectScoreItemDto> subjectItems = new ArrayList<>();
            for (Score score : scores) {
                BigDecimal coeff = score.getSubject().getCoefficient() != null ? score.getSubject().getCoefficient() : BigDecimal.ONE;
                BigDecimal maxScore = score.getSubject().getMaxScore() != null ? score.getSubject().getMaxScore() : BigDecimal.valueOf(100);
                BigDecimal val = score.getScoreValue() != null ? score.getScoreValue() : BigDecimal.ZERO;
                BigDecimal weighted = val.multiply(coeff).setScale(2, RoundingMode.HALF_UP);

                SubjectScoreItemDto sItem = new SubjectScoreItemDto(
                        score.getSubject().getId(),
                        score.getSubject().getCode(),
                        score.getSubject().getNameKm(),
                        coeff,
                        maxScore,
                        val,
                        weighted
                );
                subjectItems.add(sItem);
            }
            dto.setSubjectScores(subjectItems);
        }

        // ៣. ពិនិត្យមើលទិន្នន័យ StudyTracking ដែលបានរក្សាទុក (មតិយោបល់គ្រូ និងហត្ថលេខាអាណាព្យាបាល)
        Optional<StudyTracking> trackingOpt = studyTrackingRepository.findByEnrollmentIdAndTrackingMonthAndIsDeleted(enrollmentId, trackingMonth, 0);
        if (trackingOpt.isPresent()) {
            StudyTracking tracking = trackingOpt.get();
            dto.setId(tracking.getId());
            dto.setTeacherRemark(tracking.getTeacherRemark());
            dto.setGuardianSigned(tracking.getGuardianSigned());
            dto.setSignedDate(tracking.getSignedDate());
        } else {
            dto.setGuardianSigned(0);
            dto.setTeacherRemark("");
        }

        return dto;
    }

    /**
     * ទាញយកសៀវភៅតាមដានសម្រាប់សិស្សទាំងអស់ក្នុងថ្នាក់ប្រចាំខែ
     */
    @Transactional(readOnly = true)
    public ClassTrackingListDto getClassTracking(Long classId, String trackingMonth) {
        SchoolClass schoolClass = schoolClassRepository.findByIdAndIsDeleted(classId, 0)
                .orElseThrow(() -> new ResourceNotFoundException("រកមិនឃើញថ្នាក់រៀន ID: " + classId));

        List<Enrollment> enrollments = enrollmentRepository.findAllBySchoolClassIdAndStatusAndIsDeleted(classId, "ACTIVE", 0);

        ClassTrackingListDto listDto = new ClassTrackingListDto();
        listDto.setClassId(classId);
        listDto.setClassName(schoolClass.getName());
        listDto.setTrackingMonth(trackingMonth);
        listDto.setTotalStudents((long) enrollments.size());

        List<StudyTrackingDto> students = new ArrayList<>();
        long signedCount = 0;
        for (Enrollment enrollment : enrollments) {
            StudyTrackingDto sDto = getStudentTracking(enrollment.getId(), trackingMonth);
            students.add(sDto);
            if (sDto.getGuardianSigned() != null && sDto.getGuardianSigned() == 1) {
                signedCount++;
            }
        }
        listDto.setStudents(students);
        listDto.setSignedCount(signedCount);

        return listDto;
    }

    /**
     * រក្សាទុកមតិយោបល់គ្រូ និងការចុះហត្ថលេខារបស់អាណាព្យាបាលលើសៀវភៅតាមដាន
     */
    @Transactional
    public StudyTrackingDto saveStudyTracking(SaveStudyTrackingRequest request, String username) {
        Enrollment enrollment = enrollmentRepository.findByIdAndIsDeleted(request.getEnrollmentId(), 0)
                .orElseThrow(() -> new ResourceNotFoundException("រកមិនឃើញការចុះឈ្មោះលេខ ID: " + request.getEnrollmentId()));

        Optional<StudyTracking> existingOpt = studyTrackingRepository.findByEnrollmentIdAndTrackingMonthAndIsDeleted(
                request.getEnrollmentId(), request.getTrackingMonth(), 0
        );

        StudyTracking tracking;
        if (existingOpt.isPresent()) {
            tracking = existingOpt.get();
        } else {
            tracking = new StudyTracking();
            tracking.setEnrollment(enrollment);
            tracking.setTrackingMonth(request.getTrackingMonth());
            tracking.setCreatedBy(username);
        }

        tracking.setTeacherRemark(request.getTeacherRemark());
        tracking.setGuardianSigned(request.getGuardianSigned() != null ? request.getGuardianSigned() : 0);
        if (tracking.getGuardianSigned() == 1 && request.getSignedDate() == null) {
            tracking.setSignedDate(LocalDate.now());
        } else {
            tracking.setSignedDate(request.getSignedDate());
        }
        tracking.setUpdatedBy(username);

        StudyTracking saved = studyTrackingRepository.save(tracking);

        auditLogService.record(
                "SAVE_STUDY_TRACKING",
                "STUDY_TRACKING",
                String.valueOf(saved.getId()),
                "កត់ត្រាសៀវភៅតាមដានការសិក្សាខែ " + request.getTrackingMonth() + " សម្រាប់សិស្ស " + enrollment.getStudent().getNameKm(),
                null,
                request.getTrackingMonth(),
                username,
                null,
                1L
        );

        return getStudentTracking(request.getEnrollmentId(), request.getTrackingMonth());
    }
}
