package com.school.classroom.subject;

import com.school.classroom.schoolclass.ClassSubjectTeacherRepository;
import com.school.common.dto.PageResponse;
import com.school.common.exception.BadRequestException;
import com.school.common.exception.ResourceNotFoundException;
import com.school.institution.level.Grade;
import com.school.institution.level.GradeRepository;
import org.springframework.context.annotation.Lazy;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

/**
 * សេវាកម្មគ្រប់គ្រងមុខវិជ្ជា (Subject Service)
 */
@Service
public class SubjectService {

    private final SubjectRepository subjectRepository;
    private final SubjectGradeRepository subjectGradeRepository;
    private final GradeRepository gradeRepository;
    private final ClassSubjectTeacherRepository classSubjectTeacherRepository;

    public SubjectService(
            SubjectRepository subjectRepository,
            SubjectGradeRepository subjectGradeRepository,
            GradeRepository gradeRepository,
            @Lazy ClassSubjectTeacherRepository classSubjectTeacherRepository
    ) {
        this.subjectRepository = subjectRepository;
        this.subjectGradeRepository = subjectGradeRepository;
        this.gradeRepository = gradeRepository;
        this.classSubjectTeacherRepository = classSubjectTeacherRepository;
    }

    @Transactional(readOnly = true)
    public PageResponse<SubjectDto> searchSubjects(String keyword, Pageable pageable) {
        Page<Subject> page = subjectRepository.searchSubjects(keyword, pageable);
        List<SubjectDto> dtoList = page.getContent().stream()
                .map(this::mapToDto)
                .toList();
        return PageResponse.of(dtoList, page);
    }

    @Transactional(readOnly = true)
    public List<SubjectDto> getAllSubjects() {
        return subjectRepository.findAllByIsDeletedOrderByCodeAsc(0).stream()
                .map(this::mapToDto)
                .toList();
    }

    @Transactional(readOnly = true)
    public SubjectDto getSubjectById(Long id) {
        Subject subject = subjectRepository.findByIdAndIsDeleted(id, 0)
                .orElseThrow(() -> new ResourceNotFoundException("រកមិនឃើញមុខវិជ្ជាដែលមានលេខសម្គាល់ " + id));
        return mapToDto(subject);
    }

    @Transactional
    public SubjectDto createSubject(CreateSubjectRequest request) {
        if (subjectRepository.existsByCodeIgnoreCaseAndIsDeleted(request.getCode().trim(), 0)) {
            throw new BadRequestException("កូដមុខវិជ្ជា '" + request.getCode() + "' នេះមានរួចហើយក្នុងប្រព័ន្ធ!");
        }

        Subject subject = new Subject();
        subject.setCode(request.getCode().trim().toUpperCase());
        subject.setNameKm(request.getNameKm().trim());
        subject.setNameEn(request.getNameEn() != null ? request.getNameEn().trim() : null);
        subject.setCoefficient(request.getCoefficient());
        subject.setMaxScore(request.getMaxScore());
        subject.setBranchId(request.getBranchId() != null ? request.getBranchId() : 1L);

        Subject savedSubject = subjectRepository.save(subject);

        // ភ្ជាប់កម្រិតថ្នាក់ (Subject Grades)
        saveSubjectGrades(savedSubject, request.getGradeIds());

        return mapToDto(savedSubject);
    }

    @Transactional
    public SubjectDto updateSubject(Long id, UpdateSubjectRequest request) {
        Subject subject = subjectRepository.findByIdAndIsDeleted(id, 0)
                .orElseThrow(() -> new ResourceNotFoundException("រកមិនឃើញមុខវិជ្ជាដែលមានលេខសម្គាល់ " + id));

        if (subjectRepository.existsByCodeIgnoreCaseAndIdNotAndIsDeleted(request.getCode().trim(), id, 0)) {
            throw new BadRequestException("កូដមុខវិជ្ជា '" + request.getCode() + "' នេះមានរួចហើយក្នុងប្រព័ន្ធ!");
        }

        subject.setCode(request.getCode().trim().toUpperCase());
        subject.setNameKm(request.getNameKm().trim());
        subject.setNameEn(request.getNameEn() != null ? request.getNameEn().trim() : null);
        subject.setCoefficient(request.getCoefficient());
        subject.setMaxScore(request.getMaxScore());
        if (request.getBranchId() != null) {
            subject.setBranchId(request.getBranchId());
        }

        Subject updatedSubject = subjectRepository.save(subject);

        // ធ្វើបច្ចុប្បន្នភាពកម្រិតថ្នាក់ (Update Subject Grades)
        subjectGradeRepository.deleteBySubjectId(updatedSubject.getId());
        saveSubjectGrades(updatedSubject, request.getGradeIds());

        return mapToDto(updatedSubject);
    }

    @Transactional
    public void deleteSubject(Long id) {
        Subject subject = subjectRepository.findByIdAndIsDeleted(id, 0)
                .orElseThrow(() -> new ResourceNotFoundException("រកមិនឃើញមុខវិជ្ជាដែលមានលេខសម្គាល់ " + id));

        if (classSubjectTeacherRepository.existsBySubjectIdAndIsDeleted(id, 0)) {
            throw new BadRequestException("មិនអាចលុបមុខវិជ្ជានេះបានឡើយ ព្រោះកំពុងត្រូវបានចាត់ចែងក្នុងការបង្រៀនរបស់ថ្នាក់រៀន!");
        }

        subject.setIsDeleted(1);
        subjectRepository.save(subject);
    }

    private void saveSubjectGrades(Subject subject, List<Long> gradeIds) {
        if (gradeIds != null && !gradeIds.isEmpty()) {
            for (Long gradeId : gradeIds) {
                Grade grade = gradeRepository.findByIdAndIsDeleted(gradeId, 0).orElse(null);
                if (grade != null) {
                    SubjectGrade sg = new SubjectGrade(subject, grade);
                    sg.setBranchId(subject.getBranchId());
                    subjectGradeRepository.save(sg);
                }
            }
        }
    }

    private SubjectDto mapToDto(Subject subject) {
        List<SubjectGrade> subjectGrades = subjectGradeRepository.findAllBySubjectIdAndIsDeleted(subject.getId(), 0);
        List<Long> gradeIds = new ArrayList<>();
        List<String> gradeNames = new ArrayList<>();
        for (SubjectGrade sg : subjectGrades) {
            if (sg.getGrade() != null) {
                gradeIds.add(sg.getGrade().getId());
                gradeNames.add(sg.getGrade().getNameKm());
            }
        }
        return SubjectDto.fromEntity(subject, gradeIds, gradeNames);
    }
}
