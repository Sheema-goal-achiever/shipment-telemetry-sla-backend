package com.sheema.shipment_telemetry_sla_backend.service;

import com.sheema.shipment_telemetry_sla_backend.dto.CreateShipmentRequest;
import com.sheema.shipment_telemetry_sla_backend.dto.EventRequest;
import com.sheema.shipment_telemetry_sla_backend.dto.SlaReportResponse;
import com.sheema.shipment_telemetry_sla_backend.model.AppUser;
import com.sheema.shipment_telemetry_sla_backend.model.Shipment;
import com.sheema.shipment_telemetry_sla_backend.model.ShipmentEvent;
import com.sheema.shipment_telemetry_sla_backend.repository.ShipmentEventRepository;
import com.sheema.shipment_telemetry_sla_backend.repository.ShipmentRepository;
import com.sheema.shipment_telemetry_sla_backend.repository.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.Duration;
import java.time.OffsetDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
public class TelemetryService {

    private final UserRepository userRepository;
    private final ShipmentRepository shipmentRepository;
    private final ShipmentEventRepository eventRepository;

    public TelemetryService(
            UserRepository userRepository,
            ShipmentRepository shipmentRepository,
            ShipmentEventRepository eventRepository) {
        this.userRepository = userRepository;
        this.shipmentRepository = shipmentRepository;
        this.eventRepository = eventRepository;
    }

    // 1. Create a new user (helper so you can create a sender first)
    public AppUser createUser(AppUser user) {
        user.id = null;
        user.created_at = OffsetDateTime.now();
        return userRepository.save(user);
    }

    // 2. Create a new shipment
    @Transactional
    public Shipment createShipment(CreateShipmentRequest request) {
        AppUser sender = userRepository.findById(request.senderId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Sender not found"));

        if (shipmentRepository.findByTrackingCode(request.trackingCode).isPresent()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Tracking code already exists");
        }

        Shipment shipment = new Shipment();
        shipment.trackingCode = request.trackingCode;
        shipment.sender = sender;
        shipment.originHub = request.originHub;
        shipment.destinationHub = request.destinationHub;
        shipment.currentStatus = "CREATED";
        shipment.slaDeadline = request.slaDeadline;
        shipment.createdAt = OffsetDateTime.now();

        return shipmentRepository.save(shipment);
    }

    // 3. Get all shipments or filter by status
    public List<Shipment> getShipments(String status) {
        if (status != null && !status.isBlank()) {
            return shipmentRepository.findByCurrentStatus(status.toUpperCase());
        }
        return shipmentRepository.findAll();
    }

    // 4. Get single shipment by trackingCode
    public Shipment getShipmentByTrackingCode(String trackingCode) {
        return shipmentRepository.findByTrackingCode(trackingCode)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Shipment not found"));
    }

    // 5. Get ordered scan events for a shipment
    public List<ShipmentEvent> getShipmentEvents(String trackingCode) {
        Shipment shipment = getShipmentByTrackingCode(trackingCode);
        return eventRepository.findByShipmentIdOrderByOccurredAtAsc(shipment.id);
    }

    // 6. Idempotent event ingestion + state transition
    @Transactional
    public ShipmentEvent recordEvent(String trackingCode, EventRequest request) {
        // Step A: Idempotency check — if this scan key was already processed, return the saved event
        Optional<ShipmentEvent> existingEvent = eventRepository.findByIdempotencyKey(request.idempotencyKey);
        if (existingEvent.isPresent()) {
            return existingEvent.get();
        }

        Shipment shipment = getShipmentByTrackingCode(trackingCode);

        // Step B: Invariant check — block changes after shipment is already DELIVERED or CANCELLED
        if ("DELIVERED".equals(shipment.currentStatus) || "CANCELLED".equals(shipment.currentStatus)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Cannot add events to a shipment that is already " + shipment.currentStatus
            );
        }

        String normalizedEvent = request.eventType.toUpperCase();

        // Step C: Save the new event
        ShipmentEvent event = new ShipmentEvent();
        event.shipment = shipment;
        event.idempotencyKey = request.idempotencyKey;
        event.eventType = normalizedEvent;
        event.checkpointCode = request.checkpointCode;
        event.occurredAt = request.occurredAt;
        event.notes = request.notes;
        event.createdAt = OffsetDateTime.now();

        ShipmentEvent savedEvent = eventRepository.save(event);

        // Step D: Update shipment status based on event type
        shipment.currentStatus = mapEventToShipmentStatus(normalizedEvent);
        if ("DELIVERED".equals(normalizedEvent)) {
            shipment.deliveredAt = request.occurredAt;
        }
        shipmentRepository.save(shipment);

        return savedEvent;
    }

    // 7. Compute SLA compliance, delay minutes, and checkpoint dwell times
    public SlaReportResponse calculateSlaReport(String trackingCode) {
        Shipment shipment = getShipmentByTrackingCode(trackingCode);
        List<ShipmentEvent> events = eventRepository.findByShipmentIdOrderByOccurredAtAsc(shipment.id);

        // Calculate minutes spent at each checkpoint between consecutive scans
        Map<String, Long> dwellByCheckpoint = new LinkedHashMap<>();
        for (int i = 0; i < events.size() - 1; i++) {
            ShipmentEvent current = events.get(i);
            ShipmentEvent next = events.get(i + 1);

            long minutes = Math.max(0, Duration.between(current.occurredAt, next.occurredAt).toMinutes());
            dwellByCheckpoint.put(
                    current.checkpointCode,
                    dwellByCheckpoint.getOrDefault(current.checkpointCode, 0L) + minutes
            );
        }

        // Compare deliveredAt (or current time if not yet delivered) against slaDeadline
        OffsetDateTime comparisonTime = (shipment.deliveredAt != null)
                ? shipment.deliveredAt
                : OffsetDateTime.now();

        boolean onTime = !comparisonTime.isAfter(shipment.slaDeadline);
        long delayMinutes = onTime
                ? 0L
                : Duration.between(shipment.slaDeadline, comparisonTime).toMinutes();

        return new SlaReportResponse(
                shipment.trackingCode,
                shipment.currentStatus,
                shipment.slaDeadline,
                onTime,
                delayMinutes,
                dwellByCheckpoint
        );
    }

    private String mapEventToShipmentStatus(String eventType) {
        return switch (eventType) {
            case "CREATED" -> "CREATED";
            case "PICKED_UP" -> "PICKED_UP";
            case "HUB_ARRIVAL" -> "AT_HUB";
            case "HUB_DEPARTURE" -> "IN_TRANSIT";
            case "OUT_FOR_DELIVERY" -> "OUT_FOR_DELIVERY";
            case "DELIVERED" -> "DELIVERED";
            case "EXCEPTION" -> "DELAYED";
            default -> throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid eventType: " + eventType);
        };
    }
}