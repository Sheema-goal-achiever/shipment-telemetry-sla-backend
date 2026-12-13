package com.sheema.shipment_telemetry_sla_backend.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.OffsetDateTime;

public class CreateShipmentRequest {

    @NotBlank
    public String trackingCode;

    @NotNull
    public Long senderId;

    @NotBlank
    public String originHub;

    @NotBlank
    public String destinationHub;

    @NotNull
    public OffsetDateTime slaDeadline;
}