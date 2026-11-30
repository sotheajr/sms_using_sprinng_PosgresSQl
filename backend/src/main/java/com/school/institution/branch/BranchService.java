package com.school.institution.branch;

import com.school.common.audit.AuditLogService;
import com.school.common.dto.PageResponse;
import com.school.common.exception.BadRequestException;
import com.school.common.exception.ResourceNotFoundException;
import com.school.user.SysUserRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * សេវាកម្មគ្រប់គ្រងសាខាសាលារៀន (Branch Service)
 */
@Service
public class BranchService {

    private final BranchRepository branchRepository;
    private final SysUserRepository sysUserRepository;
    private final AuditLogService auditLogService;

    public BranchService(
            BranchRepository branchRepository,
            SysUserRepository sysUserRepository,
            AuditLogService auditLogService
    ) {
        this.branchRepository = branchRepository;
        this.sysUserRepository = sysUserRepository;
        this.auditLogService = auditLogService;
    }

    /**
     * ស្វែងរក និងទាញយកបញ្ជីសាខាទាំងអស់
     */
    @Transactional(readOnly = true)
    public PageResponse<BranchDto> searchBranches(
            String keyword,
            Integer isActive,
            int page,
            int size,
            String sortBy,
            String sortDir
    ) {
        Sort.Direction direction = "desc".equalsIgnoreCase(sortDir) ? Sort.Direction.DESC : Sort.Direction.ASC;
        String sortProperty = (sortBy == null || sortBy.trim().isEmpty()) ? "id" : sortBy;
        Pageable pageable = PageRequest.of(page, size, Sort.by(direction, sortProperty));

        Page<Branch> branchPage = branchRepository.searchBranches(keyword, isActive, pageable);
        List<BranchDto> dtoList = branchPage.getContent().stream()
                .map(BranchDto::fromEntity)
                .toList();

        return PageResponse.of(dtoList, branchPage);
    }

    /**
     * ទាញយកសាខាតាមរយៈលេខសម្គាល់ ID
     */
    @Transactional(readOnly = true)
    public BranchDto getBranchById(Long id) {
        Branch branch = findBranchOrThrow(id);
        return BranchDto.fromEntity(branch);
    }

    /**
     * បង្កើតសាខាថ្មី
     */
    @Transactional
    public BranchDto createBranch(CreateBranchRequest request, String performedBy, String clientIp) {
        String code = request.code().trim().toUpperCase();
        if (branchRepository.existsByCodeIgnoreCaseAndIsDeleted(code, 0)) {
            throw new BadRequestException("កូដសាខា '" + code + "' នេះមានរួចហើយក្នុងប្រព័ន្ធ");
        }

        Branch branch = new Branch();
        branch.setNameKm(request.nameKm().trim());
        branch.setNameEn(request.nameEn() != null ? request.nameEn().trim() : null);
        branch.setCode(code);
        branch.setAddress(request.address() != null ? request.address().trim() : null);
        branch.setPhone(request.phone() != null ? request.phone().trim() : null);
        branch.setEmail(request.email() != null ? request.email().trim() : null);
        branch.setIsActive(request.isActive() != null ? request.isActive() : 1);
        branch.setIsMain(request.isMain() != null ? request.isMain() : 0);
        branch.setCreatedBy(performedBy);
        branch.setUpdatedBy(performedBy);

        Branch saved = branchRepository.save(branch);

        auditLogService.record(
                "CREATE_BRANCH",
                "BRANCH",
                String.valueOf(saved.getId()),
                "បានបង្កើតសាខាថ្មី៖ " + saved.getNameKm() + " (" + saved.getCode() + ")",
                null,
                "Code: " + saved.getCode() + ", Name: " + saved.getNameKm(),
                performedBy,
                clientIp,
                saved.getId()
        );

        return BranchDto.fromEntity(saved);
    }

    /**
     * កែប្រែព័ត៌មានសាខា
     */
    @Transactional
    public BranchDto updateBranch(Long id, UpdateBranchRequest request, String performedBy, String clientIp) {
        Branch branch = findBranchOrThrow(id);
        String code = request.code().trim().toUpperCase();

        if (branchRepository.existsByCodeIgnoreCaseAndIdNotAndIsDeleted(code, id, 0)) {
            throw new BadRequestException("កូដសាខា '" + code + "' នេះមានរួចហើយក្នុងប្រព័ន្ធ");
        }

        String oldDetails = "Code: " + branch.getCode() + ", Name: " + branch.getNameKm() + ", Active: " + branch.getIsActive();

        branch.setNameKm(request.nameKm().trim());
        branch.setNameEn(request.nameEn() != null ? request.nameEn().trim() : null);
        branch.setCode(code);
        branch.setAddress(request.address() != null ? request.address().trim() : null);
        branch.setPhone(request.phone() != null ? request.phone().trim() : null);
        branch.setEmail(request.email() != null ? request.email().trim() : null);
        if (request.isActive() != null) {
            if (branch.getIsMain() == 1 && request.isActive() == 0) {
                throw new BadRequestException("មិនអាចបិទដំណើរការសាខាមេ (ទីស្នាក់ការកណ្តាល) បានឡើយ");
            }
            branch.setIsActive(request.isActive());
        }
        if (request.isMain() != null) {
            branch.setIsMain(request.isMain());
        }
        branch.setUpdatedBy(performedBy);

        Branch saved = branchRepository.save(branch);
        String newDetails = "Code: " + saved.getCode() + ", Name: " + saved.getNameKm() + ", Active: " + saved.getIsActive();

        auditLogService.record(
                "UPDATE_BRANCH",
                "BRANCH",
                String.valueOf(saved.getId()),
                "បានកែប្រែព័ត៌មានសាខា៖ " + saved.getNameKm(),
                oldDetails,
                newDetails,
                performedBy,
                clientIp,
                saved.getId()
        );

        return BranchDto.fromEntity(saved);
    }

    /**
     * បើក ឬបិទដំណើរការសាខា (Activate / Deactivate)
     */
    @Transactional
    public BranchDto updateBranchStatus(Long id, Integer isActive, String performedBy, String clientIp) {
        Branch branch = findBranchOrThrow(id);

        if (branch.getIsMain() == 1 && isActive == 0) {
            throw new BadRequestException("មិនអាចបិទដំណើរការសាខាមេ (ទីស្នាក់ការកណ្តាល) បានឡើយ");
        }

        Integer oldStatus = branch.getIsActive();
        branch.setIsActive(isActive);
        branch.setUpdatedBy(performedBy);
        Branch saved = branchRepository.save(branch);

        String actionDesc = isActive == 1 ? "បានបើកដំណើរការសាខា" : "បានបិទដំណើរការសាខា";
        auditLogService.record(
                "STATUS_BRANCH",
                "BRANCH",
                String.valueOf(saved.getId()),
                actionDesc + "៖ " + saved.getNameKm(),
                "Status: " + oldStatus,
                "Status: " + isActive,
                performedBy,
                clientIp,
                saved.getId()
        );

        return BranchDto.fromEntity(saved);
    }

    /**
     * លុបសាខា (Soft Delete)
     * វិធាន៖ សាខាដែលមានទិន្នន័យពាក់ព័ន្ធ អាចត្រឹមតែបិទដំណើរការ (Deactivate) បាន មិនអាចលុបបានឡើយ
     */
    @Transactional
    public void deleteBranch(Long id, String performedBy, String clientIp) {
        Branch branch = findBranchOrThrow(id);

        if (branch.getIsMain() == 1) {
            throw new BadRequestException("មិនអាចលុបសាខាមេ (ទីស្នាក់ការកណ្តាល) បានឡើយ");
        }

        // ត្រួតពិនិត្យទំនាក់ទំនងជាមួយគណនីអ្នកប្រើប្រាស់
        long userCount = sysUserRepository.countByBranchIdAndIsDeleted(id, 0);
        if (userCount > 0) {
            throw new BadRequestException("មិនអាចលុបសាខានេះបានទេ ព្រោះមានគណនីអ្នកប្រើប្រាស់ចំនួន " + userCount + " កំពុងប្រើប្រាស់។ អ្នកអាចបិទដំណើរការ (Deactivate) សាខានេះជំនួសវិញបាន។");
        }

        branch.setIsDeleted(1);
        branch.setUpdatedBy(performedBy);
        branchRepository.save(branch);

        auditLogService.record(
                "DELETE_BRANCH",
                "BRANCH",
                String.valueOf(branch.getId()),
                "បានលុបសាខា៖ " + branch.getNameKm(),
                "Name: " + branch.getNameKm() + ", Code: " + branch.getCode(),
                "DELETED",
                performedBy,
                clientIp,
                branch.getId()
        );
    }

    private Branch findBranchOrThrow(Long id) {
        return branchRepository.findByIdAndIsDeleted(id, 0)
                .orElseThrow(() -> new ResourceNotFoundException("រកមិនឃើញសាខាដែលមានលេខសម្គាល់ " + id + " ឡើយ"));
    }
}
