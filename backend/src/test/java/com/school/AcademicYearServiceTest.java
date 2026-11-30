package com.school;

import com.school.common.audit.AuditLogService;
import com.school.common.exception.BadRequestException;
import com.school.institution.academicyear.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AcademicYearServiceTest {

    @Mock
    private AcademicYearRepository academicYearRepository;

    @Mock
    private TermRepository termRepository;

    @Mock
    private AuditLogService auditLogService;

    @InjectMocks
    private AcademicYearService academicYearService;

    private AcademicYear sampleYear;

    @BeforeEach
    void setUp() {
        sampleYear = new AcademicYear();
        sampleYear.setId(1L);
        sampleYear.setName("ឆ្នាំសិក្សា ២០២៦-២០២៧");
        sampleYear.setStartDate(LocalDate.of(2026, 10, 1));
        sampleYear.setEndDate(LocalDate.of(2027, 7, 31));
        sampleYear.setIsCurrent(1);
    }

    @Test
    @DisplayName("បង្កើតឆ្នាំសិក្សា៖ បរាជ័យប្រសិនបើកាលបរិច្ឆេទចាប់ផ្តើមក្រោយកាលបរិច្ឆេទបញ្ចប់")
    void createYear_InvalidDates_ThrowsBadRequest() {
        CreateAcademicYearRequest request = new CreateAcademicYearRequest(
                "២០២៦-២០២៧",
                LocalDate.of(2027, 8, 1),
                LocalDate.of(2026, 10, 1),
                0
        );

        assertThrows(BadRequestException.class, () ->
                academicYearService.createAcademicYear(request, "admin", "127.0.0.1")
        );
    }

    @Test
    @DisplayName("កំណត់ឆ្នាំសិក្សាបច្ចុប្បន្ន៖ ត្រូវដោះលែង Current Year ចាស់")
    void setCurrentAcademicYear_ClearsOldAndSetsNew() {
        AcademicYear newYear = new AcademicYear();
        newYear.setId(2L);
        newYear.setName("ឆ្នាំសិក្សា ២០២៧-២០២៨");
        newYear.setIsCurrent(0);

        when(academicYearRepository.findByIdAndIsDeleted(2L, 0)).thenReturn(Optional.of(newYear));
        when(academicYearRepository.save(any(AcademicYear.class))).thenAnswer(invocation -> invocation.getArgument(0));

        AcademicYearDto result = academicYearService.setCurrentAcademicYear(2L, "admin", "127.0.0.1");

        verify(academicYearRepository).clearCurrentAcademicYear();
        assertEquals(1, result.isCurrent());
    }

    @Test
    @DisplayName("បង្កើតឆមាស៖ បរាជ័យប្រសិនបើកាលបរិច្ឆេទឆមាសនៅក្រៅឆ្នាំសិក្សា")
    void createTerm_OutsideYearRange_ThrowsBadRequest() {
        when(academicYearRepository.findByIdAndIsDeleted(1L, 0)).thenReturn(Optional.of(sampleYear));

        // Start date is before academic year start date
        CreateTermRequest request = new CreateTermRequest(
                "ឆមាសទី ១",
                LocalDate.of(2026, 9, 1), // year starts 2026-10-01
                LocalDate.of(2027, 2, 15),
                1
        );

        assertThrows(BadRequestException.class, () ->
                academicYearService.createTerm(1L, request, "admin", "127.0.0.1")
        );
    }

    @Test
    @DisplayName("បង្កើតឆមាស៖ បរាជ័យប្រសិនបើកាលបរិច្ឆេទជាន់គ្នាជាមួយឆមាសផ្សេង")
    void createTerm_OverlappingDates_ThrowsBadRequest() {
        when(academicYearRepository.findByIdAndIsDeleted(1L, 0)).thenReturn(Optional.of(sampleYear));

        Term existingTerm = new Term();
        existingTerm.setId(10L);
        existingTerm.setName("ឆមាសទី ១");
        existingTerm.setStartDate(LocalDate.of(2026, 10, 1));
        existingTerm.setEndDate(LocalDate.of(2027, 2, 15));
        existingTerm.setIsDeleted(0);

        when(termRepository.findAllByAcademicYearIdAndIsDeletedOrderByTermOrderAsc(1L, 0))
                .thenReturn(List.of(existingTerm));

        // Overlaps with existing term (starts before Feb 15)
        CreateTermRequest request = new CreateTermRequest(
                "ឆមាសទី ២",
                LocalDate.of(2027, 2, 10),
                LocalDate.of(2027, 7, 31),
                2
        );

        assertThrows(BadRequestException.class, () ->
                academicYearService.createTerm(1L, request, "admin", "127.0.0.1")
        );
    }

    @Test
    @DisplayName("លុបឆ្នាំសិក្សា៖ បរាជ័យប្រសិនបើជា Current Year")
    void deleteAcademicYear_CurrentYear_ThrowsBadRequest() {
        when(academicYearRepository.findByIdAndIsDeleted(1L, 0)).thenReturn(Optional.of(sampleYear));

        assertThrows(BadRequestException.class, () ->
                academicYearService.deleteAcademicYear(1L, "admin", "127.0.0.1")
        );
    }
}
