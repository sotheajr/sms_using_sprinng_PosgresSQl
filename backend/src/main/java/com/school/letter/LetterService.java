package com.school.letter;

import com.school.common.exception.BadRequestException;
import com.school.common.exception.ResourceNotFoundException;
import com.school.institution.schoolinfo.SchoolInfo;
import com.school.institution.schoolinfo.SchoolInfoRepository;
import com.school.letter.dto.*;
import com.school.staff.Staff;
import com.school.staff.StaffRepository;
import com.school.student.Enrollment;
import com.school.student.EnrollmentRepository;
import com.school.student.Student;
import com.school.student.StudentRepository;
import com.school.user.SysUser;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class LetterService {

    private final LetterTemplateRepository templateRepository;
    private final LetterIssueRepository issueRepository;
    private final StudentRepository studentRepository;
    private final EnrollmentRepository enrollmentRepository;
    private final StaffRepository staffRepository;
    private final SchoolInfoRepository schoolInfoRepository;

    public LetterService(LetterTemplateRepository templateRepository,
                         LetterIssueRepository issueRepository,
                         StudentRepository studentRepository,
                         EnrollmentRepository enrollmentRepository,
                         StaffRepository staffRepository,
                         SchoolInfoRepository schoolInfoRepository) {
        this.templateRepository = templateRepository;
        this.issueRepository = issueRepository;
        this.studentRepository = studentRepository;
        this.enrollmentRepository = enrollmentRepository;
        this.staffRepository = staffRepository;
        this.schoolInfoRepository = schoolInfoRepository;
    }

    @Transactional(readOnly = true)
    public List<LetterTemplateDto> getAllTemplates(Long branchId) {
        Long bId = branchId != null ? branchId : 1L;
        return templateRepository.findAllByBranchIdAndIsDeletedOrderByTitleKmAsc(bId, 0)
                .stream()
                .map(this::mapTemplateToDto)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<LetterTemplateDto> getActiveTemplates(Long branchId) {
        Long bId = branchId != null ? branchId : 1L;
        return templateRepository.findAllByBranchIdAndIsActiveAndIsDeletedOrderByTitleKmAsc(bId, 1, 0)
                .stream()
                .map(this::mapTemplateToDto)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public LetterTemplateDto getTemplateById(Long id) {
        LetterTemplate tmpl = templateRepository.findByIdAndIsDeleted(id, 0)
                .orElseThrow(() -> new ResourceNotFoundException("រកមិនឃើញគំរូលិខិតនេះឡើយ"));
        return mapTemplateToDto(tmpl);
    }

    @Transactional
    public LetterTemplateDto createTemplate(CreateLetterTemplateRequest req, Long branchId, SysUser user) {
        Long bId = branchId != null ? branchId : 1L;
        String username = user != null ? user.getUsername() : "SYSTEM";

        if (templateRepository.findByCodeAndBranchIdAndIsDeleted(req.getCode().trim(), bId, 0).isPresent()) {
            throw new BadRequestException("កូដគំរូលិខិត '" + req.getCode() + "' មានរួចហើយក្នុងប្រព័ន្ធ!");
        }

        LetterTemplate tmpl = new LetterTemplate();
        tmpl.setCode(req.getCode().trim().toUpperCase());
        tmpl.setType(req.getType().trim().toUpperCase());
        tmpl.setTitleKm(req.getTitleKm().trim());
        tmpl.setBodyKm(req.getBodyKm().trim());
        tmpl.setIsActive(1);
        tmpl.setBranchId(bId);
        tmpl.setCreatedBy(username);
        tmpl.setUpdatedBy(username);

        tmpl = templateRepository.save(tmpl);
        return mapTemplateToDto(tmpl);
    }

    @Transactional(readOnly = true)
    public List<LetterIssueDto> getAllIssues(Long branchId) {
        Long bId = branchId != null ? branchId : 1L;
        return issueRepository.findAllByBranchIdAndIsDeletedOrderByIssuedDateDescCreatedAtDesc(bId, 0)
                .stream()
                .map(this::mapIssueToDto)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public LetterIssueDto getIssueById(Long id) {
        LetterIssue issue = issueRepository.findByIdAndIsDeleted(id, 0)
                .orElseThrow(() -> new ResourceNotFoundException("រកមិនឃើញលិខិតរដ្ឋបាលនេះឡើយ"));
        return mapIssueToDto(issue);
    }

    @Transactional
    public LetterIssueDto issueLetter(IssueLetterRequest req, Long branchId, SysUser user) {
        Long bId = branchId != null ? branchId : 1L;
        String username = user != null ? user.getUsername() : "SYSTEM";

        LetterTemplate template = templateRepository.findByIdAndIsDeleted(req.getTemplateId(), 0)
                .orElseThrow(() -> new ResourceNotFoundException("រកមិនឃើញគំរូលិខិតសម្រាប់ចេញឡើយ"));

        Student student = null;
        if (req.getStudentId() != null) {
            student = studentRepository.findByIdAndIsDeleted(req.getStudentId(), 0).orElse(null);
        }

        Staff staff = null;
        if (req.getStaffId() != null) {
            staff = staffRepository.findByIdAndIsDeleted(req.getStaffId(), 0).orElse(null);
        }

        SchoolInfo schoolInfo = schoolInfoRepository.findFirstByIsDeletedOrderByIdAsc(0).orElse(null);

        // Build substitution map
        Map<String, String> values = new HashMap<>();
        values.put("date", LocalDate.now().toString());
        values.put("school_name", schoolInfo != null ? schoolInfo.getNameKm() : "សាលារៀន ជំនាន់ថ្មី");
        values.put("director_name", schoolInfo != null ? schoolInfo.getDirectorName() : "នាយកសាលា");

        if (student != null) {
            values.put("student_name", student.getNameKm());
            values.put("student_code", student.getCode());
            values.put("gender", student.getGender() != null && student.getGender().equalsIgnoreCase("FEMALE") ? "ស្រី" : "ប្រុស");
            values.put("dob", student.getDob() != null ? student.getDob().toString() : "");

            Optional<Enrollment> activeEnrollment = enrollmentRepository
                    .findFirstByStudentIdAndStatusAndIsDeletedOrderByEnrolledDateDesc(student.getId(), "ACTIVE", 0);
            if (activeEnrollment.isPresent()) {
                Enrollment e = activeEnrollment.get();
                values.put("class", e.getSchoolClass() != null ? e.getSchoolClass().getName() : "");
                values.put("academic_year", e.getAcademicYear() != null ? e.getAcademicYear().getName() : "");
            } else {
                values.put("class", "-");
                values.put("academic_year", "-");
            }
        }

        if (staff != null) {
            values.put("staff_name", staff.getNameKm());
            values.put("staff_code", staff.getCode());
            values.put("position", staff.getPosition() != null ? staff.getPosition() : "-");
            values.put("joined_date", staff.getCreatedAt() != null ? staff.getCreatedAt().toLocalDate().toString() : "-");
            values.put("salary", "0.00");
        }

        if (req.getVariables() != null) {
            for (Map.Entry<String, String> entry : req.getVariables().entrySet()) {
                if (entry.getValue() != null) {
                    values.put(entry.getKey(), entry.getValue());
                }
            }
        }

        // Snapshot content
        String snapshot = template.getBodyKm();
        for (Map.Entry<String, String> entry : values.entrySet()) {
            snapshot = snapshot.replace("{{" + entry.getKey() + "}}", entry.getValue());
        }

        // Generate sequential letter number per year (e.g. 001/2026)
        Long seq = issueRepository.getNextLetterNoSeq();
        int year = LocalDate.now().getYear();
        String letterNo = String.format("%03d/%d", seq, year);

        LetterIssue issue = new LetterIssue();
        issue.setLetterNo(letterNo);
        issue.setTemplate(template);
        issue.setStudent(student);
        issue.setStaff(staff);
        issue.setIssuedDate(LocalDate.now());
        issue.setIssuedBy(user != null ? user.getFullNameKh() : username);
        issue.setContentSnapshot(snapshot);
        issue.setStatus("ISSUED");
        issue.setBranchId(bId);
        issue.setCreatedBy(username);
        issue.setUpdatedBy(username);

        issue = issueRepository.save(issue);
        return mapIssueToDto(issue);
    }

    @Transactional
    public LetterIssueDto cancelLetter(Long id, CancelLetterRequest req, SysUser user) {
        LetterIssue issue = issueRepository.findByIdAndIsDeleted(id, 0)
                .orElseThrow(() -> new ResourceNotFoundException("រកមិនឃើញលិខិតរដ្ឋបាលនេះឡើយ"));

        if ("CANCELLED".equals(issue.getStatus())) {
            throw new BadRequestException("លិខិតនេះត្រូវបានលុបចោលរួចហើយ!");
        }

        String username = user != null ? user.getUsername() : "SYSTEM";
        issue.setStatus("CANCELLED");
        issue.setCancelReason(req.getReason());
        issue.setUpdatedBy(username);
        issue = issueRepository.save(issue);

        return mapIssueToDto(issue);
    }

    private LetterTemplateDto mapTemplateToDto(LetterTemplate tmpl) {
        LetterTemplateDto dto = new LetterTemplateDto();
        dto.setId(tmpl.getId());
        dto.setCode(tmpl.getCode());
        dto.setType(tmpl.getType());
        dto.setTitleKm(tmpl.getTitleKm());
        dto.setBodyKm(tmpl.getBodyKm());
        dto.setIsActive(tmpl.getIsActive());
        dto.setBranchId(tmpl.getBranchId());
        dto.setCreatedAt(tmpl.getCreatedAt());
        return dto;
    }

    private LetterIssueDto mapIssueToDto(LetterIssue issue) {
        LetterIssueDto dto = new LetterIssueDto();
        dto.setId(issue.getId());
        dto.setLetterNo(issue.getLetterNo());
        if (issue.getTemplate() != null) {
            dto.setTemplateId(issue.getTemplate().getId());
            dto.setTemplateTitleKm(issue.getTemplate().getTitleKm());
            dto.setTemplateType(issue.getTemplate().getType());
        }
        if (issue.getStudent() != null) {
            dto.setStudentId(issue.getStudent().getId());
            dto.setStudentNameKm(issue.getStudent().getNameKm());
            dto.setStudentCode(issue.getStudent().getCode());
        }
        if (issue.getStaff() != null) {
            dto.setStaffId(issue.getStaff().getId());
            dto.setStaffNameKm(issue.getStaff().getNameKm());
            dto.setStaffCode(issue.getStaff().getCode());
        }
        dto.setIssuedDate(issue.getIssuedDate());
        dto.setIssuedBy(issue.getIssuedBy());
        dto.setContentSnapshot(issue.getContentSnapshot());
        dto.setStatus(issue.getStatus());
        dto.setCancelReason(issue.getCancelReason());
        dto.setBranchId(issue.getBranchId());
        dto.setCreatedAt(issue.getCreatedAt());
        return dto;
    }
}
