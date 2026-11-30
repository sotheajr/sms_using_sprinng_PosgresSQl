package com.school.finance;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PaymentRepository extends JpaRepository<Payment, Long> {

    Optional<Payment> findByReceiptNoAndIsDeleted(String receiptNo, Integer isDeleted);

    List<Payment> findByInvoiceIdAndIsDeletedOrderByPaidAtDesc(Long invoiceId, Integer isDeleted);

    @Query("SELECT p FROM Payment p WHERE p.isDeleted = 0 AND p.invoice.enrollment.student.id = :studentId ORDER BY p.paidAt DESC")
    List<Payment> findByStudentId(@Param("studentId") Long studentId);

    @Query("SELECT p FROM Payment p WHERE p.isDeleted = 0 ORDER BY p.paidAt DESC")
    List<Payment> findAllActive();

    @Query("SELECT p FROM Payment p WHERE p.isDeleted = 0 AND p.paidAt >= :start AND p.paidAt <= :end ORDER BY p.paidAt ASC")
    List<Payment> findPaymentsBetween(@Param("start") java.time.LocalDateTime start, @Param("end") java.time.LocalDateTime end);

    @Query(value = "SELECT seq_receipt_no.NEXTVAL FROM dual", nativeQuery = true)
    Long getNextReceiptSeq();

    long countByIsDeleted(Integer isDeleted);
}
