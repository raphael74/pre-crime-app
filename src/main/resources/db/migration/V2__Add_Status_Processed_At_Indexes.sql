CREATE INDEX idx_outbox_status_processed_at ON outbox (status, processed_at);
CREATE INDEX idx_inbox_processed_at ON inbox (processed_at);
