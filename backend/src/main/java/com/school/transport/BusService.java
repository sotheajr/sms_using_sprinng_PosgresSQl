package com.school.transport;

import com.school.common.exception.BadRequestException;
import com.school.common.exception.ResourceNotFoundException;
import com.school.staff.Staff;
import com.school.staff.StaffRepository;
import com.school.student.Student;
import com.school.student.StudentRepository;
import com.school.transport.dto.*;
import com.school.user.SysUser;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@Transactional
public class BusService {

    private final BusRouteRepository busRouteRepository;
    private final BusStopRepository busStopRepository;
    private final BusAssignmentRepository busAssignmentRepository;
    private final StaffRepository staffRepository;
    private final StudentRepository studentRepository;

    public BusService(
            BusRouteRepository busRouteRepository,
            BusStopRepository busStopRepository,
            BusAssignmentRepository busAssignmentRepository,
            StaffRepository staffRepository,
            StudentRepository studentRepository
    ) {
        this.busRouteRepository = busRouteRepository;
        this.busStopRepository = busStopRepository;
        this.busAssignmentRepository = busAssignmentRepository;
        this.staffRepository = staffRepository;
        this.studentRepository = studentRepository;
    }

    // ==========================================
    // ១. គ្រប់គ្រងខ្សែរត់ (Bus Routes)
    // ==========================================
    @Transactional(readOnly = true)
    public List<BusRouteDto> getAllRoutes() {
        return busRouteRepository.findAllByIsDeletedOrderByCreatedAtDesc(0)
                .stream().map(this::toRouteDto).collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<BusRouteDto> getActiveRoutes() {
        return busRouteRepository.findAllByIsActiveAndIsDeletedOrderByNameAsc(1, 0)
                .stream().map(this::toRouteDto).collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public BusRouteDto getRouteById(Long id) {
        BusRoute route = busRouteRepository.findByIdAndIsDeleted(id, 0)
                .orElseThrow(() -> new ResourceNotFoundException("រកមិនឃើញខ្សែរត់រថយន្ត ID: " + id));
        return toRouteDto(route);
    }

    public BusRouteDto createRoute(CreateBusRouteRequest req, SysUser user) {
        Staff driver = staffRepository.findByIdAndIsDeleted(req.getDriverStaffId(), 0)
                .orElseThrow(() -> new ResourceNotFoundException("រកមិនឃើញបុគ្គលិកអ្នកបើកបរ ID: " + req.getDriverStaffId()));

        BusRoute route = new BusRoute();
        route.setName(req.getName());
        route.setVehiclePlate(req.getVehiclePlate());
        route.setDriver(driver);
        route.setCapacity(req.getCapacity());
        route.setMonthlyFee(req.getMonthlyFee());
        route.setIsActive(req.getIsActive() != null ? req.getIsActive() : 1);
        route.setCreatedBy(user != null ? user.getUsername() : "SYSTEM");
        route.setUpdatedBy(user != null ? user.getUsername() : "SYSTEM");

        if (req.getStops() != null && !req.getStops().isEmpty()) {
            for (CreateBusStopRequest sReq : req.getStops()) {
                BusStop stop = new BusStop();
                stop.setName(sReq.getName());
                stop.setSortOrder(sReq.getSortOrder() != null ? sReq.getSortOrder() : 1);
                stop.setPickupTime(sReq.getPickupTime());
                stop.setDropoffTime(sReq.getDropoffTime());
                stop.setBranchId(route.getBranchId());
                route.addStop(stop);
            }
        }

        BusRoute saved = busRouteRepository.save(route);
        return toRouteDto(saved);
    }

    public BusRouteDto updateRoute(Long id, CreateBusRouteRequest req, SysUser user) {
        BusRoute route = busRouteRepository.findByIdAndIsDeleted(id, 0)
                .orElseThrow(() -> new ResourceNotFoundException("រកមិនឃើញខ្សែរត់រថយន្ត ID: " + id));

        Staff driver = staffRepository.findByIdAndIsDeleted(req.getDriverStaffId(), 0)
                .orElseThrow(() -> new ResourceNotFoundException("រកមិនឃើញបុគ្គលិកអ្នកបើកបរ ID: " + req.getDriverStaffId()));

        // Capacity check: Cannot lower capacity below currently active assignments
        long activeCount = busAssignmentRepository.countByRouteIdAndStatusAndIsDeleted(route.getId(), "ACTIVE", 0);
        if (req.getCapacity() < activeCount) {
            throw new BadRequestException("មិនអាចកាត់បន្ថយចំណុះរថយន្តមកត្រឹម " + req.getCapacity() + " ឡើយ ព្រោះបច្ចុប្បន្នមានសិស្សជិះចំនួន " + activeCount + " នាក់!");
        }

        route.setName(req.getName());
        route.setVehiclePlate(req.getVehiclePlate());
        route.setDriver(driver);
        route.setCapacity(req.getCapacity());
        route.setMonthlyFee(req.getMonthlyFee());
        route.setIsActive(req.getIsActive() != null ? req.getIsActive() : 1);
        route.setUpdatedBy(user != null ? user.getUsername() : "SYSTEM");

        if (req.getStops() != null) {
            route.getStops().clear();
            for (CreateBusStopRequest sReq : req.getStops()) {
                BusStop stop = new BusStop();
                stop.setName(sReq.getName());
                stop.setSortOrder(sReq.getSortOrder() != null ? sReq.getSortOrder() : 1);
                stop.setPickupTime(sReq.getPickupTime());
                stop.setDropoffTime(sReq.getDropoffTime());
                stop.setBranchId(route.getBranchId());
                route.addStop(stop);
            }
        }

        BusRoute saved = busRouteRepository.save(route);
        return toRouteDto(saved);
    }

    public void deleteRoute(Long id) {
        BusRoute route = busRouteRepository.findByIdAndIsDeleted(id, 0)
                .orElseThrow(() -> new ResourceNotFoundException("រកមិនឃើញខ្សែរត់រថយន្ត ID: " + id));

        long activeCount = busAssignmentRepository.countByRouteIdAndStatusAndIsDeleted(route.getId(), "ACTIVE", 0);
        if (activeCount > 0) {
            throw new BadRequestException("មិនអាចលុបខ្សែរត់រថយន្តនេះបានទេ ព្រោះមានសិស្សកំពុងជិះចំនួន " + activeCount + " នាក់!");
        }

        route.setIsDeleted(1);
        busRouteRepository.save(route);
    }

    // ==========================================
    // ២. ចាត់ចែងសិស្សជិះរថយន្ត (Bus Assignments)
    // Rule 1: A route cannot exceed its capacity
    // Rule 2: A student has at most one active bus assignment
    // ==========================================
    @Transactional(readOnly = true)
    public List<BusAssignmentDto> getAllAssignments() {
        return busAssignmentRepository.findAllByIsDeletedOrderByCreatedAtDesc(0)
                .stream().map(this::toAssignmentDto).collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<BusAssignmentDto> getAssignmentsByRoute(Long routeId) {
        return busAssignmentRepository.findAllByRouteIdAndStatusAndIsDeleted(routeId, "ACTIVE", 0)
                .stream().map(this::toAssignmentDto).collect(Collectors.toList());
    }

    public BusAssignmentDto assignStudent(AssignStudentBusRequest req, SysUser user) {
        Student student = studentRepository.findByIdAndIsDeleted(req.getStudentId(), 0)
                .orElseThrow(() -> new ResourceNotFoundException("រកមិនឃើញសិស្ស ID: " + req.getStudentId()));

        BusRoute route = busRouteRepository.findByIdAndIsDeleted(req.getRouteId(), 0)
                .orElseThrow(() -> new ResourceNotFoundException("រកមិនឃើញខ្សែរត់រថយន្ត ID: " + req.getRouteId()));

        if (route.getIsActive() != 1) {
            throw new BadRequestException("ខ្សែរត់រថយន្ត '" + route.getName() + "' មិនដំណើរការឡើយ!");
        }

        BusStop stop = busStopRepository.findByIdAndIsDeleted(req.getStopId(), 0)
                .orElseThrow(() -> new ResourceNotFoundException("រកមិនឃើញចំណតរថយន្ត ID: " + req.getStopId()));

        if (!stop.getRoute().getId().equals(route.getId())) {
            throw new BadRequestException("ចំណត '" + stop.getName() + "' មិនស្ថិតក្នុងខ្សែរត់ '" + route.getName() + "' ឡើយ!");
        }

        // Rule 1: Capacity validation
        long activeCount = busAssignmentRepository.countByRouteIdAndStatusAndIsDeleted(route.getId(), "ACTIVE", 0);
        if (activeCount >= route.getCapacity()) {
            throw new BadRequestException(String.format(
                    "រថយន្តក្រុង '%s' ពេញចំណុះហើយ (ចំណុះអតិបរមា %d នាក់, កំពុងជិះ %d នាក់) មិនអាចបន្ថែមសិស្សបានឡើយ!",
                    route.getName(), route.getCapacity(), activeCount));
        }

        // Rule 2: Single active bus assignment per student
        Optional<BusAssignment> activeAssign = busAssignmentRepository.findFirstByStudentIdAndStatusAndIsDeleted(
                student.getId(), "ACTIVE", 0);
        if (activeAssign.isPresent()) {
            throw new BadRequestException(String.format(
                    "សិស្ស '%s' (%s) មានខ្សែរថយន្តក្រុងសកម្មរួចហើយ ('%s') មិនអាចចុះឈ្មោះលើសពីមួយបានឡើយ!",
                    student.getNameKm(), student.getCode(), activeAssign.get().getRoute().getName()));
        }

        BusAssignment assignment = new BusAssignment();
        assignment.setStudent(student);
        assignment.setRoute(route);
        assignment.setStop(stop);
        assignment.setStartDate(req.getStartDate() != null ? req.getStartDate() : LocalDate.now());
        assignment.setEndDate(req.getEndDate());
        assignment.setStatus("ACTIVE");
        assignment.setBranchId(route.getBranchId());
        assignment.setCreatedBy(user != null ? user.getUsername() : "SYSTEM");
        assignment.setUpdatedBy(user != null ? user.getUsername() : "SYSTEM");

        BusAssignment saved = busAssignmentRepository.save(assignment);
        return toAssignmentDto(saved);
    }

    public BulkAssignBusResultDto bulkAssignStudents(BulkAssignBusRequest req, SysUser user) {
        BusRoute route = busRouteRepository.findByIdAndIsDeleted(req.getRouteId(), 0)
                .orElseThrow(() -> new ResourceNotFoundException("រកមិនឃើញខ្សែរត់រថយន្ត ID: " + req.getRouteId()));

        if (route.getIsActive() != 1) {
            throw new BadRequestException("ខ្សែរត់រថយន្ត '" + route.getName() + "' មិនដំណើរការឡើយ!");
        }

        BusStop stop = busStopRepository.findByIdAndIsDeleted(req.getStopId(), 0)
                .orElseThrow(() -> new ResourceNotFoundException("រកមិនឃើញចំណតរថយន្ត ID: " + req.getStopId()));

        BulkAssignBusResultDto result = new BulkAssignBusResultDto();

        for (Long studentId : req.getStudentIds()) {
            Student student = studentRepository.findByIdAndIsDeleted(studentId, 0).orElse(null);
            if (student == null) {
                result.setSkippedCount(result.getSkippedCount() + 1);
                result.getSkippedStudentNames().add("សិស្ស ID " + studentId + " (រកមិនឃើញ)");
                continue;
            }

            // Check capacity
            long currentActive = busAssignmentRepository.countByRouteIdAndStatusAndIsDeleted(route.getId(), "ACTIVE", 0);
            if (currentActive >= route.getCapacity()) {
                result.setSkippedCount(result.getSkippedCount() + 1);
                result.getSkippedStudentNames().add(student.getNameKm() + " (ពេញចំណុះ)");
                continue;
            }

            // Check single active assignment
            Optional<BusAssignment> activeAssign = busAssignmentRepository.findFirstByStudentIdAndStatusAndIsDeleted(
                    student.getId(), "ACTIVE", 0);
            if (activeAssign.isPresent()) {
                result.setSkippedCount(result.getSkippedCount() + 1);
                result.getSkippedStudentNames().add(student.getNameKm() + " (មានឡានសកម្មរួចហើយ)");
                continue;
            }

            BusAssignment assignment = new BusAssignment();
            assignment.setStudent(student);
            assignment.setRoute(route);
            assignment.setStop(stop);
            assignment.setStartDate(req.getStartDate() != null ? req.getStartDate() : LocalDate.now());
            assignment.setEndDate(req.getEndDate());
            assignment.setStatus("ACTIVE");
            assignment.setBranchId(route.getBranchId());
            assignment.setCreatedBy(user != null ? user.getUsername() : "SYSTEM");
            assignment.setUpdatedBy(user != null ? user.getUsername() : "SYSTEM");

            busAssignmentRepository.save(assignment);
            result.setAssignedCount(result.getAssignedCount() + 1);
        }

        String msg = String.format("បានចាត់ចែងសិស្សជិះរថយន្តចំនួន %d នាក់ (រំលង៖ %d នាក់) សម្រាប់ខ្សែរត់ %s",
                result.getAssignedCount(), result.getSkippedCount(), route.getName());
        result.setMessage(msg);
        return result;
    }

    public BusAssignmentDto endAssignment(Long id, LocalDate endDate) {
        BusAssignment assignment = busAssignmentRepository.findById(id)
                .filter(a -> a.getIsDeleted() == 0)
                .orElseThrow(() -> new ResourceNotFoundException("រកមិនឃើញការចាត់ចែងរថយន្ត ID: " + id));

        assignment.setStatus("ENDED");
        assignment.setEndDate(endDate != null ? endDate : LocalDate.now());
        BusAssignment saved = busAssignmentRepository.save(assignment);
        return toAssignmentDto(saved);
    }

    public void cancelAssignment(Long id) {
        BusAssignment assignment = busAssignmentRepository.findById(id)
                .filter(a -> a.getIsDeleted() == 0)
                .orElseThrow(() -> new ResourceNotFoundException("រកមិនឃើញការចាត់ចែងរថយន្ត ID: " + id));

        assignment.setStatus("CANCELLED");
        assignment.setEndDate(LocalDate.now());
        busAssignmentRepository.save(assignment);
    }

    // ==========================================
    // MAPPERS
    // ==========================================
    public BusRouteDto toRouteDto(BusRoute r) {
        BusRouteDto dto = new BusRouteDto();
        dto.setId(r.getId());
        dto.setName(r.getName());
        dto.setVehiclePlate(r.getVehiclePlate());
        if (r.getDriver() != null) {
            dto.setDriverStaffId(r.getDriver().getId());
            dto.setDriverNameKm(r.getDriver().getNameKm());
            dto.setDriverPhone(r.getDriver().getPhone());
        }
        dto.setCapacity(r.getCapacity());

        int activeAssigned = (int) busAssignmentRepository.countByRouteIdAndStatusAndIsDeleted(r.getId(), "ACTIVE", 0);
        dto.setAssignedCount(activeAssigned);
        dto.setRemainingSeats(Math.max(0, r.getCapacity() - activeAssigned));

        dto.setMonthlyFee(r.getMonthlyFee());
        dto.setIsActive(r.getIsActive());

        if (r.getStops() != null) {
            dto.setStops(r.getStops().stream().filter(s -> s.getIsDeleted() == 0).map(this::toStopDto).collect(Collectors.toList()));
        }
        return dto;
    }

    public BusStopDto toStopDto(BusStop s) {
        BusStopDto dto = new BusStopDto();
        dto.setId(s.getId());
        dto.setRouteId(s.getRoute() != null ? s.getRoute().getId() : null);
        dto.setName(s.getName());
        dto.setSortOrder(s.getSortOrder());
        dto.setPickupTime(s.getPickupTime());
        dto.setDropoffTime(s.getDropoffTime());
        return dto;
    }

    public BusAssignmentDto toAssignmentDto(BusAssignment a) {
        BusAssignmentDto dto = new BusAssignmentDto();
        dto.setId(a.getId());
        if (a.getStudent() != null) {
            dto.setStudentId(a.getStudent().getId());
            dto.setStudentCode(a.getStudent().getCode());
            dto.setStudentNameKm(a.getStudent().getNameKm());
            dto.setStudentNameEn(a.getStudent().getNameEn());
        }
        if (a.getRoute() != null) {
            dto.setRouteId(a.getRoute().getId());
            dto.setRouteName(a.getRoute().getName());
            dto.setVehiclePlate(a.getRoute().getVehiclePlate());
            dto.setMonthlyFee(a.getRoute().getMonthlyFee());
        }
        if (a.getStop() != null) {
            dto.setStopId(a.getStop().getId());
            dto.setStopName(a.getStop().getName());
            dto.setPickupTime(a.getStop().getPickupTime());
            dto.setDropoffTime(a.getStop().getDropoffTime());
        }
        dto.setStartDate(a.getStartDate());
        dto.setEndDate(a.getEndDate());
        dto.setStatus(a.getStatus());
        return dto;
    }
}
