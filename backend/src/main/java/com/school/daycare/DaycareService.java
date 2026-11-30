package com.school.daycare;

import com.school.common.exception.BadRequestException;
import com.school.common.exception.ResourceNotFoundException;
import com.school.daycare.dto.*;
import com.school.student.Student;
import com.school.student.StudentRepository;
import com.school.user.SysUser;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

@Service
@Transactional
public class DaycareService {

    private final DaycareEnrollmentRepository daycareEnrollmentRepository;
    private final DaycareLogRepository daycareLogRepository;
    private final StudentRepository studentRepository;

    public DaycareService(
            DaycareEnrollmentRepository daycareEnrollmentRepository,
            DaycareLogRepository daycareLogRepository,
            StudentRepository studentRepository
    ) {
        this.daycareEnrollmentRepository = daycareEnrollmentRepository;
        this.daycareLogRepository = daycareLogRepository;
        this.studentRepository = studentRepository;
    }

    // ==========================================
    // ១. គ្រប់គ្រងការចុះឈ្មោះ Day Care (Enrollments)
    // Rule: Single active daycare enrollment per student
    // ==========================================
    @Transactional(readOnly = true)
    public List<DaycareEnrollmentDto> getAllEnrollments() {
        return daycareEnrollmentRepository.findAllByIsDeletedOrderByCreatedAtDesc(0)
                .stream().map(this::toEnrollmentDto).collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<DaycareEnrollmentDto> getActiveEnrollments() {
        return daycareEnrollmentRepository.findAllByStatusAndIsDeletedOrderByCreatedAtDesc("ACTIVE", 0)
                .stream().map(this::toEnrollmentDto).collect(Collectors.toList());
    }

    public DaycareEnrollmentDto enrollStudent(CreateDaycareEnrollmentRequest req, SysUser user) {
        Student student = studentRepository.findByIdAndIsDeleted(req.getStudentId(), 0)
                .orElseThrow(() -> new ResourceNotFoundException("រកមិនឃើញសិស្ស ID: " + req.getStudentId()));

        // Single active enrollment rule
        Optional<DaycareEnrollment> active = daycareEnrollmentRepository.findFirstByStudentIdAndStatusAndIsDeleted(
                student.getId(), "ACTIVE", 0);
        if (active.isPresent()) {
            throw new BadRequestException(String.format(
                    "សិស្ស '%s' (%s) មានការចុះឈ្មោះ Day Care សកម្មរួចហើយ!",
                    student.getNameKm(), student.getCode()));
        }

        DaycareEnrollment enrollment = new DaycareEnrollment();
        enrollment.setStudent(student);
        enrollment.setCareType(req.getCareType() != null ? req.getCareType().toUpperCase() : "DAY");
        enrollment.setStartDate(req.getStartDate() != null ? req.getStartDate() : LocalDate.now());
        enrollment.setEndDate(req.getEndDate());
        enrollment.setMonthlyFee(req.getMonthlyFee());
        enrollment.setStatus("ACTIVE");
        enrollment.setBranchId(student.getBranchId() != null ? student.getBranchId() : 1L);
        enrollment.setCreatedBy(user != null ? user.getUsername() : "SYSTEM");
        enrollment.setUpdatedBy(user != null ? user.getUsername() : "SYSTEM");

        DaycareEnrollment saved = daycareEnrollmentRepository.save(enrollment);
        return toEnrollmentDto(saved);
    }

    public DaycareEnrollmentDto endEnrollment(Long id, LocalDate endDate) {
        DaycareEnrollment enrollment = daycareEnrollmentRepository.findById(id)
                .filter(e -> e.getIsDeleted() == 0)
                .orElseThrow(() -> new ResourceNotFoundException("រកមិនឃើញការចុះឈ្មោះ Day Care ID: " + id));

        enrollment.setStatus("ENDED");
        enrollment.setEndDate(endDate != null ? endDate : LocalDate.now());
        DaycareEnrollment saved = daycareEnrollmentRepository.save(enrollment);
        return toEnrollmentDto(saved);
    }

    public void cancelEnrollment(Long id) {
        DaycareEnrollment enrollment = daycareEnrollmentRepository.findById(id)
                .filter(e -> e.getIsDeleted() == 0)
                .orElseThrow(() -> new ResourceNotFoundException("រកមិនឃើញការចុះឈ្មោះ Day Care ID: " + id));

        enrollment.setStatus("CANCELLED");
        enrollment.setEndDate(LocalDate.now());
        daycareEnrollmentRepository.save(enrollment);
    }

    // ==========================================
    // ២. តារាង Check-in/out ប្រចាំថ្ងៃ (Daily Board)
    // ==========================================
    @Transactional(readOnly = true)
    public DaycareDailyBoardDto getDailyBoard(LocalDate date) {
        LocalDate targetDate = date != null ? date : LocalDate.now();

        // 1. Get all active enrollments where targetDate is between start_date and end_date
        List<DaycareEnrollment> activeEnrollments = daycareEnrollmentRepository.findAllByStatusAndIsDeletedOrderByCreatedAtDesc("ACTIVE", 0)
                .stream().filter(e -> {
                    boolean startValid = !e.getStartDate().isAfter(targetDate);
                    boolean endValid = e.getEndDate() == null || !e.getEndDate().isBefore(targetDate);
                    return startValid && endValid;
                }).collect(Collectors.toList());

        // 2. Get all logs for targetDate
        List<DaycareLog> logs = daycareLogRepository.findAllByLogDateAndIsDeleted(targetDate, 0);
        Map<Long, DaycareLog> logMap = logs.stream()
                .collect(Collectors.toMap(l -> l.getStudent().getId(), l -> l, (a, b) -> a));

        DaycareDailyBoardDto board = new DaycareDailyBoardDto();
        board.setLogDate(targetDate);
        board.setTotalEnrolled(activeEnrollments.size());

        int checkedIn = 0;
        int checkedOut = 0;

        for (DaycareEnrollment e : activeEnrollments) {
            Student s = e.getStudent();
            DaycareLogDto dto = new DaycareLogDto();
            dto.setStudentId(s.getId());
            dto.setStudentCode(s.getCode());
            dto.setStudentNameKm(s.getNameKm());
            dto.setStudentNameEn(s.getNameEn());
            dto.setCareType(e.getCareType());
            dto.setLogDate(targetDate);

            DaycareLog log = logMap.get(s.getId());
            if (log != null) {
                dto.setId(log.getId());
                dto.setCheckIn(log.getCheckIn());
                dto.setCheckOut(log.getCheckOut());
                dto.setPickedUpBy(log.getPickedUpBy());
                dto.setNote(log.getNote());

                if (log.getCheckOut() != null && !log.getCheckOut().trim().isEmpty()) {
                    dto.setStatus("CHECKED_OUT");
                    checkedOut++;
                } else if (log.getCheckIn() != null && !log.getCheckIn().trim().isEmpty()) {
                    dto.setStatus("CHECKED_IN");
                    checkedIn++;
                } else {
                    dto.setStatus("NOT_ARRIVED");
                }
            } else {
                dto.setStatus("NOT_ARRIVED");
            }

            board.getRecords().add(dto);
        }

        board.setCheckedInCount(checkedIn);
        board.setCheckedOutCount(checkedOut);
        return board;
    }

    public DaycareLogDto saveLog(SaveDaycareLogRequest req, SysUser user) {
        Student student = studentRepository.findByIdAndIsDeleted(req.getStudentId(), 0)
                .orElseThrow(() -> new ResourceNotFoundException("រកមិនឃើញសិស្ស ID: " + req.getStudentId()));

        LocalDate targetDate = req.getLogDate() != null ? req.getLogDate() : LocalDate.now();

        DaycareLog log = daycareLogRepository.findFirstByStudentIdAndLogDateAndIsDeleted(student.getId(), targetDate, 0)
                .orElseGet(() -> {
                    DaycareLog l = new DaycareLog();
                    l.setStudent(student);
                    l.setLogDate(targetDate);
                    l.setBranchId(student.getBranchId() != null ? student.getBranchId() : 1L);
                    l.setCreatedBy(user != null ? user.getUsername() : "SYSTEM");
                    return l;
                });

        log.setCheckIn(req.getCheckIn());
        log.setCheckOut(req.getCheckOut());
        log.setPickedUpBy(req.getPickedUpBy());
        log.setNote(req.getNote());
        log.setUpdatedBy(user != null ? user.getUsername() : "SYSTEM");

        DaycareLog saved = daycareLogRepository.save(log);

        DaycareLogDto dto = toLogDto(saved);
        if (saved.getCheckOut() != null && !saved.getCheckOut().trim().isEmpty()) {
            dto.setStatus("CHECKED_OUT");
        } else if (saved.getCheckIn() != null && !saved.getCheckIn().trim().isEmpty()) {
            dto.setStatus("CHECKED_IN");
        } else {
            dto.setStatus("NOT_ARRIVED");
        }
        return dto;
    }

    public List<DaycareLogDto> batchSaveLogs(BatchSaveDaycareLogRequest req, SysUser user) {
        List<DaycareLogDto> results = new ArrayList<>();
        if (req.getLogs() == null || req.getLogs().isEmpty()) {
            return results;
        }

        for (SaveDaycareLogRequest lReq : req.getLogs()) {
            results.add(saveLog(lReq, user));
        }
        return results;
    }

    @Transactional(readOnly = true)
    public List<DaycareLogDto> getStudentLogHistory(Long studentId) {
        return daycareLogRepository.findAllByStudentIdAndIsDeletedOrderByLogDateDesc(studentId, 0)
                .stream().map(this::toLogDto).collect(Collectors.toList());
    }

    // ==========================================
    // MAPPERS
    // ==========================================
    public DaycareEnrollmentDto toEnrollmentDto(DaycareEnrollment e) {
        DaycareEnrollmentDto dto = new DaycareEnrollmentDto();
        dto.setId(e.getId());
        if (e.getStudent() != null) {
            dto.setStudentId(e.getStudent().getId());
            dto.setStudentCode(e.getStudent().getCode());
            dto.setStudentNameKm(e.getStudent().getNameKm());
            dto.setStudentNameEn(e.getStudent().getNameEn());
        }
        dto.setCareType(e.getCareType());
        dto.setStartDate(e.getStartDate());
        dto.setEndDate(e.getEndDate());
        dto.setMonthlyFee(e.getMonthlyFee());
        dto.setStatus(e.getStatus());
        return dto;
    }

    public DaycareLogDto toLogDto(DaycareLog l) {
        DaycareLogDto dto = new DaycareLogDto();
        dto.setId(l.getId());
        if (l.getStudent() != null) {
            dto.setStudentId(l.getStudent().getId());
            dto.setStudentCode(l.getStudent().getCode());
            dto.setStudentNameKm(l.getStudent().getNameKm());
            dto.setStudentNameEn(l.getStudent().getNameEn());
        }
        dto.setLogDate(l.getLogDate());
        dto.setCheckIn(l.getCheckIn());
        dto.setCheckOut(l.getCheckOut());
        dto.setPickedUpBy(l.getPickedUpBy());
        dto.setNote(l.getNote());
        return dto;
    }
}
