package com.school.library.dto;

import jakarta.validation.constraints.NotBlank;
import java.time.LocalDate;

public class CreateLibraryMemberRequest {

    @NotBlank(message = "ប្រភេទសមាជិកមិនអាចទទេបានទេ (STUDENT ឬ STAFF)")
    private String memberType;

    private Long studentId;
    private Long staffId;

    private LocalDate expiryDate;
    private Integer maxBorrowLimit = 3;

    public CreateLibraryMemberRequest() {
    }

    public String getMemberType() {
        return memberType;
    }

    public void setMemberType(String memberType) {
        this.memberType = memberType;
    }

    public Long getStudentId() {
        return studentId;
    }

    public void setStudentId(Long studentId) {
        this.studentId = studentId;
    }

    public Long getStaffId() {
        return staffId;
    }

    public void setStaffId(Long staffId) {
        this.staffId = staffId;
    }

    public LocalDate getExpiryDate() {
        return expiryDate;
    }

    public void setExpiryDate(LocalDate expiryDate) {
        this.expiryDate = expiryDate;
    }

    public Integer getMaxBorrowLimit() {
        return maxBorrowLimit;
    }

    public void setMaxBorrowLimit(Integer maxBorrowLimit) {
        this.maxBorrowLimit = maxBorrowLimit;
    }
}
