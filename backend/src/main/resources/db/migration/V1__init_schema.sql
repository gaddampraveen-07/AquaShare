-- AquaShare Smart Water Resource Management System
-- Flyway V1: Complete 30-Table Normalized Relational Schema

CREATE TABLE roles (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(40) NOT NULL UNIQUE,
    description VARCHAR(255)
);

CREATE TABLE users (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    full_name VARCHAR(120) NOT NULL,
    email VARCHAR(150) NOT NULL UNIQUE,
    mobile_number VARCHAR(20) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    active BOOLEAN NOT NULL DEFAULT TRUE,
    email_verified BOOLEAN NOT NULL DEFAULT FALSE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE user_roles (
    user_id BIGINT NOT NULL,
    role_id BIGINT NOT NULL,
    PRIMARY KEY (user_id, role_id),
    CONSTRAINT fk_user_roles_user FOREIGN KEY (user_id) REFERENCES users (id) ON DELETE CASCADE,
    CONSTRAINT fk_user_roles_role FOREIGN KEY (role_id) REFERENCES roles (id) ON DELETE CASCADE
);

CREATE TABLE apartments (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(150) NOT NULL,
    address VARCHAR(300) NOT NULL,
    city VARCHAR(80) NOT NULL DEFAULT 'Hyderabad',
    pincode VARCHAR(15) NOT NULL,
    latitude DECIMAL(10, 7) NOT NULL,
    longitude DECIMAL(10, 7) NOT NULL,
    total_blocks INT NOT NULL DEFAULT 1,
    total_flats INT NOT NULL DEFAULT 1,
    resident_count INT NOT NULL DEFAULT 1,
    manager_id BIGINT NOT NULL,
    monthly_water_charge_per_flat DECIMAL(10, 2) NOT NULL DEFAULT 0.00,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_apartments_manager FOREIGN KEY (manager_id) REFERENCES users (id)
);

CREATE TABLE apartment_blocks (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    apartment_id BIGINT NOT NULL,
    block_name VARCHAR(60) NOT NULL,
    total_floors INT NOT NULL DEFAULT 1,
    total_flats INT NOT NULL DEFAULT 1,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_blocks_apartment FOREIGN KEY (apartment_id) REFERENCES apartments (id) ON DELETE CASCADE
);

CREATE TABLE apartment_residents (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    apartment_id BIGINT NOT NULL,
    user_id BIGINT NOT NULL UNIQUE,
    block_name VARCHAR(60),
    flat_number VARCHAR(30) NOT NULL,
    family_members INT NOT NULL DEFAULT 1,
    verified BOOLEAN NOT NULL DEFAULT TRUE,
    joined_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_residents_apartment FOREIGN KEY (apartment_id) REFERENCES apartments (id) ON DELETE CASCADE,
    CONSTRAINT fk_residents_user FOREIGN KEY (user_id) REFERENCES users (id) ON DELETE CASCADE
);

CREATE TABLE apartment_invitations (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    apartment_id BIGINT NOT NULL,
    code VARCHAR(32) NOT NULL UNIQUE,
    max_uses INT NOT NULL DEFAULT 50,
    used_count INT NOT NULL DEFAULT 0,
    active BOOLEAN NOT NULL DEFAULT TRUE,
    expires_at TIMESTAMP NOT NULL,
    created_by BIGINT NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_invitations_apartment FOREIGN KEY (apartment_id) REFERENCES apartments (id) ON DELETE CASCADE,
    CONSTRAINT fk_invitations_creator FOREIGN KEY (created_by) REFERENCES users (id)
);

CREATE TABLE water_tanks (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    apartment_id BIGINT NOT NULL,
    tank_name VARCHAR(100) NOT NULL,
    tank_type VARCHAR(40) NOT NULL DEFAULT 'OVERHEAD',
    capacity_litres DECIMAL(12, 2) NOT NULL,
    current_level_litres DECIMAL(12, 2) NOT NULL DEFAULT 0.00,
    min_threshold_litres DECIMAL(12, 2) NOT NULL DEFAULT 1000.00,
    under_maintenance BOOLEAN NOT NULL DEFAULT FALSE,
    maintenance_notes VARCHAR(500),
    last_reading_at TIMESTAMP NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_tanks_apartment FOREIGN KEY (apartment_id) REFERENCES apartments (id) ON DELETE CASCADE
);

CREATE TABLE water_level_readings (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    tank_id BIGINT NOT NULL,
    apartment_id BIGINT NOT NULL,
    level_litres DECIMAL(12, 2) NOT NULL,
    consumption_litres DECIMAL(12, 2) NOT NULL DEFAULT 0.00,
    municipal_supply_litres DECIMAL(12, 2) NOT NULL DEFAULT 0.00,
    tanker_supply_litres DECIMAL(12, 2) NOT NULL DEFAULT 0.00,
    source_type VARCHAR(30) NOT NULL DEFAULT 'MANUAL',
    notes VARCHAR(500),
    recorded_by BIGINT,
    recorded_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_readings_tank FOREIGN KEY (tank_id) REFERENCES water_tanks (id) ON DELETE CASCADE,
    CONSTRAINT fk_readings_apartment FOREIGN KEY (apartment_id) REFERENCES apartments (id) ON DELETE CASCADE,
    CONSTRAINT fk_readings_user FOREIGN KEY (recorded_by) REFERENCES users (id)
);

CREATE TABLE water_consumption_records (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    apartment_id BIGINT NOT NULL,
    tank_id BIGINT,
    period_start TIMESTAMP NOT NULL,
    period_end TIMESTAMP NOT NULL,
    consumed_litres DECIMAL(12, 2) NOT NULL,
    hourly_rate_litres DECIMAL(12, 2) NOT NULL,
    municipal_input_litres DECIMAL(12, 2) NOT NULL DEFAULT 0.00,
    tanker_input_litres DECIMAL(12, 2) NOT NULL DEFAULT 0.00,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_consumption_apartment FOREIGN KEY (apartment_id) REFERENCES apartments (id) ON DELETE CASCADE,
    CONSTRAINT fk_consumption_tank FOREIGN KEY (tank_id) REFERENCES water_tanks (id) ON DELETE SET NULL
);

CREATE TABLE water_predictions (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    apartment_id BIGINT NOT NULL,
    remaining_water_litres DECIMAL(12, 2) NOT NULL,
    total_capacity_litres DECIMAL(12, 2) NOT NULL,
    avg_hourly_consumption DECIMAL(12, 2) NOT NULL,
    estimated_hours_remaining DECIMAL(10, 2) NOT NULL,
    estimated_depletion_time TIMESTAMP NULL,
    risk_level VARCHAR(20) NOT NULL,
    recommended_tanker_litres INT NOT NULL,
    recommended_booking_time TIMESTAMP NULL,
    confidence_indicator VARCHAR(30) NOT NULL,
    estimate_disclaimer VARCHAR(255) NOT NULL,
    predicted_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_predictions_apartment FOREIGN KEY (apartment_id) REFERENCES apartments (id) ON DELETE CASCADE
);

CREATE TABLE tanker_suppliers (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL UNIQUE,
    business_name VARCHAR(150) NOT NULL,
    license_number VARCHAR(80) NOT NULL UNIQUE,
    gst_number VARCHAR(40),
    address VARCHAR(300) NOT NULL,
    service_areas VARCHAR(500) NOT NULL,
    latitude DECIMAL(10, 7) NOT NULL,
    longitude DECIMAL(10, 7) NOT NULL,
    base_price_per_1000l DECIMAL(10, 2) NOT NULL DEFAULT 400.00,
    emergency_surcharge_pct DECIMAL(5, 2) NOT NULL DEFAULT 20.00,
    avg_delivery_minutes INT NOT NULL DEFAULT 120,
    rating DECIMAL(3, 2) NOT NULL DEFAULT 4.50,
    total_ratings INT NOT NULL DEFAULT 0,
    approval_status VARCHAR(30) NOT NULL DEFAULT 'PENDING',
    available BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_suppliers_user FOREIGN KEY (user_id) REFERENCES users (id)
);

CREATE TABLE tankers (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    supplier_id BIGINT NOT NULL,
    registration_number VARCHAR(40) NOT NULL UNIQUE,
    capacity_litres INT NOT NULL,
    price_per_trip DECIMAL(10, 2) NOT NULL,
    status VARCHAR(30) NOT NULL DEFAULT 'AVAILABLE',
    under_maintenance BOOLEAN NOT NULL DEFAULT FALSE,
    last_sanitized_at TIMESTAMP NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_tankers_supplier FOREIGN KEY (supplier_id) REFERENCES tanker_suppliers (id) ON DELETE CASCADE
);

CREATE TABLE drivers (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    supplier_id BIGINT NOT NULL,
    user_id BIGINT NOT NULL UNIQUE,
    license_number VARCHAR(60) NOT NULL UNIQUE,
    vehicle_assigned_id BIGINT NULL,
    available BOOLEAN NOT NULL DEFAULT TRUE,
    current_latitude DECIMAL(10, 7),
    current_longitude DECIMAL(10, 7),
    location_source VARCHAR(20) DEFAULT 'SIMULATED',
    last_location_at TIMESTAMP NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_drivers_supplier FOREIGN KEY (supplier_id) REFERENCES tanker_suppliers (id) ON DELETE CASCADE,
    CONSTRAINT fk_drivers_user FOREIGN KEY (user_id) REFERENCES users (id),
    CONSTRAINT fk_drivers_tanker FOREIGN KEY (vehicle_assigned_id) REFERENCES tankers (id) ON DELETE SET NULL
);

CREATE TABLE tanker_bookings (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    booking_code VARCHAR(40) NOT NULL UNIQUE,
    apartment_id BIGINT NOT NULL,
    supplier_id BIGINT NOT NULL,
    tanker_id BIGINT,
    driver_id BIGINT,
    requested_by BIGINT NOT NULL,
    requested_quantity_litres INT NOT NULL,
    actual_delivered_litres INT,
    total_price DECIMAL(12, 2) NOT NULL,
    priority VARCHAR(20) NOT NULL DEFAULT 'NORMAL',
    priority_score DECIMAL(5, 2) NOT NULL DEFAULT 0.00,
    status VARCHAR(30) NOT NULL DEFAULT 'PENDING',
    payment_status VARCHAR(20) NOT NULL DEFAULT 'PENDING',
    scheduled_delivery_time TIMESTAMP NOT NULL,
    dispatched_at TIMESTAMP NULL,
    arrived_at TIMESTAMP NULL,
    delivered_at TIMESTAMP NULL,
    delivery_address VARCHAR(300) NOT NULL,
    contact_phone VARCHAR(20) NOT NULL,
    notes VARCHAR(500),
    cancellation_reason VARCHAR(300),
    version BIGINT NOT NULL DEFAULT 0,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_bookings_apartment FOREIGN KEY (apartment_id) REFERENCES apartments (id),
    CONSTRAINT fk_bookings_supplier FOREIGN KEY (supplier_id) REFERENCES tanker_suppliers (id),
    CONSTRAINT fk_bookings_tanker FOREIGN KEY (tanker_id) REFERENCES tankers (id),
    CONSTRAINT fk_bookings_driver FOREIGN KEY (driver_id) REFERENCES drivers (id),
    CONSTRAINT fk_bookings_user FOREIGN KEY (requested_by) REFERENCES users (id)
);

CREATE TABLE booking_status_history (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    booking_id BIGINT NOT NULL,
    previous_status VARCHAR(30),
    new_status VARCHAR(30) NOT NULL,
    changed_by BIGINT,
    remarks VARCHAR(500),
    changed_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_bsh_booking FOREIGN KEY (booking_id) REFERENCES tanker_bookings (id) ON DELETE CASCADE,
    CONSTRAINT fk_bsh_user FOREIGN KEY (changed_by) REFERENCES users (id)
);

CREATE TABLE delivery_verifications (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    booking_id BIGINT NOT NULL UNIQUE,
    otp_hash VARCHAR(255) NOT NULL,
    otp_expires_at TIMESTAMP NOT NULL,
    attempts INT NOT NULL DEFAULT 0,
    max_attempts INT NOT NULL DEFAULT 5,
    verified BOOLEAN NOT NULL DEFAULT FALSE,
    verified_at TIMESTAMP NULL,
    verified_by BIGINT,
    actual_delivered_litres INT,
    discrepancy_notes VARCHAR(500),
    proof_reference VARCHAR(255),
    receipt_number VARCHAR(60),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_dv_booking FOREIGN KEY (booking_id) REFERENCES tanker_bookings (id) ON DELETE CASCADE,
    CONSTRAINT fk_dv_user FOREIGN KEY (verified_by) REFERENCES users (id)
);

CREATE TABLE shared_orders (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    order_code VARCHAR(40) NOT NULL UNIQUE,
    initiator_apartment_id BIGINT NOT NULL,
    supplier_id BIGINT,
    tanker_id BIGINT,
    recommended_capacity_litres INT NOT NULL,
    total_requested_litres INT NOT NULL,
    estimated_total_cost DECIMAL(12, 2) NOT NULL,
    individual_solo_cost_sum DECIMAL(12, 2) NOT NULL DEFAULT 0.00,
    status VARCHAR(30) NOT NULL DEFAULT 'OPEN',
    expires_at TIMESTAMP NOT NULL,
    scheduled_delivery_time TIMESTAMP NOT NULL,
    booking_id BIGINT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_so_initiator FOREIGN KEY (initiator_apartment_id) REFERENCES apartments (id),
    CONSTRAINT fk_so_supplier FOREIGN KEY (supplier_id) REFERENCES tanker_suppliers (id),
    CONSTRAINT fk_so_tanker FOREIGN KEY (tanker_id) REFERENCES tankers (id),
    CONSTRAINT fk_so_booking FOREIGN KEY (booking_id) REFERENCES tanker_bookings (id)
);

CREATE TABLE shared_order_participants (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    shared_order_id BIGINT NOT NULL,
    apartment_id BIGINT NOT NULL,
    requested_litres INT NOT NULL,
    calculated_cost DECIMAL(12, 2) NOT NULL,
    estimated_savings DECIMAL(12, 2) NOT NULL DEFAULT 0.00,
    confirmed BOOLEAN NOT NULL DEFAULT FALSE,
    status VARCHAR(30) NOT NULL DEFAULT 'JOINED',
    joined_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uq_shared_participant UNIQUE (shared_order_id, apartment_id),
    CONSTRAINT fk_sop_order FOREIGN KEY (shared_order_id) REFERENCES shared_orders (id) ON DELETE CASCADE,
    CONSTRAINT fk_sop_apartment FOREIGN KEY (apartment_id) REFERENCES apartments (id)
);

CREATE TABLE shared_order_deliveries (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    shared_order_id BIGINT NOT NULL,
    apartment_id BIGINT NOT NULL,
    allocated_litres INT NOT NULL,
    delivered_litres INT,
    delivery_status VARCHAR(30) NOT NULL DEFAULT 'PENDING',
    delivered_at TIMESTAMP NULL,
    CONSTRAINT fk_sod_order FOREIGN KEY (shared_order_id) REFERENCES shared_orders (id) ON DELETE CASCADE,
    CONSTRAINT fk_sod_apartment FOREIGN KEY (apartment_id) REFERENCES apartments (id)
);

CREATE TABLE payments (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    apartment_id BIGINT NOT NULL,
    booking_id BIGINT,
    shared_order_id BIGINT,
    amount DECIMAL(12, 2) NOT NULL,
    payment_method VARCHAR(40) NOT NULL DEFAULT 'SIMULATED_UPI',
    payment_provider VARCHAR(40) NOT NULL DEFAULT 'SIMULATED',
    payment_status VARCHAR(20) NOT NULL DEFAULT 'PENDING',
    transaction_reference VARCHAR(100) NOT NULL UNIQUE,
    is_simulated BOOLEAN NOT NULL DEFAULT TRUE,
    paid_at TIMESTAMP NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_payments_apartment FOREIGN KEY (apartment_id) REFERENCES apartments (id),
    CONSTRAINT fk_payments_booking FOREIGN KEY (booking_id) REFERENCES tanker_bookings (id),
    CONSTRAINT fk_payments_shared_order FOREIGN KEY (shared_order_id) REFERENCES shared_orders (id)
);

CREATE TABLE expenses (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    expense_code VARCHAR(40) NOT NULL UNIQUE,
    apartment_id BIGINT NOT NULL,
    booking_id BIGINT,
    payment_id BIGINT,
    category VARCHAR(40) NOT NULL,
    description VARCHAR(300) NOT NULL,
    amount DECIMAL(12, 2) NOT NULL,
    payment_method VARCHAR(40) NOT NULL DEFAULT 'SIMULATED_UPI',
    payment_status VARCHAR(20) NOT NULL DEFAULT 'PENDING',
    transaction_reference VARCHAR(100),
    expense_date TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_by BIGINT,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_expenses_apartment FOREIGN KEY (apartment_id) REFERENCES apartments (id),
    CONSTRAINT fk_expenses_booking FOREIGN KEY (booking_id) REFERENCES tanker_bookings (id),
    CONSTRAINT fk_expenses_payment FOREIGN KEY (payment_id) REFERENCES payments (id),
    CONSTRAINT fk_expenses_user FOREIGN KEY (created_by) REFERENCES users (id)
);

CREATE TABLE notifications (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    apartment_id BIGINT,
    title VARCHAR(180) NOT NULL,
    message VARCHAR(600) NOT NULL,
    category VARCHAR(40) NOT NULL,
    severity VARCHAR(20) NOT NULL DEFAULT 'INFO',
    event_key VARCHAR(120),
    is_read BOOLEAN NOT NULL DEFAULT FALSE,
    read_at TIMESTAMP NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_notifications_user FOREIGN KEY (user_id) REFERENCES users (id) ON DELETE CASCADE,
    CONSTRAINT fk_notifications_apartment FOREIGN KEY (apartment_id) REFERENCES apartments (id) ON DELETE CASCADE
);

CREATE TABLE complaints (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    apartment_id BIGINT NOT NULL,
    submitted_by BIGINT NOT NULL,
    category VARCHAR(40) NOT NULL,
    title VARCHAR(180) NOT NULL,
    description VARCHAR(1000) NOT NULL,
    status VARCHAR(30) NOT NULL DEFAULT 'OPEN',
    resolution_notes VARCHAR(600),
    resolved_by BIGINT,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_complaints_apartment FOREIGN KEY (apartment_id) REFERENCES apartments (id) ON DELETE CASCADE,
    CONSTRAINT fk_complaints_user FOREIGN KEY (submitted_by) REFERENCES users (id),
    CONSTRAINT fk_complaints_resolver FOREIGN KEY (resolved_by) REFERENCES users (id)
);

CREATE TABLE feedback (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    booking_id BIGINT NOT NULL UNIQUE,
    apartment_id BIGINT NOT NULL,
    supplier_id BIGINT NOT NULL,
    submitted_by BIGINT NOT NULL,
    rating INT NOT NULL,
    comments VARCHAR(600),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_feedback_booking FOREIGN KEY (booking_id) REFERENCES tanker_bookings (id) ON DELETE CASCADE,
    CONSTRAINT fk_feedback_apartment FOREIGN KEY (apartment_id) REFERENCES apartments (id),
    CONSTRAINT fk_feedback_supplier FOREIGN KEY (supplier_id) REFERENCES tanker_suppliers (id),
    CONSTRAINT fk_feedback_user FOREIGN KEY (submitted_by) REFERENCES users (id)
);

CREATE TABLE announcements (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    apartment_id BIGINT NULL,
    created_by BIGINT NOT NULL,
    title VARCHAR(180) NOT NULL,
    content VARCHAR(1500) NOT NULL,
    target_role VARCHAR(40) DEFAULT 'ALL',
    active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_announcements_apartment FOREIGN KEY (apartment_id) REFERENCES apartments (id) ON DELETE CASCADE,
    CONSTRAINT fk_announcements_user FOREIGN KEY (created_by) REFERENCES users (id)
);

CREATE TABLE password_reset_tokens (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    token_hash VARCHAR(255) NOT NULL UNIQUE,
    expires_at TIMESTAMP NOT NULL,
    used BOOLEAN NOT NULL DEFAULT FALSE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_prt_user FOREIGN KEY (user_id) REFERENCES users (id) ON DELETE CASCADE
);

CREATE TABLE refresh_tokens (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    token_hash VARCHAR(255) NOT NULL UNIQUE,
    expires_at TIMESTAMP NOT NULL,
    revoked BOOLEAN NOT NULL DEFAULT FALSE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_rt_user FOREIGN KEY (user_id) REFERENCES users (id) ON DELETE CASCADE
);

CREATE TABLE audit_logs (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    actor_user_id BIGINT,
    actor_email VARCHAR(150),
    action VARCHAR(80) NOT NULL,
    entity_type VARCHAR(60) NOT NULL,
    entity_id VARCHAR(60),
    details VARCHAR(1000),
    ip_address VARCHAR(60),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE system_settings (
    setting_key VARCHAR(80) PRIMARY KEY,
    setting_value VARCHAR(255) NOT NULL,
    description VARCHAR(300),
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- Indexes for query performance
CREATE INDEX idx_tanks_apartment ON water_tanks (apartment_id);
CREATE INDEX idx_readings_tank_time ON water_level_readings (tank_id, recorded_at);
CREATE INDEX idx_consumption_apt_time ON water_consumption_records (apartment_id, period_end);
CREATE INDEX idx_predictions_apt_time ON water_predictions (apartment_id, predicted_at);
CREATE INDEX idx_bookings_apt_status ON tanker_bookings (apartment_id, status);
CREATE INDEX idx_bookings_sup_status ON tanker_bookings (supplier_id, status);
CREATE INDEX idx_bookings_tanker_time ON tanker_bookings (tanker_id, scheduled_delivery_time);
CREATE INDEX idx_bookings_priority ON tanker_bookings (priority, priority_score);
CREATE INDEX idx_notifications_user_read ON notifications (user_id, is_read, created_at);
CREATE INDEX idx_notifications_event_key ON notifications (event_key);
CREATE INDEX idx_expenses_apt_date ON expenses (apartment_id, expense_date);
CREATE INDEX idx_audit_created ON audit_logs (created_at);
