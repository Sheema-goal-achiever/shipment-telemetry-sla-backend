package com.sheema.shipment_telemetry_sla_backend.dto;

import java.time.OffsetDateTime;
import java.util.Map;

public class SlaReportResponse {
    public String trackingCode;
    public String currentStatus;
    public OffsetDateTime slaDeadline;
    public boolean onTime;
    public long delayMinutes;
    public Map<String, Long> dwellMinutesByCheckpoint;

    public SlaReportResponse(
            String trackingCode,
            String currentStatus,
            OffsetDateTime slaDeadline,
            boolean onTime,
            long delayMinutes,
            Map<String, Long> dwellMinutesByCheckpoint) {
        this.trackingCode = trackingCode;
        this.currentStatus = currentStatus;
        this.slaDeadline = slaDeadline;
        this.onTime = onTime;
        this.delayMinutes = delayMinutes;
        this.dwellMinutesByCheckpoint = dwellMinutesByCheckpoint;
    }
}