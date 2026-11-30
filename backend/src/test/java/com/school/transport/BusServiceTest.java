package com.school.transport;

import com.school.common.exception.BadRequestException;
import com.school.staff.Staff;
import com.school.staff.StaffRepository;
import com.school.student.Student;
import com.school.student.StudentRepository;
import com.school.transport.dto.AssignStudentBusRequest;
import com.school.transport.dto.BusAssignmentDto;
import com.school.user.SysUser;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BusServiceTest {

    @Mock
    private BusRouteRepository busRouteRepository;
    @Mock
    private BusStopRepository busStopRepository;
    @Mock
    private BusAssignmentRepository busAssignmentRepository;
    @Mock
    private StaffRepository staffRepository;
    @Mock
    private StudentRepository studentRepository;

    private BusService busService;

    @BeforeEach
    void setUp() {
        busService = new BusService(
                busRouteRepository,
                busStopRepository,
                busAssignmentRepository,
                staffRepository,
                studentRepository
        );
    }

    @Test
    @DisplayName("ចាត់ចែងសិស្សជិះរថយន្តបានជោគជ័យ នៅពេលឡានមានកន្លែងទំនេរ")
    void testAssignStudent_Success() {
        Student student = new Student();
        student.setId(1L);
        student.setCode("STU-2026-0001");
        student.setNameKm("កែវ វិចិត្រ");

        BusRoute route = new BusRoute();
        route.setId(10L);
        route.setName("ខ្សែរត់ទី ១");
        route.setCapacity(20);
        route.setIsActive(1);
        route.setMonthlyFee(new BigDecimal("35.00"));

        BusStop stop = new BusStop();
        stop.setId(100L);
        stop.setName("ចំណតច្បារអំពៅ");
        stop.setRoute(route);

        when(studentRepository.findByIdAndIsDeleted(1L, 0)).thenReturn(Optional.of(student));
        when(busRouteRepository.findByIdAndIsDeleted(10L, 0)).thenReturn(Optional.of(route));
        when(busStopRepository.findByIdAndIsDeleted(100L, 0)).thenReturn(Optional.of(stop));
        when(busAssignmentRepository.countByRouteIdAndStatusAndIsDeleted(10L, "ACTIVE", 0)).thenReturn(5L);
        when(busAssignmentRepository.findFirstByStudentIdAndStatusAndIsDeleted(1L, "ACTIVE", 0)).thenReturn(Optional.empty());
        when(busAssignmentRepository.save(any(BusAssignment.class))).thenAnswer(inv -> {
            BusAssignment b = inv.getArgument(0);
            b.setId(50L);
            return b;
        });

        AssignStudentBusRequest req = new AssignStudentBusRequest();
        req.setStudentId(1L);
        req.setRouteId(10L);
        req.setStopId(100L);
        req.setStartDate(LocalDate.now());

        SysUser user = new SysUser();
        user.setUsername("developer");

        BusAssignmentDto result = busService.assignStudent(req, user);

        assertNotNull(result);
        assertEquals(50L, result.getId());
        assertEquals("STU-2026-0001", result.getStudentCode());
        assertEquals("ខ្សែរត់ទី ១", result.getRouteName());
        assertEquals("ACTIVE", result.getStatus());
    }

    @Test
    @DisplayName("បន្ថែមសិស្សលើសចំណុះឡាន → ត្រូវបដិសេធ (Checklist 1)")
    void testAssignStudent_ExceedCapacity_Rejected() {
        Student student = new Student();
        student.setId(2L);
        student.setCode("STU-2026-0002");
        student.setNameKm("ស៊ុន វិសាល");

        BusRoute route = new BusRoute();
        route.setId(10L);
        route.setName("ខ្សែរត់ទី ១");
        route.setCapacity(2); // Capacity is only 2!
        route.setIsActive(1);

        BusStop stop = new BusStop();
        stop.setId(100L);
        stop.setName("ចំណតច្បារអំពៅ");
        stop.setRoute(route);

        when(studentRepository.findByIdAndIsDeleted(2L, 0)).thenReturn(Optional.of(student));
        when(busRouteRepository.findByIdAndIsDeleted(10L, 0)).thenReturn(Optional.of(route));
        when(busStopRepository.findByIdAndIsDeleted(100L, 0)).thenReturn(Optional.of(stop));
        // Current active assignments = 2 (equal to capacity!)
        when(busAssignmentRepository.countByRouteIdAndStatusAndIsDeleted(10L, "ACTIVE", 0)).thenReturn(2L);

        AssignStudentBusRequest req = new AssignStudentBusRequest();
        req.setStudentId(2L);
        req.setRouteId(10L);
        req.setStopId(100L);
        req.setStartDate(LocalDate.now());

        SysUser user = new SysUser();
        user.setUsername("developer");

        BadRequestException ex = assertThrows(BadRequestException.class, () -> busService.assignStudent(req, user));
        assertTrue(ex.getMessage().contains("ពេញចំណុះហើយ"));
        assertTrue(ex.getMessage().contains("ចំណុះអតិបរមា 2"));

        verify(busAssignmentRepository, never()).save(any());
    }

    @Test
    @DisplayName("សិស្សម្នាក់មានការចាត់ចែងរថយន្តសកម្មលើសពីមួយ → ត្រូវបដិសេធ (Rule: Single Active Bus Assignment)")
    void testAssignStudent_AlreadyHasActiveAssignment_Rejected() {
        Student student = new Student();
        student.setId(1L);
        student.setCode("STU-2026-0001");
        student.setNameKm("កែវ វិចិត្រ");

        BusRoute route2 = new BusRoute();
        route2.setId(20L);
        route2.setName("ខ្សែរត់ទី ២");
        route2.setCapacity(15);
        route2.setIsActive(1);

        BusStop stop = new BusStop();
        stop.setId(200L);
        stop.setName("ចំណតទួលគោក");
        stop.setRoute(route2);

        when(studentRepository.findByIdAndIsDeleted(1L, 0)).thenReturn(Optional.of(student));
        when(busRouteRepository.findByIdAndIsDeleted(20L, 0)).thenReturn(Optional.of(route2));
        when(busStopRepository.findByIdAndIsDeleted(200L, 0)).thenReturn(Optional.of(stop));
        when(busAssignmentRepository.countByRouteIdAndStatusAndIsDeleted(20L, "ACTIVE", 0)).thenReturn(3L);

        // Student already has an active assignment on Route 1
        BusRoute route1 = new BusRoute();
        route1.setName("ខ្សែរត់ទី ១");
        BusAssignment existing = new BusAssignment();
        existing.setRoute(route1);

        when(busAssignmentRepository.findFirstByStudentIdAndStatusAndIsDeleted(1L, "ACTIVE", 0))
                .thenReturn(Optional.of(existing));

        AssignStudentBusRequest req = new AssignStudentBusRequest();
        req.setStudentId(1L);
        req.setRouteId(20L);
        req.setStopId(200L);
        req.setStartDate(LocalDate.now());

        SysUser user = new SysUser();
        user.setUsername("developer");

        BadRequestException ex = assertThrows(BadRequestException.class, () -> busService.assignStudent(req, user));
        assertTrue(ex.getMessage().contains("មានខ្សែរថយន្តក្រុងសកម្មរួចហើយ"));

        verify(busAssignmentRepository, never()).save(any());
    }
}
