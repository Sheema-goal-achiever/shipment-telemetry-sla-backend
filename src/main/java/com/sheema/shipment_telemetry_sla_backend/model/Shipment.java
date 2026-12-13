package com.sheema.shipment_telemetry_sla_backend.model;

import java.time.OffsetDateTime;

import jakarta.persistence.*;

@Entity
@Table(name = "shipments")
public class Shipment {
   @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;

    @Column(name = "tracking_code", nullable = false, unique = true)
    public String trackingCode;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "sender_id", nullable = false)
    public AppUser sender;

    @Column(name = "origin_hub", nullable = false)
    public String originHub;

    @Column(name = "destination_hub", nullable = false)
    public String destinationHub;

    @Column(name = "current_status", nullable = false)
    public String currentStatus;

    @Column(name = "sla_deadline", nullable = false)
    public OffsetDateTime slaDeadline;

    @Column(name = "delivered_at")
    public OffsetDateTime deliveredAt;

    @Column(name = "created_at", nullable = false)
    public OffsetDateTime createdAt = OffsetDateTime.now();

    public Shipment() {}
}