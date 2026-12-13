package com.sheema.shipment_telemetry_sla_backend.controller;

import com.sheema.shipment_telemetry_sla_backend.dto.CreateShipmentRequest;
import com.sheema.shipment_telemetry_sla_backend.dto.EventRequest;
import com.sheema.shipment_telemetry_sla_backend.dto.SlaReportResponse;
import com.sheema.shipment_telemetry_sla_backend.model.AppUser;
import com.sheema.shipment_telemetry_sla_backend.model.Shipment;
import com.sheema.shipment_telemetry_sla_backend.model.ShipmentEvent;
import com.sheema.shipment_telemetry_sla_backend.service.TelemetryService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
public class TelemetryController {

    private final TelemetryService telemetryService;

    public TelemetryController(TelemetryService telemetryService) {
        this.telemetryService = telemetryService;
    }

    // 1. Create a user (sender) -> POST /api/users
    @PostMapping("/users")
    public ResponseEntity<AppUser> createUser(@Valid @RequestBody AppUser user) {
        AppUser created = telemetryService.createUser(user);
        return new ResponseEntity<>(created, HttpStatus.CREATED);
    }

    // 2. Create a shipment -> POST /api/shipments
    @PostMapping("/shipments")
    public ResponseEntity<Shipment> createShipment(@Valid @RequestBody CreateShipmentRequest request) {
        Shipment created = telemetryService.createShipment(request);
        return new ResponseEntity<>(created, HttpStatus.CREATED);
    }

    // 3. Get all shipments or filter by status -> GET /api/shipments?status=IN_TRANSIT
    @GetMapping("/shipments")
    public ResponseEntity<List<Shipment>> getShipments(
            @RequestParam(required = false) String status) {
        return new ResponseEntity<>(telemetryService.getShipments(status), HttpStatus.OK);
    }

    // 4. Get shipment details by tracking code -> GET /api/shipments/{trackingCode}
    @GetMapping("/shipments/{trackingCode}")
    public ResponseEntity<Shipment> getShipment(@PathVariable String trackingCode) {
        return new ResponseEntity<>(telemetryService.getShipmentByTrackingCode(trackingCode), HttpStatus.OK);
    }

    // 5. Get ordered scan events for a shipment -> GET /api/shipments/{trackingCode}/events
    @GetMapping("/shipments/{trackingCode}/events")
    public ResponseEntity<List<ShipmentEvent>> getShipmentEvents(@PathVariable String trackingCode) {
        return new ResponseEntity<>(telemetryService.getShipmentEvents(trackingCode), HttpStatus.OK);
    }

    // 6. Record a scan event idempotently -> POST /api/shipments/{trackingCode}/events
    @PostMapping("/shipments/{trackingCode}/events")
    public ResponseEntity<ShipmentEvent> recordEvent(
            @PathVariable String trackingCode,
            @Valid @RequestBody EventRequest request) {
        ShipmentEvent saved = telemetryService.recordEvent(trackingCode, request);
        return new ResponseEntity<>(saved, HttpStatus.CREATED);
    }

    // 7. Get SLA report & checkpoint dwell times -> GET /api/shipments/{trackingCode}/sla
    @GetMapping("/shipments/{trackingCode}/sla")
    public ResponseEntity<SlaReportResponse> getSlaReport(@PathVariable String trackingCode) {
        return new ResponseEntity<>(telemetryService.calculateSlaReport(trackingCode), HttpStatus.OK);
    }
}