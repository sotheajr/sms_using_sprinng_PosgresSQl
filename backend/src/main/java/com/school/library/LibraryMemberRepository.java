package com.school.library;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface LibraryMemberRepository extends JpaRepository<LibraryMember, Long> {

    List<LibraryMember> findAllByBranchIdAndIsDeletedOrderByMemberNoAsc(Long branchId, Integer isDeleted);

    Optional<LibraryMember> findByIdAndIsDeleted(Long id, Integer isDeleted);

    Optional<LibraryMember> findByMemberNoAndBranchIdAndIsDeleted(String memberNo, Long branchId, Integer isDeleted);

    Optional<LibraryMember> findByStudentIdAndIsDeleted(Long studentId, Integer isDeleted);

    Optional<LibraryMember> findByStaffIdAndIsDeleted(Long staffId, Integer isDeleted);

    @Query(value = "SELECT seq_lib_member_no.NEXTVAL FROM dual", nativeQuery = true)
    Long getNextMemberNoSeq();

    long countByBranchIdAndStatusAndIsDeleted(Long branchId, String status, Integer isDeleted);
}
