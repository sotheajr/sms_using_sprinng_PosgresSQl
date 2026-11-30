package com.school.classroom;

import com.school.classroom.room.Room;
import com.school.classroom.room.RoomRepository;
import com.school.classroom.schoolclass.*;
import com.school.classroom.subject.Subject;
import com.school.classroom.subject.SubjectGradeRepository;
import com.school.classroom.subject.SubjectRepository;
import com.school.common.exception.BadRequestException;
import com.school.institution.academicyear.AcademicYear;
import com.school.institution.academicyear.AcademicYearRepository;
import com.school.institution.level.Grade;
import com.school.institution.level.GradeRepository;
import com.school.staff.Staff;
import com.school.staff.StaffRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SchoolClassServiceTest {

    @Mock
    private SchoolClassRepository schoolClassRepository;

    @Mock
    private ClassSubjectTeacherRepository classSubjectTeacherRepository;

    @Mock
    private AcademicYearRepository academicYearRepository;

    @Mock
    private GradeRepository gradeRepository;

    @Mock
    private RoomRepository roomRepository;

    @Mock
    private StaffRepository staffRepository;

    @Mock
    private SubjectRepository subjectRepository;

    @Mock
    private SubjectGradeRepository subjectGradeRepository;

    @InjectMocks
    private SchoolClassService schoolClassService;

    @Test
    @DisplayName("Checklist 1: បង្កើតថ្នាក់ដោយគ្មានឆ្នាំសិក្សា ឬកម្រិតថ្នាក់ ត្រូវបដិសេធ")
    void testCreateClass_WithoutYearOrGrade_ThrowsException() {
        CreateClassRequest reqNoYear = new CreateClassRequest();
        reqNoYear.setName("ថ្នាក់ទី ៧ក");
        reqNoYear.setGradeId(10L);
        reqNoYear.setAcademicYearId(null);

        assertThrows(BadRequestException.class, () -> schoolClassService.createClass(reqNoYear));

        CreateClassRequest reqNoGrade = new CreateClassRequest();
        reqNoGrade.setName("ថ្នាក់ទី ៧ក");
        reqNoGrade.setGradeId(null);
        reqNoGrade.setAcademicYearId(1L);

        when(academicYearRepository.findByIdAndIsDeleted(1L, 0)).thenReturn(Optional.of(new AcademicYear()));
        assertThrows(BadRequestException.class, () -> schoolClassService.createClass(reqNoGrade));
    }

    @Test
    @DisplayName("Rule 1: បង្កើតថ្នាក់ដែលមានឈ្មោះជាន់គ្នាក្នុងកម្រិត និងឆ្នាំសិក្សាដដែល ត្រូវបដិសេធ")
    void testCreateClass_DuplicateName_ThrowsException() {
        CreateClassRequest req = new CreateClassRequest();
        req.setName("ថ្នាក់ទី ៧ក");
        req.setGradeId(10L);
        req.setAcademicYearId(1L);
        req.setCapacity(40);
        req.setShift("MORNING");
        req.setBranchId(1L);

        AcademicYear year = new AcademicYear();
        year.setId(1L);
        when(academicYearRepository.findByIdAndIsDeleted(1L, 0)).thenReturn(Optional.of(year));

        Grade grade = new Grade();
        grade.setId(10L);
        when(gradeRepository.findByIdAndIsDeleted(10L, 0)).thenReturn(Optional.of(grade));

        when(schoolClassRepository.existsByBranchIdAndAcademicYearIdAndGradeIdAndNameIgnoreCaseAndIsDeleted(
                1L, 1L, 10L, "ថ្នាក់ទី ៧ក", 0
        )).thenReturn(true);

        assertThrows(BadRequestException.class, () -> schoolClassService.createClass(req));
    }

    @Test
    @DisplayName("Rule 4: បន្ទប់មួយមិនអាចផ្ទុកលើសពី ១ ថ្នាក់ក្នុងវេន និងឆ្នាំសិក្សាដដែល ត្រូវបដិសេធ")
    void testCreateClass_RoomCollisionSameShift_ThrowsException() {
        CreateClassRequest req = new CreateClassRequest();
        req.setName("ថ្នាក់ទី ៧ក");
        req.setGradeId(10L);
        req.setAcademicYearId(1L);
        req.setRoomId(5L);
        req.setShift("MORNING");
        req.setCapacity(40);
        req.setBranchId(1L);

        AcademicYear year = new AcademicYear();
        year.setId(1L);
        when(academicYearRepository.findByIdAndIsDeleted(1L, 0)).thenReturn(Optional.of(year));

        Grade grade = new Grade();
        grade.setId(10L);
        when(gradeRepository.findByIdAndIsDeleted(10L, 0)).thenReturn(Optional.of(grade));

        Room room = new Room("បន្ទប់ ១០១", 45, "CLASSROOM", 1L);
        room.setId(5L);
        room.setIsActive(1);
        when(roomRepository.findByIdAndIsDeleted(5L, 0)).thenReturn(Optional.of(room));

        when(schoolClassRepository.existsByAcademicYearIdAndRoomIdAndShiftAndIsDeleted(1L, 5L, "MORNING", 0))
                .thenReturn(true);

        assertThrows(BadRequestException.class, () -> schoolClassService.createClass(req));
    }

    @Test
    @DisplayName("Rule 3: គ្រូបន្ទុកថ្នាក់មិនមែនជា TEACHER ត្រូវបដិសេធ")
    void testCreateClass_NonTeacherHomeroom_ThrowsException() {
        CreateClassRequest req = new CreateClassRequest();
        req.setName("ថ្នាក់ទី ៧ក");
        req.setGradeId(10L);
        req.setAcademicYearId(1L);
        req.setHomeroomTeacherId(20L);
        req.setCapacity(40);
        req.setShift("MORNING");
        req.setBranchId(1L);

        AcademicYear year = new AcademicYear();
        year.setId(1L);
        when(academicYearRepository.findByIdAndIsDeleted(1L, 0)).thenReturn(Optional.of(year));

        Grade grade = new Grade();
        grade.setId(10L);
        when(gradeRepository.findByIdAndIsDeleted(10L, 0)).thenReturn(Optional.of(grade));

        Staff staff = new Staff();
        staff.setId(20L);
        staff.setPosition("ACCOUNTANT"); // Not TEACHER
        staff.setStatus("ACTIVE");
        when(staffRepository.findByIdAndIsDeleted(20L, 0)).thenReturn(Optional.of(staff));

        assertThrows(BadRequestException.class, () -> schoolClassService.createClass(req));
    }

    @Test
    @DisplayName("Checklist 2: Assign មុខវិជ្ជា + គ្រូ ក្នុងថ្នាក់បាន")
    void testAssignSubjectTeachers_Success() {
        SchoolClass sc = new SchoolClass();
        sc.setId(1L);
        sc.setName("ថ្នាក់ទី ៧ក");
        when(schoolClassRepository.findByIdAndIsDeleted(1L, 0)).thenReturn(Optional.of(sc));

        Subject math = new Subject("MATH", "គណិតវិទ្យា", "Mathematics", BigDecimal.valueOf(3.0), BigDecimal.valueOf(100.0));
        math.setId(2L);
        when(subjectRepository.findByIdAndIsDeleted(2L, 0)).thenReturn(Optional.of(math));

        Staff teacher = new Staff();
        teacher.setId(3L);
        teacher.setPosition("TEACHER");
        teacher.setStatus("ACTIVE");
        when(staffRepository.findByIdAndIsDeleted(3L, 0)).thenReturn(Optional.of(teacher));

        ClassSubjectTeacher cst = new ClassSubjectTeacher(sc, math, teacher, BigDecimal.valueOf(4.0));
        cst.setId(10L);
        when(classSubjectTeacherRepository.save(any(ClassSubjectTeacher.class))).thenReturn(cst);

        AssignSubjectTeacherRequest req = new AssignSubjectTeacherRequest();
        AssignSubjectTeacherRequest.Item item = new AssignSubjectTeacherRequest.Item();
        item.setSubjectId(2L);
        item.setTeacherId(3L);
        item.setHoursPerWeek(BigDecimal.valueOf(4.0));
        req.setAssignments(List.of(item));

        ClassDetailDto result = schoolClassService.assignSubjectTeachers(1L, req);
        assertNotNull(result);
        assertEquals(1, result.getSubjects().size());
        assertEquals("គណិតវិទ្យា", result.getSubjects().get(0).getSubjectNameKm());
    }

    @Test
    @DisplayName("Checklist 3: Copy ថ្នាក់ពីឆ្នាំមុនបាន")
    void testCopyClassesFromPreviousYear_Success() {
        CopyClassesRequest req = new CopyClassesRequest();
        req.setSourceAcademicYearId(1L);
        req.setTargetAcademicYearId(2L);
        req.setCopyRooms(true);
        req.setCopyTeachers(true);

        AcademicYear sourceYear = new AcademicYear();
        sourceYear.setId(1L);
        AcademicYear targetYear = new AcademicYear();
        targetYear.setId(2L);

        when(academicYearRepository.findByIdAndIsDeleted(1L, 0)).thenReturn(Optional.of(sourceYear));
        when(academicYearRepository.findByIdAndIsDeleted(2L, 0)).thenReturn(Optional.of(targetYear));

        Grade grade = new Grade();
        grade.setId(10L);

        SchoolClass sourceClass = new SchoolClass("ថ្នាក់ទី ៧ក", grade, sourceYear, null, null, 40, "MORNING", 1L);
        sourceClass.setId(100L);

        when(schoolClassRepository.findAllByAcademicYearIdAndIsDeletedOrderByNameAsc(1L, 0))
                .thenReturn(List.of(sourceClass));

        when(schoolClassRepository.existsByBranchIdAndAcademicYearIdAndGradeIdAndNameIgnoreCaseAndIsDeleted(
                1L, 2L, 10L, "ថ្នាក់ទី ៧ក", 0
        )).thenReturn(false);

        SchoolClass savedNew = new SchoolClass("ថ្នាក់ទី ៧ក", grade, targetYear, null, null, 40, "MORNING", 1L);
        savedNew.setId(200L);
        when(schoolClassRepository.save(any(SchoolClass.class))).thenReturn(savedNew);

        when(classSubjectTeacherRepository.findAllBySchoolClassIdAndIsDeleted(100L, 0))
                .thenReturn(Collections.emptyList());

        CopyClassesResultDto result = schoolClassService.copyClassesFromPreviousYear(req);
        assertNotNull(result);
        assertEquals(1, result.getCopiedClassesCount());
        assertEquals(0, result.getSkippedClassesCount());
    }
}
