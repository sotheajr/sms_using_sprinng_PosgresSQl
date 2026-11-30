package com.school.library;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface BookRepository extends JpaRepository<Book, Long> {

    List<Book> findAllByBranchIdAndIsDeletedOrderByTitleAsc(Long branchId, Integer isDeleted);

    Optional<Book> findByIdAndIsDeleted(Long id, Integer isDeleted);

    Optional<Book> findByIsbnAndBranchIdAndIsDeleted(String isbn, Long branchId, Integer isDeleted);

    @Query("SELECT b FROM Book b WHERE b.branchId = :branchId AND b.isDeleted = 0 " +
           "AND (:category IS NULL OR b.category = :category) " +
           "AND (:keyword IS NULL OR LOWER(b.title) LIKE LOWER(CONCAT('%', :keyword, '%')) " +
           "     OR LOWER(b.author) LIKE LOWER(CONCAT('%', :keyword, '%')) " +
           "     OR LOWER(b.isbn) LIKE LOWER(CONCAT('%', :keyword, '%'))) " +
           "ORDER BY b.title ASC")
    List<Book> searchBooks(@Param("branchId") Long branchId,
                           @Param("category") String category,
                           @Param("keyword") String keyword);

    long countByBranchIdAndIsDeleted(Long branchId, Integer isDeleted);

    @Query("SELECT COALESCE(SUM(b.availableCopies), 0) FROM Book b WHERE b.branchId = :branchId AND b.isDeleted = 0")
    long sumAvailableCopies(@Param("branchId") Long branchId);
}
