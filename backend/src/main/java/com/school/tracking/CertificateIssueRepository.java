package com.school.tracking;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * ឃ្លាំងផ្ទុកទិន្នន័យការចេញប័ណ្ណសរសើរ (Certificate Issue Repository)
 */
@Repository
public interface CertificateIssueRepository extends JpaRepository<CertificateIssue, Long> {

    Optional<CertificateIssue> findBySerialNoAndIsDeleted(String serialNo, Integer isDeleted);

    List<CertificateIssue> findByStudentIdAndIsDeletedOrderByIssuedDateDesc(Long studentId, Integer isDeleted);

    List<CertificateIssue> findByTemplateIdAndIsDeletedOrderByIssuedDateDesc(Long templateId, Integer isDeleted);

    List<CertificateIssue> findByExamIdAndIsDeletedOrderByIssuedDateDesc(Long examId, Integer isDeleted);

    List<CertificateIssue> findByIsDeletedOrderByIssuedDateDesc(Integer isDeleted);

    Optional<CertificateIssue> findFirstByIsDeletedOrderByCreatedAtDesc(Integer isDeleted);

    long countByIsDeleted(Integer isDeleted);

    @Query(value = "SELECT seq_cert_serial.NEXTVAL FROM DUAL", nativeQuery = true)
    Long getNextSerialVal();
}
