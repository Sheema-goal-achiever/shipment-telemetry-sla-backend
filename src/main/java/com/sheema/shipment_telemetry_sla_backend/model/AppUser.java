package com.sheema.shipment_telemetry_sla_backend.model;

import java.time.OffsetDateTime;

import jakarta.persistence.*;

@Entity
@Table(name = "users")
public class AppUser {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;

    @Column(nullable = false)
    public String full_name;

    @Column(nullable = false, unique = true)
    public String email;

    @Column(nullable = false)
    public String role;

    @Column(nullable = false)
    public OffsetDateTime created_at=OffsetDateTime.now();

    public AppUser() {
    }

}