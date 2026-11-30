package com.school.lab.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public class CreateComputerRequest {

    @NotNull(message = "សូមជ្រើសរើសបន្ទប់កុំព្យូទ័រ")
    private Long roomId;

    @NotBlank(message = "កូដម៉ាស៊ីនកុំព្យូទ័រមិនអាចទទេបានទេ")
    private String code;

    @NotBlank(message = "លក្ខណៈបច្ចេកទេស (Specs) មិនអាចទទេបានទេ")
    private String specs;

    private String status = "AVAILABLE";
    private String ipAddress;
    private String note;

    public CreateComputerRequest() {
    }

    public Long getRoomId() {
        return roomId;
    }

    public void setRoomId(Long roomId) {
        this.roomId = roomId;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getSpecs() {
        return specs;
    }

    public void setSpecs(String specs) {
        this.specs = specs;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getIpAddress() {
        return ipAddress;
    }

    public void setIpAddress(String ipAddress) {
        this.ipAddress = ipAddress;
    }

    public String getNote() {
        return note;
    }

    public void setNote(String note) {
        this.note = note;
    }
}
