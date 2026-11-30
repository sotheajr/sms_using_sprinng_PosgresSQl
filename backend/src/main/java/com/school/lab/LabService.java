package com.school.lab;

import com.school.classroom.room.Room;
import com.school.classroom.room.RoomRepository;
import com.school.classroom.schoolclass.SchoolClass;
import com.school.classroom.schoolclass.SchoolClassRepository;
import com.school.common.exception.BadRequestException;
import com.school.common.exception.ResourceNotFoundException;
import com.school.lab.dto.*;
import com.school.staff.Staff;
import com.school.staff.StaffRepository;
import com.school.timetable.TimeSlot;
import com.school.timetable.TimeSlotRepository;
import com.school.timetable.TimetableEntry;
import com.school.timetable.TimetableEntryRepository;
import com.school.user.SysUser;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class LabService {

    private final ComputerRepository computerRepository;
    private final LabBookingRepository bookingRepository;
    private final LabUsageLogRepository usageLogRepository;
    private final LabIssueRepository issueRepository;
    private final RoomRepository roomRepository;
    private final SchoolClassRepository classRepository;
    private final StaffRepository staffRepository;
    private final TimeSlotRepository timeSlotRepository;
    private final TimetableEntryRepository timetableEntryRepository;

    public LabService(ComputerRepository computerRepository,
                      LabBookingRepository bookingRepository,
                      LabUsageLogRepository usageLogRepository,
                      LabIssueRepository issueRepository,
                      RoomRepository roomRepository,
                      SchoolClassRepository classRepository,
                      StaffRepository staffRepository,
                      TimeSlotRepository timeSlotRepository,
                      TimetableEntryRepository timetableEntryRepository) {
        this.computerRepository = computerRepository;
        this.bookingRepository = bookingRepository;
        this.usageLogRepository = usageLogRepository;
        this.issueRepository = issueRepository;
        this.roomRepository = roomRepository;
        this.classRepository = classRepository;
        this.staffRepository = staffRepository;
        this.timeSlotRepository = timeSlotRepository;
        this.timetableEntryRepository = timetableEntryRepository;
    }

    // -------------------------------------------------------------------------
    // 1. Computers
    // -------------------------------------------------------------------------

    @Transactional(readOnly = true)
    public List<ComputerDto> getAllComputers(Long branchId) {
        Long bId = branchId != null ? branchId : 1L;
        return computerRepository.findAllByBranchIdAndIsDeletedOrderByCodeAsc(bId, 0)
                .stream()
                .map(this::mapComputerToDto)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<ComputerDto> getComputersByRoom(Long roomId) {
        return computerRepository.findAllByRoomIdAndIsDeletedOrderByCodeAsc(roomId, 0)
                .stream()
                .map(this::mapComputerToDto)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public ComputerDto getComputerById(Long id) {
        Computer pc = computerRepository.findByIdAndIsDeleted(id, 0)
                .orElseThrow(() -> new ResourceNotFoundException("រកមិនឃើញកុំព្យូទ័រនេះឡើយ"));
        return mapComputerToDto(pc);
    }

    @Transactional
    public ComputerDto createComputer(CreateComputerRequest req, Long branchId, SysUser user) {
        Long bId = branchId != null ? branchId : 1L;
        String username = user != null ? user.getUsername() : "SYSTEM";

        Room room = roomRepository.findByIdAndIsDeleted(req.getRoomId(), 0)
                .orElseThrow(() -> new ResourceNotFoundException("រកមិនឃើញបន្ទប់ពិសោធន៍/កុំព្យូទ័រនេះឡើយ"));

        if (computerRepository.findByCodeAndRoomIdAndIsDeleted(req.getCode().trim(), req.getRoomId(), 0).isPresent()) {
            throw new BadRequestException("កូដកុំព្យូទ័រ '" + req.getCode() + "' មានរួចហើយក្នុងបន្ទប់នេះ!");
        }

        Computer pc = new Computer();
        pc.setRoom(room);
        pc.setCode(req.getCode().trim().toUpperCase());
        pc.setSpecs(req.getSpecs().trim());
        pc.setStatus(req.getStatus() != null ? req.getStatus().toUpperCase() : "AVAILABLE");
        pc.setIpAddress(req.getIpAddress());
        pc.setNote(req.getNote());
        pc.setIsActive(1);
        pc.setBranchId(bId);
        pc.setCreatedBy(username);
        pc.setUpdatedBy(username);

        pc = computerRepository.save(pc);
        return mapComputerToDto(pc);
    }

    // -------------------------------------------------------------------------
    // 2. Lab Bookings
    // -------------------------------------------------------------------------

    @Transactional(readOnly = true)
    public List<LabBookingDto> getAllBookings(Long branchId) {
        Long bId = branchId != null ? branchId : 1L;
        return bookingRepository.findAllByBranchIdAndIsDeletedOrderByBookingDateDescCreatedAtDesc(bId, 0)
                .stream()
                .map(this::mapBookingToDto)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<LabBookingDto> getBookingsByRoomAndDate(Long roomId, LocalDate date) {
        if (roomId == null) {
            return bookingRepository.findAllByBookingDateAndIsDeleted(date, 0)
                    .stream()
                    .map(this::mapBookingToDto)
                    .collect(Collectors.toList());
        }
        return bookingRepository.findAllByRoomIdAndBookingDateAndIsDeleted(roomId, date, 0)
                .stream()
                .map(this::mapBookingToDto)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public LabBookingDto getBookingById(Long id) {
        LabBooking booking = bookingRepository.findByIdAndIsDeleted(id, 0)
                .orElseThrow(() -> new ResourceNotFoundException("រកមិនឃើញកំណត់ត្រាកក់បន្ទប់កុំព្យូទ័រនេះឡើយ"));
        return mapBookingToDto(booking);
    }

    @Transactional
    public LabBookingDto createBooking(CreateLabBookingRequest req, Long branchId, SysUser user) {
        Long bId = branchId != null ? branchId : 1L;
        String username = user != null ? user.getUsername() : "SYSTEM";

        Room room = roomRepository.findByIdAndIsDeleted(req.getRoomId(), 0)
                .orElseThrow(() -> new ResourceNotFoundException("រកមិនឃើញបន្ទប់កុំព្យូទ័រនេះឡើយ"));

        SchoolClass schoolClass = classRepository.findByIdAndIsDeleted(req.getClassId(), 0)
                .orElseThrow(() -> new ResourceNotFoundException("រកមិនឃើញថ្នាក់រៀននេះឡើយ"));

        Staff teacher = staffRepository.findByIdAndIsDeleted(req.getTeacherId(), 0)
                .orElseThrow(() -> new ResourceNotFoundException("រកមិនឃើញគ្រូបង្រៀននេះឡើយ"));

        TimeSlot timeSlot = timeSlotRepository.findByIdAndIsDeleted(req.getTimeSlotId(), 0)
                .orElseThrow(() -> new ResourceNotFoundException("រកមិនឃើញម៉ោងសិក្សា (Time Slot) នេះឡើយ"));

        // RULE 1: A lab booking must not clash with another booking
        Optional<LabBooking> existingBooking = bookingRepository
                .findFirstByRoomIdAndBookingDateAndTimeSlotIdAndStatusAndIsDeleted(
                        room.getId(), req.getBookingDate(), timeSlot.getId(), "CONFIRMED", 0
                );
        if (existingBooking.isPresent()) {
            LabBooking eb = existingBooking.get();
            String ebClass = eb.getSchoolClass() != null ? eb.getSchoolClass().getName() : "-";
            String ebTeacher = eb.getTeacher() != null ? eb.getTeacher().getNameKm() : "-";
            throw new BadRequestException(String.format(
                    "បន្ទប់ '%s' ត្រូវបានកក់រួចហើយសម្រាប់កាលបរិច្ឆេទ %s ម៉ោង %s-%s (ថ្នាក់: %s, គ្រូ: %s)!",
                    room.getName(), req.getBookingDate(), timeSlot.getStartTime(), timeSlot.getEndTime(), ebClass, ebTeacher
            ));
        }

        // RULE 2: A lab booking must not clash with the timetable
        String dayOfWeek = req.getBookingDate().getDayOfWeek().name();
        Optional<TimetableEntry> timetableClash = timetableEntryRepository
                .findFirstByRoomIdAndDayOfWeekAndTimeSlotIdAndIsDeleted(room.getId(), dayOfWeek, timeSlot.getId(), 0);

        if (timetableClash.isPresent()) {
            TimetableEntry te = timetableClash.get();
            String clName = te.getSchoolClass() != null ? te.getSchoolClass().getName() : "-";
            String subName = te.getSubject() != null ? te.getSubject().getNameKm() : "-";
            String tcName = te.getTeacher() != null ? te.getTeacher().getNameKm() : "-";

            throw new BadRequestException(String.format(
                    "បន្ទប់ '%s' មានម៉ោងបង្រៀនក្នុងកាលវិភាគរួចហើយនៅថ្ងៃ %s ម៉ោង %s-%s (ថ្នាក់: %s, មុខវិជ្ជា: %s, គ្រូ: %s) មិនអាចកក់បានឡើយ!",
                    room.getName(), dayOfWeek, timeSlot.getStartTime(), timeSlot.getEndTime(), clName, subName, tcName
            ));
        }

        LabBooking booking = new LabBooking();
        booking.setRoom(room);
        booking.setSchoolClass(schoolClass);
        booking.setTeacher(teacher);
        booking.setBookingDate(req.getBookingDate());
        booking.setTimeSlot(timeSlot);
        booking.setPurpose(req.getPurpose());
        booking.setStatus("CONFIRMED");
        booking.setBranchId(bId);
        booking.setCreatedBy(username);
        booking.setUpdatedBy(username);

        booking = bookingRepository.save(booking);
        return mapBookingToDto(booking);
    }

    @Transactional
    public LabBookingDto cancelBooking(Long id, SysUser user) {
        LabBooking booking = bookingRepository.findByIdAndIsDeleted(id, 0)
                .orElseThrow(() -> new ResourceNotFoundException("រកមិនឃើញកំណត់ត្រាកក់បន្ទប់កុំព្យូទ័រនេះឡើយ"));

        if ("CANCELLED".equalsIgnoreCase(booking.getStatus())) {
            throw new BadRequestException("ការកក់បន្ទប់នេះត្រូវបានលុបចោលរួចហើយ!");
        }

        String username = user != null ? user.getUsername() : "SYSTEM";
        booking.setStatus("CANCELLED");
        booking.setUpdatedBy(username);
        booking = bookingRepository.save(booking);

        return mapBookingToDto(booking);
    }

    // -------------------------------------------------------------------------
    // 3. Usage Logs
    // -------------------------------------------------------------------------

    @Transactional(readOnly = true)
    public List<LabUsageLogDto> getAllUsageLogs(Long branchId) {
        Long bId = branchId != null ? branchId : 1L;
        return usageLogRepository.findAllByBranchIdAndIsDeletedOrderByStartedAtDesc(bId, 0)
                .stream()
                .map(this::mapUsageLogToDto)
                .collect(Collectors.toList());
    }

    @Transactional
    public LabUsageLogDto createUsageLog(CreateLabUsageLogRequest req, Long branchId, SysUser user) {
        Long bId = branchId != null ? branchId : 1L;
        String username = user != null ? user.getUsername() : "SYSTEM";

        Room room = roomRepository.findByIdAndIsDeleted(req.getRoomId(), 0)
                .orElseThrow(() -> new ResourceNotFoundException("រកមិនឃើញបន្ទប់នេះឡើយ"));

        LabBooking booking = null;
        if (req.getBookingId() != null) {
            booking = bookingRepository.findByIdAndIsDeleted(req.getBookingId(), 0).orElse(null);
        }

        Computer pc = null;
        if (req.getComputerId() != null) {
            pc = computerRepository.findByIdAndIsDeleted(req.getComputerId(), 0).orElse(null);
        }

        LabUsageLog log = new LabUsageLog();
        log.setBooking(booking);
        log.setRoom(room);
        log.setComputer(pc);
        log.setUserName(req.getUserName());
        log.setStartedAt(req.getStartedAt() != null ? req.getStartedAt() : LocalDateTime.now());
        log.setEndedAt(req.getEndedAt());
        log.setActivityNote(req.getActivityNote());
        log.setBranchId(bId);
        log.setCreatedBy(username);
        log.setUpdatedBy(username);

        log = usageLogRepository.save(log);
        return mapUsageLogToDto(log);
    }

    // -------------------------------------------------------------------------
    // 4. Lab Issues
    // -------------------------------------------------------------------------

    @Transactional(readOnly = true)
    public List<LabIssueDto> getAllIssues(Long branchId) {
        Long bId = branchId != null ? branchId : 1L;
        return issueRepository.findAllByBranchIdAndIsDeletedOrderByReportedAtDesc(bId, 0)
                .stream()
                .map(this::mapIssueToDto)
                .collect(Collectors.toList());
    }

    @Transactional
    public LabIssueDto createIssue(CreateLabIssueRequest req, Long branchId, SysUser user) {
        Long bId = branchId != null ? branchId : 1L;
        String username = user != null ? user.getUsername() : "SYSTEM";

        Computer pc = computerRepository.findByIdAndIsDeleted(req.getComputerId(), 0)
                .orElseThrow(() -> new ResourceNotFoundException("រកមិនឃើញកុំព្យូទ័រនេះឡើយ"));

        // Update computer status to MAINTENANCE
        pc.setStatus("MAINTENANCE");
        computerRepository.save(pc);

        LabIssue issue = new LabIssue();
        issue.setComputer(pc);
        issue.setDescription(req.getDescription().trim());
        issue.setStatus("REPORTED");
        issue.setReportedAt(LocalDateTime.now());
        issue.setReportedBy(user != null ? user.getFullNameKh() : username);
        issue.setBranchId(bId);
        issue.setCreatedBy(username);
        issue.setUpdatedBy(username);

        issue = issueRepository.save(issue);
        return mapIssueToDto(issue);
    }

    @Transactional
    public LabIssueDto resolveIssue(Long issueId, ResolveLabIssueRequest req, SysUser user) {
        LabIssue issue = issueRepository.findByIdAndIsDeleted(issueId, 0)
                .orElseThrow(() -> new ResourceNotFoundException("រកមិនឃើញកំណត់ត្រាបញ្ហាបច្ចេកទេសនេះឡើយ"));

        if ("RESOLVED".equalsIgnoreCase(issue.getStatus())) {
            throw new BadRequestException("បញ្ហានេះត្រូវបានដោះស្រាយរួចហើយ!");
        }

        String username = user != null ? user.getUsername() : "SYSTEM";
        issue.setStatus("RESOLVED");
        issue.setResolvedAt(LocalDateTime.now());
        issue.setResolvedBy(user != null ? user.getFullNameKh() : username);
        issue.setResolutionNotes(req.getResolutionNotes());
        issue.setUpdatedBy(username);

        // Update computer status back
        Computer pc = issue.getComputer();
        if (pc != null) {
            pc.setStatus(req.getComputerStatus() != null ? req.getComputerStatus().toUpperCase() : "AVAILABLE");
            computerRepository.save(pc);
        }

        issue = issueRepository.save(issue);
        return mapIssueToDto(issue);
    }

    // -------------------------------------------------------------------------
    // Mappers
    // -------------------------------------------------------------------------

    private ComputerDto mapComputerToDto(Computer pc) {
        ComputerDto dto = new ComputerDto();
        dto.setId(pc.getId());
        if (pc.getRoom() != null) {
            dto.setRoomId(pc.getRoom().getId());
            dto.setRoomName(pc.getRoom().getName());
        }
        dto.setCode(pc.getCode());
        dto.setSpecs(pc.getSpecs());
        dto.setStatus(pc.getStatus());
        dto.setIpAddress(pc.getIpAddress());
        dto.setNote(pc.getNote());
        dto.setIsActive(pc.getIsActive());
        dto.setBranchId(pc.getBranchId());
        dto.setCreatedAt(pc.getCreatedAt());
        return dto;
    }

    private LabBookingDto mapBookingToDto(LabBooking b) {
        LabBookingDto dto = new LabBookingDto();
        dto.setId(b.getId());
        if (b.getRoom() != null) {
            dto.setRoomId(b.getRoom().getId());
            dto.setRoomName(b.getRoom().getName());
        }
        if (b.getSchoolClass() != null) {
            dto.setClassId(b.getSchoolClass().getId());
            dto.setClassName(b.getSchoolClass().getName());
        }
        if (b.getTeacher() != null) {
            dto.setTeacherId(b.getTeacher().getId());
            dto.setTeacherName(b.getTeacher().getNameKm());
        }
        dto.setBookingDate(b.getBookingDate());
        if (b.getTimeSlot() != null) {
            dto.setTimeSlotId(b.getTimeSlot().getId());
            dto.setTimeSlotName(b.getTimeSlot().getName());
            dto.setTimeSlotStartTime(b.getTimeSlot().getStartTime());
            dto.setTimeSlotEndTime(b.getTimeSlot().getEndTime());
        }
        dto.setPurpose(b.getPurpose());
        dto.setStatus(b.getStatus());
        dto.setBranchId(b.getBranchId());
        dto.setCreatedAt(b.getCreatedAt());
        return dto;
    }

    private LabUsageLogDto mapUsageLogToDto(LabUsageLog l) {
        LabUsageLogDto dto = new LabUsageLogDto();
        dto.setId(l.getId());
        if (l.getBooking() != null) {
            dto.setBookingId(l.getBooking().getId());
        }
        if (l.getRoom() != null) {
            dto.setRoomId(l.getRoom().getId());
            dto.setRoomName(l.getRoom().getName());
        }
        if (l.getComputer() != null) {
            dto.setComputerId(l.getComputer().getId());
            dto.setComputerCode(l.getComputer().getCode());
        }
        dto.setUserName(l.getUserName());
        dto.setStartedAt(l.getStartedAt());
        dto.setEndedAt(l.getEndedAt());
        dto.setActivityNote(l.getActivityNote());
        dto.setBranchId(l.getBranchId());
        dto.setCreatedAt(l.getCreatedAt());
        return dto;
    }

    private LabIssueDto mapIssueToDto(LabIssue i) {
        LabIssueDto dto = new LabIssueDto();
        dto.setId(i.getId());
        if (i.getComputer() != null) {
            dto.setComputerId(i.getComputer().getId());
            dto.setComputerCode(i.getComputer().getCode());
            if (i.getComputer().getRoom() != null) {
                dto.setRoomName(i.getComputer().getRoom().getName());
            }
        }
        dto.setDescription(i.getDescription());
        dto.setStatus(i.getStatus());
        dto.setReportedAt(i.getReportedAt());
        dto.setReportedBy(i.getReportedBy());
        dto.setResolvedAt(i.getResolvedAt());
        dto.setResolvedBy(i.getResolvedBy());
        dto.setResolutionNotes(i.getResolutionNotes());
        dto.setBranchId(i.getBranchId());
        dto.setCreatedAt(i.getCreatedAt());
        return dto;
    }
}
