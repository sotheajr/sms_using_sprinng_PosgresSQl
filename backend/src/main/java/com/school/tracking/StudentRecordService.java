package com.school.tracking;

import com.school.common.audit.AuditLogService;
import com.school.common.exception.ResourceNotFoundException;
import com.school.institution.schoolinfo.SchoolInfo;
import com.school.institution.schoolinfo.SchoolInfoRepository;
import com.school.score.ResultSummary;
import com.school.score.ResultSummaryRepository;
import com.school.student.Enrollment;
import com.school.student.EnrollmentRepository;
import com.school.student.Guardian;
import com.school.student.GuardianRepository;
import com.school.student.Student;
import com.school.student.StudentRepository;
import com.school.student.dto.GuardianDto;
import com.school.tracking.dto.*;
import com.school.user.SysUser;
import com.school.user.SysUserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * សេវាកម្មគ្រប់គ្រងសៀវភៅសិក្ខាគារិក (Cumulative Student Record Book Service)
 * វិធាន៖ ចងក្រងប្រវត្តិការចុះឈ្មោះ (Enrollment History), លទ្ធផលសិក្សាប្រចាំឆ្នាំ (Yearly Results),
 * ការផ្ទេរ (Transfers) និងកំណត់ត្រាកិរិយាមារយាទ/វិន័យ (Conduct/Discipline Notes) សម្រាប់សិស្សម្នាក់ៗ។
 */
@Service
public class StudentRecordService {

    private final StudentRecordEntryRepository studentRecordEntryRepository;
    private final StudentRepository studentRepository;
    private final EnrollmentRepository enrollmentRepository;
    private final GuardianRepository guardianRepository;
    private final ResultSummaryRepository resultSummaryRepository;
    private final CertificateIssueRepository certificateIssueRepository;
    private final SchoolInfoRepository schoolInfoRepository;
    private final SysUserRepository sysUserRepository;
    private final AuditLogService auditLogService;

    public StudentRecordService(
            StudentRecordEntryRepository studentRecordEntryRepository,
            StudentRepository studentRepository,
            EnrollmentRepository enrollmentRepository,
            GuardianRepository guardianRepository,
            ResultSummaryRepository resultSummaryRepository,
            CertificateIssueRepository certificateIssueRepository,
            SchoolInfoRepository schoolInfoRepository,
            SysUserRepository sysUserRepository,
            AuditLogService auditLogService
    ) {
        this.studentRecordEntryRepository = studentRecordEntryRepository;
        this.studentRepository = studentRepository;
        this.enrollmentRepository = enrollmentRepository;
        this.guardianRepository = guardianRepository;
        this.resultSummaryRepository = resultSummaryRepository;
        this.certificateIssueRepository = certificateIssueRepository;
        this.schoolInfoRepository = schoolInfoRepository;
        this.sysUserRepository = sysUserRepository;
        this.auditLogService = auditLogService;
    }

    /**
     * ទាញយកទិន្នន័យសៀវភៅសិក្ខាគារិកពេញលេញរបស់សិស្ស (Cumulative Record Book)
     */
    @Transactional(readOnly = true)
    public CumulativeRecordBookDto getCumulativeRecordBook(Long studentId) {
        Student student = studentRepository.findByIdAndIsDeleted(studentId, 0)
                .orElseThrow(() -> new ResourceNotFoundException("រកមិនឃើញសិស្សលេខ ID: " + studentId));

        CumulativeRecordBookDto book = new CumulativeRecordBookDto();

        // ១. ព័ត៌មានសាលារៀន
        Optional<SchoolInfo> schoolInfoOpt = schoolInfoRepository.findFirstByIsDeletedOrderByIdAsc(0);
        if (schoolInfoOpt.isPresent()) {
            SchoolInfo info = schoolInfoOpt.get();
            book.setSchoolNameKm(info.getNameKm());
            book.setSchoolNameEn(info.getNameEn());
            book.setSchoolLogo(info.getLogo());
            book.setSchoolAddress(info.getAddress());
            book.setSchoolPhone(info.getPhone());
            book.setDirectorName(info.getDirectorName());
            book.setStampImage(info.getStampImage());
            book.setSignatureImage(info.getSignatureImage());
        }

        // ២. ព័ត៌មានផ្ទាល់ខ្លួនរបស់សិស្ស
        book.setStudentId(student.getId());
        book.setStudentCode(student.getCode());
        book.setNameKm(student.getNameKm());
        book.setNameEn(student.getNameEn());
        book.setGender(student.getGender());
        book.setDob(student.getDob());
        book.setPob(student.getPob());
        book.setNationality(student.getNationality());
        book.setAddress(student.getAddress());
        book.setPhoto(student.getPhoto());
        book.setStatus(student.getStatus());

        // អាណាព្យាបាល
        List<Guardian> guardians = guardianRepository.findAllByStudentIdAndIsDeleted(studentId, 0);
        List<GuardianDto> gDtos = new ArrayList<>();
        for (Guardian g : guardians) {
            GuardianDto gDto = new GuardianDto();
            gDto.setId(g.getId());
            gDto.setName(g.getName());
            gDto.setRelation(g.getRelation());
            gDto.setPhone(g.getPhone());
            gDto.setOccupation(g.getOccupation());
            gDto.setIsPrimary(g.getIsPrimary());
            gDtos.add(gDto);
        }
        book.setGuardians(gDtos);

        // ៣. ប្រវត្តិការចុះឈ្មោះ និងលទ្ធផលសិក្សាប្រចាំឆ្នាំ (Enrollment History & Yearly Results)
        List<Enrollment> enrollments = enrollmentRepository.findAllByStudentIdAndIsDeletedOrderByEnrolledDateDesc(studentId, 0);
        List<EnrollmentHistoryItemDto> eHistory = new ArrayList<>();

        for (Enrollment enr : enrollments) {
            EnrollmentHistoryItemDto item = new EnrollmentHistoryItemDto();
            item.setEnrollmentId(enr.getId());
            item.setAcademicYearId(enr.getAcademicYear() != null ? enr.getAcademicYear().getId() : null);
            item.setAcademicYearName(enr.getAcademicYear() != null ? enr.getAcademicYear().getName() : "-");
            item.setGradeId(enr.getSchoolClass() != null && enr.getSchoolClass().getGrade() != null ? enr.getSchoolClass().getGrade().getId() : null);
            item.setGradeName(enr.getSchoolClass() != null && enr.getSchoolClass().getGrade() != null ? enr.getSchoolClass().getGrade().getNameKm() : "-");
            item.setClassId(enr.getSchoolClass() != null ? enr.getSchoolClass().getId() : null);
            item.setClassName(enr.getSchoolClass() != null ? enr.getSchoolClass().getName() : "-");
            item.setStatus(enr.getStatus());
            item.setEnrolledDate(enr.getEnrolledDate());

            if (enr.getSchoolClass() != null && enr.getSchoolClass().getHomeroomTeacher() != null) {
                item.setHomeroomTeacherName(enr.getSchoolClass().getHomeroomTeacher().getNameKm());
            }

            // សរុបលទ្ធផលសិក្សាពី RESULT_SUMMARY
            List<ResultSummary> summaries = resultSummaryRepository.findByEnrollmentIdAndIsDeleted(enr.getId(), 0);
            if (!summaries.isEmpty()) {
                // គណនាមធ្យមភាគសរុប ឬយក Summary ចុងក្រោយ
                BigDecimal totalSum = BigDecimal.ZERO;
                BigDecimal avgSum = BigDecimal.ZERO;
                int count = 0;
                Integer bestRank = null;
                String lastGrade = null;
                boolean allPassed = true;

                for (ResultSummary rs : summaries) {
                    if (rs.getTotalScore() != null) totalSum = totalSum.add(rs.getTotalScore());
                    if (rs.getAverageScore() != null) avgSum = avgSum.add(rs.getAverageScore());
                    if (rs.getRankPosition() != null) {
                        if (bestRank == null || rs.getRankPosition() < bestRank) {
                            bestRank = rs.getRankPosition();
                        }
                    }
                    if (rs.getGradeLetter() != null) lastGrade = rs.getGradeLetter();
                    if (rs.getPassed() != null && rs.getPassed() != 1) allPassed = false;
                    count++;
                }

                if (count > 0) {
                    item.setYearlyTotal(totalSum);
                    item.setYearlyAverage(avgSum.divide(BigDecimal.valueOf(count), 2, RoundingMode.HALF_UP));
                    item.setYearlyRank(bestRank);
                    item.setYearlyGradeLetter(lastGrade);
                    item.setPassed(allPassed);
                }
            }

            eHistory.add(item);
        }
        book.setEnrollmentHistory(eHistory);

        // ៤. កំណត់ត្រាសិស្ស (កិរិយាមារយាទ, វិន័យ, ការផ្ទេរ, ការសរសើរ)
        List<StudentRecordEntry> recordEntries = studentRecordEntryRepository.findByStudentIdAndIsDeletedOrderByEntryDateDesc(studentId, 0);
        List<StudentRecordEntryDto> rDtos = new ArrayList<>();
        for (StudentRecordEntry re : recordEntries) {
            StudentRecordEntryDto rDto = new StudentRecordEntryDto();
            rDto.setId(re.getId());
            rDto.setStudentId(studentId);
            rDto.setEntryType(re.getEntryType());
            rDto.setEntryTypeLabel(getEntryTypeLabelKhmer(re.getEntryType()));
            rDto.setEntryDate(re.getEntryDate());
            rDto.setDescription(re.getDescription());
            if (re.getRecordedBy() != null) {
                rDto.setRecordedByName(re.getRecordedBy().getFullNameKh() != null ? re.getRecordedBy().getFullNameKh() : re.getRecordedBy().getUsername());
            } else {
                rDto.setRecordedByName(re.getCreatedBy());
            }
            rDto.setCreatedAt(re.getCreatedAt());
            rDtos.add(rDto);
        }
        book.setRecordEntries(rDtos);

        // ៥. ប័ណ្ណសរសើរដែលទទួលបាន (Issued Certificates)
        List<CertificateIssue> certs = certificateIssueRepository.findByStudentIdAndIsDeletedOrderByIssuedDateDesc(studentId, 0);
        List<CertificateIssueDto> certDtos = new ArrayList<>();
        for (CertificateIssue c : certs) {
            CertificateIssueDto cDto = new CertificateIssueDto();
            cDto.setId(c.getId());
            cDto.setTemplateId(c.getTemplate() != null ? c.getTemplate().getId() : null);
            cDto.setTemplateName(c.getTemplate() != null ? c.getTemplate().getName() : "-");
            cDto.setStudentId(studentId);
            cDto.setStudentCode(student.getCode());
            cDto.setStudentNameKm(student.getNameKm());
            cDto.setReason(c.getReason());
            cDto.setIssuedDate(c.getIssuedDate());
            cDto.setSerialNo(c.getSerialNo());
            cDto.setStatus(c.getStatus());
            if (c.getTemplate() != null) {
                cDto.setTitleKm(c.getTemplate().getTitleKm());
            }
            certDtos.add(cDto);
        }
        book.setCertificates(certDtos);

        return book;
    }

    /**
     * បន្ថែមកំណត់ត្រាសិស្សថ្មី (កិរិយាមារយាទ, ការផ្ទេរ, វិន័យ, សរសើរ)
     */
    @Transactional
    public StudentRecordEntryDto addRecordEntry(CreateRecordEntryRequest request, String username) {
        Student student = studentRepository.findByIdAndIsDeleted(request.getStudentId(), 0)
                .orElseThrow(() -> new ResourceNotFoundException("រកមិនឃើញសិស្សលេខ ID: " + request.getStudentId()));

        SysUser user = null;
        if (username != null) {
            user = sysUserRepository.findByUsernameAndIsDeleted(username, 0).orElse(null);
        }

        StudentRecordEntry entry = new StudentRecordEntry();
        entry.setStudent(student);
        entry.setEntryType(request.getEntryType());
        entry.setEntryDate(request.getEntryDate());
        entry.setDescription(request.getDescription());
        entry.setRecordedBy(user);
        entry.setCreatedBy(username);
        entry.setUpdatedBy(username);

        StudentRecordEntry saved = studentRecordEntryRepository.save(entry);

        auditLogService.record(
                "ADD_STUDENT_RECORD_ENTRY",
                "STUDENT_RECORD_ENTRY",
                String.valueOf(saved.getId()),
                "បន្ថែមកំណត់ត្រា " + getEntryTypeLabelKhmer(request.getEntryType()) + " សម្រាប់សិស្ស " + student.getNameKm(),
                null,
                request.getEntryType(),
                username,
                null,
                1L
        );

        StudentRecordEntryDto dto = new StudentRecordEntryDto();
        dto.setId(saved.getId());
        dto.setStudentId(student.getId());
        dto.setEntryType(saved.getEntryType());
        dto.setEntryTypeLabel(getEntryTypeLabelKhmer(saved.getEntryType()));
        dto.setEntryDate(saved.getEntryDate());
        dto.setDescription(saved.getDescription());
        dto.setRecordedByName(user != null ? user.getFullNameKh() : username);
        dto.setCreatedAt(saved.getCreatedAt());

        return dto;
    }

    /**
     * លុបកំណត់ត្រាសិស្ស (Soft Delete)
     */
    @Transactional
    public void deleteRecordEntry(Long entryId, String username) {
        StudentRecordEntry entry = studentRecordEntryRepository.findById(entryId)
                .orElseThrow(() -> new ResourceNotFoundException("រកមិនឃើញកំណត់ត្រាលេខ ID: " + entryId));

        entry.setIsDeleted(1);
        entry.setUpdatedBy(username);
        studentRecordEntryRepository.save(entry);

        auditLogService.record(
                "DELETE_STUDENT_RECORD_ENTRY",
                "STUDENT_RECORD_ENTRY",
                String.valueOf(entryId),
                "លុបកំណត់ត្រាសិស្ស ID: " + entryId,
                "ACTIVE",
                "DELETED",
                username,
                null,
                1L
        );
    }

    private String getEntryTypeLabelKhmer(String entryType) {
        if (entryType == null) return "ផ្សេងៗ";
        return switch (entryType.toUpperCase()) {
            case "CONDUCT" -> "កិរិយាមារយាទ";
            case "ACADEMIC" -> "ការសិក្សា";
            case "TRANSFER" -> "ការផ្ទេរការសិក្សា";
            case "AWARD" -> "ការលើកសរសើរ / រង្វាន់";
            case "DISCIPLINE" -> "វិន័យ";
            case "HEALTH" -> "សុខភាព";
            default -> entryType;
        };
    }
}
