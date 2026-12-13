package com.sheema.shipment_telemetry_sla_backend.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.sheema.shipment_telemetry_sla_backend.model.AppUser;

public interface UserRepository extends JpaRepository<AppUser, Long> {}
