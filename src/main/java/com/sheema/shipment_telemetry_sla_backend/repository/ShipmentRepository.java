package com.sheema.shipment_telemetry_sla_backend.repository;

import java.util.*;
import org.springframework.data.jpa.repository.JpaRepository;
import com.sheema.shipment_telemetry_sla_backend.model.Shipment;

public interface ShipmentRepository extends JpaRepository<Shipment, Long> {
    Optional<Shipment> findByTrackingCode(String trackingCode);
    List<Shipment> findByCurrentStatus(String currentStatus);
}
