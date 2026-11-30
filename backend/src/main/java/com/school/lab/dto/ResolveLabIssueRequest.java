package com.school.lab.dto;

import jakarta.validation.constraints.NotBlank;

public class ResolveLabIssueRequest {

    @NotBlank(message = "សូមបញ្ជាក់កំណត់ចំណាំដំណោះស្រាយ")
    private String resolutionNotes;

    private String computerStatus = "AVAILABLE"; // AVAILABLE, IN_USE, BROKEN

    public ResolveLabIssueRequest() {
    }

    public String getResolutionNotes() {
        return resolutionNotes;
    }

    public void setResolutionNotes(String resolutionNotes) {
        this.resolutionNotes = resolutionNotes;
    }

    public String getComputerStatus() {
        return computerStatus;
    }

    public void setComputerStatus(String computerStatus) {
        this.computerStatus = computerStatus;
    }
}
