package com.school.daycare;

import com.school.common.exception.BadRequestException;
import com.school.daycare.dto.*;
import com.school.student.Student;
import com.school.student.StudentRepository;
import com.school.user.SysUser;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DaycareServiceTest {

    @Mock
    private DaycareEnrollmentRepository daycareEnrollmentRepository;
    @Mock
    private DaycareLogRepository daycareLogRepository;
    @Mock
    private StudentRepository studentRepository;

    private DaycareService daycareService;

    @BeforeEach
    void setUp() {
        daycareService = new DaycareService(
                daycareEnrollmentRepository,
                daycareLogRepository,
                studentRepository
        );
    }

    @Test
    @DisplayName("ចុះឈ្មោះសិស្សចូល Day Care ជោគជ័យ")
    void testEnrollStudent_Success() {
        Student student = new Student();
        student.setId(10L);
        student.setCode("STU-2026-0002");
        student.setNameKm("ស៊ុន វិសាល");

        when(studentRepository.findByIdAndIsDeleted(10L, 0)).thenReturn(Optional.of(student));
        when(daycareEnrollmentRepository.findFirstByStudentIdAndStatusAndIsDeleted(10L, "ACTIVE", 0))
                .thenReturn(Optional.empty());

        when(daycareEnrollmentRepository.save(any(DaycareEnrollment.class))).thenAnswer(inv -> {
            DaycareEnrollment d = inv.getArgument(0);
            d.setId(100L);
            return d;
        });

        CreateDaycareEnrollmentRequest req = new CreateDaycareEnrollmentRequest();
        req.setStudentId(10L);
        req.setCareType("DAY");
        req.setStartDate(LocalDate.now());
        req.setMonthlyFee(new BigDecimal("50.00"));

        SysUser user = new SysUser();
        user.setUsername("developer");

        DaycareEnrollmentDto result = daycareService.enrollStudent(req, user);

        assertNotNull(result);
        assertEquals(100L, result.getId());
        assertEquals("STU-2026-0002", result.getStudentCode());
        assertEquals("DAY", result.getCareType());
        assertEquals(new BigDecimal("50.00"), result.getMonthlyFee());
        assertEquals("ACTIVE", result.getStatus());
    }

    @Test
    @DisplayName("ចុះឈ្មោះ Day Care សកម្មលើសពីមួយសម្រាប់សិស្សតែម្នាក់ → ត្រូវបដិសេធ")
    void testEnrollStudent_DuplicateActive_Rejected() {
        Student student = new Student();
        student.setId(10L);
        student.setCode("STU-2026-0002");
        student.setNameKm("ស៊ុន វិសាល");

        when(studentRepository.findByIdAndIsDeleted(10L, 0)).thenReturn(Optional.of(student));

        DaycareEnrollment existing = new DaycareEnrollment();
        existing.setStatus("ACTIVE");
        when(daycareEnrollmentRepository.findFirstByStudentIdAndStatusAndIsDeleted(10L, "ACTIVE", 0))
                .thenReturn(Optional.of(existing));

        CreateDaycareEnrollmentRequest req = new CreateDaycareEnrollmentRequest();
        req.setStudentId(10L);
        req.setCareType("OVERNIGHT");
        req.setStartDate(LocalDate.now());
        req.setMonthlyFee(new BigDecimal("100.00"));

        SysUser user = new SysUser();
        user.setUsername("developer");

        BadRequestException ex = assertThrows(BadRequestException.class, () -> daycareService.enrollStudent(req, user));
        assertTrue(ex.getMessage().contains("មានការចុះឈ្មោះ Day Care សកម្មរួចហើយ"));

        verify(daycareEnrollmentRepository, never()).save(any());
    }

    @Test
    @DisplayName("តារាង Check-in/out ប្រចាំថ្ងៃ រក្សាទុក និងគណនាចំនួនស្ថិតិត្រឹមត្រូវ (Checklist 3)")
    void testDailyBoard_CheckInCheckOutStats() {
        LocalDate today = LocalDate.now();

        Student s1 = new Student();
        s1.setId(1L);
        s1.setCode("STU-001");
        s1.setNameKm("សិស្ស ទី១");

        Student s2 = new Student();
        s2.setId(2L);
        s2.setCode("STU-002");
        s2.setNameKm("សិស្ស ទី២");

        DaycareEnrollment e1 = new DaycareEnrollment();
        e1.setStudent(s1);
        e1.setStartDate(today.minusDays(5));
        e1.setCareType("DAY");

        DaycareEnrollment e2 = new DaycareEnrollment();
        e2.setStudent(s2);
        e2.setStartDate(today.minusDays(5));
        e2.setCareType("DAY");

        when(daycareEnrollmentRepository.findAllByStatusAndIsDeletedOrderByCreatedAtDesc("ACTIVE", 0))
                .thenReturn(List.of(e1, e2));

        // Log for s1: Check-in only
        DaycareLog log1 = new DaycareLog();
        log1.setId(101L);
        log1.setStudent(s1);
        log1.setLogDate(today);
        log1.setCheckIn("07:30");
        log1.setCheckOut(null);

        // Log for s2: Checked in and Checked out
        DaycareLog log2 = new DaycareLog();
        log2.setId(102L);
        log2.setStudent(s2);
        log2.setLogDate(today);
        log2.setCheckIn("07:45");
        log2.setCheckOut("17:15");
        log2.setPickedUpBy("ម្តាយ");

        when(daycareLogRepository.findAllByLogDateAndIsDeleted(today, 0))
                .thenReturn(List.of(log1, log2));

        DaycareDailyBoardDto board = daycareService.getDailyBoard(today);

        assertNotNull(board);
        assertEquals(2, board.getTotalEnrolled());
        assertEquals(1, board.getCheckedInCount());
        assertEquals(1, board.getCheckedOutCount());
        assertEquals(2, board.getRecords().size());

        DaycareLogDto rec1 = board.getRecords().stream().filter(r -> r.getStudentId().equals(1L)).findFirst().orElseThrow();
        assertEquals("CHECKED_IN", rec1.getStatus());
        assertEquals("07:30", rec1.getCheckIn());

        DaycareLogDto rec2 = board.getRecords().stream().filter(r -> r.getStudentId().equals(2L)).findFirst().orElseThrow();
        assertEquals("CHECKED_OUT", rec2.getStatus());
        assertEquals("17:15", rec2.getCheckOut());
        assertEquals("ម្តាយ", rec2.getPickedUpBy());
    }
}
