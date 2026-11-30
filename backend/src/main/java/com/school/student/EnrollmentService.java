package com.school.student;

import com.school.classroom.schoolclass.SchoolClass;
import com.school.classroom.schoolclass.SchoolClassRepository;
import com.school.common.exception.BadRequestException;
import com.school.common.exception.ResourceNotFoundException;
import com.school.institution.academicyear.AcademicYear;
import com.school.institution.academicyear.AcademicYearRepository;
import com.school.student.dto.CreateEnrollmentRequest;
import com.school.student.dto.EnrollmentDto;
import com.school.student.dto.TransferStudentRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Service សម្រាប់គ្រប់គ្រងការចុះឈ្មោះចូលរៀន និងការផ្ទេរថ្នាក់ (Enrollment Service)
 */
@Service
public class EnrollmentService {

    private final EnrollmentRepository enrollmentRepository;
    private final StudentRepository studentRepository;
    private final SchoolClassRepository schoolClassRepository;
    private final AcademicYearRepository academicYearRepository;

    public EnrollmentService(
            EnrollmentRepository enrollmentRepository,
            StudentRepository studentRepository,
            SchoolClassRepository schoolClassRepository,
            AcademicYearRepository academicYearRepository
    ) {
        this.enrollmentRepository = enrollmentRepository;
        this.studentRepository = studentRepository;
        this.schoolClassRepository = schoolClassRepository;
        this.academicYearRepository = academicYearRepository;
    }

    /**
     * ចុះឈ្មោះសិស្សចូលរៀនក្នុងថ្នាក់ (Enroll Student)
     * វិធាន៖
     * 1. ថ្នាក់រៀនត្រូវតែមានចំណុះទំនេរ (Free Capacity)
     * 2. សិស្សម្នាក់មានការចុះឈ្មោះសកម្មតែមួយគត់ក្នុងមួយឆ្នាំសិក្សា (One Active Enrollment per Year)
     */
    @Transactional
    public EnrollmentDto enrollStudent(CreateEnrollmentRequest request) {
        Student student = studentRepository.findByIdAndIsDeleted(request.getStudentId(), 0)
                .orElseThrow(() -> new BadRequestException("រកមិនឃើញសិស្សដែលមានលេខសម្គាល់ " + request.getStudentId()));

        SchoolClass sc = schoolClassRepository.findByIdAndIsDeleted(request.getClassId(), 0)
                .orElseThrow(() -> new BadRequestException("រកមិនឃើញថ្នាក់រៀនដែលមានលេខសម្គាល់ " + request.getClassId()));

        AcademicYear year = academicYearRepository.findByIdAndIsDeleted(request.getAcademicYearId(), 0)
                .orElseThrow(() -> new BadRequestException("រកមិនឃើញឆ្នាំសិក្សាដែលមានលេខសម្គាល់ " + request.getAcademicYearId()));

        // វិធាន ១៖ ពិនិត្យចំណុះទំនេរនៃថ្នាក់រៀន (Class Capacity Check)
        long currentCount = enrollmentRepository.countBySchoolClassIdAndStatusAndIsDeleted(sc.getId(), "ACTIVE", 0);
        if (currentCount >= sc.getCapacity()) {
            throw new BadRequestException("ថ្នាក់រៀន '" + sc.getName() + "' ពេញចំណុះហើយ (ចំណុះអតិបរមា "
                    + sc.getCapacity() + " នាក់ / ចំនួនសិស្សបច្ចុប្បន្ន " + currentCount + " នាក់)!");
        }

        // វិធាន ២៖ សិស្សម្នាក់អាចចុះឈ្មោះសកម្មតែម្តងគត់ក្នុងមួយឆ្នាំសិក្សា (One Active Enrollment per Year)
        Optional<Enrollment> existingActive = enrollmentRepository
                .findFirstByStudentIdAndAcademicYearIdAndStatusAndIsDeleted(student.getId(), year.getId(), "ACTIVE", 0);
        if (existingActive.isPresent()) {
            String existingClassName = existingActive.get().getSchoolClass() != null
                    ? existingActive.get().getSchoolClass().getName() : "មិនស្គាល់";
            throw new BadRequestException("សិស្ស '" + student.getNameKm() + "' បានចុះឈ្មោះចូលរៀនក្នុងឆ្នាំសិក្សានេះរួចហើយ (ថ្នាក់ "
                    + existingClassName + ") មិនអាចចុះឈ្មោះពីរដងក្នុងឆ្នាំតែមួយបានឡើយ!");
        }

        Enrollment enrollment = new Enrollment();
        enrollment.setStudent(student);
        enrollment.setSchoolClass(sc);
        enrollment.setAcademicYear(year);
        enrollment.setEnrolledDate(request.getEnrolledDate() != null ? request.getEnrolledDate() : LocalDate.now());
        enrollment.setStatus("ACTIVE");
        enrollment.setNotes(request.getNotes());
        enrollment.setBranchId(sc.getBranchId());

        Enrollment saved = enrollmentRepository.save(enrollment);
        return EnrollmentDto.fromEntity(saved);
    }

    /**
     * ផ្ទេរសិស្សទៅថ្នាក់ថ្មី (Transfer Student - Preserves History)
     * វិធាន ៣៖ ការផ្លាស់ប្តូរថ្នាក់រក្សាប្រវត្តិ (កំណត់ត្រាចាស់ប្តូរជា TRANSFERRED, កំណត់ត្រាថ្មីជា ACTIVE)
     */
    @Transactional
    public EnrollmentDto transferStudent(TransferStudentRequest request) {
        Student student = studentRepository.findByIdAndIsDeleted(request.getStudentId(), 0)
                .orElseThrow(() -> new BadRequestException("រកមិនឃើញសិស្សដែលមានលេខសម្គាល់ " + request.getStudentId()));

        SchoolClass targetClass = schoolClassRepository.findByIdAndIsDeleted(request.getTargetClassId(), 0)
                .orElseThrow(() -> new BadRequestException("រកមិនឃើញថ្នាក់រៀនគោលដៅដែលមានលេខសម្គាល់ " + request.getTargetClassId()));

        AcademicYear currentYear = targetClass.getAcademicYear();
        if (currentYear == null) {
            currentYear = academicYearRepository.findFirstByIsCurrentAndIsDeleted(1, 0)
                    .orElseThrow(() -> new BadRequestException("រកមិនឃើញឆ្នាំសិក្សាសកម្មក្នុងប្រព័ន្ធ"));
        }

        // ស្វែងរកការចុះឈ្មោះសកម្មបច្ចុប្បន្ន
        Enrollment currentEnrollment = enrollmentRepository
                .findFirstByStudentIdAndAcademicYearIdAndStatusAndIsDeleted(student.getId(), currentYear.getId(), "ACTIVE", 0)
                .orElseThrow(() -> new BadRequestException("សិស្ស '" + student.getNameKm() + "' មិនទាន់មានការចុះឈ្មោះសកម្មក្នុងឆ្នាំសិក្សានេះឡើយ!"));

        if (currentEnrollment.getSchoolClass().getId().equals(targetClass.getId())) {
            throw new BadRequestException("សិស្ស '" + student.getNameKm() + "' កំពុងរៀនក្នុងថ្នាក់ '" + targetClass.getName() + "' នេះរួចហើយ!");
        }

        // ពិនិត្យចំណុះថ្នាក់គោលដៅ
        long targetCount = enrollmentRepository.countBySchoolClassIdAndStatusAndIsDeleted(targetClass.getId(), "ACTIVE", 0);
        if (targetCount >= targetClass.getCapacity()) {
            throw new BadRequestException("ថ្នាក់រៀនគោលដៅ '" + targetClass.getName() + "' ពេញចំណុះហើយ (ចំណុះអតិបរមា "
                    + targetClass.getCapacity() + " នាក់ / ចំនួនសិស្សបច្ចុប្បន្ន " + targetCount + " នាក់)!");
        }

        LocalDate transferDate = request.getTransferDate() != null ? request.getTransferDate() : LocalDate.now();

        // 1. ប្តូរកំណត់ត្រាចាស់ទៅជា TRANSFERRED ដើម្បីរក្សាប្រវត្តិ
        currentEnrollment.setStatus("TRANSFERRED");
        String transferNote = "បានផ្ទេរទៅថ្នាក់ " + targetClass.getName() + " នៅថ្ងៃ " + transferDate;
        if (request.getReason() != null && !request.getReason().trim().isEmpty()) {
            transferNote += " (មូលហេតុ៖ " + request.getReason().trim() + ")";
        }
        currentEnrollment.setNotes(currentEnrollment.getNotes() != null
                ? currentEnrollment.getNotes() + " | " + transferNote : transferNote);
        enrollmentRepository.save(currentEnrollment);

        // 2. បង្កើតកំណត់ត្រាថ្មីក្នុងថ្នាក់គោលដៅជា ACTIVE
        Enrollment newEnrollment = new Enrollment();
        newEnrollment.setStudent(student);
        newEnrollment.setSchoolClass(targetClass);
        newEnrollment.setAcademicYear(currentYear);
        newEnrollment.setEnrolledDate(transferDate);
        newEnrollment.setStatus("ACTIVE");
        newEnrollment.setNotes("បានផ្ទេរមកពីថ្នាក់ " + currentEnrollment.getSchoolClass().getName());
        newEnrollment.setBranchId(targetClass.getBranchId());

        Enrollment savedNew = enrollmentRepository.save(newEnrollment);
        return EnrollmentDto.fromEntity(savedNew);
    }

    @Transactional(readOnly = true)
    public List<EnrollmentDto> getStudentEnrollmentHistory(Long studentId) {
        return enrollmentRepository.findAllByStudentIdAndIsDeletedOrderByEnrolledDateDesc(studentId, 0)
                .stream()
                .map(EnrollmentDto::fromEntity)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<EnrollmentDto> getClassEnrollments(Long classId) {
        return enrollmentRepository.findAllBySchoolClassIdAndStatusAndIsDeleted(classId, "ACTIVE", 0)
                .stream()
                .map(EnrollmentDto::fromEntity)
                .collect(Collectors.toList());
    }
}
