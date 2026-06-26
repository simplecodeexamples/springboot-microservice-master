CREATE TABLE IF NOT EXISTS transfers (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  from_account_id BIGINT NOT NULL,
  to_account_id BIGINT NOT NULL,
  amount DECIMAL(19,4) NOT NULL,
  status VARCHAR(32) NOT NULL,
  created_at TIMESTAMP(6) NOT NULL
);

CREATE TABLE IF NOT EXISTS outbox_events (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  aggregate_type VARCHAR(100) NOT NULL,
  aggregate_id VARCHAR(100) NOT NULL,
  event_type VARCHAR(100) NOT NULL,
  payload TEXT NOT NULL,
  created_at TIMESTAMP(6) NOT NULL,
  processed_at TIMESTAMP(6) NULL
);

CREATE INDEX idx_outbox_processed_at ON outbox_events(processed_at);
CREATE INDEX idx_outbox_created_at ON outbox_events(created_at);

