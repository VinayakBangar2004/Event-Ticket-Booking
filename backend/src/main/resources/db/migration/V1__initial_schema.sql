CREATE TABLE users (
  id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
  full_name VARCHAR(120) NOT NULL,
  email VARCHAR(254) NOT NULL,
  password VARCHAR(255) NOT NULL,
  role VARCHAR(20) NOT NULL DEFAULT 'USER',
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  CONSTRAINT uk_users_email UNIQUE (email),
  CONSTRAINT chk_users_role CHECK (role IN ('USER', 'ADMIN'))
);

CREATE TABLE events (
  id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
  event_code VARCHAR(40) NOT NULL,
  name VARCHAR(180) NOT NULL,
  description TEXT NOT NULL,
  venue VARCHAR(180) NOT NULL,
  category VARCHAR(60) NOT NULL,
  event_date DATETIME NOT NULL,
  ticket_price DECIMAL(10,2) NOT NULL,
  total_seats INT NOT NULL,
  available_seats INT NOT NULL,
  image_url VARCHAR(1000),
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  CONSTRAINT uk_events_event_code UNIQUE (event_code),
  CONSTRAINT chk_events_ticket_price CHECK (ticket_price > 0),
  CONSTRAINT chk_events_seats CHECK (total_seats >= 1 AND available_seats >= 0 AND available_seats <= total_seats),
  INDEX idx_events_date (event_date),
  INDEX idx_events_category (category),
  INDEX idx_events_venue (venue)
);

CREATE TABLE bookings (
  id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
  booking_reference VARCHAR(40) NOT NULL,
  user_id BIGINT NOT NULL,
  event_id BIGINT NOT NULL,
  tickets INT NOT NULL,
  ticket_price_at_booking DECIMAL(10,2) NOT NULL,
  total_price DECIMAL(12,2) NOT NULL,
  booking_date DATETIME NOT NULL,
  status VARCHAR(20) NOT NULL,
  CONSTRAINT uk_bookings_reference UNIQUE (booking_reference),
  CONSTRAINT chk_bookings_tickets CHECK (tickets >= 1),
  CONSTRAINT chk_bookings_status CHECK (status IN ('CONFIRMED', 'CANCELLED')),
  CONSTRAINT fk_bookings_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE RESTRICT,
  CONSTRAINT fk_bookings_event FOREIGN KEY (event_id) REFERENCES events(id) ON DELETE RESTRICT,
  INDEX idx_bookings_user_date (user_id, booking_date),
  INDEX idx_bookings_event (event_id)
);
