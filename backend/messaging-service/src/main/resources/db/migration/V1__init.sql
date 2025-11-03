CREATE TABLE threads (
  id            VARCHAR(36)     NOT NULL PRIMARY KEY,
  exchange_id   VARCHAR(36)     NOT NULL UNIQUE,
  created_at    TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at    TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE thread_participants (
  thread_id     VARCHAR(36)     NOT NULL,
  user_id       VARCHAR(36)     NOT NULL,
  last_read_at  TIMESTAMP    NULL DEFAULT NULL,
  PRIMARY KEY (thread_id, user_id),
  CONSTRAINT fk_tp_thread FOREIGN KEY (thread_id) REFERENCES threads(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE messages (
  id             VARCHAR(36)     NOT NULL PRIMARY KEY,
  thread_id      VARCHAR(36)     NOT NULL,
  sender_user_id VARCHAR(36)     NOT NULL,
  content        VARCHAR(2000) NOT NULL,
  created_at     TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT fk_msg_thread FOREIGN KEY (thread_id) REFERENCES threads(id) ON DELETE CASCADE,
  INDEX idx_msg_thread_created (thread_id, created_at),
  INDEX idx_msg_sender (sender_user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
