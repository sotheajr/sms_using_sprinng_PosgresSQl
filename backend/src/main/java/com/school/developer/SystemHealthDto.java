package com.school.developer;

public class SystemHealthDto {

    private String dbStatus;
    private Long dbLatencyMs;
    private String dbVersion;
    private String appVersion;
    private String uptimeFormatted;
    private Long uptimeSeconds;
    private Long jvmMemoryUsedMb;
    private Long jvmMemoryMaxMb;
    private Long jvmMemoryFreeMb;
    private Integer activeDbConnections;
    private Long errorLogCount = 0L;

    public SystemHealthDto() {}

    public Long getErrorLogCount() {
        return errorLogCount;
    }

    public void setErrorLogCount(Long errorLogCount) {
        this.errorLogCount = errorLogCount;
    }

    public String getDbStatus() {
        return dbStatus;
    }

    public void setDbStatus(String dbStatus) {
        this.dbStatus = dbStatus;
    }

    public Long getDbLatencyMs() {
        return dbLatencyMs;
    }

    public void setDbLatencyMs(Long dbLatencyMs) {
        this.dbLatencyMs = dbLatencyMs;
    }

    public String getDbVersion() {
        return dbVersion;
    }

    public void setDbVersion(String dbVersion) {
        this.dbVersion = dbVersion;
    }

    public String getAppVersion() {
        return appVersion;
    }

    public void setAppVersion(String appVersion) {
        this.appVersion = appVersion;
    }

    public String getUptimeFormatted() {
        return uptimeFormatted;
    }

    public void setUptimeFormatted(String uptimeFormatted) {
        this.uptimeFormatted = uptimeFormatted;
    }

    public Long getUptimeSeconds() {
        return uptimeSeconds;
    }

    public void setUptimeSeconds(Long uptimeSeconds) {
        this.uptimeSeconds = uptimeSeconds;
    }

    public Long getJvmMemoryUsedMb() {
        return jvmMemoryUsedMb;
    }

    public void setJvmMemoryUsedMb(Long jvmMemoryUsedMb) {
        this.jvmMemoryUsedMb = jvmMemoryUsedMb;
    }

    public Long getJvmMemoryMaxMb() {
        return jvmMemoryMaxMb;
    }

    public void setJvmMemoryMaxMb(Long jvmMemoryMaxMb) {
        this.jvmMemoryMaxMb = jvmMemoryMaxMb;
    }

    public Long getJvmMemoryFreeMb() {
        return jvmMemoryFreeMb;
    }

    public void setJvmMemoryFreeMb(Long jvmMemoryFreeMb) {
        this.jvmMemoryFreeMb = jvmMemoryFreeMb;
    }

    public Integer getActiveDbConnections() {
        return activeDbConnections;
    }

    public void setActiveDbConnections(Integer activeDbConnections) {
        this.activeDbConnections = activeDbConnections;
    }
}
