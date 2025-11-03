CREATE TABLE IF NOT EXISTS trades (
  id           BIGINT PRIMARY KEY AUTO_INCREMENT,
  proposer_id  VARCHAR(64) NOT NULL,
  responder_id VARCHAR(64) NOT NULL,
  status       VARCHAR(24) NOT NULL,
  note         VARCHAR(500),
  created_at   TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at   TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS trade_items (
  id        BIGINT PRIMARY KEY AUTO_INCREMENT,
  trade_id  BIGINT NOT NULL,
  book_id   BIGINT NOT NULL,
  owner_id  VARCHAR(64) NOT NULL,
  side      VARCHAR(16) NOT NULL, -- OFFERED or REQUESTED
  CONSTRAINT fk_trade_items_trade FOREIGN KEY (trade_id) REFERENCES trades(id)
);

CREATE TABLE IF NOT EXISTS trade_status_history (
  id        BIGINT PRIMARY KEY AUTO_INCREMENT,
  trade_id  BIGINT NOT NULL,
  status    VARCHAR(24) NOT NULL,
  by_user   VARCHAR(64) NOT NULL,
  note      VARCHAR(500),
  at_time   TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT fk_hist_trade FOREIGN KEY (trade_id) REFERENCES trades(id)
);

CREATE INDEX idx_trades_prop ON trades(proposer_id);
CREATE INDEX idx_trades_resp ON trades(responder_id);
CREATE INDEX idx_items_trade ON trade_items(trade_id);
