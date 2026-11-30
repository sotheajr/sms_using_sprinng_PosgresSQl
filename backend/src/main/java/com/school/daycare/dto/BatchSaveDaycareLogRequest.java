package com.school.daycare.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import java.util.List;

public class BatchSaveDaycareLogRequest {

    @NotEmpty(message = "បញ្ជីកត់ត្រាវត្តមានមិនអាចទទេឡើយ")
    @Valid
    private List<SaveDaycareLogRequest> logs;

    public BatchSaveDaycareLogRequest() {
    }

    public List<SaveDaycareLogRequest> getLogs() {
        return logs;
    }

    public void setLogs(List<SaveDaycareLogRequest> logs) {
        this.logs = logs;
    }
}
