package com.school.student;

import com.school.common.audit.AuditLogService;
import com.school.classroom.schoolclass.SchoolClass;
import com.school.classroom.schoolclass.SchoolClassRepository;
import com.school.common.exception.BadRequestException;
import com.school.common.exception.ResourceNotFoundException;
import com.school.institution.academicyear.AcademicYear;
import com.school.institution.academicyear.AcademicYearRepository;
import com.school.institution.branch.Branch;
import com.school.institution.branch.BranchRepository;
import com.school.student.dto.*;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Service សម្រាប់គ្រប់គ្រងសិស្សានុសិស្ស (Student Service)
 */
@Service
public class StudentService {

    private final StudentRepository studentRepository;
    private final GuardianRepository guardianRepository;
    private final EnrollmentRepository enrollmentRepository;
    private final EnrollmentService enrollmentService;
    private final IdCardIssueRepository idCardIssueRepository;
    private final SchoolClassRepository schoolClassRepository;
    private final AcademicYearRepository academicYearRepository;
    private final BranchRepository branchRepository;
    private final AuditLogService auditLogService;

    public StudentService(
            StudentRepository studentRepository,
            GuardianRepository guardianRepository,
            EnrollmentRepository enrollmentRepository,
            EnrollmentService enrollmentService,
            IdCardIssueRepository idCardIssueRepository,
            SchoolClassRepository schoolClassRepository,
            AcademicYearRepository academicYearRepository,
            BranchRepository branchRepository,
            AuditLogService auditLogService
    ) {
        this.studentRepository = studentRepository;
        this.guardianRepository = guardianRepository;
        this.enrollmentRepository = enrollmentRepository;
        this.enrollmentService = enrollmentService;
        this.idCardIssueRepository = idCardIssueRepository;
        this.schoolClassRepository = schoolClassRepository;
        this.academicYearRepository = academicYearRepository;
        this.branchRepository = branchRepository;
        this.auditLogService = auditLogService;
    }

    /**
     * ស្វែងរក និងច្រោះបញ្ជីសិស្ស (Search Students with Pagination & Filters)
     */
    @Transactional(readOnly = true)
    public Page<StudentDto> searchStudents(
            String keyword,
            String status,
            Long branchId,
            Long classId,
            Long gradeId,
            Pageable pageable
    ) {
        Page<Student> page = studentRepository.searchStudents(
                (keyword != null && !keyword.isBlank()) ? keyword.trim() : null,
                (status != null && !status.isBlank()) ? status.trim() : null,
                branchId,
                classId,
                gradeId,
                pageable
        );

        return page.map(this::enrichStudentDto);
    }

    /**
     * មើលព័ត៌មានលម្អិតរបស់សិស្ស (Get Student Detail)
     */
    @Transactional(readOnly = true)
    public StudentDetailDto getStudentDetail(Long id) {
        Student student = studentRepository.findByIdAndIsDeleted(id, 0)
                .orElseThrow(() -> new ResourceNotFoundException("រកមិនឃើញសិស្សដែលមានលេខសម្គាល់ " + id));

        StudentDto studentDto = enrichStudentDto(student);

        List<GuardianDto> guardians = guardianRepository.findAllByStudentIdAndIsDeleted(id, 0)
                .stream()
                .map(GuardianDto::fromEntity)
                .collect(Collectors.toList());

        List<EnrollmentDto> enrollmentHistory = enrollmentRepository.findAllByStudentIdAndIsDeletedOrderByEnrolledDateDesc(id, 0)
                .stream()
                .map(EnrollmentDto::fromEntity)
                .collect(Collectors.toList());

        IdCardIssueDto activeIdCard = idCardIssueRepository
                .findFirstByStudentIdAndIsDeletedOrderByIssuedDateDesc(id, 0)
                .map(IdCardIssueDto::fromEntity)
                .orElse(null);

        return new StudentDetailDto(studentDto, guardians, enrollmentHistory, activeIdCard);
    }

    /**
     * បង្កើតសិស្សថ្មី (Create Student)
     */
    @Transactional
    public StudentDetailDto createStudent(CreateStudentRequest request, String performedBy, String clientIp) {
        String code = request.getCode();
        if (code == null || code.isBlank()) {
            code = generateStudentCode();
        } else {
            code = code.trim().toUpperCase();
            if (studentRepository.existsByCodeIgnoreCaseAndIsDeleted(code, 0)) {
                throw new BadRequestException("អត្តលេខសិស្ស '" + code + "' នេះមានរួចហើយក្នុងប្រព័ន្ធ");
            }
        }

        Student student = new Student();
        student.setCode(code);
        student.setNameKm(request.getNameKm().trim());
        student.setNameEn(request.getNameEn() != null ? request.getNameEn().trim() : null);
        student.setGender(request.getGender().trim().toUpperCase());
        student.setDob(request.getDob());
        student.setPob(request.getPob() != null ? request.getPob().trim() : null);
        student.setNationality(request.getNationality() != null ? request.getNationality().trim() : "ខ្មែរ");
        student.setAddress(request.getAddress() != null ? request.getAddress().trim() : null);
        student.setPhoto(request.getPhoto());
        student.setStatus(request.getStatus() != null ? request.getStatus().trim() : "ACTIVE");
        student.setBranchId(request.getBranchId());

        Student saved = studentRepository.save(student);

        // បន្ថែមអាណាព្យាបាល (Guardians)
        if (request.getGuardians() != null && !request.getGuardians().isEmpty()) {
            for (CreateGuardianRequest gReq : request.getGuardians()) {
                if (gReq.getName() != null && !gReq.getName().isBlank()) {
                    Guardian guardian = new Guardian();
                    guardian.setStudent(saved);
                    guardian.setName(gReq.getName().trim());
                    guardian.setRelation(gReq.getRelation() != null ? gReq.getRelation().trim() : "អាណាព្យាបាល");
                    guardian.setPhone(gReq.getPhone() != null ? gReq.getPhone().trim() : null);
                    guardian.setOccupation(gReq.getOccupation() != null ? gReq.getOccupation().trim() : null);
                    guardian.setIsPrimary(gReq.getIsPrimary() != null ? gReq.getIsPrimary() : 0);
                    guardianRepository.save(guardian);
                }
            }
        }

        // ចុះឈ្មោះចូលរៀនភ្លាមៗបើមានស្នើសុំ (Immediate Enrollment)
        if (request.getEnrollmentClassId() != null && request.getAcademicYearId() != null) {
            CreateEnrollmentRequest enrollReq = new CreateEnrollmentRequest();
            enrollReq.setStudentId(saved.getId());
            enrollReq.setClassId(request.getEnrollmentClassId());
            enrollReq.setAcademicYearId(request.getAcademicYearId());
            enrollReq.setEnrolledDate(LocalDate.now());
            enrollReq.setNotes("ចុះឈ្មោះដំបូងពេលបង្កើតសិស្ស");
            enrollmentService.enrollStudent(enrollReq);
        }

        auditLogService.record(
                "CREATE",
                "STUDENT",
                String.valueOf(saved.getId()),
                "បានបង្កើតសិស្សថ្មី៖ " + saved.getNameKm() + " (" + saved.getCode() + ")",
                null,
                "Code: " + saved.getCode() + ", Name: " + saved.getNameKm(),
                performedBy,
                clientIp,
                saved.getBranchId()
        );

        return getStudentDetail(saved.getId());
    }

    /**
     * កែប្រែព័ត៌មានសិស្ស (Update Student)
     */
    @Transactional
    public StudentDetailDto updateStudent(Long id, UpdateStudentRequest request, String performedBy, String clientIp) {
        Student student = studentRepository.findByIdAndIsDeleted(id, 0)
                .orElseThrow(() -> new ResourceNotFoundException("រកមិនឃើញសិស្សដែលមានលេខសម្គាល់ " + id));

        String oldSummary = "Code: " + student.getCode() + ", Name: " + student.getNameKm() + ", Status: " + student.getStatus();

        student.setNameKm(request.getNameKm().trim());
        student.setNameEn(request.getNameEn() != null ? request.getNameEn().trim() : null);
        student.setGender(request.getGender().trim().toUpperCase());
        student.setDob(request.getDob());
        student.setPob(request.getPob() != null ? request.getPob().trim() : null);
        student.setNationality(request.getNationality() != null ? request.getNationality().trim() : "ខ្មែរ");
        student.setAddress(request.getAddress() != null ? request.getAddress().trim() : null);
        if (request.getPhoto() != null) {
            student.setPhoto(request.getPhoto());
        }
        if (request.getStatus() != null) {
            student.setStatus(request.getStatus().trim());
        }
        student.setBranchId(request.getBranchId());

        Student updated = studentRepository.save(student);

        // ធ្វើបច្ចុប្បន្នភាពអាណាព្យាបាល
        if (request.getGuardians() != null) {
            List<Guardian> existingGuardians = guardianRepository.findAllByStudentIdAndIsDeleted(id, 0);
            for (Guardian g : existingGuardians) {
                g.setIsDeleted(1);
                guardianRepository.save(g);
            }
            for (CreateGuardianRequest gReq : request.getGuardians()) {
                if (gReq.getName() != null && !gReq.getName().isBlank()) {
                    Guardian guardian = new Guardian();
                    guardian.setStudent(updated);
                    guardian.setName(gReq.getName().trim());
                    guardian.setRelation(gReq.getRelation() != null ? gReq.getRelation().trim() : "អាណាព្យាបាល");
                    guardian.setPhone(gReq.getPhone() != null ? gReq.getPhone().trim() : null);
                    guardian.setOccupation(gReq.getOccupation() != null ? gReq.getOccupation().trim() : null);
                    guardian.setIsPrimary(gReq.getIsPrimary() != null ? gReq.getIsPrimary() : 0);
                    guardianRepository.save(guardian);
                }
            }
        }

        auditLogService.record(
                "UPDATE",
                "STUDENT",
                String.valueOf(updated.getId()),
                "បានកែប្រែព័ត៌មានសិស្ស៖ " + updated.getNameKm() + " (" + updated.getCode() + ")",
                oldSummary,
                "Code: " + updated.getCode() + ", Name: " + updated.getNameKm() + ", Status: " + updated.getStatus(),
                performedBy,
                clientIp,
                updated.getBranchId()
        );

        return getStudentDetail(updated.getId());
    }

    /**
     * លុបសិស្ស (Soft Delete Student)
     */
    @Transactional
    public void deleteStudent(Long id, String performedBy, String clientIp) {
        Student student = studentRepository.findByIdAndIsDeleted(id, 0)
                .orElseThrow(() -> new ResourceNotFoundException("រកមិនឃើញសិស្សដែលមានលេខសម្គាល់ " + id));

        student.setIsDeleted(1);
        studentRepository.save(student);

        auditLogService.record(
                "DELETE",
                "STUDENT",
                String.valueOf(student.getId()),
                "បានលុបសិស្ស៖ " + student.getNameKm() + " (" + student.getCode() + ")",
                "Code: " + student.getCode() + ", Name: " + student.getNameKm(),
                "DELETED",
                performedBy,
                clientIp,
                student.getBranchId()
        );
    }

    /**
     * នាំចេញបញ្ជីសិស្សជាឯកសារ Excel (Export to Excel)
     */
    @Transactional(readOnly = true)
    public byte[] exportToExcel(String keyword, String status, Long branchId, Long classId, Long gradeId) {
        Page<Student> page = studentRepository.searchStudents(
                (keyword != null && !keyword.isBlank()) ? keyword.trim() : null,
                (status != null && !status.isBlank()) ? status.trim() : null,
                branchId,
                classId,
                gradeId,
                Pageable.unpaged()
        );

        List<Student> students = page.getContent();
        DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");

        try (Workbook workbook = new XSSFWorkbook(); ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            Sheet sheet = workbook.createSheet("បញ្ជីសិស្សានុសិស្ស");

            // Header Style
            Font headerFont = workbook.createFont();
            headerFont.setBold(true);
            headerFont.setColor(IndexedColors.WHITE.getIndex());

            CellStyle headerStyle = workbook.createCellStyle();
            headerStyle.setFillForegroundColor(IndexedColors.DARK_BLUE.getIndex());
            headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
            headerStyle.setFont(headerFont);
            headerStyle.setAlignment(HorizontalAlignment.CENTER);

            String[] columns = {
                    "ល.រ", "អត្តលេខ", "ឈ្មោះជាភាសាខ្មែរ", "ឈ្មោះជាអក្សរឡាតាំង",
                    "ភេទ", "ថ្ងៃខែឆ្នាំកំណើត", "ទីកន្លែងកំណើត", "ថ្នាក់បច្ចុប្បន្ន",
                    "អាណាព្យាបាល", "លេខទូរស័ព្ទ", "ស្ថានភាព"
            };

            Row headerRow = sheet.createRow(0);
            for (int i = 0; i < columns.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(columns[i]);
                cell.setCellStyle(headerStyle);
            }

            int rowIdx = 1;
            for (Student s : students) {
                Row row = sheet.createRow(rowIdx++);
                StudentDto dto = enrichStudentDto(s);

                row.createCell(0).setCellValue(rowIdx - 1);
                row.createCell(1).setCellValue(dto.getCode());
                row.createCell(2).setCellValue(dto.getNameKm());
                row.createCell(3).setCellValue(dto.getNameEn() != null ? dto.getNameEn() : "");
                row.createCell(4).setCellValue("MALE".equalsIgnoreCase(dto.getGender()) ? "ប្រុស" : "ស្រី");
                row.createCell(5).setCellValue(dto.getDob() != null ? dto.getDob().format(dateFormatter) : "");
                row.createCell(6).setCellValue(dto.getPob() != null ? dto.getPob() : "");
                row.createCell(7).setCellValue(dto.getCurrentClassName() != null ? dto.getCurrentClassName() : "មិនទាន់មាន");
                row.createCell(8).setCellValue(dto.getPrimaryGuardianName() != null ? dto.getPrimaryGuardianName() : "");
                row.createCell(9).setCellValue(dto.getPrimaryGuardianPhone() != null ? dto.getPrimaryGuardianPhone() : "");
                row.createCell(10).setCellValue(dto.getStatus());
            }

            for (int i = 0; i < columns.length; i++) {
                sheet.autoSizeColumn(i);
            }

            workbook.write(out);
            return out.toByteArray();
        } catch (Exception e) {
            throw new RuntimeException("មានបញ្ហាក្នុងការបង្កើតឯកសារ Excel៖ " + e.getMessage(), e);
        }
    }

    /**
     * នាំចូលសិស្សពី Excel ជាមួយរបាយការណ៍កំហុសលម្អិតតាមជួរ (Excel Import with Row-by-Row Error Report)
     */
    @Transactional
    public ExcelImportResultDto importStudentsFromExcel(
            MultipartFile file,
            Long branchId,
            Long classId,
            Long academicYearId,
            String performedBy,
            String clientIp
    ) {
        if (file == null || file.isEmpty()) {
            throw new BadRequestException("សូមជ្រើសរើសឯកសារ Excel សម្រាប់នាំចូល");
        }

        List<String> errors = new ArrayList<>();
        int importedCount = 0;
        int skippedCount = 0;
        int totalRows = 0;

        try (InputStream is = file.getInputStream(); Workbook workbook = WorkbookFactory.create(is)) {
            Sheet sheet = workbook.getSheetAt(0);

            for (int rowNum = 1; rowNum <= sheet.getLastRowNum(); rowNum++) {
                Row row = sheet.getRow(rowNum);
                if (row == null || isRowEmpty(row)) {
                    continue;
                }

                totalRows++;
                int displayRow = rowNum + 1; // 1-based index for human readability

                try {
                    String code = getCellValueAsString(row.getCell(1));
                    String nameKm = getCellValueAsString(row.getCell(2));
                    String nameEn = getCellValueAsString(row.getCell(3));
                    String genderStr = getCellValueAsString(row.getCell(4));
                    String dobStr = getCellValueAsString(row.getCell(5));
                    String pob = getCellValueAsString(row.getCell(6));
                    String address = getCellValueAsString(row.getCell(7));
                    String guardianName = getCellValueAsString(row.getCell(8));
                    String guardianPhone = getCellValueAsString(row.getCell(9));
                    String guardianRelation = getCellValueAsString(row.getCell(10));

                    // ការផ្ទៀងផ្ទាត់ឈ្មោះខ្មែរ (Validation: nameKm is required)
                    if (nameKm.isBlank()) {
                        errors.add("ជួរទី " + displayRow + "៖ ខ្វះឈ្មោះសិស្សជាភាសាខ្មែរ");
                        skippedCount++;
                        continue;
                    }

                    // ការផ្ទៀងផ្ទាត់ភេទ (Validation: gender)
                    String gender = "MALE";
                    if (genderStr.contains("ស្រី") || genderStr.equalsIgnoreCase("FEMALE") || genderStr.equalsIgnoreCase("F")) {
                        gender = "FEMALE";
                    } else if (!genderStr.contains("ប្រុស") && !genderStr.equalsIgnoreCase("MALE") && !genderStr.equalsIgnoreCase("M") && !genderStr.isBlank()) {
                        errors.add("ជួរទី " + displayRow + "៖ ភេទមិនត្រឹមត្រូវ ('" + genderStr + "') ត្រូវតែជា ប្រុស ឬ ស្រី");
                        skippedCount++;
                        continue;
                    }

                    // ការផ្ទៀងផ្ទាត់ថ្ងៃខែឆ្នាំកំណើត (Validation: dob)
                    LocalDate dob = parseDate(dobStr, row.getCell(5));
                    if (dob == null) {
                        errors.add("ជួរទី " + displayRow + "៖ ថ្ងៃខែឆ្នាំកំណើតមិនត្រឹមត្រូវ ('" + dobStr + "') ត្រូវតាមទម្រង់ dd/MM/yyyy ឬ yyyy-MM-dd");
                        skippedCount++;
                        continue;
                    }

                    // កូដសិស្ស (Code generation or verification)
                    if (code.isBlank()) {
                        code = generateStudentCode();
                    } else if (studentRepository.existsByCodeIgnoreCaseAndIsDeleted(code.trim().toUpperCase(), 0)) {
                        code = generateStudentCode(); // Auto-fallback to avoid collision
                    } else {
                        code = code.trim().toUpperCase();
                    }

                    Student student = new Student();
                    student.setCode(code);
                    student.setNameKm(nameKm.trim());
                    student.setNameEn(!nameEn.isBlank() ? nameEn.trim() : null);
                    student.setGender(gender);
                    student.setDob(dob);
                    student.setPob(!pob.isBlank() ? pob.trim() : null);
                    student.setAddress(!address.isBlank() ? address.trim() : null);
                    student.setNationality("ខ្មែរ");
                    student.setStatus("ACTIVE");
                    student.setBranchId(branchId);

                    Student saved = studentRepository.save(student);

                    // រក្សាទុកអាណាព្យាបាលបើមាន
                    if (!guardianName.isBlank()) {
                        Guardian g = new Guardian();
                        g.setStudent(saved);
                        g.setName(guardianName.trim());
                        g.setPhone(!guardianPhone.isBlank() ? guardianPhone.trim() : null);
                        g.setRelation(!guardianRelation.isBlank() ? guardianRelation.trim() : "អាណាព្យាបាល");
                        g.setIsPrimary(1);
                        guardianRepository.save(g);
                    }

                    // ចុះឈ្មោះចូលរៀនក្នុងថ្នាក់បើបានកំណត់ classId និង academicYearId
                    if (classId != null && academicYearId != null) {
                        try {
                            CreateEnrollmentRequest enrollReq = new CreateEnrollmentRequest();
                            enrollReq.setStudentId(saved.getId());
                            enrollReq.setClassId(classId);
                            enrollReq.setAcademicYearId(academicYearId);
                            enrollReq.setEnrolledDate(LocalDate.now());
                            enrollReq.setNotes("នាំចូលពី Excel");
                            enrollmentService.enrollStudent(enrollReq);
                        } catch (Exception enrollEx) {
                            errors.add("ជួរទី " + displayRow + " (សិស្ស " + nameKm + ")៖ " + enrollEx.getMessage());
                        }
                    }

                    importedCount++;
                } catch (Exception rowEx) {
                    errors.add("ជួរទី " + displayRow + "៖ មានបញ្ហា (" + rowEx.getMessage() + ")");
                    skippedCount++;
                }
            }

            auditLogService.record(
                    "IMPORT",
                    "STUDENT",
                    "BATCH",
                    "បាននាំចូលសិស្សពី Excel៖ ជោគជ័យ " + importedCount + " នាក់, បរាជ័យ " + skippedCount + " ជួរ",
                    null,
                    "Total: " + totalRows + ", Success: " + importedCount + ", Failed: " + skippedCount,
                    performedBy,
                    clientIp,
                    branchId
            );

        } catch (Exception e) {
            throw new BadRequestException("បរាជ័យក្នុងការអានឯកសារ Excel៖ " + e.getMessage());
        }

        return new ExcelImportResultDto(totalRows, importedCount, skippedCount, errors);
    }

    /**
     * បង្កើតគំរូឯកសារ Excel សម្រាប់ទាញយក (Download Excel Import Template)
     */
    public byte[] generateImportTemplate() {
        try (Workbook workbook = new XSSFWorkbook(); ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            Sheet sheet = workbook.createSheet("គំរូនាំចូលសិស្ស");

            Font headerFont = workbook.createFont();
            headerFont.setBold(true);
            headerFont.setColor(IndexedColors.WHITE.getIndex());

            CellStyle headerStyle = workbook.createCellStyle();
            headerStyle.setFillForegroundColor(IndexedColors.DARK_BLUE.getIndex());
            headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
            headerStyle.setFont(headerFont);
            headerStyle.setAlignment(HorizontalAlignment.CENTER);

            String[] columns = {
                    "ល.រ", "អត្តលេខ (ទុកទទេបើឱ្យប្រព័ន្ធបង្កើត)", "ឈ្មោះជាភាសាខ្មែរ (*)", "ឈ្មោះជាអក្សរឡាតាំង",
                    "ភេទ (ប្រុស/ស្រី) (*)", "ថ្ងៃខែឆ្នាំកំណើត (dd/MM/yyyy) (*)", "ទីកន្លែងកំណើត", "អាសយដ្ឋាន",
                    "ឈ្មោះអាណាព្យាបាល", "លេខទូរស័ព្ទអាណាព្យាបាល", "ទំនាក់ទំនងអាណាព្យាបាល"
            };

            Row headerRow = sheet.createRow(0);
            for (int i = 0; i < columns.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(columns[i]);
                cell.setCellStyle(headerStyle);
            }

            // Sample Row 1
            Row sampleRow1 = sheet.createRow(1);
            sampleRow1.createCell(0).setCellValue(1);
            sampleRow1.createCell(1).setCellValue("STU-2026-0001");
            sampleRow1.createCell(2).setCellValue("សុខ ចាន់ដារ៉ា");
            sampleRow1.createCell(3).setCellValue("Sok Chandara");
            sampleRow1.createCell(4).setCellValue("ប្រុស");
            sampleRow1.createCell(5).setCellValue("10/05/2012");
            sampleRow1.createCell(6).setCellValue("រាជធានីភ្នំពេញ");
            sampleRow1.createCell(7).setCellValue("ផ្ទះលេខ ១២ ផ្លូវ ២០០ ភ្នំពេញ");
            sampleRow1.createCell(8).setCellValue("សុខ វិបុល");
            sampleRow1.createCell(9).setCellValue("012334455");
            sampleRow1.createCell(10).setCellValue("ឪពុក");

            // Sample Row 2
            Row sampleRow2 = sheet.createRow(2);
            sampleRow2.createCell(0).setCellValue(2);
            sampleRow2.createCell(1).setCellValue(""); // Auto code
            sampleRow2.createCell(2).setCellValue("គង់ ស្រីនិច");
            sampleRow2.createCell(3).setCellValue("Kong Sreynich");
            sampleRow2.createCell(4).setCellValue("ស្រី");
            sampleRow2.createCell(5).setCellValue("15/09/2012");
            sampleRow2.createCell(6).setCellValue("ខេត្តកណ្តាល");
            sampleRow2.createCell(7).setCellValue("ក្រុងតាខ្មៅ ខេត្តកណ្តាល");
            sampleRow2.createCell(8).setCellValue("គង់ សម្បត្តិ");
            sampleRow2.createCell(9).setCellValue("098776655");
            sampleRow2.createCell(10).setCellValue("ម្ដាយ");

            for (int i = 0; i < columns.length; i++) {
                sheet.autoSizeColumn(i);
            }

            workbook.write(out);
            return out.toByteArray();
        } catch (Exception e) {
            throw new RuntimeException("មានបញ្ហាក្នុងការបង្កើតគំរូ Excel៖ " + e.getMessage(), e);
        }
    }

    /**
     * បង្កើតកូដសម្គាល់សិស្សដោយស្វ័យប្រវត្តិ (STU-YYYY-XXXX)
     */
    public synchronized String generateStudentCode() {
        int currentYear = LocalDate.now().getYear();
        String yearPrefix = String.valueOf(currentYear);
        String maxCode = studentRepository.findMaxCodeForYearPrefix(yearPrefix);

        int nextSequence = 1;
        if (maxCode != null && maxCode.startsWith("STU-" + yearPrefix + "-")) {
            try {
                String seqStr = maxCode.substring(("STU-" + yearPrefix + "-").length());
                nextSequence = Integer.parseInt(seqStr) + 1;
            } catch (NumberFormatException ignored) {}
        }

        return String.format("STU-%s-%04d", yearPrefix, nextSequence);
    }

    private StudentDto enrichStudentDto(Student s) {
        String currentClassName = null;
        Long currentClassId = null;
        String guardianName = null;
        String guardianPhone = null;

        // Current Class from active enrollment
        Optional<Enrollment> activeEnrollment = enrollmentRepository
                .findFirstByStudentIdAndStatusAndIsDeletedOrderByEnrolledDateDesc(s.getId(), "ACTIVE", 0);
        if (activeEnrollment.isPresent()) {
            SchoolClass sc = activeEnrollment.get().getSchoolClass();
            if (sc != null) {
                currentClassName = sc.getName();
                currentClassId = sc.getId();
            }
        }

        // Primary Guardian
        Optional<Guardian> primaryGuardian = guardianRepository
                .findFirstByStudentIdAndIsPrimaryAndIsDeleted(s.getId(), 1, 0);
        if (primaryGuardian.isPresent()) {
            guardianName = primaryGuardian.get().getName();
            guardianPhone = primaryGuardian.get().getPhone();
        } else {
            List<Guardian> allG = guardianRepository.findAllByStudentIdAndIsDeleted(s.getId(), 0);
            if (!allG.isEmpty()) {
                guardianName = allG.get(0).getName();
                guardianPhone = allG.get(0).getPhone();
            }
        }

        StudentDto dto = StudentDto.fromEntity(s, currentClassName, currentClassId, guardianName, guardianPhone);

        // Branch name
        if (s.getBranchId() != null) {
            branchRepository.findByIdAndIsDeleted(s.getBranchId(), 0)
                    .ifPresent(b -> dto.setBranchName(b.getNameKm()));
        }

        return dto;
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
                double num = cell.getNumericCellValue();
                if (num == (long) num) {
                    yield String.valueOf((long) num);
                }
                yield String.valueOf(num);
            }
            case BOOLEAN -> String.valueOf(cell.getBooleanCellValue());
            case FORMULA -> {
                try {
                    yield cell.getStringCellValue().trim();
                } catch (Exception ex) {
                    yield String.valueOf(cell.getNumericCellValue());
                }
            }
            default -> "";
        };
    }

    private LocalDate parseDate(String dateStr, Cell cell) {
        if (cell != null && cell.getCellType() == CellType.NUMERIC && DateUtil.isCellDateFormatted(cell)) {
            return cell.getLocalDateTimeCellValue().toLocalDate();
        }

        if (dateStr == null || dateStr.isBlank()) {
            return null;
        }

        List<DateTimeFormatter> formatters = List.of(
                DateTimeFormatter.ofPattern("dd/MM/yyyy"),
                DateTimeFormatter.ofPattern("d/M/yyyy"),
                DateTimeFormatter.ofPattern("yyyy-MM-dd"),
                DateTimeFormatter.ofPattern("dd-MM-yyyy")
        );

        for (DateTimeFormatter dtf : formatters) {
            try {
                return LocalDate.parse(dateStr.trim(), dtf);
            } catch (DateTimeParseException ignored) {}
        }

        return null;
    }
}
