package com.school.finance;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface InvoiceLineRepository extends JpaRepository<InvoiceLine, Long> {

    List<InvoiceLine> findByInvoiceIdAndIsDeleted(Long invoiceId, Integer isDeleted);

    List<InvoiceLine> findByServiceTypeAndReferenceIdAndIsDeleted(String serviceType, Long referenceId, Integer isDeleted);
}
