-- V4__processed_parcels.sql
CREATE TABLE processed_events (
    event_id   UUID PRIMARY KEY,
    handled_at TIMESTAMPTZ NOT NULL DEFAULT now()
);