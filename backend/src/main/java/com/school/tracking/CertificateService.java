package com.school.tracking;

import com.school.common.audit.AuditLogService;
import com.school.common.exception.BadRequestException;
import com.school.common.exception.ResourceNotFoundException;
import com.school.institution.academicyear.AcademicYear;
import com.school.institution.academicyear.AcademicYearRepository;
import com.school.institution.schoolinfo.SchoolInfo;
import com.school.institution.schoolinfo.SchoolInfoRepository;
import com.school.score.Exam;
import com.school.score.ExamRepository;
import com.school.score.HonorRoll;
import com.school.score.HonorRollRepository;
import com.school.score.ResultSummary;
import com.school.score.ResultSummaryRepository;
import com.school.student.Enrollment;
import com.school.student.EnrollmentRepository;
import com.school.student.Student;
import com.school.student.StudentRepository;
import com.school.tracking.dto.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * សេវាកម្មរៀបចំប័ណ្ណសរសើរ និងវិញ្ញាបនបត្រ (Certificate Service)
 * វិធាន៖
 * - លេខស៊េរីប័ណ្ណសរសើររត់ដោយស្វ័យប្រវត្តិ (Auto Serial Number Generation: CERT-YYYY-XXXX)
 * - ចេញប័ណ្ណសរសើរជាក្រុម (Batch Issue) ដល់សិស្សក្នុងតារាងកិត្តិយស ឬតាមថ្នាក់/ការប្រឡង
 * - Certificate Designer & Live Preview ជាមួយស្ទីលក្បាច់ខ្មែរ ត្រា និងហត្ថលេខានាយក
 */
@Service
public class CertificateService {

    private final CertificateTemplateRepository certificateTemplateRepository;
    private final CertificateIssueRepository certificateIssueRepository;
    private final StudentRepository studentRepository;
    private final EnrollmentRepository enrollmentRepository;
    private final ExamRepository examRepository;
    private final AcademicYearRepository academicYearRepository;
    private final HonorRollRepository honorRollRepository;
    private final ResultSummaryRepository resultSummaryRepository;
    private final SchoolInfoRepository schoolInfoRepository;
    private final AuditLogService auditLogService;

    public CertificateService(
            CertificateTemplateRepository certificateTemplateRepository,
            CertificateIssueRepository certificateIssueRepository,
            StudentRepository studentRepository,
            EnrollmentRepository enrollmentRepository,
            ExamRepository examRepository,
            AcademicYearRepository academicYearRepository,
            HonorRollRepository honorRollRepository,
            ResultSummaryRepository resultSummaryRepository,
            SchoolInfoRepository schoolInfoRepository,
            AuditLogService auditLogService
    ) {
        this.certificateTemplateRepository = certificateTemplateRepository;
        this.certificateIssueRepository = certificateIssueRepository;
        this.studentRepository = studentRepository;
        this.enrollmentRepository = enrollmentRepository;
        this.examRepository = examRepository;
        this.academicYearRepository = academicYearRepository;
        this.honorRollRepository = honorRollRepository;
        this.resultSummaryRepository = resultSummaryRepository;
        this.schoolInfoRepository = schoolInfoRepository;
        this.auditLogService = auditLogService;
    }

    /**
     * ទាញយកគំរូប័ណ្ណសរសើរទាំងអស់
     */
    @Transactional(readOnly = true)
    public List<CertificateTemplateDto> getAllTemplates() {
        List<CertificateTemplate> templates = certificateTemplateRepository.findByIsDeletedOrderByCreatedAtDesc(0);
        List<CertificateTemplateDto> dtos = new ArrayList<>();
        for (CertificateTemplate t : templates) {
            dtos.add(mapTemplateToDto(t));
        }
        return dtos;
    }

    /**
     * ទាញយកគំរូប័ណ្ណសរសើរតាម ID
     */
    @Transactional(readOnly = true)
    public CertificateTemplateDto getTemplateById(Long id) {
        CertificateTemplate template = certificateTemplateRepository.findByIdAndIsDeleted(id, 0)
                .orElseThrow(() -> new ResourceNotFoundException("រកមិនឃើញគំរូប័ណ្ណសរសើរលេខ ID: " + id));
        return mapTemplateToDto(template);
    }

    /**
     * បង្កើតគំរូប័ណ្ណសរសើរថ្មី
     */
    @Transactional
    public CertificateTemplateDto createTemplate(CreateCertificateTemplateRequest request, String username) {
        CertificateTemplate template = new CertificateTemplate();
        template.setName(request.getName());
        template.setTitleKm(request.getTitleKm());
        template.setBackgroundImage(request.getBackgroundImage());
        template.setLayoutJson(request.getLayoutJson());
        template.setTextKm(request.getTextKm());
        template.setIncludeStamp(request.getIncludeStamp() != null ? request.getIncludeStamp() : 1);
        template.setIncludeSignature(request.getIncludeSignature() != null ? request.getIncludeSignature() : 1);
        template.setIsActive(request.getIsActive() != null ? request.getIsActive() : 1);
        template.setCreatedBy(username);
        template.setUpdatedBy(username);

        CertificateTemplate saved = certificateTemplateRepository.save(template);

        auditLogService.record(
                "CREATE_CERTIFICATE_TEMPLATE",
                "CERTIFICATE_TEMPLATE",
                String.valueOf(saved.getId()),
                "បង្កើតគំរូប័ណ្ណសរសើរថ្មី៖ " + saved.getName(),
                null,
                saved.getName(),
                username,
                null,
                1L
        );

        return mapTemplateToDto(saved);
    }

    /**
     * កែប្រែគំរូប័ណ្ណសរសើរ
     */
    @Transactional
    public CertificateTemplateDto updateTemplate(Long id, CreateCertificateTemplateRequest request, String username) {
        CertificateTemplate template = certificateTemplateRepository.findByIdAndIsDeleted(id, 0)
                .orElseThrow(() -> new ResourceNotFoundException("រកមិនឃើញគំរូប័ណ្ណសរសើរលេខ ID: " + id));

        template.setName(request.getName());
        template.setTitleKm(request.getTitleKm());
        template.setBackgroundImage(request.getBackgroundImage());
        template.setLayoutJson(request.getLayoutJson());
        template.setTextKm(request.getTextKm());
        template.setIncludeStamp(request.getIncludeStamp() != null ? request.getIncludeStamp() : 1);
        template.setIncludeSignature(request.getIncludeSignature() != null ? request.getIncludeSignature() : 1);
        template.setIsActive(request.getIsActive() != null ? request.getIsActive() : 1);
        template.setUpdatedBy(username);

        CertificateTemplate saved = certificateTemplateRepository.save(template);

        auditLogService.record(
                "UPDATE_CERTIFICATE_TEMPLATE",
                "CERTIFICATE_TEMPLATE",
                String.valueOf(saved.getId()),
                "កែប្រែគំរូប័ណ្ណសរសើរ៖ " + saved.getName(),
                null,
                saved.getName(),
                username,
                null,
                1L
        );

        return mapTemplateToDto(saved);
    }

    /**
     * ចេញប័ណ្ណសរសើរជាក្រុមដល់សិស្សក្នុងតារាងកិត្តិយស (Batch Issue to Honor Roll)
     * វិធាន៖ លេខស៊េរីរត់ស្វ័យប្រវត្តិ (CERT-YYYY-XXXX)
     */
    @Transactional
    public List<CertificateIssueDto> batchIssueCertificates(BatchIssueCertificateRequest request, String username) {
        CertificateTemplate template = certificateTemplateRepository.findByIdAndIsDeleted(request.getTemplateId(), 0)
                .orElseThrow(() -> new ResourceNotFoundException("រកមិនឃើញគំរូប័ណ្ណសរសើរលេខ ID: " + request.getTemplateId()));

        if (request.getStudentIds() == null || request.getStudentIds().isEmpty()) {
            throw new BadRequestException("សូមជ្រើសរើសសិស្សយ៉ាងហោចណាស់ម្នាក់ដើម្បីចេញប័ណ្ណសរសើរ!");
        }

        AcademicYear academicYear = null;
        if (request.getAcademicYearId() != null) {
            academicYear = academicYearRepository.findById(request.getAcademicYearId()).orElse(null);
        }

        Exam exam = null;
        if (request.getExamId() != null) {
            exam = examRepository.findByIdAndIsDeleted(request.getExamId(), 0).orElse(null);
            if (academicYear == null && exam != null) {
                academicYear = exam.getAcademicYear();
            }
        }

        LocalDate issueDate = request.getIssuedDate() != null ? request.getIssuedDate() : LocalDate.now();

        List<CertificateIssueDto> issuedList = new ArrayList<>();

        for (Long studentId : request.getStudentIds()) {
            Student student = studentRepository.findByIdAndIsDeleted(studentId, 0).orElse(null);
            if (student == null) continue;

            // ស្វែងរកចំណាត់ថ្នាក់ពីតារាងកិត្តិយស ឬ ResultSummary ប្រសិនបើមាន
            String resolvedReason = request.getReason() != null ? request.getReason() : "ទទួលបានជ័យលាភីសិស្សឆ្នើម";
            Integer rank = null;

            if (exam != null) {
                // ស្វែងរកក្នុង HonorRoll
                List<HonorRoll> hList = honorRollRepository.findByExamIdAndIsDeletedOrderByRankPositionAsc(exam.getId(), 0);
                for (HonorRoll h : hList) {
                    if (h.getEnrollment() != null && h.getEnrollment().getStudent().getId().equals(studentId)) {
                        rank = h.getRankPosition();
                        break;
                    }
                }
                // បើគ្មានក្នុង HonorRoll ស្វែងរកក្នុង ResultSummary
                if (rank == null) {
                    Optional<Enrollment> enrOpt = enrollmentRepository.findFirstByStudentIdAndStatusAndIsDeletedOrderByEnrolledDateDesc(studentId, "ACTIVE", 0);
                    if (enrOpt.isPresent()) {
                        Optional<ResultSummary> rsOpt = resultSummaryRepository.findByExamIdAndEnrollmentIdAndIsDeleted(exam.getId(), enrOpt.get().getId(), 0);
                        if (rsOpt.isPresent()) {
                            rank = rsOpt.get().getRankPosition();
                        }
                    }
                }
            }

            if (rank != null) {
                String rankKhmer = toKhmerNumber(rank);
                resolvedReason = resolvedReason.replace("{rank}", "លេខ " + rankKhmer);
            } else {
                resolvedReason = resolvedReason.replace("{rank}", "ឆ្នើម");
            }

            // បង្កើតលេខស៊េរីស្វ័យប្រវត្តិ (CERT-YYYY-XXXX)
            String serialNo = generateNextSerialNo();

            CertificateIssue issue = new CertificateIssue();
            issue.setTemplate(template);
            issue.setStudent(student);
            issue.setAcademicYear(academicYear);
            issue.setExam(exam);
            issue.setReason(resolvedReason);
            issue.setIssuedDate(issueDate);
            issue.setSerialNo(serialNo);
            issue.setStatus("ISSUED");
            issue.setCreatedBy(username);
            issue.setUpdatedBy(username);

            CertificateIssue saved = certificateIssueRepository.save(issue);

            auditLogService.record(
                    "ISSUE_CERTIFICATE",
                    "CERTIFICATE_ISSUE",
                    String.valueOf(saved.getId()),
                    "ចេញប័ណ្ណសរសើរលេខ " + serialNo + " ជូនសិស្ស " + student.getNameKm() + " (មូលហេតុ៖ " + resolvedReason + ")",
                    null,
                    serialNo,
                    username,
                    null,
                    1L
            );

            issuedList.add(mapIssueToDto(saved));
        }

        return issuedList;
    }

    /**
     * មើលគំរូប័ណ្ណសរសើរផ្ទាល់ (Live Preview - មិនទាន់ Save)
     */
    @Transactional(readOnly = true)
    public CertificateIssueDto previewCertificate(CertificatePreviewRequest request) {
        CertificateTemplate template = null;
        if (request.getTemplateId() != null) {
            template = certificateTemplateRepository.findByIdAndIsDeleted(request.getTemplateId(), 0).orElse(null);
        }

        Student student = null;
        if (request.getStudentId() != null) {
            student = studentRepository.findByIdAndIsDeleted(request.getStudentId(), 0).orElse(null);
        }

        Exam exam = null;
        if (request.getExamId() != null) {
            exam = examRepository.findByIdAndIsDeleted(request.getExamId(), 0).orElse(null);
        }

        CertificateIssueDto dto = new CertificateIssueDto();
        dto.setSerialNo("CERT-" + LocalDate.now().getYear() + "-PREVIEW");
        dto.setIssuedDate(LocalDate.now());
        dto.setStatus("PREVIEW");

        String title = request.getCustomTitle();
        if (title == null || title.isBlank()) {
            title = template != null ? template.getTitleKm() : "ប័ណ្ណសរសើរ";
        }
        dto.setTitleKm(title);

        String templateText = request.getCustomText();
        if (templateText == null || templateText.isBlank()) {
            templateText = template != null ? template.getTextKm() : "គណៈគ្រប់គ្រងសាលា សូមសម្តែងនូវការកោតសរសើរចំពោះ សិស្ស {student_name} នៃ {class_name} ដែលបានខិតខំប្រឹងប្រែងសិក្សា និងទទួលបានជ័យលាភី {reason} ក្នុងឆ្នាំសិក្សា {academic_year}។";
        }

        String studentNameKm = student != null ? student.getNameKm() : "សុខ សុវណ្ណ";
        String studentNameEn = student != null ? student.getNameEn() : "SOK SOVANN";
        String studentCode = student != null ? student.getCode() : "STU-2026-0001";
        String gender = student != null ? student.getGender() : "M";

        String className = "ថ្នាក់ទី ៧ក";
        String acadYearName = "ឆ្នាំសិក្សា ២០២៦-២០២៧";
        if (student != null) {
            Optional<Enrollment> enrOpt = enrollmentRepository.findFirstByStudentIdAndStatusAndIsDeletedOrderByEnrolledDateDesc(student.getId(), "ACTIVE", 0);
            if (enrOpt.isPresent()) {
                Enrollment e = enrOpt.get();
                if (e.getSchoolClass() != null) className = e.getSchoolClass().getName();
                if (e.getAcademicYear() != null) acadYearName = e.getAcademicYear().getName();
            }
        }

        String reason = request.getReason();
        if (reason == null || reason.isBlank()) {
            reason = "ចំណាត់ថ្នាក់លេខ ១ ប្រចាំខែ";
        }

        String examName = exam != null ? exam.getName() : "ការប្រឡងប្រចាំខែវិច្ឆិកា ២០២៦";

        // ដោះស្រាយ Placeholder ទាំងអស់ក្នុងអត្ថបទប័ណ្ណសរសើរ
        String resolvedText = templateText
                .replace("{student_name}", studentNameKm)
                .replace("{student_code}", studentCode)
                .replace("{class_name}", className)
                .replace("{academic_year}", acadYearName)
                .replace("{exam_name}", examName)
                .replace("{reason}", reason);

        dto.setStudentNameKm(studentNameKm);
        dto.setStudentNameEn(studentNameEn);
        dto.setStudentCode(studentCode);
        dto.setGender(gender);
        dto.setClassName(className);
        dto.setAcademicYearName(acadYearName);
        dto.setExamName(examName);
        dto.setReason(reason);
        dto.setTextResolved(resolvedText);

        if (template != null) {
            dto.setTemplateId(template.getId());
            dto.setTemplateName(template.getName());
            dto.setLayoutJson(template.getLayoutJson());
        }

        dto.setIncludeStamp(request.getIncludeStamp() != null ? request.getIncludeStamp() : (template != null ? template.getIncludeStamp() : 1));
        dto.setIncludeSignature(request.getIncludeSignature() != null ? request.getIncludeSignature() : (template != null ? template.getIncludeSignature() : 1));

        // ព័ត៌មានសាលា
        Optional<SchoolInfo> schoolInfoOpt = schoolInfoRepository.findFirstByIsDeletedOrderByIdAsc(0);
        if (schoolInfoOpt.isPresent()) {
            SchoolInfo info = schoolInfoOpt.get();
            dto.setSchoolNameKm(info.getNameKm());
            dto.setDirectorName(info.getDirectorName());
            dto.setStampImage(info.getStampImage());
            dto.setSignatureImage(info.getSignatureImage());
        }

        return dto;
    }

    /**
     * ទាញយកបញ្ជីប័ណ្ណសរសើរដែលបានចេញ (Issued Certificates)
     */
    @Transactional(readOnly = true)
    public List<CertificateIssueDto> getIssuedCertificates(Long examId, Long templateId) {
        List<CertificateIssue> issues;
        if (examId != null) {
            issues = certificateIssueRepository.findByExamIdAndIsDeletedOrderByIssuedDateDesc(examId, 0);
        } else if (templateId != null) {
            issues = certificateIssueRepository.findByTemplateIdAndIsDeletedOrderByIssuedDateDesc(templateId, 0);
        } else {
            issues = certificateIssueRepository.findByIsDeletedOrderByIssuedDateDesc(0);
        }

        List<CertificateIssueDto> dtos = new ArrayList<>();
        for (CertificateIssue issue : issues) {
            dtos.add(mapIssueToDto(issue));
        }
        return dtos;
    }

    /**
     * ទាញយកប័ណ្ណសរសើររបស់សិស្សជាក់លាក់
     */
    @Transactional(readOnly = true)
    public List<CertificateIssueDto> getStudentCertificates(Long studentId) {
        List<CertificateIssue> issues = certificateIssueRepository.findByStudentIdAndIsDeletedOrderByIssuedDateDesc(studentId, 0);
        List<CertificateIssueDto> dtos = new ArrayList<>();
        for (CertificateIssue issue : issues) {
            dtos.add(mapIssueToDto(issue));
        }
        return dtos;
    }

    /**
     * បង្កើតលេខស៊េរីស្វ័យប្រវត្តិតាមទម្រង់ CERT-YYYY-XXXX
     */
    public synchronized String generateNextSerialNo() {
        int currentYear = LocalDate.now().getYear();
        long nextVal;
        try {
            Long seqVal = certificateIssueRepository.getNextSerialVal();
            nextVal = (seqVal != null) ? seqVal : (certificateIssueRepository.countByIsDeleted(0) + 1);
        } catch (Exception e) {
            // Fallback ប្រសិនបើ Sequence លើ Oracle មិនទាន់ sync ឬនៅក្នុង Mock unit test
            nextVal = certificateIssueRepository.countByIsDeleted(0) + 1;
        }
        return String.format("CERT-%d-%04d", currentYear, nextVal);
    }

    private CertificateTemplateDto mapTemplateToDto(CertificateTemplate t) {
        CertificateTemplateDto dto = new CertificateTemplateDto();
        dto.setId(t.getId());
        dto.setName(t.getName());
        dto.setTitleKm(t.getTitleKm());
        dto.setBackgroundImage(t.getBackgroundImage());
        dto.setLayoutJson(t.getLayoutJson());
        dto.setTextKm(t.getTextKm());
        dto.setIncludeStamp(t.getIncludeStamp());
        dto.setIncludeSignature(t.getIncludeSignature());
        dto.setIsActive(t.getIsActive());
        return dto;
    }

    private CertificateIssueDto mapIssueToDto(CertificateIssue issue) {
        CertificateIssueDto dto = new CertificateIssueDto();
        dto.setId(issue.getId());
        dto.setTemplateId(issue.getTemplate() != null ? issue.getTemplate().getId() : null);
        dto.setTemplateName(issue.getTemplate() != null ? issue.getTemplate().getName() : "-");
        dto.setStudentId(issue.getStudent() != null ? issue.getStudent().getId() : null);
        dto.setStudentCode(issue.getStudent() != null ? issue.getStudent().getCode() : "-");
        dto.setStudentNameKm(issue.getStudent() != null ? issue.getStudent().getNameKm() : "-");
        dto.setStudentNameEn(issue.getStudent() != null ? issue.getStudent().getNameEn() : "-");
        dto.setGender(issue.getStudent() != null ? issue.getStudent().getGender() : "-");
        dto.setExamId(issue.getExam() != null ? issue.getExam().getId() : null);
        dto.setExamName(issue.getExam() != null ? issue.getExam().getName() : "-");
        dto.setAcademicYearName(issue.getAcademicYear() != null ? issue.getAcademicYear().getName() : "-");
        dto.setReason(issue.getReason());
        dto.setIssuedDate(issue.getIssuedDate());
        dto.setSerialNo(issue.getSerialNo());
        dto.setStatus(issue.getStatus());

        // ស្វែងរកថ្នាក់រៀនសកម្មរបស់សិស្ស
        if (issue.getStudent() != null) {
            Optional<Enrollment> enrOpt = enrollmentRepository.findFirstByStudentIdAndStatusAndIsDeletedOrderByEnrolledDateDesc(
                    issue.getStudent().getId(), "ACTIVE", 0
            );
            if (enrOpt.isPresent() && enrOpt.get().getSchoolClass() != null) {
                dto.setClassName(enrOpt.get().getSchoolClass().getName());
            }
        }

        if (issue.getTemplate() != null) {
            dto.setTitleKm(issue.getTemplate().getTitleKm());
            dto.setIncludeStamp(issue.getTemplate().getIncludeStamp());
            dto.setIncludeSignature(issue.getTemplate().getIncludeSignature());
            dto.setLayoutJson(issue.getTemplate().getLayoutJson());

            // ដោះស្រាយអត្ថបទប័ណ្ណសរសើរ
            String rawText = issue.getTemplate().getTextKm() != null ? issue.getTemplate().getTextKm() : "";
            String resolved = rawText
                    .replace("{student_name}", dto.getStudentNameKm() != null ? dto.getStudentNameKm() : "")
                    .replace("{student_code}", dto.getStudentCode() != null ? dto.getStudentCode() : "")
                    .replace("{class_name}", dto.getClassName() != null ? dto.getClassName() : "")
                    .replace("{academic_year}", dto.getAcademicYearName() != null ? dto.getAcademicYearName() : "")
                    .replace("{exam_name}", dto.getExamName() != null ? dto.getExamName() : "")
                    .replace("{reason}", dto.getReason() != null ? dto.getReason() : "");
            dto.setTextResolved(resolved);
        }

        // ព័ត៌មានសាលារៀន
        Optional<SchoolInfo> schoolInfoOpt = schoolInfoRepository.findFirstByIsDeletedOrderByIdAsc(0);
        if (schoolInfoOpt.isPresent()) {
            SchoolInfo info = schoolInfoOpt.get();
            dto.setSchoolNameKm(info.getNameKm());
            dto.setDirectorName(info.getDirectorName());
            dto.setStampImage(info.getStampImage());
            dto.setSignatureImage(info.getSignatureImage());
        }

        return dto;
    }

    private String toKhmerNumber(int num) {
        String s = String.valueOf(num);
        StringBuilder sb = new StringBuilder();
        for (char c : s.toCharArray()) {
            if (c >= '0' && c <= '9') {
                sb.append((char) ('០' + (c - '0')));
            } else {
                sb.append(c);
            }
        }
        return sb.toString();
    }
}
