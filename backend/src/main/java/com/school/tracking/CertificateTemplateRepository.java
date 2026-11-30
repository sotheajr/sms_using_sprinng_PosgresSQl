package com.school.tracking;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * ឃ្លាំងផ្ទុកទិន្នន័យគំរូប័ណ្ណសរសើរ (Certificate Template Repository)
 */
@Repository
public interface CertificateTemplateRepository extends JpaRepository<CertificateTemplate, Long> {

    List<CertificateTemplate> findByIsDeletedAndIsActiveOrderByCreatedAtDesc(Integer isDeleted, Integer isActive);

    List<CertificateTemplate> findByIsDeletedOrderByCreatedAtDesc(Integer isDeleted);

    Optional<CertificateTemplate> findByIdAndIsDeleted(Long id, Integer isDeleted);

    long countByIsDeleted(Integer isDeleted);
}
