package com.sheema.shipment_telemetry_sla_backend.dto;

import java.time.Instant;

public record EventResponse(
    Long id,
    Long shipmentId,
    String trackingCode,
    String idempotencyKey,
    String eventType,
    String checkpointCode,
    Instant occurredAt,
    String notes,
    Instant createdAt
) {}