package com.school.calendar;

import com.school.common.exception.BadRequestException;
import com.school.common.exception.ResourceNotFoundException;
import com.school.institution.level.Grade;
import com.school.institution.level.GradeRepository;
import com.school.score.Exam;
import com.school.score.ExamRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class CalendarService {

    private final SchoolEventRepository schoolEventRepository;
    private final GradeRepository gradeRepository;
    private final ExamRepository examRepository;

    public CalendarService(SchoolEventRepository schoolEventRepository,
                           GradeRepository gradeRepository,
                           ExamRepository examRepository) {
        this.schoolEventRepository = schoolEventRepository;
        this.gradeRepository = gradeRepository;
        this.examRepository = examRepository;
    }

    @Transactional(readOnly = true)
    public List<SchoolEventDto> getAllEvents(Long branchId) {
        Long branch = branchId != null ? branchId : 1L;
        return schoolEventRepository.findAllByBranchIdAndIsDeletedOrderByStartDateAsc(branch, 0)
                .stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public SchoolEventDto getEventById(Long id) {
        SchoolEvent event = schoolEventRepository.findByIdAndIsDeleted(id, 0)
                .orElseThrow(() -> new ResourceNotFoundException("រកមិនឃើញព្រឹត្តិការណ៍ដែលមានលេខសម្គាល់ " + id));
        return mapToDto(event);
    }

    /**
     * ទាញយកព្រឹត្តិការណ៍ក្នុងចន្លោះកាលបរិច្ឆេទសម្រាប់ Calendar View (រួមទាំង Exam)
     */
    @Transactional(readOnly = true)
    public List<SchoolEventDto> getEventsBetween(LocalDate startDate, LocalDate endDate) {
        LocalDate start = startDate != null ? startDate : LocalDate.now().withDayOfMonth(1);
        LocalDate end = endDate != null ? endDate : start.plusMonths(1).withDayOfMonth(start.plusMonths(1).lengthOfMonth());

        List<SchoolEventDto> result = new ArrayList<>();

        // 1. School Events (HOLIDAY, EVENT, MEETING, EXAM)
        List<SchoolEvent> events = schoolEventRepository.findEventsBetweenDates(start, end);
        for (SchoolEvent e : events) {
            result.add(mapToDto(e));
        }

        // 2. Wired Hook: Exams show in the calendar
        List<Exam> exams = examRepository.findByIsDeletedOrderByIdDesc(0);
        for (Exam ex : exams) {
            LocalDate examStart = ex.getStartDate();
            LocalDate examEnd = ex.getEndDate();

            if (examStart == null && ex.getExamMonth() != null) {
                // If specific start date was not set, anchor to the examMonth of current year
                int year = LocalDate.now().getYear();
                examStart = LocalDate.of(year, ex.getExamMonth(), 15);
                examEnd = examStart.plusDays(2);
            }

            if (examStart != null && examEnd != null) {
                if (!examStart.isAfter(end) && !examEnd.isBefore(start)) {
                    // Avoid duplicating if an event with the same title already exists
                    boolean alreadyExists = events.stream()
                            .anyMatch(e -> e.getTitle().equalsIgnoreCase(ex.getName()));
                    if (!alreadyExists) {
                        SchoolEventDto examDto = new SchoolEventDto();
                        examDto.setId(100000L + ex.getId()); // Virtual ID for calendar view
                        examDto.setTitle("សម័យប្រឡង៖ " + ex.getName());
                        examDto.setType("EXAM");
                        examDto.setStartDate(examStart);
                        examDto.setEndDate(examEnd);
                        examDto.setDescription(ex.getDescription() != null ? ex.getDescription() : "ការប្រឡង " + ex.getExamType());
                        examDto.setColor("#3B82F6"); // Blue for exams
                        examDto.setIsActive(ex.getIsActive());
                        examDto.setBranchId(1L);
                        examDto.setCreatedBy("EXAM_MODULE");
                        examDto.setCreatedAt(ex.getCreatedAt() != null ? ex.getCreatedAt() : LocalDateTime.now());
                        result.add(examDto);
                    }
                }
            }
        }

        return result;
    }

    @Transactional
    public SchoolEventDto createEvent(CreateSchoolEventRequest req, String username) {
        if (req.getStartDate() == null || req.getEndDate() == null) {
            throw new BadRequestException("សូមជ្រើសរើសកាលបរិច្ឆេទចាប់ផ្តើម និងបញ្ចប់");
        }
        if (req.getEndDate().isBefore(req.getStartDate())) {
            throw new BadRequestException("កាលបរិច្ឆេទបញ្ចប់មិនអាចមុនកាលបរិច្ឆេទចាប់ផ្តើមឡើយ");
        }

        SchoolEvent event = new SchoolEvent();
        event.setTitle(req.getTitle().trim());
        event.setType(req.getType().trim().toUpperCase());
        event.setStartDate(req.getStartDate());
        event.setEndDate(req.getEndDate());
        event.setDescription(req.getDescription() != null ? req.getDescription().trim() : null);

        // Determine default color based on type if not provided
        if (req.getColor() != null && !req.getColor().isBlank()) {
            event.setColor(req.getColor().trim());
        } else {
            switch (event.getType()) {
                case "HOLIDAY" -> event.setColor("#EF4444"); // Red
                case "EXAM" -> event.setColor("#3B82F6");    // Blue
                case "MEETING" -> event.setColor("#8B5CF6"); // Purple
                default -> event.setColor("#10B981");        // Emerald for general events
            }
        }

        if (req.getGradeId() != null) {
            Grade grade = gradeRepository.findById(req.getGradeId())
                    .orElseThrow(() -> new ResourceNotFoundException("រកមិនឃើញកម្រិតថ្នាក់ " + req.getGradeId()));
            event.setGrade(grade);
        }

        event.setBranchId(req.getBranchId() != null ? req.getBranchId() : 1L);
        event.setIsActive(1);
        event.setCreatedBy(username != null ? username : "SYSTEM");

        SchoolEvent saved = schoolEventRepository.save(event);
        return mapToDto(saved);
    }

    @Transactional
    public SchoolEventDto updateEvent(Long id, UpdateSchoolEventRequest req, String username) {
        SchoolEvent event = schoolEventRepository.findByIdAndIsDeleted(id, 0)
                .orElseThrow(() -> new ResourceNotFoundException("រកមិនឃើញព្រឹត្តិការណ៍ដែលមានលេខសម្គាល់ " + id));

        if (req.getTitle() != null && !req.getTitle().isBlank()) {
            event.setTitle(req.getTitle().trim());
        }
        if (req.getType() != null && !req.getType().isBlank()) {
            event.setType(req.getType().trim().toUpperCase());
        }
        if (req.getStartDate() != null) {
            event.setStartDate(req.getStartDate());
        }
        if (req.getEndDate() != null) {
            event.setEndDate(req.getEndDate());
        }
        if (event.getEndDate().isBefore(event.getStartDate())) {
            throw new BadRequestException("កាលបរិច្ឆេទបញ្ចប់មិនអាចមុនកាលបរិច្ឆេទចាប់ផ្តើមឡើយ");
        }

        if (req.getDescription() != null) {
            event.setDescription(req.getDescription().trim());
        }
        if (req.getColor() != null && !req.getColor().isBlank()) {
            event.setColor(req.getColor().trim());
        }
        if (req.getIsActive() != null) {
            event.setIsActive(req.getIsActive());
        }

        if (req.getGradeId() != null) {
            Grade grade = gradeRepository.findById(req.getGradeId())
                    .orElseThrow(() -> new ResourceNotFoundException("រកមិនឃើញកម្រិតថ្នាក់ " + req.getGradeId()));
            event.setGrade(grade);
        }

        event.setUpdatedBy(username != null ? username : "SYSTEM");
        event.setUpdatedAt(LocalDateTime.now());

        SchoolEvent saved = schoolEventRepository.save(event);
        return mapToDto(saved);
    }

    @Transactional
    public void deleteEvent(Long id, String username) {
        SchoolEvent event = schoolEventRepository.findByIdAndIsDeleted(id, 0)
                .orElseThrow(() -> new ResourceNotFoundException("រកមិនឃើញព្រឹត្តិការណ៍ដែលមានលេខសម្គាល់ " + id));
        event.setIsDeleted(1);
        event.setUpdatedBy(username);
        event.setUpdatedAt(LocalDateTime.now());
        schoolEventRepository.save(event);
    }

    private SchoolEventDto mapToDto(SchoolEvent event) {
        SchoolEventDto dto = new SchoolEventDto();
        dto.setId(event.getId());
        dto.setTitle(event.getTitle());
        dto.setType(event.getType());
        dto.setStartDate(event.getStartDate());
        dto.setEndDate(event.getEndDate());
        dto.setDescription(event.getDescription());
        dto.setColor(event.getColor());
        dto.setIsActive(event.getIsActive());
        dto.setBranchId(event.getBranchId());
        dto.setCreatedAt(event.getCreatedAt());
        dto.setCreatedBy(event.getCreatedBy());

        if (event.getGrade() != null) {
            dto.setGradeId(event.getGrade().getId());
            dto.setGradeNameKm(event.getGrade().getNameKm());
        }

        return dto;
    }
}
