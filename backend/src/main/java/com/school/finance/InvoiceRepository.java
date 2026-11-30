package com.school.finance;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface InvoiceRepository extends JpaRepository<Invoice, Long> {

    Optional<Invoice> findByInvoiceNoAndIsDeleted(String invoiceNo, Integer isDeleted);

    Optional<Invoice> findFirstByEnrollmentIdAndBillingMonthAndIsDeletedAndStatusNot(
            Long enrollmentId,
            String billingMonth,
            Integer isDeleted,
            String status
    );

    @Query("SELECT i FROM Invoice i WHERE i.isDeleted = 0 AND i.enrollment.schoolClass.id = :classId AND i.billingMonth = :month ORDER BY i.invoiceNo ASC")
    List<Invoice> findByClassIdAndBillingMonth(@Param("classId") Long classId, @Param("month") String month);

    @Query("SELECT i FROM Invoice i WHERE i.isDeleted = 0 AND i.enrollment.student.id = :studentId ORDER BY i.issueDate DESC")
    List<Invoice> findByStudentId(@Param("studentId") Long studentId);

    @Query("SELECT i FROM Invoice i WHERE i.isDeleted = 0 AND i.enrollment.student.id = :studentId AND i.status IN ('UNPAID', 'PARTIAL') ORDER BY i.dueDate ASC")
    List<Invoice> findOutstandingByStudentId(@Param("studentId") Long studentId);

    @Query("SELECT i FROM Invoice i WHERE i.isDeleted = 0 AND i.status IN ('UNPAID', 'PARTIAL') AND i.dueDate < :currentDate ORDER BY i.dueDate ASC")
    List<Invoice> findOverdueInvoices(@Param("currentDate") LocalDate currentDate);

    @Query("SELECT i FROM Invoice i WHERE i.isDeleted = 0 ORDER BY i.createdAt DESC")
    List<Invoice> findAllActive();

    List<Invoice> findByStatusInAndIsDeleted(List<String> statuses, Integer isDeleted);

    @Query(value = "SELECT seq_invoice_no.NEXTVAL FROM dual", nativeQuery = true)
    Long getNextInvoiceSeq();

    long countByIsDeleted(Integer isDeleted);

    long countByStatusAndIsDeleted(String status, Integer isDeleted);

    @Query("SELECT COUNT(i) FROM Invoice i WHERE i.isDeleted = 0 AND i.status IN ('UNPAID', 'PARTIAL') AND i.dueDate < :currentDate")
    long countOverdueInvoices(@Param("currentDate") LocalDate currentDate);
}
