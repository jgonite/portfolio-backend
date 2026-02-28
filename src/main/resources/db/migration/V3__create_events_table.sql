CREATE TABLE events (
    id BIGSERIAL PRIMARY KEY,
    asset_id BIGINT NOT NULL REFERENCES assets(id),
    event_date DATE NOT NULL,
    event_type VARCHAR(20) NOT NULL,  -- DIVIDEND, INPLIT, SPLIT, BONIFICATION
    inplit_split_factor NUMERIC(18, 8),
    bonification_quantity NUMERIC(18, 8),
    dividend_value NUMERIC(18, 8),
    created_at TIMESTAMP NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_events_asset_id ON events(asset_id);
CREATE INDEX idx_events_date ON events(event_date);
CREATE INDEX idx_events_asset_date ON events(asset_id, event_date);
