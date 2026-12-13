package com.sheema.shipment_telemetry_sla_backend.dto;

import java.time.Instant;

public record ShipmentResponse(
    Long id,
    String trackingCode,
    Long senderId,
    String originHub,
    String destinationHub,
    String currentStatus,
    Instant slaDeadline,
    Instant deliveredAt,
    Instant createdAt
) {}