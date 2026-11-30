package com.school.classroom;

import com.school.classroom.schoolclass.ClassSubjectTeacherRepository;
import com.school.classroom.subject.*;
import com.school.common.exception.BadRequestException;
import com.school.institution.level.GradeRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SubjectServiceTest {

    @Mock
    private SubjectRepository subjectRepository;

    @Mock
    private SubjectGradeRepository subjectGradeRepository;

    @Mock
    private GradeRepository gradeRepository;

    @Mock
    private ClassSubjectTeacherRepository classSubjectTeacherRepository;

    @InjectMocks
    private SubjectService subjectService;

    @Test
    @DisplayName("បង្កើតមុខវិជ្ជាថ្មីជោគជ័យ")
    void testCreateSubject_Success() {
        CreateSubjectRequest req = new CreateSubjectRequest();
        req.setCode("MATH");
        req.setNameKm("គណិតវិទ្យា");
        req.setNameEn("Mathematics");
        req.setCoefficient(BigDecimal.valueOf(3.0));
        req.setMaxScore(BigDecimal.valueOf(100.0));

        when(subjectRepository.existsByCodeIgnoreCaseAndIsDeleted("MATH", 0)).thenReturn(false);

        Subject saved = new Subject("MATH", "គណិតវិទ្យា", "Mathematics", BigDecimal.valueOf(3.0), BigDecimal.valueOf(100.0));
        saved.setId(1L);
        when(subjectRepository.save(any(Subject.class))).thenReturn(saved);

        SubjectDto dto = subjectService.createSubject(req);
        assertNotNull(dto);
        assertEquals("MATH", dto.getCode());
        assertEquals("គណិតវិទ្យា", dto.getNameKm());
    }

    @Test
    @DisplayName("បង្កើតមុខវិជ្ជាដែលមានកូដជាន់គ្នា ត្រូវបដិសេធ")
    void testCreateSubject_DuplicateCode_ThrowsException() {
        CreateSubjectRequest req = new CreateSubjectRequest();
        req.setCode("MATH");
        req.setNameKm("គណិតវិទ្យា");
        req.setCoefficient(BigDecimal.valueOf(3.0));
        req.setMaxScore(BigDecimal.valueOf(100.0));

        when(subjectRepository.existsByCodeIgnoreCaseAndIsDeleted("MATH", 0)).thenReturn(true);

        assertThrows(BadRequestException.class, () -> subjectService.createSubject(req));
    }

    @Test
    @DisplayName("លុបមុខវិជ្ជាដែលកំពុងចាត់ចែងក្នុងថ្នាក់រៀន ត្រូវបដិសេធ")
    void testDeleteSubject_InUse_ThrowsException() {
        Subject s = new Subject("MATH", "គណិតវិទ្យា", "Mathematics", BigDecimal.valueOf(3.0), BigDecimal.valueOf(100.0));
        s.setId(1L);
        when(subjectRepository.findByIdAndIsDeleted(1L, 0)).thenReturn(Optional.of(s));
        when(classSubjectTeacherRepository.existsBySubjectIdAndIsDeleted(1L, 0)).thenReturn(true);

        assertThrows(BadRequestException.class, () -> subjectService.deleteSubject(1L));
    }
}
