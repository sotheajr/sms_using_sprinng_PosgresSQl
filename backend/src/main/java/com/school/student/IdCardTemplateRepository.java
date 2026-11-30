package com.school.student;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * ឃ្លាំងផ្ទុកទិន្នន័យគំរូកាតសិស្ស (IdCardTemplate Repository)
 */
@Repository
public interface IdCardTemplateRepository extends JpaRepository<IdCardTemplate, Long> {

    List<IdCardTemplate> findAllByIsDeletedOrderByIdAsc(Integer isDeleted);

    Optional<IdCardTemplate> findByIdAndIsDeleted(Long id, Integer isDeleted);

    Optional<IdCardTemplate> findFirstByIsDefaultAndIsDeleted(Integer isDefault, Integer isDeleted);
}
