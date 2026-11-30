package com.school.classroom.schoolclass;

import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * សំណើចាត់ចែងមុខវិជ្ជា និងគ្រូបង្រៀនប្រចាំថ្នាក់ (Assignment Matrix)
 */
public class AssignSubjectTeacherRequest {

    @Valid
    private List<Item> assignments = new ArrayList<>();

    public static class Item {
        @NotNull(message = "សូមជ្រើសរើសមុខវិជ្ជា")
        private Long subjectId;

        private Long teacherId;

        @NotNull(message = "សូមបញ្ចូលចំនួនម៉ោងបង្រៀនក្នុងមួយសប្តាហ៍")
        @DecimalMin(value = "0.5", message = "ម៉ោងបង្រៀនក្នុងមួយសប្តាហ៍ត្រូវតែយ៉ាងតិច 0.5 ម៉ោង")
        private BigDecimal hoursPerWeek = BigDecimal.valueOf(2.0);

        public Long getSubjectId() {
            return subjectId;
        }

        public void setSubjectId(Long subjectId) {
            this.subjectId = subjectId;
        }

        public Long getTeacherId() {
            return teacherId;
        }

        public void setTeacherId(Long teacherId) {
            this.teacherId = teacherId;
        }

        public BigDecimal getHoursPerWeek() {
            return hoursPerWeek;
        }

        public void setHoursPerWeek(BigDecimal hoursPerWeek) {
            this.hoursPerWeek = hoursPerWeek;
        }
    }

    public List<Item> getAssignments() {
        return assignments;
    }

    public void setAssignments(List<Item> assignments) {
        this.assignments = assignments;
    }
}
