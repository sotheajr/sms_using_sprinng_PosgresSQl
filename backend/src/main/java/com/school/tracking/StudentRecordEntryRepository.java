package com.school.tracking;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * ឃ្លាំងផ្ទុកទិន្នន័យកំណត់ត្រាសិស្សសម្រាប់សៀវភៅសិក្ខាគារិក (Student Record Entry Repository)
 */
@Repository
public interface StudentRecordEntryRepository extends JpaRepository<StudentRecordEntry, Long> {

    List<StudentRecordEntry> findByStudentIdAndIsDeletedOrderByEntryDateDesc(Long studentId, Integer isDeleted);

    List<StudentRecordEntry> findByStudentIdAndEntryTypeAndIsDeletedOrderByEntryDateDesc(
            Long studentId, String entryType, Integer isDeleted
    );

    long countByStudentIdAndIsDeleted(Long studentId, Integer isDeleted);
}
