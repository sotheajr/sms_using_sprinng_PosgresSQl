package com.school;

import com.school.common.audit.AuditLogService;
import com.school.common.exception.BadRequestException;
import com.school.institution.branch.Branch;
import com.school.institution.branch.BranchRepository;
import com.school.institution.branch.BranchService;
import com.school.user.SysUserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BranchServiceTest {

    @Mock
    private BranchRepository branchRepository;

    @Mock
    private SysUserRepository sysUserRepository;

    @Mock
    private AuditLogService auditLogService;

    @InjectMocks
    private BranchService branchService;

    private Branch mainBranch;
    private Branch subBranch;

    @BeforeEach
    void setUp() {
        mainBranch = new Branch();
        mainBranch.setId(1L);
        mainBranch.setNameKm("សាខាទី ១ - ទីស្នាក់ការកណ្តាល");
        mainBranch.setCode("BR-001");
        mainBranch.setIsMain(1);
        mainBranch.setIsActive(1);

        subBranch = new Branch();
        subBranch.setId(2L);
        subBranch.setNameKm("សាខាទី ២");
        subBranch.setCode("BR-002");
        subBranch.setIsMain(0);
        subBranch.setIsActive(1);
    }

    @Test
    @DisplayName("លុបសាខា៖ បរាជ័យប្រសិនបើជាសាខាមេ (ទីស្នាក់ការកណ្តាល)")
    void deleteBranch_MainBranch_ThrowsBadRequest() {
        when(branchRepository.findByIdAndIsDeleted(1L, 0)).thenReturn(Optional.of(mainBranch));

        BadRequestException ex = assertThrows(BadRequestException.class, () ->
                branchService.deleteBranch(1L, "admin", "127.0.0.1")
        );

        assertTrue(ex.getMessage().contains("មិនអាចលុបសាខាមេ"));
        verify(branchRepository, never()).save(any());
    }

    @Test
    @DisplayName("លុបសាខា៖ បរាជ័យប្រសិនបើមានទិន្នន័យអ្នកប្រើប្រាស់កំពុងប្រើប្រាស់")
    void deleteBranch_ReferencedByUsers_ThrowsBadRequest() {
        when(branchRepository.findByIdAndIsDeleted(2L, 0)).thenReturn(Optional.of(subBranch));
        when(sysUserRepository.countByBranchIdAndIsDeleted(2L, 0)).thenReturn(3L);

        BadRequestException ex = assertThrows(BadRequestException.class, () ->
                branchService.deleteBranch(2L, "admin", "127.0.0.1")
        );

        assertTrue(ex.getMessage().contains("មិនអាចលុបសាខានេះបានទេ"));
        verify(branchRepository, never()).save(any());
    }

    @Test
    @DisplayName("បិទដំណើរការសាខា៖ បរាជ័យប្រសិនបើព្យាយាមបិទសាខាមេ")
    void updateBranchStatus_DeactivateMainBranch_ThrowsBadRequest() {
        when(branchRepository.findByIdAndIsDeleted(1L, 0)).thenReturn(Optional.of(mainBranch));

        BadRequestException ex = assertThrows(BadRequestException.class, () ->
                branchService.updateBranchStatus(1L, 0, "admin", "127.0.0.1")
        );

        assertTrue(ex.getMessage().contains("មិនអាចបិទដំណើរការសាខាមេ"));
    }

    @Test
    @DisplayName("លុបសាខា៖ ជោគជ័យប្រសិនជាសាខារងដែលគ្មានទិន្នន័យភ្ជាប់")
    void deleteBranch_UnreferencedSubBranch_Succeeds() {
        when(branchRepository.findByIdAndIsDeleted(2L, 0)).thenReturn(Optional.of(subBranch));
        when(sysUserRepository.countByBranchIdAndIsDeleted(2L, 0)).thenReturn(0L);

        branchService.deleteBranch(2L, "admin", "127.0.0.1");

        assertEquals(1, subBranch.getIsDeleted());
        verify(branchRepository).save(subBranch);
    }
}
