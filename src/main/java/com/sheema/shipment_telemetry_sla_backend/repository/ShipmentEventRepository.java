package com.sheema.shipment_telemetry_sla_backend.repository;

import java.util.*;
import org.springframework.data.jpa.repository.JpaRepository;
import com.sheema.shipment_telemetry_sla_backend.model.ShipmentEvent;

public interface ShipmentEventRepository extends JpaRepository<ShipmentEvent, Long> {
    Optional<ShipmentEvent> findByIdempotencyKey(String idempotencyKey);

    List<ShipmentEvent> findByShipmentIdOrderByOccurredAtAsc(Long shipmentId);
}
