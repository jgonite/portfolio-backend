CREATE TABLE daily_prices (
    id BIGSERIAL PRIMARY KEY,
    asset_id BIGINT NOT NULL REFERENCES assets(id),
    price_date DATE NOT NULL,
    close_price NUMERIC(18, 8) NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT NOW(),
    UNIQUE(asset_id, price_date)
);

CREATE INDEX idx_daily_prices_asset_date ON daily_prices(asset_id, price_date);
CREATE INDEX idx_daily_prices_date ON daily_prices(price_date);
