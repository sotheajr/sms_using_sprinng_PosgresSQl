package com.school.tracking.dto;

import com.school.student.dto.GuardianDto;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * DTO សម្រាប់សៀវភៅសិក្ខាគារិកផ្លូវការរបស់សិស្ស (Cumulative Student Record Book DTO)
 * ចងក្រងប្រវត្តិនៃការចុះឈ្មោះ លទ្ធផលសិក្សាប្រចាំឆ្នាំ ការផ្ទេរ កិរិយាមារយាទ និងប័ណ្ណសរសើរ
 */
public class CumulativeRecordBookDto {
    // ព័ត៌មានសាលា
    private String schoolNameKm;
    private String schoolNameEn;
    private String schoolLogo;
    private String schoolAddress;
    private String schoolPhone;
    private String directorName;
    private String stampImage;
    private String signatureImage;

    // ព័ត៌មានផ្ទាល់ខ្លួនរបស់សិស្ស
    private Long studentId;
    private String studentCode;
    private String nameKm;
    private String nameEn;
    private String gender;
    private LocalDate dob;
    private String pob;
    private String nationality;
    private String address;
    private String photo;
    private String status;
    private List<GuardianDto> guardians = new ArrayList<>();

    // ប្រវត្តិសិក្សា និងលទ្ធផលប្រចាំឆ្នាំ (Enrollment History & Yearly Results)
    private List<EnrollmentHistoryItemDto> enrollmentHistory = new ArrayList<>();

    // កំណត់ត្រាសិស្ស (កិរិយាមារយាទ, វិន័យ, ផ្ទេរ, សរសើរ)
    private List<StudentRecordEntryDto> recordEntries = new ArrayList<>();

    // ប័ណ្ណសរសើរដែលទទួលបាន (Issued Certificates)
    private List<CertificateIssueDto> certificates = new ArrayList<>();

    public CumulativeRecordBookDto() {}

    public String getSchoolNameKm() {
        return schoolNameKm;
    }

    public void setSchoolNameKm(String schoolNameKm) {
        this.schoolNameKm = schoolNameKm;
    }

    public String getSchoolNameEn() {
        return schoolNameEn;
    }

    public void setSchoolNameEn(String schoolNameEn) {
        this.schoolNameEn = schoolNameEn;
    }

    public String getSchoolLogo() {
        return schoolLogo;
    }

    public void setSchoolLogo(String schoolLogo) {
        this.schoolLogo = schoolLogo;
    }

    public String getSchoolAddress() {
        return schoolAddress;
    }

    public void setSchoolAddress(String schoolAddress) {
        this.schoolAddress = schoolAddress;
    }

    public String getSchoolPhone() {
        return schoolPhone;
    }

    public void setSchoolPhone(String schoolPhone) {
        this.schoolPhone = schoolPhone;
    }

    public String getDirectorName() {
        return directorName;
    }

    public void setDirectorName(String directorName) {
        this.directorName = directorName;
    }

    public String getStampImage() {
        return stampImage;
    }

    public void setStampImage(String stampImage) {
        this.stampImage = stampImage;
    }

    public String getSignatureImage() {
        return signatureImage;
    }

    public void setSignatureImage(String signatureImage) {
        this.signatureImage = signatureImage;
    }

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

    public String getPob() {
        return pob;
    }

    public void setPob(String pob) {
        this.pob = pob;
    }

    public String getNationality() {
        return nationality;
    }

    public void setNationality(String nationality) {
        this.nationality = nationality;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public String getPhoto() {
        return photo;
    }

    public void setPhoto(String photo) {
        this.photo = photo;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public List<GuardianDto> getGuardians() {
        return guardians;
    }

    public void setGuardians(List<GuardianDto> guardians) {
        this.guardians = guardians;
    }

    public List<EnrollmentHistoryItemDto> getEnrollmentHistory() {
        return enrollmentHistory;
    }

    public void setEnrollmentHistory(List<EnrollmentHistoryItemDto> enrollmentHistory) {
        this.enrollmentHistory = enrollmentHistory;
    }

    public List<StudentRecordEntryDto> getRecordEntries() {
        return recordEntries;
    }

    public void setRecordEntries(List<StudentRecordEntryDto> recordEntries) {
        this.recordEntries = recordEntries;
    }

    public List<CertificateIssueDto> getCertificates() {
        return certificates;
    }

    public void setCertificates(List<CertificateIssueDto> certificates) {
        this.certificates = certificates;
    }
}
