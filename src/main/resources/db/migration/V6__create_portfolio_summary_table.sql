CREATE TABLE portfolio_summary (
    id BIGSERIAL PRIMARY KEY,
    summary_date DATE NOT NULL UNIQUE,
    total_market_value NUMERIC(18, 8),
    total_quota_value NUMERIC(18, 8),
    total_quota_quantity NUMERIC(18, 8),
    daily_gross_return NUMERIC(18, 8),
    cumulative_gross_return NUMERIC(18, 8),
    return_pct NUMERIC(18, 8),
    created_at TIMESTAMP NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_portfolio_summary_date ON portfolio_summary(summary_date);
