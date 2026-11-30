package com.school;

import com.school.common.audit.AuditLogService;
import com.school.common.exception.BadRequestException;
import com.school.institution.level.*;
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
class EduLevelServiceTest {

    @Mock
    private EduLevelRepository eduLevelRepository;

    @Mock
    private GradeRepository gradeRepository;

    @Mock
    private AuditLogService auditLogService;

    @InjectMocks
    private EduLevelService eduLevelService;

    private EduLevel sampleLevel;

    @BeforeEach
    void setUp() {
        sampleLevel = new EduLevel();
        sampleLevel.setId(1L);
        sampleLevel.setNameKm("បឋមសិក្សា");
        sampleLevel.setSortOrder(2);
    }

    @Test
    @DisplayName("លុបកម្រិតសិក្សា៖ បរាជ័យប្រសិនបើមានថ្នាក់រៀនកំពុងប្រើប្រាស់")
    void deleteLevel_WithActiveGrades_ThrowsBadRequest() {
        when(eduLevelRepository.findByIdAndIsDeleted(1L, 0)).thenReturn(Optional.of(sampleLevel));
        when(gradeRepository.countByEduLevelIdAndIsDeleted(1L, 0)).thenReturn(6L);

        BadRequestException ex = assertThrows(BadRequestException.class, () ->
                eduLevelService.deleteLevel(1L, "admin", "127.0.0.1")
        );

        assertTrue(ex.getMessage().contains("មិនអាចលុបកម្រិតសិក្សានេះបានទេ"));
        verify(eduLevelRepository, never()).save(any());
    }

    @Test
    @DisplayName("លុបកម្រិតសិក្សា៖ ជោគជ័យប្រសិនបើគ្មានថ្នាក់រៀនក្នុងកម្រិត")
    void deleteLevel_NoGrades_Succeeds() {
        when(eduLevelRepository.findByIdAndIsDeleted(1L, 0)).thenReturn(Optional.of(sampleLevel));
        when(gradeRepository.countByEduLevelIdAndIsDeleted(1L, 0)).thenReturn(0L);

        eduLevelService.deleteLevel(1L, "admin", "127.0.0.1");

        assertEquals(1, sampleLevel.getIsDeleted());
        verify(eduLevelRepository).save(sampleLevel);
    }

    @Test
    @DisplayName("កែប្រែថ្នាក់រៀន៖ បរាជ័យប្រសិនបើសម្គាល់ខ្លួនឯងជា Next Grade")
    void updateGrade_NextGradeIsSelf_ThrowsBadRequest() {
        Grade grade = new Grade();
        grade.setId(5L);
        grade.setEduLevel(sampleLevel);
        grade.setNameKm("ថ្នាក់ទី ២");
        grade.setSortOrder(2);

        when(eduLevelRepository.findByIdAndIsDeleted(1L, 0)).thenReturn(Optional.of(sampleLevel));
        when(gradeRepository.findByIdAndIsDeleted(5L, 0)).thenReturn(Optional.of(grade));

        UpdateGradeRequest request = new UpdateGradeRequest("ថ្នាក់ទី ២", 2, 5L);

        assertThrows(BadRequestException.class, () ->
                eduLevelService.updateGrade(1L, 5L, request, "admin", "127.0.0.1")
        );
    }
}
