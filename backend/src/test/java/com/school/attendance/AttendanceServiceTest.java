package com.school.attendance;

import com.school.attendance.dto.DailyAttendanceDto;
import com.school.attendance.dto.SaveAttendanceRequest;
import com.school.classroom.schoolclass.ClassSubjectTeacherRepository;
import com.school.classroom.schoolclass.SchoolClass;
import com.school.classroom.schoolclass.SchoolClassRepository;
import com.school.common.audit.AuditLogService;
import com.school.common.exception.BadRequestException;
import com.school.staff.Staff;
import com.school.staff.StaffRepository;
import com.school.student.Enrollment;
import com.school.student.EnrollmentRepository;
import com.school.student.GuardianRepository;
import com.school.student.Student;
import com.school.timetable.HolidayHookService;
import com.school.timetable.TimetableEntryRepository;
import com.school.user.SysUser;
import com.school.user.SysUserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AttendanceServiceTest {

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

    @InjectMocks
    private AttendanceService attendanceService;

    private SchoolClass mockClass;
    private Staff mockStaff;
    private SysUser mockTeacherUser;
    private Enrollment mockEnrollment;

    @BeforeEach
    void setUp() {
        mockClass = new SchoolClass();
        mockClass.setId(10L);
        mockClass.setName("ថ្នាក់ទី ៧ក");
        mockClass.setCapacity(30);

        mockStaff = new Staff();
        mockStaff.setId(5L);
        mockStaff.setCode("STF-2026-0005");
        mockStaff.setNameKm("សុខ ចិន្តា");

        mockTeacherUser = new SysUser();
        mockTeacherUser.setId(21L);
        mockTeacherUser.setUsername("teacher.chenda");

        Student student = new Student();
        student.setId(101L);
        student.setCode("STU-2026-0001");
        student.setNameKm("កែវ វិចិត្រ");
        student.setGender("MALE");

        mockEnrollment = new Enrollment();
        mockEnrollment.setId(50L);
        mockEnrollment.setStudent(student);
        mockEnrollment.setSchoolClass(mockClass);
        mockEnrollment.setStatus("ACTIVE");
    }

    @Test
    @DisplayName("បដិសេធនៅពេលគ្រូចុះវត្តមានថ្នាក់ដែលមិនមែនជារបស់ខ្លួន (Teacher cannot record attendance for other classes)")
    void testValidateTeacherClassAccess_Unauthorized_ThrowsException() {
        // Teacher is not homeroom teacher
        mockClass.setHomeroomTeacher(null);

        when(sysUserRepository.findByUsernameAndIsDeleted("teacher.chenda", 0))
                .thenReturn(Optional.of(mockTeacherUser));
        when(staffRepository.findBySysUserIdAndIsDeleted(21L, 0))
                .thenReturn(Optional.of(mockStaff));

        // Teacher is not in ClassSubjectTeacher and not in Timetable
        when(classSubjectTeacherRepository.existsBySchoolClassIdAndTeacherIdAndIsDeleted(10L, 5L, 0)).thenReturn(false);
        when(timetableEntryRepository.existsBySchoolClassIdAndTeacherIdAndIsDeleted(10L, 5L, 0)).thenReturn(false);

        BadRequestException ex = assertThrows(BadRequestException.class, () ->
                attendanceService.validateTeacherClassAccess(mockClass, "teacher.chenda", List.of("ROLE_TEACHER"))
        );

        assertTrue(ex.getMessage().contains("មិនមានសិទ្ធិកត់ត្រាវត្តមានសម្រាប់ថ្នាក់"));
    }

    @Test
    @DisplayName("អនុញ្ញាតឱ្យគ្រូកត់ត្រាវត្តមានពេលជាគ្រូបន្ទុកថ្នាក់ ឬគ្រូក្នុងកាលវិភាគ (Homeroom or Timetable teacher allowed)")
    void testValidateTeacherClassAccess_HomeroomTeacher_Success() {
        // Teacher IS homeroom teacher
        mockClass.setHomeroomTeacher(mockStaff);

        when(sysUserRepository.findByUsernameAndIsDeleted("teacher.chenda", 0))
                .thenReturn(Optional.of(mockTeacherUser));
        when(staffRepository.findBySysUserIdAndIsDeleted(21L, 0))
                .thenReturn(Optional.of(mockStaff));

        assertDoesNotThrow(() ->
                attendanceService.validateTeacherClassAccess(mockClass, "teacher.chenda", List.of("ROLE_TEACHER"))
        );
    }

    @Test
    @DisplayName("បដិសេធការកែប្រែវត្តមានលើសពី ៣ ថ្ងៃសម្រាប់គ្រូបង្រៀន (3-day edit window violation for teacher)")
    void testValidateEditWindow_Exceeds3Days_ThrowsException() {
        LocalDate fourDaysAgo = LocalDate.now().minusDays(4);

        BadRequestException ex = assertThrows(BadRequestException.class, () ->
                attendanceService.validateEditWindow(fourDaysAgo, List.of("ROLE_TEACHER"))
        );

        assertTrue(ex.getMessage().contains("មិនអាចកែប្រែវត្តមានដែលលើសពី ៣ ថ្ងៃបានឡើយ"));
    }

    @Test
    @DisplayName("អនុញ្ញាតឱ្យ Admin (ACADEMIC_ADMIN/DIRECTOR) កែប្រែវត្តមានលើសពី ៣ ថ្ងៃបាន")
    void testValidateEditWindow_Admin_Success() {
        LocalDate tenDaysAgo = LocalDate.now().minusDays(10);

        assertDoesNotThrow(() ->
                attendanceService.validateEditWindow(tenDaysAgo, List.of("ROLE_ACADEMIC_ADMIN"))
        );
    }

    @Test
    @DisplayName("កត់ត្រាវត្តមានសិស្សជោគជ័យ (Save Daily Attendance)")
    void testSaveAttendance_Success() {
        // Teacher is homeroom teacher
        mockClass.setHomeroomTeacher(mockStaff);
        when(schoolClassRepository.findByIdAndIsDeleted(10L, 0)).thenReturn(Optional.of(mockClass));

        when(sysUserRepository.findByUsernameAndIsDeleted("teacher.chenda", 0))
                .thenReturn(Optional.of(mockTeacherUser));
        when(staffRepository.findBySysUserIdAndIsDeleted(21L, 0))
                .thenReturn(Optional.of(mockStaff));

        when(enrollmentRepository.findByIdAndIsDeleted(50L, 0)).thenReturn(Optional.of(mockEnrollment));
        when(attendanceRepository.findFirstByEnrollmentIdAndAttendanceDateAndIsDeleted(50L, LocalDate.now(), 0))
                .thenReturn(Optional.empty());

        when(enrollmentRepository.findAllBySchoolClassIdAndStatusAndIsDeleted(10L, "ACTIVE", 0))
                .thenReturn(List.of(mockEnrollment));

        SaveAttendanceRequest request = new SaveAttendanceRequest();
        request.setClassId(10L);
        request.setAttendanceDate(LocalDate.now());
        request.setItems(List.of(new SaveAttendanceRequest.Item(50L, "PRESENT", "មកទៀងទាត់")));

        DailyAttendanceDto result = attendanceService.saveAttendance(
                request, "teacher.chenda", List.of("ROLE_TEACHER"), "127.0.0.1"
        );

        assertNotNull(result);
        assertEquals(10L, result.getClassId());
        verify(attendanceRepository, times(1)).save(any(Attendance.class));
        verify(auditLogService, times(1)).record(
                eq("ATTENDANCE"), eq("CLASS"), eq("10"), anyString(), isNull(), anyString(), eq("teacher.chenda"), eq("127.0.0.1"), any()
        );
    }

    @Test
    @DisplayName("គណនាភាគរយវត្តមានថ្ងៃនេះសម្រាប់ Sidebar Badge (Today's attendance percentage)")
    void testGetTodayAttendancePercentage() {
        LocalDate today = LocalDate.now();

        // 10 students total, 9 attended (8 PRESENT + 1 LATE), 1 ABSENT -> 90%
        when(attendanceRepository.countByAttendanceDateAndIsDeleted(today, 0)).thenReturn(10L);
        when(attendanceRepository.countByAttendanceDateAndStatusInAndIsDeleted(today, List.of("PRESENT", "LATE"), 0))
                .thenReturn(9L);

        long pct = attendanceService.getTodayAttendancePercentage();
        assertEquals(90L, pct);
    }
}
