package com.school.pos.dto;

import jakarta.validation.constraints.NotBlank;

public class VoidSaleRequest {
    @NotBlank(message = "សូមបញ្ជាក់មូលហេតុនៃការលុបចោលវិក្កយបត្រ (Void)")
    private String reason;

    public VoidSaleRequest() {}

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }
}
