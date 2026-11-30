package com.school.letter.dto;

import jakarta.validation.constraints.NotBlank;

public class CancelLetterRequest {

    @NotBlank(message = "សូមបញ្ជាក់មូលហេតុនៃការលុបចោលលិខិត")
    private String reason;

    public CancelLetterRequest() {
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }
}
