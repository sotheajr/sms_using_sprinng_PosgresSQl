package com.school.developer;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SystemErrorLogRepository extends JpaRepository<SystemErrorLog, Long> {

    List<SystemErrorLog> findTop20ByIsDeletedOrderByCreatedAtDesc(Integer isDeleted);

    Page<SystemErrorLog> findAllByIsDeletedOrderByCreatedAtDesc(Integer isDeleted, Pageable pageable);

    long countByIsDeleted(Integer isDeleted);
}
