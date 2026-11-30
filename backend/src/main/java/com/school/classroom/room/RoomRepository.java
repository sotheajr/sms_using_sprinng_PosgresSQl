package com.school.classroom.room;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * ឃ្លាំងផ្ទុកទិន្នន័យបន្ទប់រៀន (Room Repository)
 */
@Repository
public interface RoomRepository extends JpaRepository<Room, Long> {

    Optional<Room> findByIdAndIsDeleted(Long id, Integer isDeleted);

    boolean existsByNameIgnoreCaseAndBranchIdAndIsDeleted(String name, Long branchId, Integer isDeleted);

    boolean existsByNameIgnoreCaseAndBranchIdAndIdNotAndIsDeleted(String name, Long branchId, Long id, Integer isDeleted);

    long countByIsDeleted(Integer isDeleted);

    List<Room> findAllByBranchIdAndIsDeletedAndIsActiveOrderByNameAsc(Long branchId, Integer isDeleted, Integer isActive);

    List<Room> findAllByIsDeletedAndIsActiveOrderByNameAsc(Integer isDeleted, Integer isActive);

    @Query("""
        SELECT r FROM Room r
        WHERE r.isDeleted = 0
        AND (:branchId IS NULL OR r.branchId = :branchId)
        AND (:type IS NULL OR :type = '' OR r.type = :type)
        AND (:keyword IS NULL OR :keyword = '' OR LOWER(r.name) LIKE LOWER(CONCAT('%', :keyword, '%')))
        ORDER BY r.name ASC
    """)
    Page<Room> searchRooms(
            @Param("keyword") String keyword,
            @Param("type") String type,
            @Param("branchId") Long branchId,
            Pageable pageable
    );
}
