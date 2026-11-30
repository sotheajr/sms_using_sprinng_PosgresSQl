package com.school.classroom.schoolclass;

import java.util.ArrayList;
import java.util.List;

/**
 * DTO លម្អិតនៃថ្នាក់រៀន រួមបញ្ចូលទាំងមុខវិជ្ជា និងគ្រូបង្រៀនដែលបានចាត់ចែង
 */
public class ClassDetailDto {

    private SchoolClassDto schoolClass;
    private List<ClassSubjectTeacherDto> subjects = new ArrayList<>();

    public ClassDetailDto() {}

    public ClassDetailDto(SchoolClassDto schoolClass, List<ClassSubjectTeacherDto> subjects) {
        this.schoolClass = schoolClass;
        this.subjects = subjects;
    }

    public SchoolClassDto getSchoolClass() {
        return schoolClass;
    }

    public void setSchoolClass(SchoolClassDto schoolClass) {
        this.schoolClass = schoolClass;
    }

    public List<ClassSubjectTeacherDto> getSubjects() {
        return subjects;
    }

    public void setSubjects(List<ClassSubjectTeacherDto> subjects) {
        this.subjects = subjects;
    }
}
