CREATE TABLE IF NOT EXISTS users (
    id BIGSERIAL PRIMARY KEY,
    full_name VARCHAR(120) NOT NULL,
    email VARCHAR(160) NOT NULL UNIQUE,
    role VARCHAR(30) NOT NULL CHECK (role IN ('SENDER', 'RECEIVER', 'DISPATCHER', 'ADMIN')),
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE IF NOT EXISTS shipments (
    id BIGSERIAL PRIMARY KEY,
    tracking_code VARCHAR(64) NOT NULL UNIQUE,
    sender_id BIGINT NOT NULL REFERENCES users(id),
    origin_hub VARCHAR(80) NOT NULL,
    destination_hub VARCHAR(80) NOT NULL,
    current_status VARCHAR(30) NOT NULL CHECK (
        current_status IN ('CREATED', 'PICKED_UP', 'IN_TRANSIT', 'AT_HUB', 'OUT_FOR_DELIVERY', 'DELIVERED', 'DELAYED', 'CANCELLED')
    ),
    sla_deadline TIMESTAMPTZ NOT NULL,
    delivered_at TIMESTAMPTZ,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE IF NOT EXISTS shipment_events (
    id BIGSERIAL PRIMARY KEY,
    shipment_id BIGINT NOT NULL REFERENCES shipments(id) ON DELETE CASCADE,
    idempotency_key VARCHAR(128) NOT NULL UNIQUE,
    event_type VARCHAR(30) NOT NULL CHECK (
        event_type IN ('CREATED', 'PICKED_UP', 'HUB_ARRIVAL', 'HUB_DEPARTURE', 'OUT_FOR_DELIVERY', 'DELIVERED', 'EXCEPTION')
    ),
    checkpoint_code VARCHAR(60) NOT NULL,
    occurred_at TIMESTAMPTZ NOT NULL,
    notes TEXT,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX IF NOT EXISTS idx_shipments_status ON shipments(current_status);
CREATE INDEX IF NOT EXISTS idx_events_shipment_time ON shipment_events(shipment_id, occurred_at);