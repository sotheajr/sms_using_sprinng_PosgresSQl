package com.school.institution.schoolinfo;

import com.school.common.audit.AuditLogService;
import com.school.common.file.FileStorageService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

/**
 * សេវាកម្មគ្រប់គ្រងព័ត៌មានសាលារៀន (School Info Service)
 */
@Service
public class SchoolInfoService {

    private final SchoolInfoRepository schoolInfoRepository;
    private final FileStorageService fileStorageService;
    private final AuditLogService auditLogService;

    public SchoolInfoService(
            SchoolInfoRepository schoolInfoRepository,
            FileStorageService fileStorageService,
            AuditLogService auditLogService
    ) {
        this.schoolInfoRepository = schoolInfoRepository;
        this.fileStorageService = fileStorageService;
        this.auditLogService = auditLogService;
    }

    /**
     * ទាញយកទិន្នន័យព័ត៌មានសាលារៀនបច្ចុប្បន្ន
     */
    @Transactional(readOnly = true)
    public SchoolInfoDto getSchoolInfo() {
        SchoolInfo schoolInfo = getOrCreateDefaultEntity();
        return SchoolInfoDto.fromEntity(schoolInfo);
    }

    /**
     * កែប្រែព័ត៌មានសាលារៀន
     */
    @Transactional
    public SchoolInfoDto updateSchoolInfo(UpdateSchoolInfoRequest request, String performedBy, String clientIp) {
        SchoolInfo schoolInfo = getOrCreateDefaultEntity();

        String oldDetails = "ឈ្មោះខ្មែរ: " + schoolInfo.getNameKm() + ", ឈ្មោះអង់គ្លេស: " + schoolInfo.getNameEn();
        schoolInfo.setNameKm(request.nameKm().trim());
        schoolInfo.setNameEn(request.nameEn() != null ? request.nameEn().trim() : null);
        schoolInfo.setAddress(request.address() != null ? request.address().trim() : null);
        schoolInfo.setPhone(request.phone() != null ? request.phone().trim() : null);
        schoolInfo.setEmail(request.email() != null ? request.email().trim() : null);
        schoolInfo.setDirectorName(request.directorName() != null ? request.directorName().trim() : null);
        schoolInfo.setUpdatedBy(performedBy);

        SchoolInfo saved = schoolInfoRepository.save(schoolInfo);

        String newDetails = "ឈ្មោះខ្មែរ: " + saved.getNameKm() + ", ឈ្មោះអង់គ្លេស: " + saved.getNameEn();
        auditLogService.record(
                "UPDATE_SCHOOL_INFO",
                "SCHOOL_INFO",
                String.valueOf(saved.getId()),
                "បានកែប្រែព័ត៌មានទូទៅរបស់សាលារៀន",
                oldDetails,
                newDetails,
                performedBy,
                clientIp,
                saved.getBranchId()
        );

        return SchoolInfoDto.fromEntity(saved);
    }

    /**
     * ផ្ទុកឡើងរូបសញ្ញាសាលា (Logo Upload)
     */
    @Transactional
    public SchoolInfoDto uploadLogo(MultipartFile file, String performedBy, String clientIp) {
        SchoolInfo schoolInfo = getOrCreateDefaultEntity();
        String fileUrl = fileStorageService.storeImage(file, "school", "logo");

        String oldLogo = schoolInfo.getLogo();
        schoolInfo.setLogo(fileUrl);
        schoolInfo.setUpdatedBy(performedBy);
        SchoolInfo saved = schoolInfoRepository.save(schoolInfo);

        auditLogService.record(
                "UPLOAD_LOGO",
                "SCHOOL_INFO",
                String.valueOf(saved.getId()),
                "បានផ្លាស់ប្តូររូបសញ្ញាសាលា (Logo)",
                oldLogo,
                fileUrl,
                performedBy,
                clientIp,
                saved.getBranchId()
        );

        return SchoolInfoDto.fromEntity(saved);
    }

    /**
     * ផ្ទុកឡើងរូបត្រាសាលា (Stamp Image Upload)
     */
    @Transactional
    public SchoolInfoDto uploadStamp(MultipartFile file, String performedBy, String clientIp) {
        SchoolInfo schoolInfo = getOrCreateDefaultEntity();
        String fileUrl = fileStorageService.storeImage(file, "school", "stamp");

        String oldStamp = schoolInfo.getStampImage();
        schoolInfo.setStampImage(fileUrl);
        schoolInfo.setUpdatedBy(performedBy);
        SchoolInfo saved = schoolInfoRepository.save(schoolInfo);

        auditLogService.record(
                "UPLOAD_STAMP",
                "SCHOOL_INFO",
                String.valueOf(saved.getId()),
                "បានផ្លាស់ប្តូររូបត្រាសាលា (Official Stamp)",
                oldStamp,
                fileUrl,
                performedBy,
                clientIp,
                saved.getBranchId()
        );

        return SchoolInfoDto.fromEntity(saved);
    }

    /**
     * ផ្ទុកឡើងហត្ថលេខានាយកសាលា (Director Signature Upload)
     */
    @Transactional
    public SchoolInfoDto uploadSignature(MultipartFile file, String performedBy, String clientIp) {
        SchoolInfo schoolInfo = getOrCreateDefaultEntity();
        String fileUrl = fileStorageService.storeImage(file, "school", "signature");

        String oldSig = schoolInfo.getSignatureImage();
        schoolInfo.setSignatureImage(fileUrl);
        schoolInfo.setUpdatedBy(performedBy);
        SchoolInfo saved = schoolInfoRepository.save(schoolInfo);

        auditLogService.record(
                "UPLOAD_SIGNATURE",
                "SCHOOL_INFO",
                String.valueOf(saved.getId()),
                "បានផ្លាស់ប្តូររូបហត្ថលេខានាយកសាលា (Director Signature)",
                oldSig,
                fileUrl,
                performedBy,
                clientIp,
                saved.getBranchId()
        );

        return SchoolInfoDto.fromEntity(saved);
    }

    private SchoolInfo getOrCreateDefaultEntity() {
        return schoolInfoRepository.findFirstByIsDeletedOrderByIdAsc(0)
                .orElseGet(() -> {
                    SchoolInfo defaultInfo = new SchoolInfo();
                    defaultInfo.setNameKm("សាលារៀន ជំនាន់ថ្មី");
                    defaultInfo.setNameEn("New Generation School");
                    defaultInfo.setAddress("រាជធានីភ្នំពេញ ព្រះរាជាណាចក្រកម្ពុជា");
                    defaultInfo.setPhone("012 345 678");
                    defaultInfo.setEmail("info@school.edu.kh");
                    defaultInfo.setDirectorName("ឯកឧត្តម បណ្ឌិត នាយកសាលា");
                    defaultInfo.setCreatedBy("SYSTEM");
                    defaultInfo.setUpdatedBy("SYSTEM");
                    return schoolInfoRepository.save(defaultInfo);
                });
    }
}
