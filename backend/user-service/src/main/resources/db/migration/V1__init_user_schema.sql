CREATE TABLE IF NOT EXISTS users (
  id           VARCHAR(36)  NOT NULL,
  username     VARCHAR(50)  NOT NULL,
  email        VARCHAR(255) NOT NULL,
  full_name    VARCHAR(100) NULL,
  phone        VARCHAR(20)  NULL,
  bio          TEXT         NULL,
  avatar_path  VARCHAR(255) NULL,
  is_active    TINYINT(1)   NOT NULL DEFAULT 1,
  created_at   TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at   TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  CONSTRAINT pk_users PRIMARY KEY (id),
  CONSTRAINT uk_users_username UNIQUE (username),
  CONSTRAINT uk_users_email    UNIQUE (email)
);
