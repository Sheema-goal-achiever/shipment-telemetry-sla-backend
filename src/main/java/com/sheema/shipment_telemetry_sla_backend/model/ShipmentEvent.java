package com.sheema.shipment_telemetry_sla_backend.model;

import java.time.OffsetDateTime;

import jakarta.persistence.*;


@Entity
@Table(name = "shipment_events")
public class ShipmentEvent {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "shipment_id", nullable = false)
    public Shipment shipment;

    @Column(name = "idempotency_key", nullable = false, unique = true)
    public String idempotencyKey;

    @Column(name = "event_type", nullable = false)
    public String eventType;

    @Column(name = "checkpoint_code", nullable = false)
    public String checkpointCode;

    @Column(name = "occurred_at", nullable = false)
    public OffsetDateTime occurredAt;

    public String notes;

    @Column(name = "created_at", nullable = false)
    public OffsetDateTime createdAt = OffsetDateTime.now();

    public ShipmentEvent() {}
}
