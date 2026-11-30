package com.school.lab;

import com.school.classroom.room.Room;
import com.school.classroom.room.RoomRepository;
import com.school.classroom.schoolclass.SchoolClass;
import com.school.classroom.schoolclass.SchoolClassRepository;
import com.school.classroom.subject.Subject;
import com.school.common.exception.BadRequestException;
import com.school.common.exception.ResourceNotFoundException;
import com.school.lab.dto.CreateLabBookingRequest;
import com.school.lab.dto.LabBookingDto;
import com.school.staff.Staff;
import com.school.staff.StaffRepository;
import com.school.timetable.TimeSlot;
import com.school.timetable.TimeSlotRepository;
import com.school.timetable.TimetableEntry;
import com.school.timetable.TimetableEntryRepository;
import com.school.user.SysUser;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class LabServiceTest {

    @Mock
    private ComputerRepository computerRepository;

    @Mock
    private LabBookingRepository bookingRepository;

    @Mock
    private LabUsageLogRepository usageLogRepository;

    @Mock
    private LabIssueRepository issueRepository;

    @Mock
    private RoomRepository roomRepository;

    @Mock
    private SchoolClassRepository classRepository;

    @Mock
    private StaffRepository staffRepository;

    @Mock
    private TimeSlotRepository timeSlotRepository;

    @Mock
    private TimetableEntryRepository timetableEntryRepository;

    @InjectMocks
    private LabService labService;

    private Room room;
    private SchoolClass schoolClass;
    private Staff teacher;
    private TimeSlot timeSlot;
    private SysUser user;

    @BeforeEach
    void setUp() {
        room = new Room();
        room.setName("បន្ទប់កុំព្យូទ័រ ១");

        schoolClass = new SchoolClass();
        schoolClass.setName("ថ្នាក់ទី ៧A");

        teacher = new Staff();
        teacher.setNameKm("សុខ ចិន្តា");

        timeSlot = new TimeSlot();
        timeSlot.setName("ម៉ោងទី ១");
        timeSlot.setStartTime("07:00");
        timeSlot.setEndTime("07:50");

        user = new SysUser();
        user.setUsername("developer");
    }

    @Test
    void testCreateBookingSuccess_WhenNoClash() {
        LocalDate date = LocalDate.of(2026, 12, 1); // Tuesday
        when(roomRepository.findByIdAndIsDeleted(1L, 0)).thenReturn(Optional.of(room));
        when(classRepository.findByIdAndIsDeleted(2L, 0)).thenReturn(Optional.of(schoolClass));
        when(staffRepository.findByIdAndIsDeleted(3L, 0)).thenReturn(Optional.of(teacher));
        when(timeSlotRepository.findByIdAndIsDeleted(4L, 0)).thenReturn(Optional.of(timeSlot));

        // No clash with existing lab booking
        when(bookingRepository.findFirstByRoomIdAndBookingDateAndTimeSlotIdAndStatusAndIsDeleted(
                room.getId(), date, timeSlot.getId(), "CONFIRMED", 0)).thenReturn(Optional.empty());

        // No clash with timetable
        when(timetableEntryRepository.findFirstByRoomIdAndDayOfWeekAndTimeSlotIdAndIsDeleted(
                room.getId(), date.getDayOfWeek().name(), timeSlot.getId(), 0)).thenReturn(Optional.empty());

        when(bookingRepository.save(any(LabBooking.class))).thenAnswer(inv -> inv.getArgument(0));

        CreateLabBookingRequest req = new CreateLabBookingRequest();
        req.setRoomId(1L);
        req.setClassId(2L);
        req.setTeacherId(3L);
        req.setTimeSlotId(4L);
        req.setBookingDate(date);
        req.setPurpose("រៀនការប្រើប្រាស់ Word/Excel");

        LabBookingDto result = labService.createBooking(req, 1L, user);

        assertNotNull(result);
        assertEquals("CONFIRMED", result.getStatus());
        verify(bookingRepository, times(1)).save(any(LabBooking.class));
    }

    @Test
    void testCreateBookingFails_WhenClashWithExistingBooking() {
        LocalDate date = LocalDate.of(2026, 12, 1);
        when(roomRepository.findByIdAndIsDeleted(1L, 0)).thenReturn(Optional.of(room));
        when(classRepository.findByIdAndIsDeleted(2L, 0)).thenReturn(Optional.of(schoolClass));
        when(staffRepository.findByIdAndIsDeleted(3L, 0)).thenReturn(Optional.of(teacher));
        when(timeSlotRepository.findByIdAndIsDeleted(4L, 0)).thenReturn(Optional.of(timeSlot));

        LabBooking existing = new LabBooking();
        existing.setSchoolClass(schoolClass);
        existing.setTeacher(teacher);
        when(bookingRepository.findFirstByRoomIdAndBookingDateAndTimeSlotIdAndStatusAndIsDeleted(
                room.getId(), date, timeSlot.getId(), "CONFIRMED", 0)).thenReturn(Optional.of(existing));

        CreateLabBookingRequest req = new CreateLabBookingRequest();
        req.setRoomId(1L);
        req.setClassId(2L);
        req.setTeacherId(3L);
        req.setTimeSlotId(4L);
        req.setBookingDate(date);

        BadRequestException ex = assertThrows(BadRequestException.class, () -> labService.createBooking(req, 1L, user));
        assertTrue(ex.getMessage().contains("ត្រូវបានកក់រួចហើយ"));
        verify(bookingRepository, never()).save(any(LabBooking.class));
    }

    @Test
    void testCreateBookingFails_WhenClashWithTimetable() {
        LocalDate date = LocalDate.of(2026, 12, 1);
        when(roomRepository.findByIdAndIsDeleted(1L, 0)).thenReturn(Optional.of(room));
        when(classRepository.findByIdAndIsDeleted(2L, 0)).thenReturn(Optional.of(schoolClass));
        when(staffRepository.findByIdAndIsDeleted(3L, 0)).thenReturn(Optional.of(teacher));
        when(timeSlotRepository.findByIdAndIsDeleted(4L, 0)).thenReturn(Optional.of(timeSlot));

        when(bookingRepository.findFirstByRoomIdAndBookingDateAndTimeSlotIdAndStatusAndIsDeleted(
                room.getId(), date, timeSlot.getId(), "CONFIRMED", 0)).thenReturn(Optional.empty());

        TimetableEntry te = new TimetableEntry();
        te.setSchoolClass(schoolClass);
        Subject subject = new Subject();
        subject.setNameKm("ព័ត៌មានវិទ្យា");
        te.setSubject(subject);
        te.setTeacher(teacher);

        when(timetableEntryRepository.findFirstByRoomIdAndDayOfWeekAndTimeSlotIdAndIsDeleted(
                room.getId(), date.getDayOfWeek().name(), timeSlot.getId(), 0)).thenReturn(Optional.of(te));

        CreateLabBookingRequest req = new CreateLabBookingRequest();
        req.setRoomId(1L);
        req.setClassId(2L);
        req.setTeacherId(3L);
        req.setTimeSlotId(4L);
        req.setBookingDate(date);

        BadRequestException ex = assertThrows(BadRequestException.class, () -> labService.createBooking(req, 1L, user));
        assertTrue(ex.getMessage().contains("មានម៉ោងបង្រៀនក្នុងកាលវិភាគរួចហើយ"));
        verify(bookingRepository, never()).save(any(LabBooking.class));
    }
}
