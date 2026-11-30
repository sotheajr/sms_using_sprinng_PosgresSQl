package com.school.promotion;

import jakarta.validation.constraints.NotBlank;

public class UpdatePromotionItemRequest {

    @NotBlank(message = "សូមជ្រើសរើសសេចក្តីសម្រេច (PROMOTE, RETAIN, GRADUATE)")
    private String decision; // PROMOTE, RETAIN, GRADUATE

    private Long targetClassId;
    private String notes;

    public UpdatePromotionItemRequest() {}

    public String getDecision() {
        return decision;
    }

    public void setDecision(String decision) {
        this.decision = decision;
    }

    public Long getTargetClassId() {
        return targetClassId;
    }

    public void setTargetClassId(Long targetClassId) {
        this.targetClassId = targetClassId;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }
}
