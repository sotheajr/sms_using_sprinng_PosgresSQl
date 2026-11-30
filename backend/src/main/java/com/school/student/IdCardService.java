package com.school.student;

import com.school.classroom.schoolclass.SchoolClass;
import com.school.classroom.schoolclass.SchoolClassRepository;
import com.school.common.exception.BadRequestException;
import com.school.common.exception.ResourceNotFoundException;
import com.school.institution.schoolinfo.SchoolInfo;
import com.school.institution.schoolinfo.SchoolInfoRepository;
import com.school.student.dto.IdCardIssueDto;
import com.school.student.dto.IdCardTemplateDto;
import com.school.student.dto.StudentCardBatchDto;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Service សម្រាប់គ្រប់គ្រងគំរូកាត និងការចេញកាតសិស្ស (ID Card Service)
 */
@Service
public class IdCardService {

    private final IdCardTemplateRepository templateRepository;
    private final IdCardIssueRepository cardIssueRepository;
    private final StudentRepository studentRepository;
    private final SchoolClassRepository schoolClassRepository;
    private final SchoolInfoRepository schoolInfoRepository;

    public IdCardService(
            IdCardTemplateRepository templateRepository,
            IdCardIssueRepository cardIssueRepository,
            StudentRepository studentRepository,
            SchoolClassRepository schoolClassRepository,
            SchoolInfoRepository schoolInfoRepository
    ) {
        this.templateRepository = templateRepository;
        this.cardIssueRepository = cardIssueRepository;
        this.studentRepository = studentRepository;
        this.schoolClassRepository = schoolClassRepository;
        this.schoolInfoRepository = schoolInfoRepository;
    }

    /**
     * យកគំរូកាតសិស្សលំនាំដើម (Get Default ID Card Template)
     */
    @Transactional(readOnly = true)
    public IdCardTemplateDto getDefaultTemplate() {
        return templateRepository.findFirstByIsDefaultAndIsDeleted(1, 0)
                .map(IdCardTemplateDto::fromEntity)
                .orElseGet(this::createFallbackTemplate);
    }

    /**
     * យកបញ្ជីគំរូកាតទាំងអស់
     */
    @Transactional(readOnly = true)
    public List<IdCardTemplateDto> getAllTemplates() {
        return templateRepository.findAllByIsDeletedOrderByIdAsc(0)
                .stream()
                .map(IdCardTemplateDto::fromEntity)
                .collect(Collectors.toList());
    }

    /**
     * រៀបចំទិន្នន័យកាតសិស្សជាបាច់តាមថ្នាក់រៀន (Batch ID Cards Print per Class)
     * ប្រសិនបើសិស្សមិនទាន់មានកាត នឹងបង្កើតកាតថ្មីជូនដោយស្វ័យប្រវត្តិ
     */
    @Transactional
    public StudentCardBatchDto getCardBatchForClass(Long classId) {
        SchoolClass sc = schoolClassRepository.findByIdAndIsDeleted(classId, 0)
                .orElseThrow(() -> new ResourceNotFoundException("រកមិនឃើញថ្នាក់រៀនដែលមានលេខសម្គាល់ " + classId));

        IdCardTemplate template = templateRepository.findFirstByIsDefaultAndIsDeleted(1, 0)
                .orElseGet(() -> {
                    IdCardTemplate t = new IdCardTemplate();
                    t.setName("គំរូលំនាំដើម");
                    t.setSchoolNameKm("សាលាគំរូអន្តរជាតិ");
                    t.setSchoolNameEn("International Model School");
                    t.setBackgroundColor("#1e3a8a");
                    t.setHeaderColor("#ffffff");
                    t.setFooterText("កាតនេះជាកម្មសិទ្ធិរបស់សាលា ប្រសិនបើរើសបានសូមប្រគល់ជូនការិយាល័យរដ្ឋបាល");
                    t.setIsDefault(1);
                    return templateRepository.save(t);
                });

        // ស្រង់ព័ត៌មានសាលាដើម្បីបំពេញបន្ថែមលើ Template បើខ្វះ
        schoolInfoRepository.findById(1L).ifPresent(info -> {
            if (template.getSchoolNameKm() == null || template.getSchoolNameKm().isBlank()) {
                template.setSchoolNameKm(info.getNameKm());
            }
            if (template.getSchoolNameEn() == null || template.getSchoolNameEn().isBlank()) {
                template.setSchoolNameEn(info.getNameEn());
            }
            if (template.getLogoUrl() == null || template.getLogoUrl().isBlank()) {
                template.setLogoUrl(info.getLogo());
            }
        });

        List<Student> students = studentRepository.findAllActiveInClass(classId);

        StudentCardBatchDto batch = new StudentCardBatchDto();
        batch.setClassId(sc.getId());
        batch.setClassName(sc.getName());
        batch.setAcademicYearName(sc.getAcademicYear() != null ? sc.getAcademicYear().getName() : "");
        batch.setTemplate(IdCardTemplateDto.fromEntity(template));

        List<StudentCardBatchDto.CardItem> cardItems = new ArrayList<>();
        LocalDate today = LocalDate.now();
        LocalDate expiryDate = today.plusYears(1);

        for (Student s : students) {
            IdCardIssue issue = cardIssueRepository
                    .findFirstByStudentIdAndIsDeletedOrderByIssuedDateDesc(s.getId(), 0)
                    .orElseGet(() -> {
                        IdCardIssue newCard = new IdCardIssue();
                        newCard.setStudent(s);
                        newCard.setCardNo(generateCardNo());
                        newCard.setIssuedDate(today);
                        newCard.setExpiryDate(expiryDate);
                        newCard.setTemplate(template);
                        return cardIssueRepository.save(newCard);
                    });

            StudentCardBatchDto.CardItem item = new StudentCardBatchDto.CardItem();
            item.setStudentId(s.getId());
            item.setStudentCode(s.getCode());
            item.setNameKm(s.getNameKm());
            item.setNameEn(s.getNameEn());
            item.setGender(s.getGender());
            item.setDob(s.getDob());
            item.setPhoto(s.getPhoto());
            item.setCardNo(issue.getCardNo());
            item.setIssuedDate(issue.getIssuedDate());
            item.setExpiryDate(issue.getExpiryDate());

            cardItems.add(item);
        }

        batch.setCards(cardItems);
        return batch;
    }

    /**
     * ចេញកាតសិស្សសម្រាប់សិស្សម្នាក់ (Issue Single ID Card)
     */
    @Transactional
    public IdCardIssueDto issueCard(Long studentId, LocalDate expiryDate, Long templateId) {
        Student s = studentRepository.findByIdAndIsDeleted(studentId, 0)
                .orElseThrow(() -> new BadRequestException("រកមិនឃើញសិស្សដែលមានលេខសម្គាល់ " + studentId));

        IdCardTemplate template = null;
        if (templateId != null) {
            template = templateRepository.findByIdAndIsDeleted(templateId, 0).orElse(null);
        }
        if (template == null) {
            template = templateRepository.findFirstByIsDefaultAndIsDeleted(1, 0).orElse(null);
        }

        IdCardIssue card = new IdCardIssue();
        card.setStudent(s);
        card.setCardNo(generateCardNo());
        card.setIssuedDate(LocalDate.now());
        card.setExpiryDate(expiryDate != null ? expiryDate : LocalDate.now().plusYears(1));
        card.setTemplate(template);

        IdCardIssue saved = cardIssueRepository.save(card);
        return IdCardIssueDto.fromEntity(saved);
    }

    /**
     * ស្វែងរកកាតសកម្មចុងក្រោយរបស់សិស្ស
     */
    @Transactional(readOnly = true)
    public Optional<IdCardIssueDto> getActiveCardForStudent(Long studentId) {
        return cardIssueRepository.findFirstByStudentIdAndIsDeletedOrderByIssuedDateDesc(studentId, 0)
                .map(IdCardIssueDto::fromEntity);
    }

    /**
     * បង្កើតលេខកាតសិស្សស្វ័យប្រវត្តិ (CARD-YYYY-XXXX)
     */
    public synchronized String generateCardNo() {
        int currentYear = LocalDate.now().getYear();
        String yearPrefix = String.valueOf(currentYear);
        String maxCardNo = cardIssueRepository.findMaxCardNoForYearPrefix(yearPrefix);

        int nextSequence = 1;
        if (maxCardNo != null && maxCardNo.startsWith("CARD-" + yearPrefix + "-")) {
            try {
                String seqStr = maxCardNo.substring(("CARD-" + yearPrefix + "-").length());
                nextSequence = Integer.parseInt(seqStr) + 1;
            } catch (NumberFormatException ignored) {}
        }

        return String.format("CARD-%s-%04d", yearPrefix, nextSequence);
    }

    private IdCardTemplateDto createFallbackTemplate() {
        IdCardTemplateDto dto = new IdCardTemplateDto();
        dto.setName("គំរូលំនាំដើម");
        dto.setSchoolNameKm("សាលាគំរូអន្តរជាតិ");
        dto.setSchoolNameEn("International Model School");
        dto.setBackgroundColor("#1e3a8a");
        dto.setHeaderColor("#ffffff");
        dto.setFooterText("កាតនេះជាកម្មសិទ្ធិរបស់សាលា ប្រសិនបើរើសបានសូមប្រគល់ជូនការិយាល័យរដ្ឋបាល");
        dto.setIsDefault(1);
        return dto;
    }
}
