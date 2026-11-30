package com.school.attendance;

import com.school.attendance.dto.SaveAttendanceRequest;
import com.school.calendar.SchoolEvent;
import com.school.calendar.SchoolEventRepository;
import com.school.classroom.schoolclass.ClassSubjectTeacherRepository;
import com.school.classroom.schoolclass.SchoolClass;
import com.school.classroom.schoolclass.SchoolClassRepository;
import com.school.common.audit.AuditLogService;
import com.school.common.exception.BadRequestException;
import com.school.staff.StaffRepository;
import com.school.student.EnrollmentRepository;
import com.school.student.GuardianRepository;
import com.school.timetable.DefaultHolidayHookService;
import com.school.timetable.HolidayHookService;
import com.school.timetable.TimetableEntryRepository;
import com.school.user.SysUserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class HolidayAttendanceHookTest {

    @Mock
    private AttendanceRepository attendanceRepository;

    @Mock
    private EnrollmentRepository enrollmentRepository;

    @Mock
    private SchoolClassRepository schoolClassRepository;

    @Mock
    private StaffRepository staffRepository;

    @Mock
    private SysUserRepository sysUserRepository;

    @Mock
    private ClassSubjectTeacherRepository classSubjectTeacherRepository;

    @Mock
    private TimetableEntryRepository timetableEntryRepository;

    @Mock
    private HolidayHookService holidayHookService;

    @Mock
    private GuardianRepository guardianRepository;

    @Mock
    private AuditLogService auditLogService;

    @Mock
    private SchoolEventRepository schoolEventRepository;

    @InjectMocks
    private AttendanceService attendanceService;

    @Test
    void testHolidayHook_ReturnsTrueForHolidayDate() {
        DefaultHolidayHookService hookService = new DefaultHolidayHookService(schoolEventRepository);

        LocalDate holidayDate = LocalDate.of(2026, 11, 26);
        SchoolEvent holiday = new SchoolEvent();
        holiday.setTitle("ពិធីបុណ្យអុំទូក");
        holiday.setType("HOLIDAY");

        when(schoolEventRepository.findHolidaysBetweenDates(holidayDate, holidayDate))
                .thenReturn(List.of(holiday));

        assertTrue(hookService.isHolidayDate(holidayDate));
        assertEquals("ពិធីបុណ្យអុំទូក", hookService.getHolidayNameForDate(holidayDate).orElse(""));
    }

    @Test
    void testSaveAttendance_OnHoliday_ThrowsBadRequestException() {
        LocalDate holidayDate = LocalDate.of(2026, 11, 26);

        SchoolClass sc = new SchoolClass();
        sc.setId(1L);
        sc.setName("ថ្នាក់ទី១១A");
        when(schoolClassRepository.findByIdAndIsDeleted(1L, 0)).thenReturn(Optional.of(sc));

        when(holidayHookService.isHolidayDate(holidayDate)).thenReturn(true);
        when(holidayHookService.getHolidayNameForDate(holidayDate))
                .thenReturn(Optional.of("ពិធីបុណ្យអុំទូក"));

        SaveAttendanceRequest req = new SaveAttendanceRequest();
        req.setClassId(1L);
        req.setAttendanceDate(holidayDate);

        BadRequestException ex = assertThrows(BadRequestException.class, () ->
                attendanceService.saveAttendance(req, "developer", List.of("DEVELOPER"), "127.0.0.1")
        );

        assertTrue(ex.getMessage().contains("ពិធីបុណ្យអុំទូក") || ex.getMessage().contains("ថ្ងៃឈប់សម្រាក"));
    }
}
