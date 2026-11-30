package com.school.calendar;

import com.school.common.exception.BadRequestException;
import com.school.institution.level.GradeRepository;
import com.school.score.Exam;
import com.school.score.ExamRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CalendarServiceTest {

    @Mock
    private SchoolEventRepository schoolEventRepository;

    @Mock
    private GradeRepository gradeRepository;

    @Mock
    private ExamRepository examRepository;

    @InjectMocks
    private CalendarService calendarService;

    private SchoolEvent sampleHoliday;

    @BeforeEach
    void setUp() {
        sampleHoliday = new SchoolEvent();
        sampleHoliday.setId(1L);
        sampleHoliday.setTitle("ពិធីបុណ្យអុំទូក");
        sampleHoliday.setType("HOLIDAY");
        sampleHoliday.setStartDate(LocalDate.of(2026, 11, 26));
        sampleHoliday.setEndDate(LocalDate.of(2026, 11, 28));
        sampleHoliday.setColor("#EF4444");
        sampleHoliday.setIsActive(1);
    }

    @Test
    void testCreateEvent_Success() {
        CreateSchoolEventRequest req = new CreateSchoolEventRequest();
        req.setTitle("ពិធីបុណ្យអុំទូក");
        req.setType("HOLIDAY");
        req.setStartDate(LocalDate.of(2026, 11, 26));
        req.setEndDate(LocalDate.of(2026, 11, 28));

        when(schoolEventRepository.save(any(SchoolEvent.class))).thenAnswer(invocation -> {
            SchoolEvent e = invocation.getArgument(0);
            e.setId(10L);
            return e;
        });

        SchoolEventDto dto = calendarService.createEvent(req, "developer");
        assertNotNull(dto);
        assertEquals("ពិធីបុណ្យអុំទូក", dto.getTitle());
        assertEquals("HOLIDAY", dto.getType());
        assertEquals("#EF4444", dto.getColor());
    }

    @Test
    void testCreateEvent_InvalidDates_ThrowsBadRequest() {
        CreateSchoolEventRequest req = new CreateSchoolEventRequest();
        req.setTitle("កិច្ចប្រជុំ");
        req.setType("MEETING");
        req.setStartDate(LocalDate.of(2026, 11, 28));
        req.setEndDate(LocalDate.of(2026, 11, 20)); // End before start!

        assertThrows(BadRequestException.class, () -> calendarService.createEvent(req, "developer"));
    }

    @Test
    void testGetEventsBetween_IncludesExams() {
        LocalDate start = LocalDate.of(2026, 11, 1);
        LocalDate end = LocalDate.of(2026, 11, 30);

        when(schoolEventRepository.findEventsBetweenDates(start, end))
                .thenReturn(List.of(sampleHoliday));

        Exam exam = new Exam();
        exam.setId(5L);
        exam.setName("ប្រឡងប្រចាំខែវិច្ឆិកា");
        exam.setExamType("MONTHLY");
        exam.setStartDate(LocalDate.of(2026, 11, 20));
        exam.setEndDate(LocalDate.of(2026, 11, 22));
        exam.setIsActive(1);

        when(examRepository.findByIsDeletedOrderByIdDesc(0)).thenReturn(List.of(exam));

        List<SchoolEventDto> list = calendarService.getEventsBetween(start, end);
        assertEquals(2, list.size());
        assertTrue(list.stream().anyMatch(e -> e.getType().equals("HOLIDAY")));
        assertTrue(list.stream().anyMatch(e -> e.getType().equals("EXAM")));
    }
}
