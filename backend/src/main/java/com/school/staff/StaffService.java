package com.school.staff;

import com.school.common.audit.AuditLogService;
import com.school.common.dto.PageResponse;
import com.school.common.exception.BadRequestException;
import com.school.common.exception.ResourceNotFoundException;
import com.school.common.file.FileStorageService;
import com.school.institution.branch.Branch;
import com.school.institution.branch.BranchRepository;
import com.school.user.Role;
import com.school.user.RoleRepository;
import com.school.user.SysUser;
import com.school.user.SysUserRepository;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

/**
 * សេវាកម្មគ្រប់គ្រងបុគ្គលិក និងគ្រូបង្រៀន (Staff & Teacher Service)
 */
@Service
public class StaffService {

    private final StaffRepository staffRepository;
    private final StaffContractRepository staffContractRepository;
    private final StaffEducationRepository staffEducationRepository;
    private final StaffExperienceRepository staffExperienceRepository;
    private final StaffDocumentRepository staffDocumentRepository;
    private final BranchRepository branchRepository;
    private final SysUserRepository sysUserRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    private final FileStorageService fileStorageService;
    private final AuditLogService auditLogService;

    public StaffService(
            StaffRepository staffRepository,
            StaffContractRepository staffContractRepository,
            StaffEducationRepository staffEducationRepository,
            StaffExperienceRepository staffExperienceRepository,
            StaffDocumentRepository staffDocumentRepository,
            BranchRepository branchRepository,
            SysUserRepository sysUserRepository,
            RoleRepository roleRepository,
            PasswordEncoder passwordEncoder,
            FileStorageService fileStorageService,
            AuditLogService auditLogService
    ) {
        this.staffRepository = staffRepository;
        this.staffContractRepository = staffContractRepository;
        this.staffEducationRepository = staffEducationRepository;
        this.staffExperienceRepository = staffExperienceRepository;
        this.staffDocumentRepository = staffDocumentRepository;
        this.branchRepository = branchRepository;
        this.sysUserRepository = sysUserRepository;
        this.roleRepository = roleRepository;
        this.passwordEncoder = passwordEncoder;
        this.fileStorageService = fileStorageService;
        this.auditLogService = auditLogService;
    }

    /**
     * ស្វែងរក និងទាញយកបញ្ជីបុគ្គលិកជាមួយ Pagination
     */
    @Transactional(readOnly = true)
    public PageResponse<StaffDto> searchStaff(
            String keyword,
            String position,
            String department,
            Long branchId,
            String status,
            int page,
            int size,
            String sortBy,
            String sortDir
    ) {
        Sort.Direction direction = "desc".equalsIgnoreCase(sortDir) ? Sort.Direction.DESC : Sort.Direction.ASC;
        String sortProperty = (sortBy == null || sortBy.trim().isEmpty()) ? "id" : sortBy;
        Pageable pageable = PageRequest.of(page, size, Sort.by(direction, sortProperty));

        Page<Staff> staffPage = staffRepository.searchStaff(keyword, position, department, branchId, status, pageable);

        Map<Long, String> branchNames = branchRepository.findAll().stream()
                .collect(Collectors.toMap(Branch::getId, Branch::getNameKm, (a, b) -> a));

        Map<Long, String> userNames = sysUserRepository.findAll().stream()
                .collect(Collectors.toMap(SysUser::getId, SysUser::getUsername, (a, b) -> a));

        List<StaffDto> dtoList = staffPage.getContent().stream()
                .map(s -> StaffDto.fromEntity(
                        s,
                        branchNames.get(s.getBranchId()),
                        s.getSysUserId() != null ? userNames.get(s.getSysUserId()) : null
                ))
                .toList();

        return PageResponse.of(dtoList, staffPage);
    }

    /**
     * ទាញយកប្រវត្តិរូបលម្អិតរបស់បុគ្គលិក (Staff Full Profile)
     */
    @Transactional(readOnly = true)
    public StaffDetailDto getStaffDetail(Long id) {
        Staff staff = findStaffOrThrow(id);

        String branchName = branchRepository.findByIdAndIsDeleted(staff.getBranchId(), 0)
                .map(Branch::getNameKm)
                .orElse(null);

        String sysUsername = null;
        String sysUserRole = null;
        if (staff.getSysUserId() != null) {
            Optional<SysUser> userOpt = sysUserRepository.findById(staff.getSysUserId());
            if (userOpt.isPresent()) {
                SysUser user = userOpt.get();
                sysUsername = user.getUsername();
                sysUserRole = user.getRoles().stream()
                        .findFirst()
                        .map(Role::getNameKh)
                        .orElse(null);
            }
        }

        List<StaffContractDto> contracts = staffContractRepository.findAllByStaffIdAndIsDeletedOrderByStartDateDesc(id, 0).stream()
                .map(StaffContractDto::fromEntity)
                .toList();

        List<StaffEducationDto> educations = staffEducationRepository.findAllByStaffIdAndIsDeletedOrderByGraduatedYearDesc(id, 0).stream()
                .map(StaffEducationDto::fromEntity)
                .toList();

        List<StaffExperienceDto> experiences = staffExperienceRepository.findAllByStaffIdAndIsDeletedOrderByStartDateDesc(id, 0).stream()
                .map(StaffExperienceDto::fromEntity)
                .toList();

        List<StaffDocumentDto> documents = staffDocumentRepository.findAllByStaffIdAndIsDeletedOrderByIdDesc(id, 0).stream()
                .map(StaffDocumentDto::fromEntity)
                .toList();

        return StaffDetailDto.fromEntity(
                staff,
                branchName,
                sysUsername,
                sysUserRole,
                contracts,
                educations,
                experiences,
                documents
        );
    }

    /**
     * បង្កើតបុគ្គលិកថ្មី (បង្កើតកូដស្វ័យប្រវត្ត ប្រសិនបើមិនបានបញ្ជាក់)
     */
    @Transactional
    public StaffDto createStaff(CreateStaffRequest request, String performedBy, String clientIp) {
        String code = request.code();
        if (code == null || code.trim().isEmpty()) {
            code = generateStaffCode();
        } else {
            code = code.trim().toUpperCase();
            if (staffRepository.existsByCodeIgnoreCaseAndIsDeleted(code, 0)) {
                throw new BadRequestException("កូដបុគ្គលិក '" + code + "' នេះមានរួចហើយក្នុងប្រព័ន្ធ");
            }
        }

        String phone = request.phone().trim();
        if (staffRepository.existsByPhoneAndIsDeleted(phone, 0)) {
            throw new BadRequestException("លេខទូរស័ព្ទ '" + phone + "' នេះមានរួចហើយក្នុងប្រព័ន្ធ");
        }

        Long branchId = request.branchId() != null ? request.branchId() : 1L;
        branchRepository.findByIdAndIsDeleted(branchId, 0)
                .orElseThrow(() -> new BadRequestException("រកមិនឃើញសាខាដែលមានលេខសម្គាល់ " + branchId + " ឡើយ"));

        Staff staff = new Staff();
        staff.setCode(code);
        staff.setNameKm(request.nameKm().trim());
        staff.setNameEn(request.nameEn() != null ? request.nameEn().trim() : null);
        staff.setGender(request.gender().trim().toUpperCase());
        staff.setDob(request.dob());
        staff.setPhone(phone);
        staff.setEmail(request.email() != null ? request.email().trim() : null);
        staff.setPosition(request.position().trim());
        staff.setDepartment(request.department() != null ? request.department().trim() : null);
        staff.setHireDate(request.hireDate());
        staff.setStatus("ACTIVE");
        staff.setBranchId(branchId);
        staff.setCreatedBy(performedBy);
        staff.setUpdatedBy(performedBy);

        Staff saved = staffRepository.save(staff);

        auditLogService.record(
                "CREATE_STAFF",
                "STAFF",
                String.valueOf(saved.getId()),
                "បានបង្កើតបុគ្គលិកថ្មី៖ " + saved.getNameKm() + " (" + saved.getCode() + ")",
                null,
                "Code: " + saved.getCode() + ", Name: " + saved.getNameKm() + ", Position: " + saved.getPosition(),
                performedBy,
                clientIp,
                saved.getBranchId()
        );

        String branchName = branchRepository.findByIdAndIsDeleted(saved.getBranchId(), 0).map(Branch::getNameKm).orElse(null);
        return StaffDto.fromEntity(saved, branchName, null);
    }

    /**
     * កែប្រែព័ត៌មានបុគ្គលិក
     */
    @Transactional
    public StaffDto updateStaff(Long id, UpdateStaffRequest request, String performedBy, String clientIp) {
        Staff staff = findStaffOrThrow(id);
        String phone = request.phone().trim();

        if (staffRepository.existsByPhoneAndIdNotAndIsDeleted(phone, id, 0)) {
            throw new BadRequestException("លេខទូរស័ព្ទ '" + phone + "' នេះមានរួចហើយក្នុងប្រព័ន្ធ");
        }

        Long branchId = request.branchId() != null ? request.branchId() : staff.getBranchId();
        branchRepository.findByIdAndIsDeleted(branchId, 0)
                .orElseThrow(() -> new BadRequestException("រកមិនឃើញសាខាដែលមានលេខសម្គាល់ " + branchId + " ឡើយ"));

        String oldDetails = "Name: " + staff.getNameKm() + ", Phone: " + staff.getPhone() + ", Status: " + staff.getStatus();

        staff.setNameKm(request.nameKm().trim());
        staff.setNameEn(request.nameEn() != null ? request.nameEn().trim() : null);
        staff.setGender(request.gender().trim().toUpperCase());
        staff.setDob(request.dob());
        staff.setPhone(phone);
        staff.setEmail(request.email() != null ? request.email().trim() : null);
        staff.setPosition(request.position().trim());
        staff.setDepartment(request.department() != null ? request.department().trim() : null);
        staff.setHireDate(request.hireDate());
        staff.setStatus(request.status().trim().toUpperCase());
        staff.setBranchId(branchId);
        staff.setUpdatedBy(performedBy);

        Staff saved = staffRepository.save(staff);
        String newDetails = "Name: " + saved.getNameKm() + ", Phone: " + saved.getPhone() + ", Status: " + saved.getStatus();

        auditLogService.record(
                "UPDATE_STAFF",
                "STAFF",
                String.valueOf(saved.getId()),
                "បានកែប្រែព័ត៌មានបុគ្គលិក៖ " + saved.getNameKm(),
                oldDetails,
                newDetails,
                performedBy,
                clientIp,
                saved.getBranchId()
        );

        String branchName = branchRepository.findByIdAndIsDeleted(saved.getBranchId(), 0).map(Branch::getNameKm).orElse(null);
        String sysUsername = staff.getSysUserId() != null ? sysUserRepository.findById(staff.getSysUserId()).map(SysUser::getUsername).orElse(null) : null;
        return StaffDto.fromEntity(saved, branchName, sysUsername);
    }

    /**
     * លុបបុគ្គលិក (Soft Delete)
     */
    @Transactional
    public void deleteStaff(Long id, String performedBy, String clientIp) {
        Staff staff = findStaffOrThrow(id);

        staff.setIsDeleted(1);
        staff.setUpdatedBy(performedBy);
        staffRepository.save(staff);

        // បិទដំណើរការគណនី SYS_USER ប្រសិនបើមាន
        if (staff.getSysUserId() != null) {
            sysUserRepository.findById(staff.getSysUserId()).ifPresent(u -> {
                u.setIsActive(0);
                u.setUpdatedBy(performedBy);
                sysUserRepository.save(u);
            });
        }

        auditLogService.record(
                "DELETE_STAFF",
                "STAFF",
                String.valueOf(staff.getId()),
                "បានលុបបុគ្គលិក៖ " + staff.getNameKm() + " (" + staff.getCode() + ")",
                "Code: " + staff.getCode() + ", Name: " + staff.getNameKm(),
                "DELETED",
                performedBy,
                clientIp,
                staff.getBranchId()
        );
    }

    /**
     * ផ្ទុកឡើងរូបថតបុគ្គលិក (Staff Photo Upload)
     */
    @Transactional
    public StaffDto uploadPhoto(Long id, MultipartFile file, String performedBy, String clientIp) {
        Staff staff = findStaffOrThrow(id);
        String fileUrl = fileStorageService.storeImage(file, "staff", "photo");

        String oldPhoto = staff.getPhoto();
        staff.setPhoto(fileUrl);
        staff.setUpdatedBy(performedBy);
        Staff saved = staffRepository.save(staff);

        // Update photo on SYS_USER if linked
        if (saved.getSysUserId() != null) {
            sysUserRepository.findById(saved.getSysUserId()).ifPresent(u -> {
                u.setAvatarUrl(fileUrl);
                u.setUpdatedBy(performedBy);
                sysUserRepository.save(u);
            });
        }

        auditLogService.record(
                "UPLOAD_PHOTO",
                "STAFF",
                String.valueOf(saved.getId()),
                "បានផ្លាស់ប្តូររូបថតបុគ្គលិក៖ " + saved.getNameKm(),
                oldPhoto,
                fileUrl,
                performedBy,
                clientIp,
                saved.getBranchId()
        );

        String branchName = branchRepository.findByIdAndIsDeleted(saved.getBranchId(), 0).map(Branch::getNameKm).orElse(null);
        String sysUsername = saved.getSysUserId() != null ? sysUserRepository.findById(saved.getSysUserId()).map(SysUser::getUsername).orElse(null) : null;
        return StaffDto.fromEntity(saved, branchName, sysUsername);
    }

    /**
     * បង្កើតគណនីចូលប្រព័ន្ធ (SYS_USER) ជូនបុគ្គលិក
     * វិធាន៖ បង្កើតគណនី SYS_USER ភ្ជាប់តួនាទីដែលត្រូវគ្នា (ឧទាហរណ៍ TEACHER)
     */
    @Transactional
    public StaffDto createLoginAccount(Long staffId, CreateStaffAccountRequest request, String performedBy, String clientIp) {
        Staff staff = findStaffOrThrow(staffId);

        if (staff.getSysUserId() != null) {
            throw new BadRequestException("បុគ្គលិកនេះមានគណនីចូលប្រព័ន្ធរួចរាល់ហើយ");
        }

        String username = request.username().trim().toLowerCase();
        if (sysUserRepository.existsByUsernameAndIsDeleted(username, 0)) {
            throw new BadRequestException("ឈ្មោះគណនី '" + username + "' នេះមានរួចហើយក្នុងប្រព័ន្ធ");
        }

        Role role = roleRepository.findByCode(request.roleCode().trim())
                .orElseThrow(() -> new BadRequestException("រកមិនឃើញតួនាទី '" + request.roleCode() + "' ឡើយ"));

        SysUser user = new SysUser();
        user.setUsername(username);
        user.setPasswordHash(passwordEncoder.encode(request.password()));
        user.setFullNameKh(staff.getNameKm());
        user.setFullNameEn(staff.getNameEn());
        user.setEmail(staff.getEmail());
        user.setPhoneNumber(staff.getPhone());
        user.setAvatarUrl(staff.getPhoto());
        user.setBranchId(staff.getBranchId());
        user.setIsActive(1);
        user.setIsLocked(0);
        user.setRoles(Set.of(role));
        user.setCreatedBy(performedBy);
        user.setUpdatedBy(performedBy);

        SysUser savedUser = sysUserRepository.save(user);

        staff.setSysUserId(savedUser.getId());
        staff.setUpdatedBy(performedBy);
        Staff savedStaff = staffRepository.save(staff);

        auditLogService.record(
                "CREATE_STAFF_ACCOUNT",
                "STAFF",
                String.valueOf(savedStaff.getId()),
                "បានបង្កើតគណនីចូលប្រព័ន្ធ (" + savedUser.getUsername() + ") ជាមួយតួនាទី " + role.getNameKh() + " ជូន " + savedStaff.getNameKm(),
                null,
                "Username: " + savedUser.getUsername() + ", Role: " + role.getCode(),
                performedBy,
                clientIp,
                savedStaff.getBranchId()
        );

        String branchName = branchRepository.findByIdAndIsDeleted(savedStaff.getBranchId(), 0).map(Branch::getNameKm).orElse(null);
        return StaffDto.fromEntity(savedStaff, branchName, savedUser.getUsername());
    }

    // =========================================================================
    // ផ្នែកកិច្ចសន្យាការងារ (CONTRACT MANAGEMENT)
    // =========================================================================

    @Transactional
    public StaffContractDto addContract(Long staffId, CreateStaffContractRequest request, String performedBy, String clientIp) {
        Staff staff = findStaffOrThrow(staffId);

        if (request.endDate() != null && request.startDate().isAfter(request.endDate())) {
            throw new BadRequestException("កាលបរិច្ឆេទចាប់ផ្តើមកិច្ចសន្យាមិនអាចក្រោយកាលបរិច្ឆេទបញ្ចប់បានឡើយ");
        }

        String contractStatus = request.status() != null ? request.status() : "ACTIVE";
        LocalDate today = LocalDate.now();

        // វិធាន៖ ប្រសិនកាលបរិច្ឆេទបញ្ចប់កន្លងផុត ឬកិច្ចសន្យាត្រូវបានបញ្ចប់
        if (request.endDate() != null && request.endDate().isBefore(today)) {
            contractStatus = "EXPIRED";
        }

        StaffContract contract = new StaffContract();
        contract.setStaff(staff);
        contract.setContractType(request.contractType());
        contract.setStartDate(request.startDate());
        contract.setEndDate(request.endDate());
        contract.setSalary(request.salary());
        contract.setCurrency(request.currency().toUpperCase());
        contract.setStatus(contractStatus);
        contract.setCreatedBy(performedBy);
        contract.setUpdatedBy(performedBy);

        StaffContract saved = staffContractRepository.save(contract);

        // ត្រួតពិនិត្យ និងកែប្រែស្ថានភាពបុគ្គលិកតាមវិធាន Ended contract sets status inactive
        updateStaffStatusBasedOnContracts(staff);

        auditLogService.record(
                "CREATE_CONTRACT",
                "STAFF_CONTRACT",
                String.valueOf(saved.getId()),
                "បានបង្កើតកិច្ចសន្យាថ្មី (" + saved.getContractType() + ") ជូន " + staff.getNameKm(),
                null,
                "Type: " + saved.getContractType() + ", Salary: " + saved.getSalary() + " " + saved.getCurrency(),
                performedBy,
                clientIp,
                staff.getBranchId()
        );

        return StaffContractDto.fromEntity(saved);
    }

    /**
     * ត្រួតពិនិត្យ និងធ្វើបច្ចុប្បន្នភាពស្ថានភាពបុគ្គលិកផ្អែកលើកិច្ចសន្យា
     * វិធាន៖ ប្រសិនបើកិច្ចសន្យាបានផុតកំណត់ទាំងអស់ ស្ថានភាពបុគ្គលិកត្រូវកំណត់ជា INACTIVE
     */
    private void updateStaffStatusBasedOnContracts(Staff staff) {
        List<StaffContract> contracts = staffContractRepository.findAllByStaffIdAndIsDeletedOrderByStartDateDesc(staff.getId(), 0);
        LocalDate today = LocalDate.now();

        boolean hasActiveContract = false;
        for (StaffContract c : contracts) {
            boolean isExpired = (c.getEndDate() != null && c.getEndDate().isBefore(today)) || "EXPIRED".equalsIgnoreCase(c.getStatus()) || "TERMINATED".equalsIgnoreCase(c.getStatus());
            if (!isExpired && "ACTIVE".equalsIgnoreCase(c.getStatus())) {
                hasActiveContract = true;
                break;
            }
        }

        if (!hasActiveContract && !contracts.isEmpty()) {
            staff.setStatus("INACTIVE");
            staffRepository.save(staff);
        }
    }

    // =========================================================================
    // ផ្នែកកម្រិតវប្បធម៌ & បទពិសោធន៍ & ឯកសារ
    // =========================================================================

    @Transactional
    public StaffEducationDto addEducation(Long staffId, CreateStaffEducationRequest request, String performedBy, String clientIp) {
        Staff staff = findStaffOrThrow(staffId);

        StaffEducation edu = new StaffEducation();
        edu.setStaff(staff);
        edu.setDegree(request.degree().trim());
        edu.setInstitution(request.institution().trim());
        edu.setMajor(request.major() != null ? request.major().trim() : null);
        edu.setGraduatedYear(request.graduatedYear());
        edu.setCreatedBy(performedBy);
        edu.setUpdatedBy(performedBy);

        StaffEducation saved = staffEducationRepository.save(edu);
        return StaffEducationDto.fromEntity(saved);
    }

    @Transactional
    public void deleteEducation(Long staffId, Long educationId, String performedBy, String clientIp) {
        findStaffOrThrow(staffId);
        StaffEducation edu = staffEducationRepository.findByIdAndIsDeleted(educationId, 0)
                .orElseThrow(() -> new ResourceNotFoundException("រកមិនឃើញកម្រិតវប្បធម៌នេះឡើយ"));

        edu.setIsDeleted(1);
        edu.setUpdatedBy(performedBy);
        staffEducationRepository.save(edu);
    }

    @Transactional
    public StaffExperienceDto addExperience(Long staffId, CreateStaffExperienceRequest request, String performedBy, String clientIp) {
        Staff staff = findStaffOrThrow(staffId);

        StaffExperience exp = new StaffExperience();
        exp.setStaff(staff);
        exp.setInstitutionName(request.institutionName().trim());
        exp.setPosition(request.position().trim());
        exp.setStartDate(request.startDate());
        exp.setEndDate(request.endDate());
        exp.setDescription(request.description() != null ? request.description().trim() : null);
        exp.setCreatedBy(performedBy);
        exp.setUpdatedBy(performedBy);

        StaffExperience saved = staffExperienceRepository.save(exp);
        return StaffExperienceDto.fromEntity(saved);
    }

    @Transactional
    public void deleteExperience(Long staffId, Long experienceId, String performedBy, String clientIp) {
        findStaffOrThrow(staffId);
        StaffExperience exp = staffExperienceRepository.findByIdAndIsDeleted(experienceId, 0)
                .orElseThrow(() -> new ResourceNotFoundException("រកមិនឃើញបទពិសោធន៍ការងារនេះឡើយ"));

        exp.setIsDeleted(1);
        exp.setUpdatedBy(performedBy);
        staffExperienceRepository.save(exp);
    }

    @Transactional
    public StaffDocumentDto uploadDocument(Long staffId, String documentName, MultipartFile file, String performedBy, String clientIp) {
        Staff staff = findStaffOrThrow(staffId);
        String fileUrl = fileStorageService.storeImage(file, "staff/docs", "doc");

        StaffDocument doc = new StaffDocument();
        doc.setStaff(staff);
        doc.setDocumentName(documentName != null && !documentName.trim().isEmpty() ? documentName.trim() : file.getOriginalFilename());
        doc.setFileUrl(fileUrl);
        doc.setFileType(file.getContentType());
        doc.setFileSize(file.getSize());
        doc.setCreatedBy(performedBy);
        doc.setUpdatedBy(performedBy);

        StaffDocument saved = staffDocumentRepository.save(doc);
        return StaffDocumentDto.fromEntity(saved);
    }

    @Transactional
    public void deleteDocument(Long staffId, Long documentId, String performedBy, String clientIp) {
        findStaffOrThrow(staffId);
        StaffDocument doc = staffDocumentRepository.findByIdAndIsDeleted(documentId, 0)
                .orElseThrow(() -> new ResourceNotFoundException("រកមិនឃើញឯកសារភ្ជាប់នេះឡើយ"));

        doc.setIsDeleted(1);
        doc.setUpdatedBy(performedBy);
        staffDocumentRepository.save(doc);
    }

    // =========================================================================
    // EXCEL IMPORT & EXPORT (APACHE POI)
    // =========================================================================

    /**
     * Export បញ្ជីបុគ្គលិកជាឯកសារ Excel (.xlsx)
     */
    @Transactional(readOnly = true)
    public byte[] exportStaffToExcel(String keyword, String position, String department, Long branchId, String status) {
        List<Staff> staffList = staffRepository.findStaffForExport(keyword, position, department, branchId, status);
        Map<Long, String> branchNames = branchRepository.findAll().stream()
                .collect(Collectors.toMap(Branch::getId, Branch::getNameKm, (a, b) -> a));

        try (Workbook workbook = new XSSFWorkbook(); ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            Sheet sheet = workbook.createSheet("បញ្ជីបុគ្គលិក និងគ្រូ");

            // Header Style
            Font headerFont = workbook.createFont();
            headerFont.setBold(true);
            headerFont.setColor(IndexedColors.WHITE.getIndex());

            CellStyle headerStyle = workbook.createCellStyle();
            headerStyle.setFont(headerFont);
            headerStyle.setFillForegroundColor(IndexedColors.ROYAL_BLUE.getIndex());
            headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
            headerStyle.setAlignment(HorizontalAlignment.CENTER);
            headerStyle.setVerticalAlignment(VerticalAlignment.CENTER);

            String[] columns = {
                    "ល.រ", "កូដបុគ្គលិក", "ឈ្មោះជាភាសាខ្មែរ", "ឈ្មោះជាឡាតាំង", "ភេទ",
                    "ថ្ងៃខែឆ្នាំកំណើត", "លេខទូរស័ព្ទ", "អ៊ីមែល", "មុខតំណែង",
                    "ដេប៉ាតឺម៉ង់/ផ្នែក", "ថ្ងៃចូលធ្វើការ", "ស្ថានភាព", "សាខា"
            };

            Row headerRow = sheet.createRow(0);
            headerRow.setHeightInPoints(26);
            for (int i = 0; i < columns.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(columns[i]);
                cell.setCellStyle(headerStyle);
            }

            // Data Rows
            int rowIdx = 1;
            DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");

            for (Staff staff : staffList) {
                Row row = sheet.createRow(rowIdx++);

                row.createCell(0).setCellValue(rowIdx - 1);
                row.createCell(1).setCellValue(staff.getCode());
                row.createCell(2).setCellValue(staff.getNameKm());
                row.createCell(3).setCellValue(staff.getNameEn() != null ? staff.getNameEn() : "");
                row.createCell(4).setCellValue("MALE".equalsIgnoreCase(staff.getGender()) ? "ប្រុស" : "ស្រី");
                row.createCell(5).setCellValue(staff.getDob() != null ? staff.getDob().format(dateFormatter) : "");
                row.createCell(6).setCellValue(staff.getPhone());
                row.createCell(7).setCellValue(staff.getEmail() != null ? staff.getEmail() : "");
                row.createCell(8).setCellValue(staff.getPosition());
                row.createCell(9).setCellValue(staff.getDepartment() != null ? staff.getDepartment() : "");
                row.createCell(10).setCellValue(staff.getHireDate() != null ? staff.getHireDate().format(dateFormatter) : "");
                row.createCell(11).setCellValue(staff.getStatus());
                row.createCell(12).setCellValue(branchNames.getOrDefault(staff.getBranchId(), "ទីស្នាក់ការកណ្តាល"));
            }

            for (int i = 0; i < columns.length; i++) {
                sheet.autoSizeColumn(i);
            }

            workbook.write(out);
            return out.toByteArray();
        } catch (IOException e) {
            throw new RuntimeException("មានបញ្ហាក្នុងការទាញយកទិន្នន័យជា Excel", e);
        }
    }

    /**
     * Import បុគ្គលិកពីឯកសារ Excel (.xlsx)
     */
    @Transactional
    public Map<String, Object> importStaffFromExcel(MultipartFile file, String performedBy, String clientIp) {
        if (file.isEmpty()) {
            throw new BadRequestException("សូមជ្រើសរើសឯកសារ Excel ដែលត្រឹមត្រូវ");
        }

        int importedCount = 0;
        int skippedCount = 0;
        List<String> errors = new ArrayList<>();

        try (InputStream is = file.getInputStream(); Workbook workbook = WorkbookFactory.create(is)) {
            Sheet sheet = workbook.getSheetAt(0);
            Iterator<Row> rows = sheet.iterator();

            // Skip header row
            if (rows.hasNext()) {
                rows.next();
            }

            int rowNumber = 1;
            while (rows.hasNext()) {
                rowNumber++;
                Row row = rows.next();
                if (row == null || isRowEmpty(row)) {
                    continue;
                }

                try {
                    String code = getCellValueAsString(row.getCell(1));
                    String nameKm = getCellValueAsString(row.getCell(2));
                    String nameEn = getCellValueAsString(row.getCell(3));
                    String genderStr = getCellValueAsString(row.getCell(4));
                    String phone = getCellValueAsString(row.getCell(6));
                    String email = getCellValueAsString(row.getCell(7));
                    String position = getCellValueAsString(row.getCell(8));
                    String department = getCellValueAsString(row.getCell(9));

                    if (nameKm.isEmpty()) {
                        errors.add("ជួរទី " + rowNumber + "៖ ខ្វះឈ្មោះខ្មែរ");
                        skippedCount++;
                        continue;
                    }

                    if (phone.isEmpty()) {
                        errors.add("ជួរទី " + rowNumber + "៖ ខ្វះលេខទូរស័ព្ទ");
                        skippedCount++;
                        continue;
                    }

                    if (staffRepository.existsByPhoneAndIsDeleted(phone, 0)) {
                        errors.add("ជួរទី " + rowNumber + "៖ លេខទូរស័ព្ទ '" + phone + "' មានក្នុងប្រព័ន្ធរួចហើយ");
                        skippedCount++;
                        continue;
                    }

                    if (code.isEmpty()) {
                        code = generateStaffCode();
                    } else if (staffRepository.existsByCodeIgnoreCaseAndIsDeleted(code, 0)) {
                        code = generateStaffCode(); // Fallback to unique auto code
                    }

                    String gender = "MALE";
                    if (genderStr.contains("ស្រី") || genderStr.equalsIgnoreCase("FEMALE") || genderStr.equalsIgnoreCase("F")) {
                        gender = "FEMALE";
                    }

                    Staff staff = new Staff();
                    staff.setCode(code);
                    staff.setNameKm(nameKm);
                    staff.setNameEn(!nameEn.isEmpty() ? nameEn : null);
                    staff.setGender(gender);
                    staff.setPhone(phone);
                    staff.setEmail(!email.isEmpty() ? email : null);
                    staff.setPosition(!position.isEmpty() ? position : "TEACHER");
                    staff.setDepartment(!department.isEmpty() ? department : null);
                    staff.setHireDate(LocalDate.now());
                    staff.setStatus("ACTIVE");
                    staff.setBranchId(1L);
                    staff.setCreatedBy(performedBy);
                    staff.setUpdatedBy(performedBy);

                    staffRepository.save(staff);
                    importedCount++;
                } catch (Exception e) {
                    errors.add("ជួរទី " + rowNumber + "៖ បរាជ័យដោយសារកំហុសទិន្នន័យ");
                    skippedCount++;
                }
            }

            auditLogService.record(
                    "IMPORT_EXCEL_STAFF",
                    "STAFF",
                    "BULK",
                    "បាននាំចូលបុគ្គលិកតាម Excel ចំនួន " + importedCount + " នាក់ (រំលង " + skippedCount + " ជួរ)",
                    null,
                    "Imported: " + importedCount,
                    performedBy,
                    clientIp,
                    1L
            );

            Map<String, Object> result = new HashMap<>();
            result.put("importedCount", importedCount);
            result.put("skippedCount", skippedCount);
            result.put("errors", errors);
            return result;
        } catch (Exception e) {
            throw new BadRequestException("មិនអាចអានឯកសារ Excel បានឡើយ៖ " + e.getMessage());
        }
    }

    /**
     * បង្កើតគំរូឯកសារ Excel សម្រាប់ Import
     */
    public byte[] generateImportTemplate() {
        try (Workbook workbook = new XSSFWorkbook(); ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            Sheet sheet = workbook.createSheet("គំរូនាំចូលបុគ្គលិក");

            Font headerFont = workbook.createFont();
            headerFont.setBold(true);
            headerFont.setColor(IndexedColors.WHITE.getIndex());

            CellStyle headerStyle = workbook.createCellStyle();
            headerStyle.setFont(headerFont);
            headerStyle.setFillForegroundColor(IndexedColors.TEAL.getIndex());
            headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);

            String[] columns = {
                    "ល.រ", "កូដបុគ្គលិក (ទុកទទេបើចង់ឱ្យ Auto)", "ឈ្មោះជាភាសាខ្មែរ (*)", "ឈ្មោះជាឡាតាំង",
                    "ភេទ (ប្រុស/ស្រី)", "ថ្ងៃខែឆ្នាំកំណើត", "លេខទូរស័ព្ទ (*)", "អ៊ីមែល",
                    "មុខតំណែង (*)", "ដេប៉ាតឺម៉ង់/ផ្នែក", "ថ្ងៃចូលធ្វើការ", "ស្ថានភាព", "សាខា"
            };

            Row headerRow = sheet.createRow(0);
            for (int i = 0; i < columns.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(columns[i]);
                cell.setCellStyle(headerStyle);
            }

            // Sample Row
            Row sampleRow = sheet.createRow(1);
            sampleRow.createCell(0).setCellValue(1);
            sampleRow.createCell(1).setCellValue("STF-2026-0002");
            sampleRow.createCell(2).setCellValue("ចាន់ វិចិត្រ");
            sampleRow.createCell(3).setCellValue("Chan Vicheth");
            sampleRow.createCell(4).setCellValue("ប្រុស");
            sampleRow.createCell(5).setCellValue("15/08/1992");
            sampleRow.createCell(6).setCellValue("012888777");
            sampleRow.createCell(7).setCellValue("vicheth@school.edu.kh");
            sampleRow.createCell(8).setCellValue("TEACHER");
            sampleRow.createCell(9).setCellValue("បឋមសិក្សា");
            sampleRow.createCell(10).setCellValue("01/02/2025");
            sampleRow.createCell(11).setCellValue("ACTIVE");
            sampleRow.createCell(12).setCellValue("សាខាទី ១ - ទីស្នាក់ការកណ្តាល");

            for (int i = 0; i < columns.length; i++) {
                sheet.autoSizeColumn(i);
            }

            workbook.write(out);
            return out.toByteArray();
        } catch (IOException e) {
            throw new RuntimeException("មិនអាចបង្កើតគំរូ Excel បានឡើយ", e);
        }
    }

    private boolean isRowEmpty(Row row) {
        for (int c = row.getFirstCellNum(); c < row.getLastCellNum(); c++) {
            Cell cell = row.getCell(c);
            if (cell != null && cell.getCellType() != CellType.BLANK) {
                return false;
            }
        }
        return true;
    }

    private String getCellValueAsString(Cell cell) {
        if (cell == null) return "";
        return switch (cell.getCellType()) {
            case STRING -> cell.getStringCellValue().trim();
            case NUMERIC -> {
                if (DateUtil.isCellDateFormatted(cell)) {
                    yield cell.getLocalDateTimeCellValue().toLocalDate().format(DateTimeFormatter.ofPattern("dd/MM/yyyy"));
                }
                yield String.valueOf((long) cell.getNumericCellValue());
            }
            case BOOLEAN -> String.valueOf(cell.getBooleanCellValue());
            default -> "";
        };
    }

    /**
     * បង្កើតកូដសម្គាល់បុគ្គលិកដោយស្វ័យប្រវត្តិ (STF-YYYY-XXXX)
     */
    private synchronized String generateStaffCode() {
        int currentYear = LocalDate.now().getYear();
        String yearPrefix = String.valueOf(currentYear);
        String maxCode = staffRepository.findMaxCodeForYearPrefix(yearPrefix);

        int nextSequence = 1;
        if (maxCode != null && maxCode.startsWith("STF-" + yearPrefix + "-")) {
            try {
                String seqStr = maxCode.substring(("STF-" + yearPrefix + "-").length());
                nextSequence = Integer.parseInt(seqStr) + 1;
            } catch (NumberFormatException ignored) {}
        }

        return String.format("STF-%s-%04d", yearPrefix, nextSequence);
    }

    private Staff findStaffOrThrow(Long id) {
        return staffRepository.findByIdAndIsDeleted(id, 0)
                .orElseThrow(() -> new ResourceNotFoundException("រកមិនឃើញបុគ្គលិកដែលមានលេខសម្គាល់ " + id + " ឡើយ"));
    }
}
