package com.school.timetable;

import com.school.classroom.room.Room;
import com.school.classroom.room.RoomRepository;
import com.school.classroom.schoolclass.ClassSubjectTeacher;
import com.school.classroom.schoolclass.ClassSubjectTeacherRepository;
import com.school.classroom.schoolclass.SchoolClass;
import com.school.classroom.schoolclass.SchoolClassRepository;
import com.school.classroom.subject.Subject;
import com.school.classroom.subject.SubjectRepository;
import com.school.common.exception.BadRequestException;
import com.school.institution.academicyear.AcademicYear;
import com.school.institution.academicyear.AcademicYearRepository;
import com.school.staff.Staff;
import com.school.staff.StaffRepository;
import com.school.timetable.dto.CreateTimetableEntryRequest;
import com.school.timetable.dto.TimetableEntryDto;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TimetableServiceTest {

    @Mock
    private TimetableEntryRepository timetableEntryRepository;

    @Mock
    private TimeSlotRepository timeSlotRepository;

    @Mock
    private SchoolClassRepository schoolClassRepository;

    @Mock
    private SubjectRepository subjectRepository;

    @Mock
    private StaffRepository staffRepository;

    @Mock
    private RoomRepository roomRepository;

    @Mock
    private ClassSubjectTeacherRepository classSubjectTeacherRepository;

    @Mock
    private AcademicYearRepository academicYearRepository;

    @Mock
    private HolidayHookService holidayHookService;

    @InjectMocks
    private TimetableService timetableService;

    private SchoolClass schoolClassA;
    private SchoolClass schoolClassB;
    private TimeSlot slotMorning1;
    private TimeSlot slotBreak;
    private Subject mathSubject;
    private Subject khmerSubject;
    private Staff teacherSok;
    private Staff teacherChan;
    private Room room101;
    private Room room102;
    private AcademicYear academicYear;
    private ClassSubjectTeacher cstMath;

    @BeforeEach
    void setUp() {
        academicYear = new AcademicYear();
        academicYear.setId(1L);
        academicYear.setName("ឆ្នាំសិក្សា ២០២៦-២០២៧");

        schoolClassA = new SchoolClass();
        schoolClassA.setId(10L);
        schoolClassA.setName("ថ្នាក់ទី ៧ក");
        schoolClassA.setShift("MORNING");
        schoolClassA.setAcademicYear(academicYear);

        schoolClassB = new SchoolClass();
        schoolClassB.setId(20L);
        schoolClassB.setName("ថ្នាក់ទី ៧ខ");
        schoolClassB.setShift("MORNING");
        schoolClassB.setAcademicYear(academicYear);

        slotMorning1 = new TimeSlot("ម៉ោងទី ១", "07:00", "07:45", "MORNING", 0, 1);
        slotMorning1.setId(100L);

        slotBreak = new TimeSlot("ម៉ោងសម្រាកលំហែកាយ", "08:35", "08:50", "MORNING", 1, 3);
        slotBreak.setId(103L);

        mathSubject = new Subject();
        mathSubject.setId(5L);
        mathSubject.setCode("MATH");
        mathSubject.setNameKm("គណិតវិទ្យា");

        khmerSubject = new Subject();
        khmerSubject.setId(6L);
        khmerSubject.setCode("KHM");
        khmerSubject.setNameKm("ភាសាខ្មែរ");

        teacherSok = new Staff();
        teacherSok.setId(50L);
        teacherSok.setNameKm("សុខ ចិន្តា");
        teacherSok.setPosition("TEACHER");
        teacherSok.setStatus("ACTIVE");

        teacherChan = new Staff();
        teacherChan.setId(51L);
        teacherChan.setNameKm("ចាន់ ធារ៉ា");
        teacherChan.setPosition("TEACHER");
        teacherChan.setStatus("ACTIVE");

        room101 = new Room();
        room101.setId(201L);
        room101.setName("បន្ទប់ ១០១");

        room102 = new Room();
        room102.setId(202L);
        room102.setName("បន្ទប់ ១០២");

        cstMath = new ClassSubjectTeacher(schoolClassA, mathSubject, teacherSok, BigDecimal.valueOf(4.0));
    }

    @Test
    @DisplayName("ចាត់ចែងក្រឡាកាលវិភាគជោគជ័យ")
    void createEntry_Success() {
        CreateTimetableEntryRequest request = new CreateTimetableEntryRequest();
        request.setClassId(10L);
        request.setDayOfWeek("MONDAY");
        request.setTimeSlotId(100L);
        request.setSubjectId(5L);
        request.setTeacherId(50L);
        request.setRoomId(201L);

        when(schoolClassRepository.findByIdAndIsDeleted(10L, 0)).thenReturn(Optional.of(schoolClassA));
        when(timeSlotRepository.findByIdAndIsDeleted(100L, 0)).thenReturn(Optional.of(slotMorning1));
        when(subjectRepository.findByIdAndIsDeleted(5L, 0)).thenReturn(Optional.of(mathSubject));
        when(staffRepository.findByIdAndIsDeleted(50L, 0)).thenReturn(Optional.of(teacherSok));
        when(roomRepository.findByIdAndIsDeleted(201L, 0)).thenReturn(Optional.of(room101));

        when(classSubjectTeacherRepository.findBySchoolClassIdAndSubjectIdAndIsDeleted(10L, 5L, 0))
                .thenReturn(Optional.of(cstMath));

        when(timetableEntryRepository.findFirstByTeacherIdAndDayOfWeekAndTimeSlotIdAndIsDeleted(50L, "MONDAY", 100L, 0))
                .thenReturn(Optional.empty());
        when(timetableEntryRepository.findFirstByRoomIdAndDayOfWeekAndTimeSlotIdAndIsDeleted(201L, "MONDAY", 100L, 0))
                .thenReturn(Optional.empty());
        when(timetableEntryRepository.findFirstBySchoolClassIdAndDayOfWeekAndTimeSlotIdAndIsDeleted(10L, "MONDAY", 100L, 0))
                .thenReturn(Optional.empty());
        when(timetableEntryRepository.countBySchoolClassIdAndSubjectIdAndIsDeleted(10L, 5L, 0))
                .thenReturn(2L);

        TimetableEntry saved = new TimetableEntry(schoolClassA, "MONDAY", slotMorning1, mathSubject, teacherSok, room101);
        saved.setId(999L);
        when(timetableEntryRepository.save(any(TimetableEntry.class))).thenReturn(saved);

        TimetableEntryDto result = timetableService.createEntry(request);

        assertNotNull(result);
        assertEquals(999L, result.getId());
        assertEquals("ថ្នាក់ទី ៧ក", result.getClassName());
        assertEquals("គណិតវិទ្យា", result.getSubjectNameKm());
        assertEquals("សុខ ចិន្តា", result.getTeacherNameKm());
        assertEquals("បន្ទប់ ១០១", result.getRoomName());
        assertNull(result.getWarning());
    }

    @Test
    @DisplayName("ជាន់ម៉ោងគ្រូបង្រៀន (Teacher Conflict) ត្រូវបដិសេធជាមួយសារខ្មែរជាក់លាក់")
    void createEntry_TeacherConflict_ThrowsBadRequestExceptionWithKhmerMessage() {
        CreateTimetableEntryRequest request = new CreateTimetableEntryRequest();
        request.setClassId(10L);
        request.setDayOfWeek("MONDAY");
        request.setTimeSlotId(100L);
        request.setSubjectId(5L);
        request.setTeacherId(50L);
        request.setRoomId(201L);

        when(schoolClassRepository.findByIdAndIsDeleted(10L, 0)).thenReturn(Optional.of(schoolClassA));
        when(timeSlotRepository.findByIdAndIsDeleted(100L, 0)).thenReturn(Optional.of(slotMorning1));
        when(subjectRepository.findByIdAndIsDeleted(5L, 0)).thenReturn(Optional.of(mathSubject));
        when(staffRepository.findByIdAndIsDeleted(50L, 0)).thenReturn(Optional.of(teacherSok));
        when(roomRepository.findByIdAndIsDeleted(201L, 0)).thenReturn(Optional.of(room101));

        when(classSubjectTeacherRepository.findBySchoolClassIdAndSubjectIdAndIsDeleted(10L, 5L, 0))
                .thenReturn(Optional.of(cstMath));

        // Mock existing entry where teacherSok is already teaching in schoolClassB at the same day & slot
        TimetableEntry conflictingEntry = new TimetableEntry(schoolClassB, "MONDAY", slotMorning1, mathSubject, teacherSok, room102);
        conflictingEntry.setId(888L);
        when(timetableEntryRepository.findFirstByTeacherIdAndDayOfWeekAndTimeSlotIdAndIsDeleted(50L, "MONDAY", 100L, 0))
                .thenReturn(Optional.of(conflictingEntry));

        BadRequestException ex = assertThrows(BadRequestException.class, () -> timetableService.createEntry(request));

        // ត្រូវបដិសេធជាមួយសារខ្មែរដែលបញ្ជាក់ឈ្មោះគ្រូ ថ្នាក់ និងម៉ោង
        assertTrue(ex.getMessage().contains("គ្រូបង្រៀន សុខ ចិន្តា"));
        assertTrue(ex.getMessage().contains("ថ្នាក់ទី ៧ខ"));
        assertTrue(ex.getMessage().contains("ថ្ងៃច័ន្ទ"));
        assertTrue(ex.getMessage().contains("ម៉ោងទី ១"));
    }

    @Test
    @DisplayName("ជាន់បន្ទប់រៀន (Room Conflict) ត្រូវបដិសេធជាមួយសារខ្មែរជាក់លាក់")
    void createEntry_RoomConflict_ThrowsBadRequestExceptionWithKhmerMessage() {
        CreateTimetableEntryRequest request = new CreateTimetableEntryRequest();
        request.setClassId(10L);
        request.setDayOfWeek("MONDAY");
        request.setTimeSlotId(100L);
        request.setSubjectId(5L);
        request.setTeacherId(50L);
        request.setRoomId(201L);

        when(schoolClassRepository.findByIdAndIsDeleted(10L, 0)).thenReturn(Optional.of(schoolClassA));
        when(timeSlotRepository.findByIdAndIsDeleted(100L, 0)).thenReturn(Optional.of(slotMorning1));
        when(subjectRepository.findByIdAndIsDeleted(5L, 0)).thenReturn(Optional.of(mathSubject));
        when(staffRepository.findByIdAndIsDeleted(50L, 0)).thenReturn(Optional.of(teacherSok));
        when(roomRepository.findByIdAndIsDeleted(201L, 0)).thenReturn(Optional.of(room101));

        when(classSubjectTeacherRepository.findBySchoolClassIdAndSubjectIdAndIsDeleted(10L, 5L, 0))
                .thenReturn(Optional.of(cstMath));

        when(timetableEntryRepository.findFirstByTeacherIdAndDayOfWeekAndTimeSlotIdAndIsDeleted(50L, "MONDAY", 100L, 0))
                .thenReturn(Optional.empty());

        // Room 101 is already used by schoolClassB at the same day & slot
        TimetableEntry conflictingRoomEntry = new TimetableEntry(schoolClassB, "MONDAY", slotMorning1, khmerSubject, teacherChan, room101);
        conflictingRoomEntry.setId(777L);
        when(timetableEntryRepository.findFirstByRoomIdAndDayOfWeekAndTimeSlotIdAndIsDeleted(201L, "MONDAY", 100L, 0))
                .thenReturn(Optional.of(conflictingRoomEntry));

        BadRequestException ex = assertThrows(BadRequestException.class, () -> timetableService.createEntry(request));

        assertTrue(ex.getMessage().contains("បន្ទប់រៀន បន្ទប់ ១០១"));
        assertTrue(ex.getMessage().contains("ថ្នាក់ទី ៧ខ"));
        assertTrue(ex.getMessage().contains("ថ្ងៃច័ន្ទ"));
    }

    @Test
    @DisplayName("ជាន់ម៉ោងថ្នាក់រៀន (Class Conflict) ត្រូវបដិសេធជាមួយសារខ្មែរជាក់លាក់")
    void createEntry_ClassConflict_ThrowsBadRequestExceptionWithKhmerMessage() {
        CreateTimetableEntryRequest request = new CreateTimetableEntryRequest();
        request.setClassId(10L);
        request.setDayOfWeek("MONDAY");
        request.setTimeSlotId(100L);
        request.setSubjectId(5L);
        request.setTeacherId(50L);
        request.setRoomId(201L);

        when(schoolClassRepository.findByIdAndIsDeleted(10L, 0)).thenReturn(Optional.of(schoolClassA));
        when(timeSlotRepository.findByIdAndIsDeleted(100L, 0)).thenReturn(Optional.of(slotMorning1));
        when(subjectRepository.findByIdAndIsDeleted(5L, 0)).thenReturn(Optional.of(mathSubject));
        when(staffRepository.findByIdAndIsDeleted(50L, 0)).thenReturn(Optional.of(teacherSok));
        when(roomRepository.findByIdAndIsDeleted(201L, 0)).thenReturn(Optional.of(room101));

        when(classSubjectTeacherRepository.findBySchoolClassIdAndSubjectIdAndIsDeleted(10L, 5L, 0))
                .thenReturn(Optional.of(cstMath));

        when(timetableEntryRepository.findFirstByTeacherIdAndDayOfWeekAndTimeSlotIdAndIsDeleted(50L, "MONDAY", 100L, 0))
                .thenReturn(Optional.empty());
        when(timetableEntryRepository.findFirstByRoomIdAndDayOfWeekAndTimeSlotIdAndIsDeleted(201L, "MONDAY", 100L, 0))
                .thenReturn(Optional.empty());

        // Class A already has a timetable entry at Monday slot 1
        TimetableEntry existingClassEntry = new TimetableEntry(schoolClassA, "MONDAY", slotMorning1, khmerSubject, teacherChan, room101);
        existingClassEntry.setId(666L);
        when(timetableEntryRepository.findFirstBySchoolClassIdAndDayOfWeekAndTimeSlotIdAndIsDeleted(10L, "MONDAY", 100L, 0))
                .thenReturn(Optional.of(existingClassEntry));

        BadRequestException ex = assertThrows(BadRequestException.class, () -> timetableService.createEntry(request));

        assertTrue(ex.getMessage().contains("ថ្នាក់រៀន ថ្នាក់ទី ៧ក"));
        assertTrue(ex.getMessage().contains("ភាសាខ្មែរ"));
        assertTrue(ex.getMessage().contains("ថ្ងៃច័ន្ទ"));
    }

    @Test
    @DisplayName("ចាត់ចែងក្នុងម៉ោងសម្រាក (Break Slot) ត្រូវបដិសេធ")
    void createEntry_BreakSlot_ThrowsBadRequestException() {
        CreateTimetableEntryRequest request = new CreateTimetableEntryRequest();
        request.setClassId(10L);
        request.setDayOfWeek("MONDAY");
        request.setTimeSlotId(103L);
        request.setSubjectId(5L);
        request.setTeacherId(50L);

        when(schoolClassRepository.findByIdAndIsDeleted(10L, 0)).thenReturn(Optional.of(schoolClassA));
        when(timeSlotRepository.findByIdAndIsDeleted(103L, 0)).thenReturn(Optional.of(slotBreak));
        when(subjectRepository.findByIdAndIsDeleted(5L, 0)).thenReturn(Optional.of(mathSubject));
        when(staffRepository.findByIdAndIsDeleted(50L, 0)).thenReturn(Optional.of(teacherSok));

        BadRequestException ex = assertThrows(BadRequestException.class, () -> timetableService.createEntry(request));
        assertTrue(ex.getMessage().contains("មិនអាចចាត់ចែងមុខវិជ្ជានៅក្នុងម៉ោងសម្រាក"));
    }

    @Test
    @DisplayName("មុខវិជ្ជា និងគ្រូមិនត្រូវគ្នានឹង CLASS_SUBJECT_TEACHER ត្រូវបដិសេធ")
    void createEntry_TeacherMismatch_ThrowsBadRequestException() {
        CreateTimetableEntryRequest request = new CreateTimetableEntryRequest();
        request.setClassId(10L);
        request.setDayOfWeek("MONDAY");
        request.setTimeSlotId(100L);
        request.setSubjectId(5L);
        request.setTeacherId(51L); // Teacher Chan instead of assigned Teacher Sok

        when(schoolClassRepository.findByIdAndIsDeleted(10L, 0)).thenReturn(Optional.of(schoolClassA));
        when(timeSlotRepository.findByIdAndIsDeleted(100L, 0)).thenReturn(Optional.of(slotMorning1));
        when(subjectRepository.findByIdAndIsDeleted(5L, 0)).thenReturn(Optional.of(mathSubject));
        when(staffRepository.findByIdAndIsDeleted(51L, 0)).thenReturn(Optional.of(teacherChan));

        // Assigned teacher is Sok
        when(classSubjectTeacherRepository.findBySchoolClassIdAndSubjectIdAndIsDeleted(10L, 5L, 0))
                .thenReturn(Optional.of(cstMath));

        BadRequestException ex = assertThrows(BadRequestException.class, () -> timetableService.createEntry(request));
        assertTrue(ex.getMessage().contains("ត្រូវបានចាត់ចែងជូនគ្រូ 'សុខ ចិន្តា' មិនត្រូវគ្នានឹងគ្រូដែលបានជ្រើសរើសឡើយ"));
    }

    @Test
    @DisplayName("ម៉ោងបង្រៀនលើស hours_per_week ត្រូវផ្តល់ Warning ក្នុង DTO")
    void createEntry_WeeklyHoursExceeded_ReturnsWarningInDto() {
        CreateTimetableEntryRequest request = new CreateTimetableEntryRequest();
        request.setClassId(10L);
        request.setDayOfWeek("FRIDAY");
        request.setTimeSlotId(100L);
        request.setSubjectId(5L);
        request.setTeacherId(50L);

        when(schoolClassRepository.findByIdAndIsDeleted(10L, 0)).thenReturn(Optional.of(schoolClassA));
        when(timeSlotRepository.findByIdAndIsDeleted(100L, 0)).thenReturn(Optional.of(slotMorning1));
        when(subjectRepository.findByIdAndIsDeleted(5L, 0)).thenReturn(Optional.of(mathSubject));
        when(staffRepository.findByIdAndIsDeleted(50L, 0)).thenReturn(Optional.of(teacherSok));

        when(classSubjectTeacherRepository.findBySchoolClassIdAndSubjectIdAndIsDeleted(10L, 5L, 0))
                .thenReturn(Optional.of(cstMath)); // limit is 4.0

        when(timetableEntryRepository.findFirstByTeacherIdAndDayOfWeekAndTimeSlotIdAndIsDeleted(50L, "FRIDAY", 100L, 0))
                .thenReturn(Optional.empty());
        when(timetableEntryRepository.findFirstBySchoolClassIdAndDayOfWeekAndTimeSlotIdAndIsDeleted(10L, "FRIDAY", 100L, 0))
                .thenReturn(Optional.empty());

        // Already 4 hours scheduled, adding 1 makes it 5 (> 4)
        when(timetableEntryRepository.countBySchoolClassIdAndSubjectIdAndIsDeleted(10L, 5L, 0))
                .thenReturn(4L);

        TimetableEntry saved = new TimetableEntry(schoolClassA, "FRIDAY", slotMorning1, mathSubject, teacherSok, null);
        saved.setId(111L);
        when(timetableEntryRepository.save(any(TimetableEntry.class))).thenReturn(saved);

        TimetableEntryDto result = timetableService.createEntry(request);

        assertNotNull(result);
        assertNotNull(result.getWarning());
        assertTrue(result.getWarning().contains("លើសកម្រិតកំណត់ (5 ម៉ោង / កំណត់ត្រឹម 4.0 ម៉ោង)"));
    }
}
