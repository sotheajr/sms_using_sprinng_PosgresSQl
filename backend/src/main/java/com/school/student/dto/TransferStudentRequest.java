package com.school.student.dto;

import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;

/**
 * DTO សម្រាប់ស្នើសុំផ្ទេរសិស្សទៅថ្នាក់ថ្មី (Transfer Student)
 */
public class TransferStudentRequest {

    @NotNull(message = "លេខសម្គាល់សិស្សមិនអាចទទេបានឡើយ")
    private Long studentId;

    @NotNull(message = "លេខសម្គាល់ថ្នាក់រៀនគោលដៅមិនអាចទទេបានឡើយ")
    private Long targetClassId;

    private LocalDate transferDate;
    private String reason;

    public TransferStudentRequest() {}

    public Long getStudentId() {
        return studentId;
    }

    public void setStudentId(Long studentId) {
        this.studentId = studentId;
    }

    public Long getTargetClassId() {
        return targetClassId;
    }

    public void setTargetClassId(Long targetClassId) {
        this.targetClassId = targetClassId;
    }

    public LocalDate getTransferDate() {
        return transferDate;
    }

    public void setTransferDate(LocalDate transferDate) {
        this.transferDate = transferDate;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }
}
