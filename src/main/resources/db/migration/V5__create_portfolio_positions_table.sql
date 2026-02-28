CREATE TABLE portfolio_positions (
    id BIGSERIAL PRIMARY KEY,
    asset_id BIGINT NOT NULL REFERENCES assets(id),
    position_date DATE NOT NULL,
    quantity NUMERIC(18, 8) NOT NULL,
    quota_value NUMERIC(18, 8) NOT NULL,
    quota_quantity NUMERIC(18, 8) NOT NULL,
    market_value NUMERIC(18, 8),      -- quantity * close_price
    gross_return NUMERIC(18, 8),      -- day's gross return in currency
    cumulative_gross_return NUMERIC(18, 8),  -- accumulated gross return
    return_pct NUMERIC(18, 8),        -- (quota_value / 10 - 1) * 100
    created_at TIMESTAMP NOT NULL DEFAULT NOW(),
    UNIQUE(asset_id, position_date)
);

CREATE INDEX idx_portfolio_positions_asset_date ON portfolio_positions(asset_id, position_date);
CREATE INDEX idx_portfolio_positions_date ON portfolio_positions(position_date);
