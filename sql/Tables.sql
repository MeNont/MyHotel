CREATE SEQUENCE guest_id_seq START 1;
CREATE SEQUENCE reservation_id_seq START 1;
CREATE SEQUENCE reservation_service_id_seq START 1;
CREATE SEQUENCE event_id_seq START 1;
CREATE SEQUENCE payment_id_seq START 1;
CREATE SEQUENCE user_id_seq START 1;
CREATE SEQUENCE catalog_id_seq START 1;
CREATE SEQUENCE event_area_id_seq START 1;

CREATE TABLE users(
	id VARCHAR(8) DEFAULT ('U' || LPAD(nextval('user_id_seq')::TEXT, 7, '0')),
	username VARCHAR(20) NOT NULL UNIQUE,
	password VARCHAR(255) NOT NULL,
	role VARCHAR(50) NOT NULL,
	is_active BOOLEAN NOT NULL DEFAULT TRUE,
	created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
	PRIMARY KEY (id),
	
	CONSTRAINT chk_user_role CHECK (role IN ('admin', 'receptionist', 'manager'))
);

CREATE TABLE room_categories(
    code VARCHAR(3), -- 'KNG', 'RGL'
    display_name VARCHAR(50) NOT NULL,-- 'King Oda', 'Standart Oda'
    PRIMARY KEY (code)
);

CREATE TABLE room_types(
	id VARCHAR(5), --KNG01, RGL01
	category_code VARCHAR(3) NOT NULL,
	capacity SMALLINT NOT NULL,
	price NUMERIC(10,2) NOT NULL,
	bed_description VARCHAR(120),
	PRIMARY KEY (id),
	FOREIGN KEY (category_code) REFERENCES room_categories(code),
	
	CONSTRAINT chk_capacity CHECK (capacity > 0),
	CONSTRAINT chk_price CHECK (price >= 0)
);

CREATE TABLE rooms(
	number VARCHAR(5),
	floor VARCHAR(5) NOT NULL ,
	type_id VARCHAR(5) NOT NULL,
	status VARCHAR(50) NOT NULL,
	PRIMARY KEY (number),
	FOREIGN KEY (type_id) REFERENCES room_types(id),
	
	CONSTRAINT chk_room_status CHECK (status IN ('available', 'occupied', 'dirty', 'maintenance'))
);

CREATE TABLE guests(
	id VARCHAR(8) DEFAULT ('G' || LPAD(nextval('guest_id_seq')::TEXT, 7, '0')),
	national_id VARCHAR(20) NOT NULL UNIQUE ,
	name VARCHAR(50) NOT NULL,
	surname VARCHAR(50) NOT NULL,
	phone VARCHAR(15) NOT NULL,
	email VARCHAR(50),
	created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
	PRIMARY KEY (id)
);

CREATE TABLE campaigns(
	id VARCHAR(8),
	room_type_id VARCHAR(5),
	type VARCHAR(12) NOT NULL, -- percentage, fixed
	discount NUMERIC(10,2) NOT NULL,
	start_time TIMESTAMPTZ NOT NULL,
	end_time TIMESTAMPTZ NOT NULL,
	created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
	PRIMARY KEY (id),
	FOREIGN KEY (room_type_id) REFERENCES room_types(id),
	
	CONSTRAINT chk_times CHECK (end_time > start_time)
);

CREATE TABLE reservations(
	id VARCHAR(8) DEFAULT ('R' || LPAD(nextval('reservation_id_seq')::TEXT, 7, '0')),
	room_number VARCHAR(5) NOT NULL,
	guest_id VARCHAR(8) NOT NULL,
	guest_count SMALLINT NOT NULL,
	price NUMERIC(10,2) NOT NULL,
	check_in DATE NOT NULL,
	check_out DATE NOT NULL,
	status VARCHAR(50) NOT NULL,
	campaign_id VARCHAR(8),
	created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
	PRIMARY KEY (id),
	FOREIGN KEY (room_number) REFERENCES rooms(number),
	FOREIGN KEY (guest_id) REFERENCES guests(id),
	FOREIGN KEY (campaign_id) REFERENCES campaigns(id),
	
	CONSTRAINT chk_reservation_dates CHECK (check_out > check_in),
	CONSTRAINT chk_guest_count CHECK (guest_count > 0),
	CONSTRAINT chk_price CHECK (price >= 0),
	CONSTRAINT chk_status CHECK (status IN ('pending', 'confirmed', 'checked_in', 'checked_out', 'cancelled'))
);

CREATE TABLE reservation_guests(
	reservation_id VARCHAR(8),
	guest_id VARCHAR(8),
	PRIMARY KEY (reservation_id, guest_id),
	FOREIGN KEY (reservation_id) REFERENCES reservations(id),
	FOREIGN KEY (guest_id) REFERENCES guests(id)
);

CREATE TABLE service_categories(
	category VARCHAR(50),
	PRIMARY KEY (category)
);

CREATE TABLE service_catalog(
	id VARCHAR(8) DEFAULT ('C' || LPAD(nextval('catalog_id_seq')::TEXT, 7, '0')),
	category VARCHAR(50) NOT NULL,
	product VARCHAR(50) NOT NULL,
	price NUMERIC(10,2) NOT NULL,
	PRIMARY KEY (id),
	FOREIGN KEY (category) REFERENCES service_categories(category),
	
	CONSTRAINT chk_price CHECK (price >= 0)
);

CREATE TABLE reservation_services(
	id VARCHAR(8) DEFAULT ('S' || LPAD(nextval('reservation_service_id_seq')::TEXT, 7, '0')),
	reservation_id VARCHAR(8) NOT NULL,
	service_id VARCHAR(8) NOT NULL,
	quantity SMALLINT NOT NULL,
	price NUMERIC(10,2) NOT NULL,
	ordered_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
	PRIMARY KEY (id),
	FOREIGN KEY (reservation_id) REFERENCES reservations(id),
	FOREIGN KEY (service_id) REFERENCES service_catalog(id),
	
	CONSTRAINT chk_quantity CHECK (quantity > 0),
	CONSTRAINT chk_price CHECK (price >= 0)
);

CREATE TABLE event_areas(
	id VARCHAR(8) DEFAULT ('A' || LPAD(nextval('event_area_id_seq')::TEXT, 7, '0')),
	name VARCHAR(50) NOT NULL,
	capacity SMALLINT NOT NULL,
	hourly_price NUMERIC(10,2) NOT NULL,
	daily_price NUMERIC(10,2) NOT NULL,
	PRIMARY KEY (id),
	
	CONSTRAINT chk_capacity CHECK (capacity > 0),
	CONSTRAINT chk_price1 CHECK (hourly_price >= 0),
	CONSTRAINT chk_price2 CHECK (daily_price >= 0)
);

CREATE TABLE event_bookings(
	id VARCHAR(8) DEFAULT ('E' || LPAD(nextval('event_id_seq')::TEXT, 7, '0')),
	type VARCHAR(50) NOT NULL,
	area_id VARCHAR(8) NOT NULL,
	guest_id VARCHAR(8) NOT NULL,
	guest_count SMALLINT NOT NULL,
	price NUMERIC(10,2) NOT NULL,
	description VARCHAR(120),
	start_time TIMESTAMPTZ NOT NULL,
	end_time TIMESTAMPTZ NOT NULL,
	created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
	PRIMARY KEY (id),
	FOREIGN KEY (area_id) REFERENCES event_areas(id),
	FOREIGN KEY (guest_id) REFERENCES guests(id),
	
	CONSTRAINT chk_times CHECK (end_time > start_time)
);

CREATE TABLE payments(
	id VARCHAR(8) DEFAULT ('P' || LPAD(nextval('payment_id_seq')::TEXT, 7, '0')),
    reservation_id VARCHAR(8),
    event_booking_id VARCHAR(8),
	type VARCHAR(20) NOT NULL, -- Cash, Credit Card, Bank Transfer
	amount NUMERIC(10,2) NOT NULL,
    completed_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    FOREIGN KEY (reservation_id) REFERENCES reservations(id),
    FOREIGN KEY (event_booking_id) REFERENCES event_bookings(id),

    CONSTRAINT chk_amount CHECK (amount > 0),
    CONSTRAINT chk_payment_type CHECK (type IN ('cash', 'credit_card', 'bank_transfer')),
    CONSTRAINT chk_payment_target CHECK (
        (reservation_id IS NOT NULL AND event_booking_id IS NULL) OR
        (reservation_id IS NULL AND event_booking_id IS NOT NULL)
    )
);