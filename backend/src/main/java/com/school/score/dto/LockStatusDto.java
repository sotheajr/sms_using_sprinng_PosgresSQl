package com.school.score.dto;

import java.time.LocalDateTime;

public class LockStatusDto {
    private boolean isLocked;
    private String lockedBy;
    private LocalDateTime lockedAt;
    private String unlockedBy;
    private LocalDateTime unlockedAt;
    private String unlockReason;

    public LockStatusDto() {}

    public LockStatusDto(boolean isLocked, String lockedBy, LocalDateTime lockedAt,
                         String unlockedBy, LocalDateTime unlockedAt, String unlockReason) {
        this.isLocked = isLocked;
        this.lockedBy = lockedBy;
        this.lockedAt = lockedAt;
        this.unlockedBy = unlockedBy;
        this.unlockedAt = unlockedAt;
        this.unlockReason = unlockReason;
    }

    public boolean isLocked() {
        return isLocked;
    }

    public void setLocked(boolean locked) {
        isLocked = locked;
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
