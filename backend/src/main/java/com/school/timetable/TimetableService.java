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
import com.school.common.exception.ResourceNotFoundException;
import com.school.institution.academicyear.AcademicYear;
import com.school.institution.academicyear.AcademicYearRepository;
import com.school.staff.Staff;
import com.school.staff.StaffRepository;
import com.school.timetable.dto.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

/**
 * Service សម្រាប់គ្រប់គ្រងកាលវិភាគបង្រៀន & រៀន (Timetable Service)
 */
@Service
public class TimetableService {

    private final TimetableEntryRepository timetableEntryRepository;
    private final TimeSlotRepository timeSlotRepository;
    private final SchoolClassRepository schoolClassRepository;
    private final SubjectRepository subjectRepository;
    private final StaffRepository staffRepository;
    private final RoomRepository roomRepository;
    private final ClassSubjectTeacherRepository classSubjectTeacherRepository;
    private final AcademicYearRepository academicYearRepository;
    private final HolidayHookService holidayHookService;

    public TimetableService(
            TimetableEntryRepository timetableEntryRepository,
            TimeSlotRepository timeSlotRepository,
            SchoolClassRepository schoolClassRepository,
            SubjectRepository subjectRepository,
            StaffRepository staffRepository,
            RoomRepository roomRepository,
            ClassSubjectTeacherRepository classSubjectTeacherRepository,
            AcademicYearRepository academicYearRepository,
            HolidayHookService holidayHookService
    ) {
        this.timetableEntryRepository = timetableEntryRepository;
        this.timeSlotRepository = timeSlotRepository;
        this.schoolClassRepository = schoolClassRepository;
        this.subjectRepository = subjectRepository;
        this.staffRepository = staffRepository;
        this.roomRepository = roomRepository;
        this.classSubjectTeacherRepository = classSubjectTeacherRepository;
        this.academicYearRepository = academicYearRepository;
        this.holidayHookService = holidayHookService;
    }

    // =========================================================================
    // ១. កាលវិភាគតាមថ្នាក់រៀន (Class Timetable View)
    // =========================================================================
    @Transactional(readOnly = true)
    public TimetableGridDto getClassTimetable(Long classId) {
        SchoolClass sc = schoolClassRepository.findByIdAndIsDeleted(classId, 0)
                .orElseThrow(() -> new ResourceNotFoundException("រកមិនឃើញថ្នាក់រៀនដែលមានលេខសម្គាល់ " + classId));

        // ទាញយកម៉ោងសិក្សាតាមវេនរបស់ថ្នាក់រៀន (ឬគ្រប់វេនបើមិនបានកំណត់)
        List<TimeSlot> slots = timeSlotRepository.findAllByShiftAndIsDeletedOrderBySortOrderAsc(sc.getShift(), 0);
        if (slots.isEmpty()) {
            slots = timeSlotRepository.findAllByIsDeletedOrderByShiftAscSortOrderAsc(0);
        }

        List<TimetableEntry> entries = timetableEntryRepository.findAllBySchoolClassIdAndIsDeleted(classId, 0);

        List<String> days = List.of("MONDAY", "TUESDAY", "WEDNESDAY", "THURSDAY", "FRIDAY", "SATURDAY");
        Map<String, String> holidayMap = new HashMap<>();
        for (String day : days) {
            if (holidayHookService.isHoliday(day, sc.getAcademicYear().getId())) {
                holidayHookService.getHolidayName(day, sc.getAcademicYear().getId())
                        .ifPresent(name -> holidayMap.put(day, name));
            }
        }

        // ត្រួតពិនិត្យម៉ោងលើសសម្រាប់មុខវិជ្ជានីមួយៗ
        List<String> warnings = new ArrayList<>();
        Map<Long, Long> countsBySubject = entries.stream()
                .collect(Collectors.groupingBy(e -> e.getSubject().getId(), Collectors.counting()));

        List<ClassSubjectTeacher> assignments = classSubjectTeacherRepository.findAllBySchoolClassIdAndIsDeleted(classId, 0);
        for (ClassSubjectTeacher cst : assignments) {
            Long count = countsBySubject.getOrDefault(cst.getSubject().getId(), 0L);
            if (cst.getHoursPerWeek() != null && count > cst.getHoursPerWeek().longValue()) {
                warnings.add("មុខវិជ្ជា '" + cst.getSubject().getNameKm() + "' បង្រៀនលើសម៉ោងកំណត់ (" + count + " ម៉ោង / កំណត់ត្រឹម " + cst.getHoursPerWeek() + " ម៉ោង/សប្តាហ៍)");
            }
        }

        TimetableGridDto grid = new TimetableGridDto();
        grid.setTitle("កាលវិភាគប្រចាំសប្តាហ៍៖ " + sc.getName());
        grid.setTargetType("CLASS");
        grid.setTargetId(sc.getId());
        grid.setTargetName(sc.getName());
        grid.setAcademicYearId(sc.getAcademicYear().getId());
        grid.setAcademicYearName(sc.getAcademicYear().getName());
        grid.setShift(sc.getShift());
        grid.setDays(days);
        grid.setTimeSlots(slots.stream().map(TimeSlotDto::fromEntity).collect(Collectors.toList()));
        grid.setEntries(entries.stream().map(TimetableEntryDto::fromEntity).collect(Collectors.toList()));
        grid.setWarnings(warnings);
        grid.setHolidayInfo(holidayMap);
        return grid;
    }

    // =========================================================================
    // ២. កាលវិភាគតាមគ្រូបង្រៀន (Teacher Timetable View)
    // =========================================================================
    @Transactional(readOnly = true)
    public TimetableGridDto getTeacherTimetable(Long teacherId, Long academicYearId) {
        Staff teacher = staffRepository.findByIdAndIsDeleted(teacherId, 0)
                .orElseThrow(() -> new ResourceNotFoundException("រកមិនឃើញគ្រូបង្រៀនដែលមានលេខសម្គាល់ " + teacherId));

        AcademicYear year = null;
        if (academicYearId != null) {
            year = academicYearRepository.findByIdAndIsDeleted(academicYearId, 0)
                    .orElseThrow(() -> new ResourceNotFoundException("រកមិនឃើញឆ្នាំសិក្សាដែលមានលេខសម្គាល់ " + academicYearId));
        } else {
            year = academicYearRepository.findFirstByIsCurrentAndIsDeleted(1, 0)
                    .orElse(null);
        }

        List<TimetableEntry> entries;
        if (year != null) {
            entries = timetableEntryRepository.findAllByTeacherIdAndAcademicYearIdAndIsDeleted(teacherId, year.getId(), 0);
        } else {
            entries = timetableEntryRepository.findAllByTeacherIdAndIsDeleted(teacherId, 0);
        }

        List<TimeSlot> slots = timeSlotRepository.findAllByIsDeletedOrderByShiftAscSortOrderAsc(0);
        List<String> days = List.of("MONDAY", "TUESDAY", "WEDNESDAY", "THURSDAY", "FRIDAY", "SATURDAY");

        TimetableGridDto grid = new TimetableGridDto();
        grid.setTitle("កាលវិភាគបង្រៀនរបស់លោកគ្រូ/អ្នកគ្រូ៖ " + teacher.getNameKm());
        grid.setTargetType("TEACHER");
        grid.setTargetId(teacher.getId());
        grid.setTargetName(teacher.getNameKm());
        grid.setAcademicYearId(year != null ? year.getId() : null);
        grid.setAcademicYearName(year != null ? year.getName() : null);
        grid.setDays(days);
        grid.setTimeSlots(slots.stream().map(TimeSlotDto::fromEntity).collect(Collectors.toList()));
        grid.setEntries(entries.stream().map(TimetableEntryDto::fromEntity).collect(Collectors.toList()));
        return grid;
    }

    // =========================================================================
    // ៣. កាលវិភាគតាមបន្ទប់រៀន (Room Timetable View)
    // =========================================================================
    @Transactional(readOnly = true)
    public TimetableGridDto getRoomTimetable(Long roomId, Long academicYearId) {
        Room room = roomRepository.findByIdAndIsDeleted(roomId, 0)
                .orElseThrow(() -> new ResourceNotFoundException("រកមិនឃើញបន្ទប់រៀនដែលមានលេខសម្គាល់ " + roomId));

        AcademicYear year = null;
        if (academicYearId != null) {
            year = academicYearRepository.findByIdAndIsDeleted(academicYearId, 0)
                    .orElseThrow(() -> new ResourceNotFoundException("រកមិនឃើញឆ្នាំសិក្សាដែលមានលេខសម្គាល់ " + academicYearId));
        } else {
            year = academicYearRepository.findFirstByIsCurrentAndIsDeleted(1, 0)
                    .orElse(null);
        }

        List<TimetableEntry> entries;
        if (year != null) {
            entries = timetableEntryRepository.findAllByRoomIdAndAcademicYearIdAndIsDeleted(roomId, year.getId(), 0);
        } else {
            entries = timetableEntryRepository.findAllByRoomIdAndIsDeleted(roomId, 0);
        }

        List<TimeSlot> slots = timeSlotRepository.findAllByIsDeletedOrderByShiftAscSortOrderAsc(0);
        List<String> days = List.of("MONDAY", "TUESDAY", "WEDNESDAY", "THURSDAY", "FRIDAY", "SATURDAY");

        TimetableGridDto grid = new TimetableGridDto();
        grid.setTitle("កាលវិភាគប្រើប្រាស់បន្ទប់៖ " + room.getName());
        grid.setTargetType("ROOM");
        grid.setTargetId(room.getId());
        grid.setTargetName(room.getName());
        grid.setAcademicYearId(year != null ? year.getId() : null);
        grid.setAcademicYearName(year != null ? year.getName() : null);
        grid.setDays(days);
        grid.setTimeSlots(slots.stream().map(TimeSlotDto::fromEntity).collect(Collectors.toList()));
        grid.setEntries(entries.stream().map(TimetableEntryDto::fromEntity).collect(Collectors.toList()));
        return grid;
    }

    // =========================================================================
    // ៤. បង្កើត និងកែប្រែធាតុក្រឡាកាលវិភាគ (Create & Update Timetable Entry)
    // =========================================================================
    @Transactional
    public TimetableEntryDto createEntry(CreateTimetableEntryRequest request) {
        SchoolClass sc = schoolClassRepository.findByIdAndIsDeleted(request.getClassId(), 0)
                .orElseThrow(() -> new BadRequestException("រកមិនឃើញថ្នាក់រៀនដែលមានលេខសម្គាល់ " + request.getClassId()));

        TimeSlot slot = timeSlotRepository.findByIdAndIsDeleted(request.getTimeSlotId(), 0)
                .orElseThrow(() -> new BadRequestException("រកមិនឃើញម៉ោងសិក្សាដែលមានលេខសម្គាល់ " + request.getTimeSlotId()));

        Subject subject = subjectRepository.findByIdAndIsDeleted(request.getSubjectId(), 0)
                .orElseThrow(() -> new BadRequestException("រកមិនឃើញមុខវិជ្ជាដែលមានលេខសម្គាល់ " + request.getSubjectId()));

        Staff teacher = staffRepository.findByIdAndIsDeleted(request.getTeacherId(), 0)
                .orElseThrow(() -> new BadRequestException("រកមិនឃើញគ្រូបង្រៀនដែលមានលេខសម្គាល់ " + request.getTeacherId()));

        Room room = null;
        if (request.getRoomId() != null) {
            room = roomRepository.findByIdAndIsDeleted(request.getRoomId(), 0)
                    .orElseThrow(() -> new BadRequestException("រកមិនឃើញបន្ទប់រៀនដែលមានលេខសម្គាល់ " + request.getRoomId()));
        } else if (sc.getRoom() != null) {
            // ប្រសិនបើមិនបានជ្រើសរើសបន្ទប់ទេ យកបន្ទប់ប្រចាំថ្នាក់រៀន (Classroom default room)
            room = sc.getRoom();
        }

        String dayOfWeek = request.getDayOfWeek().toUpperCase();

        // ត្រួតពិនិត្យវិធានទាំងអស់ (Validate All Rules)
        String warning = validateRules(sc, slot, subject, teacher, room, dayOfWeek, null);

        TimetableEntry entry = new TimetableEntry();
        entry.setSchoolClass(sc);
        entry.setTimeSlot(slot);
        entry.setSubject(subject);
        entry.setTeacher(teacher);
        entry.setRoom(room);
        entry.setDayOfWeek(dayOfWeek);
        entry.setBranchId(request.getBranchId() != null ? request.getBranchId() : sc.getBranchId());

        TimetableEntry saved = timetableEntryRepository.save(entry);
        return TimetableEntryDto.fromEntity(saved, warning);
    }

    @Transactional
    public TimetableEntryDto updateEntry(Long id, UpdateTimetableEntryRequest request) {
        TimetableEntry entry = timetableEntryRepository.findByIdAndIsDeleted(id, 0)
                .orElseThrow(() -> new ResourceNotFoundException("រកមិនឃើញធាតុក្រឡាកាលវិភាគដែលមានលេខសម្គាល់ " + id));

        SchoolClass sc = entry.getSchoolClass();

        TimeSlot slot = entry.getTimeSlot();
        if (request.getTimeSlotId() != null) {
            slot = timeSlotRepository.findByIdAndIsDeleted(request.getTimeSlotId(), 0)
                    .orElseThrow(() -> new BadRequestException("រកមិនឃើញម៉ោងសិក្សាដែលមានលេខសម្គាល់ " + request.getTimeSlotId()));
        }

        String dayOfWeek = request.getDayOfWeek() != null ? request.getDayOfWeek().toUpperCase() : entry.getDayOfWeek();

        Subject subject = subjectRepository.findByIdAndIsDeleted(request.getSubjectId(), 0)
                .orElseThrow(() -> new BadRequestException("រកមិនឃើញមុខវិជ្ជាដែលមានលេខសម្គាល់ " + request.getSubjectId()));

        Staff teacher = staffRepository.findByIdAndIsDeleted(request.getTeacherId(), 0)
                .orElseThrow(() -> new BadRequestException("រកមិនឃើញគ្រូបង្រៀនដែលមានលេខសម្គាល់ " + request.getTeacherId()));

        Room room = null;
        if (request.getRoomId() != null) {
            room = roomRepository.findByIdAndIsDeleted(request.getRoomId(), 0)
                    .orElseThrow(() -> new BadRequestException("រកមិនឃើញបន្ទប់រៀនដែលមានលេខសម្គាល់ " + request.getRoomId()));
        }

        String warning = validateRules(sc, slot, subject, teacher, room, dayOfWeek, id);

        entry.setTimeSlot(slot);
        entry.setDayOfWeek(dayOfWeek);
        entry.setSubject(subject);
        entry.setTeacher(teacher);
        entry.setRoom(room);

        TimetableEntry updated = timetableEntryRepository.save(entry);
        return TimetableEntryDto.fromEntity(updated, warning);
    }

    @Transactional
    public void deleteEntry(Long id) {
        TimetableEntry entry = timetableEntryRepository.findByIdAndIsDeleted(id, 0)
                .orElseThrow(() -> new ResourceNotFoundException("រកមិនឃើញធាតុក្រឡាកាលវិភាគដែលមានលេខសម្គាល់ " + id));
        entry.setIsDeleted(1);
        timetableEntryRepository.save(entry);
    }

    // =========================================================================
    // ៥. មុខងារត្រួតពិនិត្យវិធានអាជីវកម្ម និងទប់ស្កាត់ការជាន់គ្នា (Rules Validation)
    // =========================================================================
    private String validateRules(
            SchoolClass sc,
            TimeSlot slot,
            Subject subject,
            Staff teacher,
            Room room,
            String dayOfWeek,
            Long currentEntryId
    ) {
        String dayKm = TimetableEntryDto.getDayKm(dayOfWeek);

        // វិធាន ៤៖ ទប់ស្កាត់ការចាត់ចែងក្នុងម៉ោងសម្រាក (Break Slot Conflict)
        if (slot.getIsBreak() == 1) {
            throw new BadRequestException("មិនអាចចាត់ចែងមុខវិជ្ជានៅក្នុងម៉ោងសម្រាក (" + slot.getName() + ") បានឡើយ!");
        }

        // វិធាន ៥៖ ផ្ទៀងផ្ទាត់ថាមុខវិជ្ជា និងគ្រូបង្រៀនត្រូវបានចាត់ចែងក្នុងថ្នាក់តាម CLASS_SUBJECT_TEACHER
        ClassSubjectTeacher cst = classSubjectTeacherRepository
                .findBySchoolClassIdAndSubjectIdAndIsDeleted(sc.getId(), subject.getId(), 0)
                .orElseThrow(() -> new BadRequestException(
                        "មុខវិជ្ជា '" + subject.getNameKm() + "' មិនត្រូវបានចាត់ចែងក្នុងថ្នាក់ '" + sc.getName() + "' ឡើយ!"));

        if (cst.getTeacher() != null && !cst.getTeacher().getId().equals(teacher.getId())) {
            throw new BadRequestException("មុខវិជ្ជា '" + subject.getNameKm() + "' ក្នុងថ្នាក់នេះ ត្រូវបានចាត់ចែងជូនគ្រូ '"
                    + cst.getTeacher().getNameKm() + "' មិនត្រូវគ្នានឹងគ្រូដែលបានជ្រើសរើសឡើយ!");
        }

        if (!"TEACHER".equalsIgnoreCase(teacher.getPosition()) || !"ACTIVE".equalsIgnoreCase(teacher.getStatus())) {
            throw new BadRequestException("គ្រូបង្រៀនត្រូវតែជាបុគ្គលិកដែលមានមុខតំណែងជាគ្រូបង្រៀន (TEACHER) និងមានស្ថានភាពសកម្ម (ACTIVE)!");
        }

        // វិធាន ១៖ ទប់ស្កាត់ការជាន់ម៉ោងគ្រូបង្រៀន (Teacher double-booking)
        Optional<TimetableEntry> teacherConflict = timetableEntryRepository
                .findFirstByTeacherIdAndDayOfWeekAndTimeSlotIdAndIsDeleted(teacher.getId(), dayOfWeek, slot.getId(), 0);
        if (teacherConflict.isPresent() && (currentEntryId == null || !teacherConflict.get().getId().equals(currentEntryId))) {
            TimetableEntry existing = teacherConflict.get();
            throw new BadRequestException("គ្រូបង្រៀន " + teacher.getNameKm() + " មានម៉ោងបង្រៀននៅថ្នាក់ "
                    + existing.getSchoolClass().getName() + " ក្នុងថ្ងៃ" + dayKm + " " + slot.getName() + " រួចហើយ!");
        }

        // វិធាន ២៖ ទប់ស្កាត់ការជាន់បន្ទប់រៀន (Room double-booking)
        if (room != null) {
            Optional<TimetableEntry> roomConflict = timetableEntryRepository
                    .findFirstByRoomIdAndDayOfWeekAndTimeSlotIdAndIsDeleted(room.getId(), dayOfWeek, slot.getId(), 0);
            if (roomConflict.isPresent() && (currentEntryId == null || !roomConflict.get().getId().equals(currentEntryId))) {
                TimetableEntry existing = roomConflict.get();
                throw new BadRequestException("បន្ទប់រៀន " + room.getName() + " ត្រូវបានប្រើប្រាស់ដោយថ្នាក់ "
                        + existing.getSchoolClass().getName() + " ក្នុងថ្ងៃ" + dayKm + " " + slot.getName() + " រួចហើយ!");
            }
        }

        // វិធាន ៣៖ ទប់ស្កាត់ការជាន់ម៉ោងថ្នាក់រៀន (Class double-booking)
        Optional<TimetableEntry> classConflict = timetableEntryRepository
                .findFirstBySchoolClassIdAndDayOfWeekAndTimeSlotIdAndIsDeleted(sc.getId(), dayOfWeek, slot.getId(), 0);
        if (classConflict.isPresent() && (currentEntryId == null || !classConflict.get().getId().equals(currentEntryId))) {
            TimetableEntry existing = classConflict.get();
            throw new BadRequestException("ថ្នាក់រៀន " + sc.getName() + " មានមុខវិជ្ជា "
                    + existing.getSubject().getNameKm() + " ក្នុងថ្ងៃ" + dayKm + " " + slot.getName() + " រួចហើយ!");
        }

        // វិធាន ៦៖ ព្រមានករណីម៉ោងលើស (Warn when weekly hours exceed hours_per_week)
        long currentCount = timetableEntryRepository.countBySchoolClassIdAndSubjectIdAndIsDeleted(sc.getId(), subject.getId(), 0);
        long projectedCount = (currentEntryId == null) ? currentCount + 1 : currentCount;
        String warning = null;
        if (cst.getHoursPerWeek() != null && projectedCount > cst.getHoursPerWeek().longValue()) {
            warning = "ចំនួនម៉ោងបង្រៀនមុខវិជ្ជា '" + subject.getNameKm() + "' ក្នុងមួយសប្តាហ៍លើសកម្រិតកំណត់ ("
                    + projectedCount + " ម៉ោង / កំណត់ត្រឹម " + cst.getHoursPerWeek() + " ម៉ោង)";
        }

        return warning;
    }
}
