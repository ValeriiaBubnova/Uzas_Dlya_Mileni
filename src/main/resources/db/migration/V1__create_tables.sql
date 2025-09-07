CREATE TABLE hotels (
                        id BIGSERIAL PRIMARY KEY,
                        name VARCHAR(255) NOT NULL,
                        address VARCHAR(255)
);


CREATE TABLE rooms (
                       id BIGSERIAL PRIMARY KEY,
                       hotel_id BIGINT NOT NULL REFERENCES hotels(id) ON DELETE CASCADE,
                       room_number VARCHAR(50) NOT NULL,
                       type VARCHAR(20) NOT NULL CHECK (type IN ('SINGLE', 'DOUBLE', 'SUITE', 'APARTMENT')),
                       price DECIMAL(10,2) NOT NULL
);


CREATE TABLE bookings (
                          id BIGSERIAL PRIMARY KEY,
                          user_id BIGINT NOT NULL,
                          room_id BIGINT NOT NULL REFERENCES rooms(id) ON DELETE CASCADE,
                          status VARCHAR(20) NOT NULL CHECK (status IN ('BOOKED', 'PAID', 'CANCELLED', 'EXPIRED')),
                          check_out TIMESTAMP,
                          expires_at TIMESTAMP
);