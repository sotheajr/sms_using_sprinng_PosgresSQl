package com.school.lab.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public class CreateLabIssueRequest {

    @NotNull(message = "សូមជ្រើសរើសកុំព្យូទ័រដែលមានបញ្ហា")
    private Long computerId;

    @NotBlank(message = "សូមរៀបរាប់ពីបញ្ហាបច្ចេកទេស")
    private String description;

    public CreateLabIssueRequest() {
    }

    public Long getComputerId() {
        return computerId;
    }

    public void setComputerId(Long computerId) {
        this.computerId = computerId;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }
}
