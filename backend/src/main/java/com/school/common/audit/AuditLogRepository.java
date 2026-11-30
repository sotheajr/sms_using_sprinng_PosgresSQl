package com.school.common.audit;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Repository សម្រាប់គ្រប់គ្រងកំណត់ត្រាសវនកម្ម (AuditLog)
 */
@Repository
public interface AuditLogRepository extends JpaRepository<AuditLog, Long> {

    List<AuditLog> findTop50ByEntityNameAndEntityIdOrderByCreatedAtDesc(String entityName, String entityId);

    Page<AuditLog> findAllByOrderByCreatedAtDesc(Pageable pageable);

    @Query("SELECT a FROM AuditLog a WHERE a.isDeleted = 0 " +
           "AND (:username IS NULL OR LOWER(COALESCE(a.username, a.performedBy)) LIKE LOWER(CONCAT('%', :username, '%'))) " +
           "AND (:actionType IS NULL OR a.action = :actionType OR a.actionType = :actionType) " +
           "AND (:entityName IS NULL OR LOWER(COALESCE(a.entityTable, a.entityName)) LIKE LOWER(CONCAT('%', :entityName, '%'))) " +
           "AND (:startDate IS NULL OR a.createdAt >= :startDate) " +
           "AND (:endDate IS NULL OR a.createdAt <= :endDate) " +
           "ORDER BY a.createdAt DESC")
    Page<AuditLog> findFilteredAuditLogs(
            @Param("username") String username,
            @Param("actionType") String actionType,
            @Param("entityName") String entityName,
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate,
            Pageable pageable
    );

    @Query("SELECT a FROM AuditLog a WHERE a.isDeleted = 0 " +
           "AND (:username IS NULL OR LOWER(COALESCE(a.username, a.performedBy)) LIKE LOWER(CONCAT('%', :username, '%'))) " +
           "AND (:action IS NULL OR a.action = :action OR a.actionType = :action) " +
           "AND (:entityTable IS NULL OR LOWER(COALESCE(a.entityTable, a.entityName)) LIKE LOWER(CONCAT('%', :entityTable, '%'))) " +
           "AND (:startDate IS NULL OR a.createdAt >= :startDate) " +
           "AND (:endDate IS NULL OR a.createdAt <= :endDate) " +
           "AND (:search IS NULL OR " +
           "     LOWER(COALESCE(a.username, a.performedBy)) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
           "     LOWER(COALESCE(a.entityTable, a.entityName)) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
           "     LOWER(a.entityId) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
           "     LOWER(a.actionDetailKh) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
           "     LOWER(COALESCE(a.action, a.actionType)) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
           "     LOWER(a.ipAddress) LIKE LOWER(CONCAT('%', :search, '%'))" +
           ") " +
           "ORDER BY a.createdAt DESC")
    Page<AuditLog> findAuditLogsWithFilter(
            @Param("username") String username,
            @Param("action") String action,
            @Param("entityTable") String entityTable,
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate,
            @Param("search") String search,
            Pageable pageable
    );

    @Query("SELECT COUNT(a) FROM AuditLog a WHERE a.isDeleted = 0 AND a.createdAt >= :startOfDay AND a.createdAt <= :endOfDay")
    long countTodayAuditLogs(@Param("startOfDay") LocalDateTime startOfDay, @Param("endOfDay") LocalDateTime endOfDay);
}
