# Shipment Telemetry & SLA Analytics Backend

A Spring Boot REST API for tracking multi-hub shipment lifecycles, ingesting idempotent telemetry scan events, and computing checkpoint dwell times and SLA compliance backed by PostgreSQL (Neon).

## Architecture

- **Controller Layer (`TelemetryController`)**: Exposes REST endpoints for users, shipments, scan events, and SLA reports; returns clean response DTOs.
- **Service Layer (`TelemetryService`)**: Enforces `idempotency_key` deduplication, shipment state invariants, checkpoint dwell-time aggregation, and SLA breach/delay calculations.
- **Persistence Layer (Spring Data JPA + PostgreSQL)**: Normalized schema (`users`, `shipments`, `shipment_events`) with foreign keys, `CHECK` constraints, `TIMESTAMPTZ` columns, and indexes.
- **Exception Handling (`@RestControllerAdvice`)**: Returns consistent JSON error payloads for `400`, `404`, and `409` responses.

## Database Schema Summary

- `users`: `id` (PK), `full_name`, `email` (unique), `role` (`SENDER`, `RECEIVER`, `DISPATCHER`, `ADMIN`), `created_at` (`TIMESTAMPTZ`).
- `shipments`: `id` (PK), `tracking_code` (unique), `sender_id` (FK -> `users.id`), `origin_hub`, `destination_hub`, `current_status`, `sla_deadline` (`TIMESTAMPTZ`), `delivered_at` (`TIMESTAMPTZ`), `created_at` (`TIMESTAMPTZ`).
- `shipment_events`: `id` (PK), `shipment_id` (FK -> `shipments.id` ON DELETE CASCADE), `idempotency_key` (unique), `event_type`, `checkpoint_code`, `occurred_at` (`TIMESTAMPTZ`), `notes`, `created_at` (`TIMESTAMPTZ`).
- **Indexes**: `idx_shipments_status` on `shipments(current_status)` and `idx_events_shipment_time` on `shipment_events(shipment_id, occurred_at)`.

## Key Design Decisions

1. **Idempotent Event Ingestion (`idempotency_key`)**: Warehouse/hub scanners and network retries can send duplicate payloads. A unique `idempotency_key` ensures retries are safely deduplicated instead of creating duplicate events or corrupting shipment state.
2. **Timezone-Safe Timestamps (`TIMESTAMPTZ` / `Instant`)**: Storing event and SLA timestamps as timezone-aware instants prevents local-time vs. server-time drift across hubs and time zones.
3. **Checkpoint Dwell Time & SLA Calculation**: Ordered events (`occurred_at`) along a shipment's timeline allow computing time spent at checkpoints and comparing delivery/current timestamps against `sla_deadline`.

## Running Locally

Set environment variables before starting the app (never commit database credentials):

```powershell
$env:DB_URL="jdbc:postgresql://<your-neon-host>/neondb?sslmode=require"
$env:DB_USERNAME="<your-neon-username>"
$env:DB_PASSWORD="<your-neon-password>"
.\mvnw spring-boot:run