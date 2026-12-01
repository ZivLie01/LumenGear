CREATE TABLE users (
  id BIGINT NOT NULL AUTO_INCREMENT,
  username VARCHAR(64) NOT NULL,
  password_hash VARCHAR(255) NOT NULL,
  display_name VARCHAR(64) NOT NULL,
  role VARCHAR(32) NOT NULL,
  phone VARCHAR(32) NULL,
  enabled BIT(1) NOT NULL,
  created_at DATETIME(6) NOT NULL,
  PRIMARY KEY (id),
  UNIQUE KEY uk_users_username (username)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE gear_items (
  id BIGINT NOT NULL AUTO_INCREMENT,
  asset_code VARCHAR(64) NOT NULL,
  name VARCHAR(128) NOT NULL,
  category VARCHAR(64) NOT NULL,
  brand VARCHAR(64) NULL,
  model VARCHAR(64) NULL,
  serial_no VARCHAR(64) NULL,
  status VARCHAR(32) NOT NULL,
  location VARCHAR(128) NULL,
  description VARCHAR(500) NULL,
  qr_token VARCHAR(64) NOT NULL,
  created_at DATETIME(6) NOT NULL,
  updated_at DATETIME(6) NOT NULL,
  PRIMARY KEY (id),
  UNIQUE KEY uk_gear_asset_code (asset_code),
  UNIQUE KEY uk_gear_qr_token (qr_token)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE gear_accessories (
  id BIGINT NOT NULL AUTO_INCREMENT,
  gear_item_id BIGINT NOT NULL,
  accessory_type VARCHAR(32) NOT NULL,
  name VARCHAR(128) NOT NULL,
  expected_quantity INT NOT NULL,
  PRIMARY KEY (id),
  KEY idx_accessory_gear (gear_item_id),
  CONSTRAINT fk_accessory_gear FOREIGN KEY (gear_item_id) REFERENCES gear_items (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE borrow_requests (
  id BIGINT NOT NULL AUTO_INCREMENT,
  request_no VARCHAR(32) NOT NULL,
  borrower_id BIGINT NOT NULL,
  gear_item_id BIGINT NOT NULL,
  purpose VARCHAR(500) NOT NULL,
  expected_checkout_at DATETIME(6) NOT NULL,
  expected_return_at DATETIME(6) NOT NULL,
  status VARCHAR(32) NOT NULL,
  reject_reason VARCHAR(500) NULL,
  reviewer_id BIGINT NULL,
  reviewed_at DATETIME(6) NULL,
  created_at DATETIME(6) NOT NULL,
  PRIMARY KEY (id),
  UNIQUE KEY uk_borrow_request_no (request_no),
  KEY idx_borrow_borrower (borrower_id),
  KEY idx_borrow_gear (gear_item_id),
  KEY idx_borrow_status (status),
  CONSTRAINT fk_borrow_borrower FOREIGN KEY (borrower_id) REFERENCES users (id),
  CONSTRAINT fk_borrow_gear FOREIGN KEY (gear_item_id) REFERENCES gear_items (id),
  CONSTRAINT fk_borrow_reviewer FOREIGN KEY (reviewer_id) REFERENCES users (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE checkout_records (
  id BIGINT NOT NULL AUTO_INCREMENT,
  request_id BIGINT NOT NULL,
  gear_item_id BIGINT NOT NULL,
  operator_id BIGINT NOT NULL,
  qr_payload VARCHAR(128) NOT NULL,
  checked_out_at DATETIME(6) NOT NULL,
  due_at DATETIME(6) NOT NULL,
  note VARCHAR(500) NULL,
  accessory_complete BIT(1) NOT NULL,
  PRIMARY KEY (id),
  UNIQUE KEY uk_checkout_request (request_id),
  CONSTRAINT fk_checkout_request FOREIGN KEY (request_id) REFERENCES borrow_requests (id),
  CONSTRAINT fk_checkout_gear FOREIGN KEY (gear_item_id) REFERENCES gear_items (id),
  CONSTRAINT fk_checkout_operator FOREIGN KEY (operator_id) REFERENCES users (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE return_records (
  id BIGINT NOT NULL AUTO_INCREMENT,
  request_id BIGINT NOT NULL,
  checkout_id BIGINT NOT NULL,
  gear_item_id BIGINT NOT NULL,
  operator_id BIGINT NOT NULL,
  qr_payload VARCHAR(128) NOT NULL,
  returned_at DATETIME(6) NOT NULL,
  item_condition VARCHAR(32) NOT NULL,
  note VARCHAR(500) NULL,
  accessory_complete BIT(1) NOT NULL,
  PRIMARY KEY (id),
  UNIQUE KEY uk_return_request (request_id),
  UNIQUE KEY uk_return_checkout (checkout_id),
  CONSTRAINT fk_return_request FOREIGN KEY (request_id) REFERENCES borrow_requests (id),
  CONSTRAINT fk_return_checkout FOREIGN KEY (checkout_id) REFERENCES checkout_records (id),
  CONSTRAINT fk_return_gear FOREIGN KEY (gear_item_id) REFERENCES gear_items (id),
  CONSTRAINT fk_return_operator FOREIGN KEY (operator_id) REFERENCES users (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE accessory_checks (
  id BIGINT NOT NULL AUTO_INCREMENT,
  phase VARCHAR(16) NOT NULL,
  checkout_id BIGINT NULL,
  return_id BIGINT NULL,
  accessory_id BIGINT NULL,
  accessory_type VARCHAR(32) NOT NULL,
  accessory_name VARCHAR(128) NOT NULL,
  expected_quantity INT NOT NULL,
  actual_quantity INT NOT NULL,
  matched BIT(1) NOT NULL,
  PRIMARY KEY (id),
  KEY idx_check_checkout (checkout_id),
  KEY idx_check_return (return_id),
  CONSTRAINT fk_check_checkout FOREIGN KEY (checkout_id) REFERENCES checkout_records (id),
  CONSTRAINT fk_check_return FOREIGN KEY (return_id) REFERENCES return_records (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE overdue_reminders (
  id BIGINT NOT NULL AUTO_INCREMENT,
  request_id BIGINT NOT NULL,
  borrower_id BIGINT NOT NULL,
  gear_item_id BIGINT NOT NULL,
  due_at DATETIME(6) NOT NULL,
  reminded_at DATETIME(6) NOT NULL,
  message VARCHAR(500) NOT NULL,
  status VARCHAR(32) NOT NULL,
  PRIMARY KEY (id),
  UNIQUE KEY uk_reminder_request (request_id),
  CONSTRAINT fk_reminder_request FOREIGN KEY (request_id) REFERENCES borrow_requests (id),
  CONSTRAINT fk_reminder_borrower FOREIGN KEY (borrower_id) REFERENCES users (id),
  CONSTRAINT fk_reminder_gear FOREIGN KEY (gear_item_id) REFERENCES gear_items (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE damage_records (
  id BIGINT NOT NULL AUTO_INCREMENT,
  request_id BIGINT NOT NULL,
  gear_item_id BIGINT NOT NULL,
  return_id BIGINT NULL,
  reporter_id BIGINT NOT NULL,
  description VARCHAR(1000) NOT NULL,
  severity VARCHAR(32) NOT NULL,
  created_at DATETIME(6) NOT NULL,
  PRIMARY KEY (id),
  KEY idx_damage_request (request_id),
  CONSTRAINT fk_damage_request FOREIGN KEY (request_id) REFERENCES borrow_requests (id),
  CONSTRAINT fk_damage_gear FOREIGN KEY (gear_item_id) REFERENCES gear_items (id),
  CONSTRAINT fk_damage_return FOREIGN KEY (return_id) REFERENCES return_records (id),
  CONSTRAINT fk_damage_reporter FOREIGN KEY (reporter_id) REFERENCES users (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
