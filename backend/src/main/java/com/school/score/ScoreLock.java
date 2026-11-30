package com.school.score;

import com.school.classroom.schoolclass.SchoolClass;
import com.school.common.entity.BaseEntity;
import jakarta.persistence.*;
import org.hibernate.annotations.Nationalized;

import java.time.LocalDateTime;

/**
 * អង្គភាពតំណាងឱ្យការចាក់សោពិន្ទុ (SCORE_LOCK)
 * រារាំងការកែប្រែពិន្ទុក្រោយពេលអនុម័តដោយ Director ឬ Academic Admin
 */
@Entity
@Table(name = "SCORE_LOCK")
public class ScoreLock extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "exam_id", nullable = false)
    private Exam exam;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "class_id", nullable = false)
    private SchoolClass schoolClass;

    @Column(name = "is_locked", nullable = false)
    private Integer isLocked = 1;

    @Column(name = "locked_by", nullable = false, length = 100)
    private String lockedBy;

    @Column(name = "locked_at", nullable = false)
    private LocalDateTime lockedAt;

    @Column(name = "unlocked_by", length = 100)
    private String unlockedBy;

    @Column(name = "unlocked_at")
    private LocalDateTime unlockedAt;

    @Nationalized
    @Column(name = "unlock_reason", length = 500)
    private String unlockReason;

    public ScoreLock() {}

    public ScoreLock(Exam exam, SchoolClass schoolClass, String lockedBy) {
        this.exam = exam;
        this.schoolClass = schoolClass;
        this.lockedBy = lockedBy;
        this.lockedAt = LocalDateTime.now();
        this.isLocked = 1;
    }

    public Exam getExam() {
        return exam;
    }

    public void setExam(Exam exam) {
        this.exam = exam;
    }

    public SchoolClass getSchoolClass() {
        return schoolClass;
    }

    public void setSchoolClass(SchoolClass schoolClass) {
        this.schoolClass = schoolClass;
    }

    public Integer getIsLocked() {
        return isLocked;
    }

    public void setIsLocked(Integer isLocked) {
        this.isLocked = isLocked;
    }

    public String getLockedBy() {
        return lockedBy;
    }

    public void setLockedBy(String lockedBy) {
        this.lockedBy = lockedBy;
    }

    public LocalDateTime getLockedAt() {
        return lockedAt;
    }

    public void setLockedAt(LocalDateTime lockedAt) {
        this.lockedAt = lockedAt;
    }

    public String getUnlockedBy() {
        return unlockedBy;
    }

    public void setUnlockedBy(String unlockedBy) {
        this.unlockedBy = unlockedBy;
    }

    public LocalDateTime getUnlockedAt() {
        return unlockedAt;
    }

    public void setUnlockedAt(LocalDateTime unlockedAt) {
        this.unlockedAt = unlockedAt;
    }

    public String getUnlockReason() {
        return unlockReason;
    }

    public void setUnlockReason(String unlockReason) {
        this.unlockReason = unlockReason;
    }
}
