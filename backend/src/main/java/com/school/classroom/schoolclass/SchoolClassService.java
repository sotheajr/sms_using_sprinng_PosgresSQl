package com.school.classroom.schoolclass;

import com.school.classroom.room.Room;
import com.school.classroom.room.RoomRepository;
import com.school.classroom.subject.Subject;
import com.school.classroom.subject.SubjectGrade;
import com.school.classroom.subject.SubjectGradeRepository;
import com.school.classroom.subject.SubjectRepository;
import com.school.common.dto.PageResponse;
import com.school.common.exception.BadRequestException;
import com.school.common.exception.ResourceNotFoundException;
import com.school.institution.academicyear.AcademicYear;
import com.school.institution.academicyear.AcademicYearRepository;
import com.school.institution.level.Grade;
import com.school.institution.level.GradeRepository;
import com.school.staff.Staff;
import com.school.staff.StaffRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

/**
 * សេវាកម្មគ្រប់គ្រងថ្នាក់រៀន និងការចាត់ចែងមុខវិជ្ជា/គ្រូបង្រៀន (SchoolClass Service)
 */
@Service
public class SchoolClassService {

    private final SchoolClassRepository schoolClassRepository;
    private final ClassSubjectTeacherRepository classSubjectTeacherRepository;
    private final AcademicYearRepository academicYearRepository;
    private final GradeRepository gradeRepository;
    private final RoomRepository roomRepository;
    private final StaffRepository staffRepository;
    private final SubjectRepository subjectRepository;
    private final SubjectGradeRepository subjectGradeRepository;

    public SchoolClassService(
            SchoolClassRepository schoolClassRepository,
            ClassSubjectTeacherRepository classSubjectTeacherRepository,
            AcademicYearRepository academicYearRepository,
            GradeRepository gradeRepository,
            RoomRepository roomRepository,
            StaffRepository staffRepository,
            SubjectRepository subjectRepository,
            SubjectGradeRepository subjectGradeRepository
    ) {
        this.schoolClassRepository = schoolClassRepository;
        this.classSubjectTeacherRepository = classSubjectTeacherRepository;
        this.academicYearRepository = academicYearRepository;
        this.gradeRepository = gradeRepository;
        this.roomRepository = roomRepository;
        this.staffRepository = staffRepository;
        this.subjectRepository = subjectRepository;
        this.subjectGradeRepository = subjectGradeRepository;
    }

    @Transactional(readOnly = true)
    public PageResponse<SchoolClassDto> searchClasses(
            String keyword, Long academicYearId, Long gradeId, Long branchId, String shift, Pageable pageable
    ) {
        Page<SchoolClass> page = schoolClassRepository.searchClasses(keyword, academicYearId, gradeId, branchId, shift, pageable);
        List<SchoolClassDto> dtoList = page.getContent().stream()
                .map(c -> {
                    int count = classSubjectTeacherRepository.findAllBySchoolClassIdAndIsDeleted(c.getId(), 0).size();
                    return SchoolClassDto.fromEntity(c, count);
                })
                .toList();
        return PageResponse.of(dtoList, page);
    }

    @Transactional(readOnly = true)
    public ClassDetailDto getClassById(Long id) {
        SchoolClass schoolClass = schoolClassRepository.findByIdAndIsDeleted(id, 0)
                .orElseThrow(() -> new ResourceNotFoundException("រកមិនឃើញថ្នាក់រៀនដែលមានលេខសម្គាល់ " + id));

        List<ClassSubjectTeacher> assignments = classSubjectTeacherRepository.findAllBySchoolClassIdAndIsDeleted(id, 0);
        List<ClassSubjectTeacherDto> assignmentDtos = assignments.stream()
                .map(ClassSubjectTeacherDto::fromEntity)
                .toList();

        SchoolClassDto classDto = SchoolClassDto.fromEntity(schoolClass, assignments.size());
        return new ClassDetailDto(classDto, assignmentDtos);
    }

    @Transactional
    public SchoolClassDto createClass(CreateClassRequest request) {
        // Rule 2: a class requires an existing academic year and grade
        if (request.getAcademicYearId() == null) {
            throw new BadRequestException("សូមជ្រើសរើសឆ្នាំសិក្សា!");
        }
        AcademicYear academicYear = academicYearRepository.findByIdAndIsDeleted(request.getAcademicYearId(), 0)
                .orElseThrow(() -> new BadRequestException("រកមិនឃើញឆ្នាំសិក្សាដែលមានលេខសម្គាល់ " + request.getAcademicYearId() + " ឡើយ!"));

        if (request.getGradeId() == null) {
            throw new BadRequestException("សូមជ្រើសរើសកម្រិតថ្នាក់!");
        }
        Grade grade = gradeRepository.findByIdAndIsDeleted(request.getGradeId(), 0)
                .orElseThrow(() -> new BadRequestException("រកមិនឃើញកម្រិតថ្នាក់ដែលមានលេខសម្គាល់ " + request.getGradeId() + " ឡើយ!"));

        // Rule 5: capacity > 0
        if (request.getCapacity() == null || request.getCapacity() <= 0) {
            throw new BadRequestException("ចំណុះសិស្សក្នុងថ្នាក់ត្រូវតែធំជាង 0!");
        }

        Long branchId = request.getBranchId() != null ? request.getBranchId() : 1L;

        // Rule 1: class name unique per grade + year + branch
        if (schoolClassRepository.existsByBranchIdAndAcademicYearIdAndGradeIdAndNameIgnoreCaseAndIsDeleted(
                branchId, academicYear.getId(), grade.getId(), request.getName().trim(), 0)) {
            throw new BadRequestException("ឈ្មោះថ្នាក់ '" + request.getName() + "' នេះមានរួចហើយនៅក្នុងកម្រិតថ្នាក់ និងឆ្នាំសិក្សានេះ!");
        }

        // Rule 4: one room cannot host two classes in the same shift for the same academic year
        Room room = null;
        if (request.getRoomId() != null) {
            room = roomRepository.findByIdAndIsDeleted(request.getRoomId(), 0)
                    .orElseThrow(() -> new BadRequestException("រកមិនឃើញបន្ទប់រៀនដែលមានលេខសម្គាល់ " + request.getRoomId()));
            if (room.getIsActive() == 0) {
                throw new BadRequestException("បន្ទប់រៀន '" + room.getName() + "' ត្រូវបានផ្អាកដំណើរការ មិនអាចប្រើប្រាស់បានឡើយ!");
            }
            if (schoolClassRepository.existsByAcademicYearIdAndRoomIdAndShiftAndIsDeleted(
                    academicYear.getId(), room.getId(), request.getShift(), 0)) {
                throw new BadRequestException("បន្ទប់ '" + room.getName() + "' នេះត្រូវបានប្រើប្រាស់ដោយថ្នាក់ផ្សេងរួចហើយក្នុងវេន " + request.getShift() + " សម្រាប់ឆ្នាំសិក្សានេះ!");
            }
        }

        // Rule 3: homeroom teacher must be STAFF with a teacher position and active
        Staff homeroomTeacher = null;
        if (request.getHomeroomTeacherId() != null) {
            homeroomTeacher = staffRepository.findByIdAndIsDeleted(request.getHomeroomTeacherId(), 0)
                    .orElseThrow(() -> new BadRequestException("រកមិនឃើញបុគ្គលិកដែលមានលេខសម្គាល់ " + request.getHomeroomTeacherId()));
            if (!"TEACHER".equalsIgnoreCase(homeroomTeacher.getPosition())) {
                throw new BadRequestException("គ្រូបន្ទុកថ្នាក់ត្រូវតែជាបុគ្គលិកដែលមានមុខតំណែងជាគ្រូបង្រៀន (TEACHER)!");
            }
            if (!"ACTIVE".equalsIgnoreCase(homeroomTeacher.getStatus())) {
                throw new BadRequestException("គ្រូបន្ទុកថ្នាក់ត្រូវតែជាគ្រូបង្រៀនដែលមានស្ថានភាពសកម្ម (ACTIVE)!");
            }
        }

        SchoolClass sc = new SchoolClass();
        sc.setName(request.getName().trim());
        sc.setGrade(grade);
        sc.setAcademicYear(academicYear);
        sc.setBranchId(branchId);
        sc.setRoom(room);
        sc.setHomeroomTeacher(homeroomTeacher);
        sc.setCapacity(request.getCapacity());
        sc.setShift(request.getShift());

        SchoolClass saved = schoolClassRepository.save(sc);

        // Auto-assign subjects linked to this grade from SUBJECT_GRADE
        List<SubjectGrade> linkedGrades = subjectGradeRepository.findAllByGradeIdAndIsDeleted(grade.getId(), 0);
        int autoAssignedCount = 0;
        for (SubjectGrade sg : linkedGrades) {
            if (sg.getSubject() != null && sg.getSubject().getIsDeleted() == 0) {
                ClassSubjectTeacher cst = new ClassSubjectTeacher(saved, sg.getSubject(), null, java.math.BigDecimal.valueOf(2.0));
                cst.setBranchId(branchId);
                classSubjectTeacherRepository.save(cst);
                autoAssignedCount++;
            }
        }

        return SchoolClassDto.fromEntity(saved, autoAssignedCount);
    }

    @Transactional
    public SchoolClassDto updateClass(Long id, UpdateClassRequest request) {
        SchoolClass sc = schoolClassRepository.findByIdAndIsDeleted(id, 0)
                .orElseThrow(() -> new ResourceNotFoundException("រកមិនឃើញថ្នាក់រៀនដែលមានលេខសម្គាល់ " + id));

        // Rule 2: academic year and grade
        AcademicYear academicYear = academicYearRepository.findByIdAndIsDeleted(request.getAcademicYearId(), 0)
                .orElseThrow(() -> new BadRequestException("រកមិនឃើញឆ្នាំសិក្សាដែលមានលេខសម្គាល់ " + request.getAcademicYearId() + " ឡើយ!"));

        Grade grade = gradeRepository.findByIdAndIsDeleted(request.getGradeId(), 0)
                .orElseThrow(() -> new BadRequestException("រកមិនឃើញកម្រិតថ្នាក់ដែលមានលេខសម្គាល់ " + request.getGradeId() + " ឡើយ!"));

        // Rule 5: capacity > 0
        if (request.getCapacity() == null || request.getCapacity() <= 0) {
            throw new BadRequestException("ចំណុះសិស្សក្នុងថ្នាក់ត្រូវតែធំជាង 0!");
        }

        Long branchId = request.getBranchId() != null ? request.getBranchId() : sc.getBranchId();

        // Rule 1: class name unique per grade + year + branch
        if (schoolClassRepository.existsByBranchIdAndAcademicYearIdAndGradeIdAndNameIgnoreCaseAndIdNotAndIsDeleted(
                branchId, academicYear.getId(), grade.getId(), request.getName().trim(), id, 0)) {
            throw new BadRequestException("ឈ្មោះថ្នាក់ '" + request.getName() + "' នេះមានរួចហើយនៅក្នុងកម្រិតថ្នាក់ និងឆ្នាំសិក្សានេះ!");
        }

        // Rule 4: room conflict per shift
        Room room = null;
        if (request.getRoomId() != null) {
            room = roomRepository.findByIdAndIsDeleted(request.getRoomId(), 0)
                    .orElseThrow(() -> new BadRequestException("រកមិនឃើញបន្ទប់រៀនដែលមានលេខសម្គាល់ " + request.getRoomId()));
            if (room.getIsActive() == 0) {
                throw new BadRequestException("បន្ទប់រៀន '" + room.getName() + "' ត្រូវបានផ្អាកដំណើរការ មិនអាចប្រើប្រាស់បានឡើយ!");
            }
            if (schoolClassRepository.existsByAcademicYearIdAndRoomIdAndShiftAndIdNotAndIsDeleted(
                    academicYear.getId(), room.getId(), request.getShift(), id, 0)) {
                throw new BadRequestException("បន្ទប់ '" + room.getName() + "' នេះត្រូវបានប្រើប្រាស់ដោយថ្នាក់ផ្សេងរួចហើយក្នុងវេន " + request.getShift() + " សម្រាប់ឆ្នាំសិក្សានេះ!");
            }
        }

        // Rule 3: homeroom teacher position
        Staff homeroomTeacher = null;
        if (request.getHomeroomTeacherId() != null) {
            homeroomTeacher = staffRepository.findByIdAndIsDeleted(request.getHomeroomTeacherId(), 0)
                    .orElseThrow(() -> new BadRequestException("រកមិនឃើញបុគ្គលិកដែលមានលេខសម្គាល់ " + request.getHomeroomTeacherId()));
            if (!"TEACHER".equalsIgnoreCase(homeroomTeacher.getPosition())) {
                throw new BadRequestException("គ្រូបន្ទុកថ្នាក់ត្រូវតែជាបុគ្គលិកដែលមានមុខតំណែងជាគ្រូបង្រៀន (TEACHER)!");
            }
            if (!"ACTIVE".equalsIgnoreCase(homeroomTeacher.getStatus())) {
                throw new BadRequestException("គ្រូបន្ទុកថ្នាក់ត្រូវតែជាគ្រូបង្រៀនដែលមានស្ថានភាពសកម្ម (ACTIVE)!");
            }
        }

        sc.setName(request.getName().trim());
        sc.setGrade(grade);
        sc.setAcademicYear(academicYear);
        sc.setBranchId(branchId);
        sc.setRoom(room);
        sc.setHomeroomTeacher(homeroomTeacher);
        sc.setCapacity(request.getCapacity());
        sc.setShift(request.getShift());

        SchoolClass updated = schoolClassRepository.save(sc);
        int count = classSubjectTeacherRepository.findAllBySchoolClassIdAndIsDeleted(updated.getId(), 0).size();
        return SchoolClassDto.fromEntity(updated, count);
    }

    @Transactional
    public void deleteClass(Long id) {
        SchoolClass sc = schoolClassRepository.findByIdAndIsDeleted(id, 0)
                .orElseThrow(() -> new ResourceNotFoundException("រកមិនឃើញថ្នាក់រៀនដែលមានលេខសម្គាល់ " + id));

        sc.setIsDeleted(1);
        schoolClassRepository.save(sc);
    }

    @Transactional
    public ClassDetailDto assignSubjectTeachers(Long classId, AssignSubjectTeacherRequest request) {
        SchoolClass sc = schoolClassRepository.findByIdAndIsDeleted(classId, 0)
                .orElseThrow(() -> new ResourceNotFoundException("រកមិនឃើញថ្នាក់រៀនដែលមានលេខសម្គាល់ " + classId));

        // Clear existing assignments for this class
        classSubjectTeacherRepository.deleteBySchoolClassId(classId);

        List<ClassSubjectTeacherDto> resultList = new ArrayList<>();

        if (request.getAssignments() != null) {
            for (AssignSubjectTeacherRequest.Item item : request.getAssignments()) {
                Subject subject = subjectRepository.findByIdAndIsDeleted(item.getSubjectId(), 0)
                        .orElseThrow(() -> new BadRequestException("រកមិនឃើញមុខវិជ្ជាដែលមានលេខសម្គាល់ " + item.getSubjectId()));

                Staff teacher = null;
                // Rule 3: subject teachers must be STAFF with a teacher position
                if (item.getTeacherId() != null) {
                    teacher = staffRepository.findByIdAndIsDeleted(item.getTeacherId(), 0)
                            .orElseThrow(() -> new BadRequestException("រកមិនឃើញគ្រូបង្រៀនដែលមានលេខសម្គាល់ " + item.getTeacherId()));
                    if (!"TEACHER".equalsIgnoreCase(teacher.getPosition())) {
                        throw new BadRequestException("គ្រូបង្រៀនមុខវិជ្ជាត្រូវតែជាបុគ្គលិកដែលមានមុខតំណែងជាគ្រូបង្រៀន (TEACHER)!");
                    }
                    if (!"ACTIVE".equalsIgnoreCase(teacher.getStatus())) {
                        throw new BadRequestException("គ្រូបង្រៀនមុខវិជ្ជាត្រូវតែជាគ្រូបង្រៀនដែលមានស្ថានភាពសកម្ម (ACTIVE)!");
                    }
                }

                ClassSubjectTeacher cst = new ClassSubjectTeacher();
                cst.setSchoolClass(sc);
                cst.setSubject(subject);
                cst.setTeacher(teacher);
                cst.setHoursPerWeek(item.getHoursPerWeek() != null ? item.getHoursPerWeek() : java.math.BigDecimal.valueOf(2.0));
                cst.setBranchId(sc.getBranchId());

                ClassSubjectTeacher saved = classSubjectTeacherRepository.save(cst);
                resultList.add(ClassSubjectTeacherDto.fromEntity(saved));
            }
        }

        SchoolClassDto classDto = SchoolClassDto.fromEntity(sc, resultList.size());
        return new ClassDetailDto(classDto, resultList);
    }

    @Transactional
    public CopyClassesResultDto copyClassesFromPreviousYear(CopyClassesRequest request) {
        if (request.getSourceAcademicYearId().equals(request.getTargetAcademicYearId())) {
            throw new BadRequestException("ឆ្នាំសិក្សាប្រភព និងឆ្នាំសិក្សាគោលដៅមិនអាចដូចគ្នាបានឡើយ!");
        }

        AcademicYear sourceYear = academicYearRepository.findByIdAndIsDeleted(request.getSourceAcademicYearId(), 0)
                .orElseThrow(() -> new BadRequestException("រកមិនឃើញឆ្នាំសិក្សាប្រភព!"));
        AcademicYear targetYear = academicYearRepository.findByIdAndIsDeleted(request.getTargetAcademicYearId(), 0)
                .orElseThrow(() -> new BadRequestException("រកមិនឃើញឆ្នាំសិក្សាគោលដៅ!"));

        List<SchoolClass> sourceClasses = schoolClassRepository.findAllByAcademicYearIdAndIsDeletedOrderByNameAsc(sourceYear.getId(), 0);
        int copiedClasses = 0;
        int skippedClasses = 0;
        int copiedAssignments = 0;
        List<String> details = new ArrayList<>();

        for (SchoolClass sc : sourceClasses) {
            // Check if class with same name, grade, year, branch already exists in target
            boolean exists = schoolClassRepository.existsByBranchIdAndAcademicYearIdAndGradeIdAndNameIgnoreCaseAndIsDeleted(
                    sc.getBranchId(), targetYear.getId(), sc.getGrade().getId(), sc.getName(), 0
            );
            if (exists) {
                skippedClasses++;
                details.add("រំលងថ្នាក់ " + sc.getName() + " (មានរួចហើយក្នុងឆ្នាំគោលដៅ)");
                continue;
            }

            SchoolClass newClass = new SchoolClass();
            newClass.setName(sc.getName());
            newClass.setGrade(sc.getGrade());
            newClass.setAcademicYear(targetYear);
            newClass.setBranchId(sc.getBranchId());
            newClass.setCapacity(sc.getCapacity());
            newClass.setShift(sc.getShift());

            // Copy room if requested and no conflict
            if (request.isCopyRooms() && sc.getRoom() != null) {
                boolean roomBusy = schoolClassRepository.existsByAcademicYearIdAndRoomIdAndShiftAndIsDeleted(
                        targetYear.getId(), sc.getRoom().getId(), sc.getShift(), 0
                );
                if (!roomBusy) {
                    newClass.setRoom(sc.getRoom());
                } else {
                    details.add("ថ្នាក់ " + sc.getName() + "៖ មិនអាចចម្លងបន្ទប់ " + sc.getRoom().getName() + " បានទេ ដោយសារជាន់បន្ទប់ក្នុងឆ្នាំគោលដៅ");
                }
            }

            // Copy homeroom teacher if requested
            if (request.isCopyTeachers() && sc.getHomeroomTeacher() != null) {
                if ("ACTIVE".equalsIgnoreCase(sc.getHomeroomTeacher().getStatus())
                        && "TEACHER".equalsIgnoreCase(sc.getHomeroomTeacher().getPosition())) {
                    newClass.setHomeroomTeacher(sc.getHomeroomTeacher());
                }
            }

            SchoolClass savedNewClass = schoolClassRepository.save(newClass);
            copiedClasses++;

            // Copy subject assignments
            List<ClassSubjectTeacher> sourceAssignments = classSubjectTeacherRepository.findAllBySchoolClassIdAndIsDeleted(sc.getId(), 0);
            for (ClassSubjectTeacher cst : sourceAssignments) {
                ClassSubjectTeacher newCst = new ClassSubjectTeacher();
                newCst.setSchoolClass(savedNewClass);
                newCst.setSubject(cst.getSubject());
                newCst.setHoursPerWeek(cst.getHoursPerWeek());
                newCst.setBranchId(savedNewClass.getBranchId());

                if (request.isCopyTeachers() && cst.getTeacher() != null) {
                    if ("ACTIVE".equalsIgnoreCase(cst.getTeacher().getStatus())
                            && "TEACHER".equalsIgnoreCase(cst.getTeacher().getPosition())) {
                        newCst.setTeacher(cst.getTeacher());
                    }
                }

                classSubjectTeacherRepository.save(newCst);
                copiedAssignments++;
            }
        }

        CopyClassesResultDto result = new CopyClassesResultDto(copiedClasses, skippedClasses, copiedAssignments);
        result.setDetails(details);
        return result;
    }
}
