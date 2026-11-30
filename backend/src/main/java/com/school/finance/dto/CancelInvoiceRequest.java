package com.school.finance.dto;

import jakarta.validation.constraints.NotBlank;

public class CancelInvoiceRequest {

    @NotBlank(message = "សូមបញ្ចូលមូលហេតុនៃការលុបចោលវិក្កយបត្រ")
    private String reason;

    public CancelInvoiceRequest() {}

    public CancelInvoiceRequest(String reason) {
        this.reason = reason;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }
}
