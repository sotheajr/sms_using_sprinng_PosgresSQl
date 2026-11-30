package com.school.library;

import com.school.common.entity.BaseEntity;
import com.school.staff.Staff;
import com.school.student.Student;
import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name = "library_member")
public class LibraryMember extends BaseEntity {

    @Column(name = "member_no", nullable = false, length = 50)
    private String memberNo;

    @Column(name = "member_type", nullable = false, length = 20)
    private String memberType; // STUDENT, STAFF

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "student_id")
    private Student student;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "staff_id")
    private Staff staff;

    @Column(name = "status", nullable = false, length = 20)
    private String status = "ACTIVE"; // ACTIVE, EXPIRED, SUSPENDED

    @Column(name = "joined_date", nullable = false)
    private LocalDate joinedDate;

    @Column(name = "expiry_date")
    private LocalDate expiryDate;

    @Column(name = "max_borrow_limit", nullable = false)
    private Integer maxBorrowLimit = 3;

    public LibraryMember() {
    }

    public String getMemberNo() {
        return memberNo;
    }

    public void setMemberNo(String memberNo) {
        this.memberNo = memberNo;
    }

    public String getMemberType() {
        return memberType;
    }

    public void setMemberType(String memberType) {
        this.memberType = memberType;
    }

    public Student getStudent() {
        return student;
    }

    public void setStudent(Student student) {
        this.student = student;
    }

    public Staff getStaff() {
        return staff;
    }

    public void setStaff(Staff staff) {
        this.staff = staff;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public LocalDate getJoinedDate() {
        return joinedDate;
    }

    public void setJoinedDate(LocalDate joinedDate) {
        this.joinedDate = joinedDate;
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
