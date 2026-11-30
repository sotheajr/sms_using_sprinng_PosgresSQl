package com.school.institution.schoolinfo;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * ឃ្លាំងផ្ទុកទិន្នន័យព័ត៌មានសាលារៀន (School Info Repository)
 */
@Repository
public interface SchoolInfoRepository extends JpaRepository<SchoolInfo, Long> {

    Optional<SchoolInfo> findFirstByIsDeletedOrderByIdAsc(Integer isDeleted);
}
