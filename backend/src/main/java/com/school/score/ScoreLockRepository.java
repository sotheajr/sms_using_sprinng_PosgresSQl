package com.school.score;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ScoreLockRepository extends JpaRepository<ScoreLock, Long> {

    Optional<ScoreLock> findByExamIdAndSchoolClassIdAndIsDeleted(Long examId, Long classId, Integer isDeleted);

    boolean existsByExamIdAndSchoolClassIdAndIsLockedAndIsDeleted(Long examId, Long classId, Integer isLocked, Integer isDeleted);
}
