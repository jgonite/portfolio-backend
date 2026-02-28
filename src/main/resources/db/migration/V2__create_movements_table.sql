CREATE TABLE movements (
    id BIGSERIAL PRIMARY KEY,
    asset_id BIGINT NOT NULL REFERENCES assets(id),
    movement_date DATE NOT NULL,
    operation VARCHAR(20) NOT NULL,  -- BUY, SELL, BONIFICATION, DIVIDEND
    quantity NUMERIC(18, 8) NOT NULL,
    price NUMERIC(18, 8) NOT NULL,
    source VARCHAR(20) NOT NULL DEFAULT 'IMPORT',  -- IMPORT, EVENT
    event_id BIGINT,  -- reference to originating event if source=EVENT
    created_at TIMESTAMP NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_movements_asset_id ON movements(asset_id);
CREATE INDEX idx_movements_date ON movements(movement_date);
CREATE INDEX idx_movements_asset_date ON movements(asset_id, movement_date);
