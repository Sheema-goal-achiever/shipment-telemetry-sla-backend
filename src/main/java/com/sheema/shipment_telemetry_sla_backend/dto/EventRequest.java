package com.sheema.shipment_telemetry_sla_backend.dto;

import java.time.OffsetDateTime;

import jakarta.validation.constraints.*;

public class EventRequest {
    @NotBlank
    public String idempotencyKey;

    @NotBlank
    public String eventType;

    @NotBlank
    public String checkpointCode;

    @NotNull
    public OffsetDateTime occurredAt;

    public String notes;
}
