package com.school.student.dto;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * DTO សម្រាប់ផ្តល់ទិន្នន័យកាតសិស្សជាបាច់តាមថ្នាក់រៀន (Batch ID Cards Print)
 */
public class StudentCardBatchDto {
    private Long classId;
    private String className;
    private String academicYearName;
    private IdCardTemplateDto template;
    private List<CardItem> cards = new ArrayList<>();

    public static class CardItem {
        private Long studentId;
        private String studentCode;
        private String nameKm;
        private String nameEn;
        private String gender;
        private LocalDate dob;
        private String photo;
        private String cardNo;
        private LocalDate issuedDate;
        private LocalDate expiryDate;

        public CardItem() {}

        public Long getStudentId() {
            return studentId;
        }

        public void setStudentId(Long studentId) {
            this.studentId = studentId;
        }

        public String getStudentCode() {
            return studentCode;
        }

        public void setStudentCode(String studentCode) {
            this.studentCode = studentCode;
        }

        public String getNameKm() {
            return nameKm;
        }

        public void setNameKm(String nameKm) {
            this.nameKm = nameKm;
        }

        public String getNameEn() {
            return nameEn;
        }

        public void setNameEn(String nameEn) {
            this.nameEn = nameEn;
        }

        public String getGender() {
            return gender;
        }

        public void setGender(String gender) {
            this.gender = gender;
        }

        public LocalDate getDob() {
            return dob;
        }

        public void setDob(LocalDate dob) {
            this.dob = dob;
        }

        public String getPhoto() {
            return photo;
        }

        public void setPhoto(String photo) {
            this.photo = photo;
        }

        public String getCardNo() {
            return cardNo;
        }

        public void setCardNo(String cardNo) {
            this.cardNo = cardNo;
        }

        public LocalDate getIssuedDate() {
            return issuedDate;
        }

        public void setIssuedDate(LocalDate issuedDate) {
            this.issuedDate = issuedDate;
        }

        public LocalDate getExpiryDate() {
            return expiryDate;
        }

        public void setExpiryDate(LocalDate expiryDate) {
            this.expiryDate = expiryDate;
        }
    }

    public StudentCardBatchDto() {}

    public Long getClassId() {
        return classId;
    }

    public void setClassId(Long classId) {
        this.classId = classId;
    }

    public String getClassName() {
        return className;
    }

    public void setClassName(String className) {
        this.className = className;
    }

    public String getAcademicYearName() {
        return academicYearName;
    }

    public void setAcademicYearName(String academicYearName) {
        this.academicYearName = academicYearName;
    }

    public IdCardTemplateDto getTemplate() {
        return template;
    }

    public void setTemplate(IdCardTemplateDto template) {
        this.template = template;
    }

    public List<CardItem> getCards() {
        return cards;
    }

    public void setCards(List<CardItem> cards) {
        this.cards = cards;
    }
}
