-- AquaShare Flyway V2: Realistic Hyderabad Development Seed Data
-- Note: Password for all demo accounts is generated via Application Seed Runner if needed,
-- and pre-hashed here using standard BCrypt ($2a$10$) for: AquaShare@123

-- Roles
INSERT INTO roles (id, name, description) VALUES
(1, 'ADMIN', 'Platform administrator'),
(2, 'APARTMENT_MANAGER', 'Residential apartment manager'),
(3, 'RESIDENT', 'Apartment resident'),
(4, 'TANKER_SUPPLIER', 'Water tanker supplier business owner'),
(5, 'DRIVER', 'Tanker delivery driver');

-- System Settings (Configurable Thresholds, Allocation Weights, Priority Weights)
INSERT INTO system_settings (setting_key, setting_value, description) VALUES
('prediction.normal_hours_threshold', '24', 'Hours remaining above which risk is NORMAL'),
('prediction.low_hours_threshold', '12', 'Hours remaining above which risk is LOW (<=24h)'),
('prediction.high_hours_threshold', '4', 'Hours remaining above which risk is HIGH (<=12h); <=4h is CRITICAL'),
('prediction.safety_buffer_hours', '1', 'Safety buffer hours added to supplier delivery lead time'),
('prediction.default_consumption_per_resident_lph', '6.0', 'Fallback hourly water consumption per resident in litres'),
('allocation.weight.delivery_time', '0.30', 'Weight for estimated delivery time'),
('allocation.weight.distance', '0.25', 'Weight for Haversine distance'),
('allocation.weight.price', '0.20', 'Weight for trip price'),
('allocation.weight.rating', '0.15', 'Weight for supplier rating'),
('allocation.weight.capacity', '0.10', 'Weight for capacity suitability'),
('priority.weight.shortage_severity', '0.40', 'Weight for water shortage severity'),
('priority.weight.remaining_time', '0.30', 'Weight for estimated hours remaining'),
('priority.weight.affected_residents', '0.20', 'Weight for number of affected residents'),
('priority.weight.waiting_time', '0.10', 'Weight for booking waiting time');

-- Demo password hash for "AquaShare@123" (BCrypt cost 10)
-- Verified in SeedPasswordVerifier / Auth integration tests
INSERT INTO users (id, full_name, email, mobile_number, password_hash, active, email_verified) VALUES
-- Admin (1)
(1, 'Ananya Rao', 'admin@aquashare.in', '9000000001', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', TRUE, TRUE),
-- Apartment Managers (2..6)
(2, 'Rajesh Kulkarni', 'manager.jubilee@aquashare.in', '9000000002', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', TRUE, TRUE),
(3, 'Priya Sharma', 'manager.gachibowli@aquashare.in', '9000000003', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', TRUE, TRUE),
(4, 'Vikram Reddy', 'manager.madhapur@aquashare.in', '9000000004', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', TRUE, TRUE),
(5, 'Kavitha Nair', 'manager.kondapur@aquashare.in', '9000000005', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', TRUE, TRUE),
(6, 'Suresh Babu', 'manager.banjara@aquashare.in', '9000000006', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', TRUE, TRUE),
-- Tanker Suppliers (7..9)
(7, 'Mahesh Yadav', 'supplier.deccan@aquashare.in', '9000000007', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', TRUE, TRUE),
(8, 'Ramesh Goud', 'supplier.manjeera@aquashare.in', '9000000008', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', TRUE, TRUE),
(9, 'Farhan Siddiqui', 'supplier.hyderabad@aquashare.in', '9000000009', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', TRUE, TRUE),
-- Drivers (10..19)
(10, 'Srinivas Rao', 'driver1@aquashare.in', '9000000010', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', TRUE, TRUE),
(11, 'Kiran Kumar', 'driver2@aquashare.in', '9000000011', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', TRUE, TRUE),
(12, 'Venkatesh N', 'driver3@aquashare.in', '9000000012', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', TRUE, TRUE),
(13, 'Imran Khan', 'driver4@aquashare.in', '9000000013', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', TRUE, TRUE),
(14, 'Balaji Naik', 'driver5@aquashare.in', '9000000014', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', TRUE, TRUE),
(15, 'Narsimha P', 'driver6@aquashare.in', '9000000015', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', TRUE, TRUE),
(16, 'Prakash M', 'driver7@aquashare.in', '9000000016', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', TRUE, TRUE),
(17, 'Ravi Teja', 'driver8@aquashare.in', '9000000017', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', TRUE, TRUE),
(18, 'Salman Ali', 'driver9@aquashare.in', '9000000018', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', TRUE, TRUE),
(19, 'Harish Verma', 'driver10@aquashare.in', '9000000019', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', TRUE, TRUE),
-- Residents (20..39)
(20, 'Aarav Mehta', 'resident1@aquashare.in', '9000000020', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', TRUE, TRUE),
(21, 'Divya Menon', 'resident2@aquashare.in', '9000000021', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', TRUE, TRUE),
(22, 'Rohan Verma', 'resident3@aquashare.in', '9000000022', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', TRUE, TRUE),
(23, 'Sneha Iyer', 'resident4@aquashare.in', '9000000023', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', TRUE, TRUE),
(24, 'Karthikeya S', 'resident5@aquashare.in', '9000000024', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', TRUE, TRUE),
(25, 'Meera Joshi', 'resident6@aquashare.in', '9000000025', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', TRUE, TRUE),
(26, 'Nikhil Deshmukh', 'resident7@aquashare.in', '9000000026', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', TRUE, TRUE),
(27, 'Pooja Hegde', 'resident8@aquashare.in', '9000000027', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', TRUE, TRUE),
(28, 'Siddharth Roy', 'resident9@aquashare.in', '9000000028', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', TRUE, TRUE),
(29, 'Anjali Gupta', 'resident10@aquashare.in', '9000000029', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', TRUE, TRUE),
(30, 'Varun Krishnan', 'resident11@aquashare.in', '9000000030', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', TRUE, TRUE),
(31, 'Lakshmi Prasad', 'resident12@aquashare.in', '9000000031', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', TRUE, TRUE),
(32, 'Tarun Malhotra', 'resident13@aquashare.in', '9000000032', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', TRUE, TRUE),
(33, 'Neha Kapoor', 'resident14@aquashare.in', '9000000033', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', TRUE, TRUE),
(34, 'Arjun Varma', 'resident15@aquashare.in', '9000000034', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', TRUE, TRUE),
(35, 'Swathi Reddy', 'resident16@aquashare.in', '9000000035', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', TRUE, TRUE),
(36, 'Deepak Chawla', 'resident17@aquashare.in', '9000000036', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', TRUE, TRUE),
(37, 'Bhavna Patel', 'resident18@aquashare.in', '9000000037', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', TRUE, TRUE),
(38, 'Gautam Sen', 'resident19@aquashare.in', '9000000038', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', TRUE, TRUE),
(39, 'Keerthi Suresh', 'resident20@aquashare.in', '9000000039', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', TRUE, TRUE);

INSERT INTO user_roles (user_id, role_id) VALUES
(1, 1),
(2, 2), (3, 2), (4, 2), (5, 2), (6, 2),
(7, 4), (8, 4), (9, 4),
(10, 5), (11, 5), (12, 5), (13, 5), (14, 5), (15, 5), (16, 5), (17, 5), (18, 5), (19, 5),
(20, 3), (21, 3), (22, 3), (23, 3), (24, 3), (25, 3), (26, 3), (27, 3), (28, 3), (29, 3),
(30, 3), (31, 3), (32, 3), (33, 3), (34, 3), (35, 3), (36, 3), (37, 3), (38, 3), (39, 3);

-- 5 Hyderabad Residential Apartments
INSERT INTO apartments (id, name, address, city, pincode, latitude, longitude, total_blocks, total_flats, resident_count, manager_id, monthly_water_charge_per_flat) VALUES
(1, 'Jubilee Crest Residency', 'Road No. 36, Jubilee Hills, Hyderabad', 'Hyderabad', '500033', 17.4326000, 78.4071000, 2, 40, 120, 2, 650.00),
(2, 'Gachibowli Lakeview Towers', 'Financial District Road, Gachibowli, Hyderabad', 'Hyderabad', '500032', 17.4401000, 78.3489000, 3, 72, 210, 3, 750.00),
(3, 'Madhapur Cyber Meadows', 'Ayyappa Society Main Rd, Madhapur, Hyderabad', 'Hyderabad', '500081', 17.4483000, 78.3915000, 2, 48, 145, 4, 600.00),
(4, 'Kondapur Botanica Enclave', 'Botanical Garden Rd, Kondapur, Hyderabad', 'Hyderabad', '500084', 17.4602000, 78.3596000, 2, 36, 110, 5, 580.00),
(5, 'Banjara Heritage Greens', 'Road No. 12, Banjara Hills, Hyderabad', 'Hyderabad', '500034', 17.4156000, 78.4347000, 2, 32, 95, 6, 800.00);

INSERT INTO apartment_blocks (apartment_id, block_name, total_floors, total_flats) VALUES
(1, 'Block A', 5, 20), (1, 'Block B', 5, 20),
(2, 'Tower 1', 8, 24), (2, 'Tower 2', 8, 24), (2, 'Tower 3', 8, 24),
(3, 'East Wing', 6, 24), (3, 'West Wing', 6, 24),
(4, 'Lotus', 6, 18), (4, 'Jasmine', 6, 18),
(5, 'Emerald', 4, 16), (5, 'Sapphire', 4, 16);

-- 20 Residents distributed across the 5 Hyderabad apartments
INSERT INTO apartment_residents (apartment_id, user_id, block_name, flat_number, family_members, verified) VALUES
(1, 20, 'Block A', 'A-101', 4, TRUE),
(1, 21, 'Block A', 'A-204', 3, TRUE),
(1, 22, 'Block B', 'B-302', 3, TRUE),
(1, 23, 'Block B', 'B-401', 2, TRUE),
(2, 24, 'Tower 1', 'T1-502', 4, TRUE),
(2, 25, 'Tower 1', 'T1-701', 3, TRUE),
(2, 26, 'Tower 2', 'T2-203', 5, TRUE),
(2, 27, 'Tower 3', 'T3-604', 2, TRUE),
(3, 28, 'East Wing', 'E-102', 3, TRUE),
(3, 29, 'East Wing', 'E-305', 4, TRUE),
(3, 30, 'West Wing', 'W-201', 3, TRUE),
(3, 31, 'West Wing', 'W-404', 2, TRUE),
(4, 32, 'Lotus', 'L-101', 4, TRUE),
(4, 33, 'Lotus', 'L-202', 3, TRUE),
(4, 34, 'Jasmine', 'J-301', 3, TRUE),
(4, 35, 'Jasmine', 'J-502', 2, TRUE),
(5, 36, 'Emerald', 'EM-101', 4, TRUE),
(5, 37, 'Emerald', 'EM-302', 3, TRUE),
(5, 38, 'Sapphire', 'SP-201', 3, TRUE),
(5, 39, 'Sapphire', 'SP-401', 2, TRUE);

-- Apartment Invitations
INSERT INTO apartment_invitations (apartment_id, code, max_uses, used_count, active, expires_at, created_by) VALUES
(1, 'JUBILEE-2026', 100, 4, TRUE, TIMESTAMPADD(DAY, 90, CURRENT_TIMESTAMP), 2),
(2, 'GACHIBOWLI-2026', 100, 4, TRUE, TIMESTAMPADD(DAY, 90, CURRENT_TIMESTAMP), 3),
(3, 'MADHAPUR-2026', 100, 4, TRUE, TIMESTAMPADD(DAY, 90, CURRENT_TIMESTAMP), 4),
(4, 'KONDAPUR-2026', 100, 4, TRUE, TIMESTAMPADD(DAY, 90, CURRENT_TIMESTAMP), 5),
(5, 'BANJARA-2026', 100, 4, TRUE, TIMESTAMPADD(DAY, 90, CURRENT_TIMESTAMP), 6);

-- Water Tanks (Apt 1 matches exact demonstration scenario: 10,000L capacity, 2,000L current!)
INSERT INTO water_tanks (id, apartment_id, tank_name, tank_type, capacity_litres, current_level_litres, min_threshold_litres, under_maintenance, last_reading_at) VALUES
(1, 1, 'Main Overhead Sump', 'OVERHEAD', 10000.00, 2000.00, 2500.00, FALSE, CURRENT_TIMESTAMP),
(2, 2, 'Tower Sump Alpha', 'UNDERGROUND', 30000.00, 14500.00, 5000.00, FALSE, CURRENT_TIMESTAMP),
(3, 2, 'Tower Overhead Beta', 'OVERHEAD', 20000.00, 9000.00, 3000.00, FALSE, CURRENT_TIMESTAMP),
(4, 3, 'Cyber Meadows Primary', 'OVERHEAD', 15000.00, 3200.00, 3500.00, FALSE, CURRENT_TIMESTAMP),
(5, 4, 'Botanica Sump', 'UNDERGROUND', 12000.00, 4200.00, 2500.00, FALSE, CURRENT_TIMESTAMP),
(6, 5, 'Banjara Reserve Tank', 'OVERHEAD', 15000.00, 11800.00, 3000.00, FALSE, CURRENT_TIMESTAMP);

-- Historical Water Level Readings & Consumption Records
-- Apartment 1 has steady 500 L/hr consumption so prediction yields 2000 / 500 = 4.0h CRITICAL!
INSERT INTO water_level_readings (tank_id, apartment_id, level_litres, consumption_litres, municipal_supply_litres, tanker_supply_litres, source_type, notes, recorded_by, recorded_at) VALUES
(1, 1, 5000.00, 500.00, 0.00, 0.00, 'MANUAL', 'Morning check', 2, TIMESTAMPADD(HOUR, -6, CURRENT_TIMESTAMP)),
(1, 1, 4000.00, 1000.00, 0.00, 0.00, 'MANUAL', 'Mid-day reading', 2, TIMESTAMPADD(HOUR, -4, CURRENT_TIMESTAMP)),
(1, 1, 3000.00, 1000.00, 0.00, 0.00, 'MANUAL', 'Afternoon drop', 2, TIMESTAMPADD(HOUR, -2, CURRENT_TIMESTAMP)),
(1, 1, 2000.00, 1000.00, 0.00, 0.00, 'MANUAL', 'Critical drop to 2000L', 2, CURRENT_TIMESTAMP),
(2, 2, 16000.00, 1500.00, 500.00, 0.00, 'MANUAL', 'Normal morning supply', 3, TIMESTAMPADD(HOUR, -3, CURRENT_TIMESTAMP)),
(2, 2, 14500.00, 1500.00, 0.00, 0.00, 'MANUAL', 'Afternoon reading', 3, CURRENT_TIMESTAMP),
(4, 3, 4400.00, 600.00, 0.00, 0.00, 'MANUAL', 'Pre-noon check', 4, TIMESTAMPADD(HOUR, -2, CURRENT_TIMESTAMP)),
(4, 3, 3200.00, 1200.00, 0.00, 0.00, 'MANUAL', 'High consumption spike', 4, CURRENT_TIMESTAMP),
(5, 4, 5200.00, 500.00, 0.00, 0.00, 'MANUAL', 'Routine check', 5, TIMESTAMPADD(HOUR, -2, CURRENT_TIMESTAMP)),
(5, 4, 4200.00, 1000.00, 0.00, 0.00, 'MANUAL', 'Evening check', 5, CURRENT_TIMESTAMP),
(6, 5, 12400.00, 300.00, 2000.00, 0.00, 'MANUAL', 'Municipal supply received', 6, TIMESTAMPADD(HOUR, -2, CURRENT_TIMESTAMP)),
(6, 5, 11800.00, 600.00, 0.00, 0.00, 'MANUAL', 'Evening check', 6, CURRENT_TIMESTAMP);

INSERT INTO water_consumption_records (apartment_id, tank_id, period_start, period_end, consumed_litres, hourly_rate_litres, municipal_input_litres, tanker_input_litres) VALUES
(1, 1, TIMESTAMPADD(HOUR, -6, CURRENT_TIMESTAMP), TIMESTAMPADD(HOUR, -4, CURRENT_TIMESTAMP), 1000.00, 500.00, 0.00, 0.00),
(1, 1, TIMESTAMPADD(HOUR, -4, CURRENT_TIMESTAMP), TIMESTAMPADD(HOUR, -2, CURRENT_TIMESTAMP), 1000.00, 500.00, 0.00, 0.00),
(1, 1, TIMESTAMPADD(HOUR, -2, CURRENT_TIMESTAMP), CURRENT_TIMESTAMP, 1000.00, 500.00, 0.00, 0.00),
(2, 2, TIMESTAMPADD(HOUR, -6, CURRENT_TIMESTAMP), TIMESTAMPADD(HOUR, -3, CURRENT_TIMESTAMP), 2400.00, 800.00, 1000.00, 0.00),
(2, 2, TIMESTAMPADD(HOUR, -3, CURRENT_TIMESTAMP), CURRENT_TIMESTAMP, 2400.00, 800.00, 0.00, 0.00),
(3, 4, TIMESTAMPADD(HOUR, -4, CURRENT_TIMESTAMP), TIMESTAMPADD(HOUR, -2, CURRENT_TIMESTAMP), 1000.00, 500.00, 0.00, 0.00),
(3, 4, TIMESTAMPADD(HOUR, -2, CURRENT_TIMESTAMP), CURRENT_TIMESTAMP, 1000.00, 500.00, 0.00, 0.00),
(4, 5, TIMESTAMPADD(HOUR, -4, CURRENT_TIMESTAMP), CURRENT_TIMESTAMP, 1600.00, 400.00, 0.00, 0.00),
(5, 6, TIMESTAMPADD(HOUR, -4, CURRENT_TIMESTAMP), CURRENT_TIMESTAMP, 1200.00, 300.00, 2000.00, 0.00);

INSERT INTO water_predictions (apartment_id, remaining_water_litres, total_capacity_litres, avg_hourly_consumption, estimated_hours_remaining, estimated_depletion_time, risk_level, recommended_tanker_litres, recommended_booking_time, confidence_indicator, estimate_disclaimer) VALUES
(1, 2000.00, 10000.00, 500.00, 4.00, TIMESTAMPADD(HOUR, 4, CURRENT_TIMESTAMP), 'CRITICAL', 5000, CURRENT_TIMESTAMP, 'HIGH', 'Estimated using historical weighted moving average; actual depletion may vary with usage.'),
(2, 23500.00, 50000.00, 800.00, 29.38, TIMESTAMPADD(HOUR, 29, CURRENT_TIMESTAMP), 'NORMAL', 10000, TIMESTAMPADD(HOUR, 25, CURRENT_TIMESTAMP), 'MEDIUM', 'Estimated using historical weighted moving average; actual depletion may vary with usage.'),
(3, 3200.00, 15000.00, 500.00, 6.40, TIMESTAMPADD(HOUR, 6, CURRENT_TIMESTAMP), 'HIGH', 10000, TIMESTAMPADD(HOUR, 2, CURRENT_TIMESTAMP), 'MEDIUM', 'Estimated using historical weighted moving average; actual depletion may vary with usage.'),
(4, 4200.00, 12000.00, 400.00, 10.50, TIMESTAMPADD(HOUR, 10, CURRENT_TIMESTAMP), 'HIGH', 5000, TIMESTAMPADD(HOUR, 6, CURRENT_TIMESTAMP), 'MEDIUM', 'Estimated using historical weighted moving average; actual depletion may vary with usage.'),
(5, 11800.00, 15000.00, 300.00, 39.33, TIMESTAMPADD(HOUR, 39, CURRENT_TIMESTAMP), 'NORMAL', 5000, TIMESTAMPADD(HOUR, 35, CURRENT_TIMESTAMP), 'MEDIUM', 'Estimated using historical weighted moving average; actual depletion may vary with usage.');

-- 3 Tanker Suppliers in Hyderabad
INSERT INTO tanker_suppliers (id, user_id, business_name, license_number, gst_number, address, service_areas, latitude, longitude, base_price_per_1000l, emergency_surcharge_pct, avg_delivery_minutes, rating, total_ratings, approval_status, available) VALUES
(1, 7, 'Deccan Pure Water Tankers', 'TS-HYD-WT-101', '36AABCU9603R1ZM', 'Plot 42, Madhapur, Hyderabad', 'Jubilee Hills, Madhapur, Gachibowli, Banjara Hills', 17.4410000, 78.3930000, 200.00, 20.00, 90, 4.80, 42, 'APPROVED', TRUE),
(2, 8, 'Manjeera Express Water Supply', 'TS-HYD-WT-204', '36AACFM4421B1Z5', 'Kothaguda X Roads, Kondapur, Hyderabad', 'Kondapur, Gachibowli, Miyapur, Madhapur', 17.4560000, 78.3650000, 190.00, 25.00, 120, 4.50, 28, 'APPROVED', TRUE),
(3, 9, 'Hyderabad Metro Aqua Logistics', 'TS-HYD-WT-309', '36AADCH8812N1Z9', 'Panjagutta Circle, Hyderabad', 'Banjara Hills, Jubilee Hills, Somajiguda, Begumpet', 17.4250000, 78.4510000, 210.00, 15.00, 110, 4.65, 19, 'APPROVED', TRUE);

-- 10 Tankers across 3 Suppliers
INSERT INTO tankers (id, supplier_id, registration_number, capacity_litres, price_per_trip, status, under_maintenance) VALUES
(1, 1, 'TS09UB1101', 5000, 1200.00, 'AVAILABLE', FALSE),
(2, 1, 'TS09UB1102', 10000, 2000.00, 'AVAILABLE', FALSE),
(3, 1, 'TS09UB1103', 15000, 2900.00, 'AVAILABLE', FALSE),
(4, 1, 'TS09UB1104', 2000, 650.00, 'AVAILABLE', FALSE),
(5, 2, 'TS07UA2201', 5000, 1150.00, 'AVAILABLE', FALSE),
(6, 2, 'TS07UA2202', 10000, 1950.00, 'AVAILABLE', FALSE),
(7, 2, 'TS07UA2203', 20000, 3600.00, 'AVAILABLE', FALSE),
(8, 3, 'TS09UC3301', 5000, 1250.00, 'AVAILABLE', FALSE),
(9, 3, 'TS09UC3302', 10000, 2100.00, 'AVAILABLE', FALSE),
(10, 3, 'TS09UC3303', 15000, 3000.00, 'MAINTENANCE', TRUE);

-- 10 Drivers linked to the 10 tankers
INSERT INTO drivers (id, supplier_id, user_id, license_number, vehicle_assigned_id, available, current_latitude, current_longitude, location_source) VALUES
(1, 1, 10, 'TS0920190011001', 1, TRUE, 17.4410000, 78.3930000, 'SIMULATED'),
(2, 1, 11, 'TS0920190011002', 2, TRUE, 17.4420000, 78.3940000, 'SIMULATED'),
(3, 1, 12, 'TS0920190011003', 3, TRUE, 17.4400000, 78.3920000, 'SIMULATED'),
(4, 1, 13, 'TS0920190011004', 4, TRUE, 17.4390000, 78.3910000, 'SIMULATED'),
(5, 2, 14, 'TS0720180022001', 5, TRUE, 17.4560000, 78.3650000, 'SIMULATED'),
(6, 2, 15, 'TS0720180022002', 6, TRUE, 17.4570000, 78.3660000, 'SIMULATED'),
(7, 2, 16, 'TS0720180022003', 7, TRUE, 17.4550000, 78.3640000, 'SIMULATED'),
(8, 3, 17, 'TS0920200033001', 8, TRUE, 17.4250000, 78.4510000, 'SIMULATED'),
(9, 3, 18, 'TS0920200033002', 9, TRUE, 17.4260000, 78.4520000, 'SIMULATED'),
(10, 3, 19, 'TS0920200033003', 10, FALSE, 17.4240000, 78.4500000, 'SIMULATED');

-- Seed Bookings (Completed, Pending, Emergency)
INSERT INTO tanker_bookings (id, booking_code, apartment_id, supplier_id, tanker_id, driver_id, requested_by, requested_quantity_litres, actual_delivered_litres, total_price, priority, priority_score, status, payment_status, scheduled_delivery_time, delivered_at, delivery_address, contact_phone, notes) VALUES
(1, 'BK-HYD-1001', 2, 2, 6, 6, 3, 10000, 10000, 1950.00, 'NORMAL', 28.50, 'DELIVERED', 'PAID', TIMESTAMPADD(DAY, -2, CURRENT_TIMESTAMP), TIMESTAMPADD(DAY, -2, CURRENT_TIMESTAMP), 'Financial District Road, Gachibowli, Hyderabad', '9000000003', 'Routine refill completed'),
(2, 'BK-HYD-1002', 5, 3, 8, 8, 6, 5000, 5000, 1250.00, 'NORMAL', 22.00, 'DELIVERED', 'PAID', TIMESTAMPADD(DAY, -1, CURRENT_TIMESTAMP), TIMESTAMPADD(DAY, -1, CURRENT_TIMESTAMP), 'Road No. 12, Banjara Hills, Hyderabad', '9000000006', 'Evening delivery verified'),
(3, 'BK-HYD-1003', 3, 1, 2, 2, 4, 10000, NULL, 2400.00, 'EMERGENCY', 78.40, 'PENDING', 'PENDING', TIMESTAMPADD(HOUR, 2, CURRENT_TIMESTAMP), NULL, 'Ayyappa Society Main Rd, Madhapur, Hyderabad', '9000000004', 'Low reserve emergency request');

INSERT INTO booking_status_history (booking_id, previous_status, new_status, changed_by, remarks) VALUES
(1, NULL, 'PENDING', 3, 'Booking created'),
(1, 'PENDING', 'DELIVERED', 15, 'Verified via OTP'),
(2, NULL, 'PENDING', 6, 'Booking created'),
(2, 'PENDING', 'DELIVERED', 17, 'Verified via OTP'),
(3, NULL, 'PENDING', 4, 'Emergency booking requested');

-- Shared Tanker Order Example (Madhapur 3000L + Kondapur 4000L open for 3000L partner -> 10,000L tanker)
INSERT INTO shared_orders (id, order_code, initiator_apartment_id, supplier_id, tanker_id, recommended_capacity_litres, total_requested_litres, estimated_total_cost, individual_solo_cost_sum, status, expires_at, scheduled_delivery_time) VALUES
(1, 'SO-HYD-5001', 3, 1, 2, 10000, 7000, 2000.00, 2400.00, 'OPEN', TIMESTAMPADD(HOUR, 6, CURRENT_TIMESTAMP), TIMESTAMPADD(HOUR, 4, CURRENT_TIMESTAMP));

INSERT INTO shared_order_participants (shared_order_id, apartment_id, requested_litres, calculated_cost, estimated_savings, confirmed, status) VALUES
(1, 3, 3000, 857.14, 342.86, FALSE, 'JOINED'),
(1, 4, 4000, 1142.86, 57.14, FALSE, 'JOINED');

-- Expenses & Payments
INSERT INTO payments (id, apartment_id, booking_id, amount, payment_method, payment_provider, payment_status, transaction_reference, is_simulated, paid_at) VALUES
(1, 2, 1, 1950.00, 'SIMULATED_UPI', 'SIMULATED', 'PAID', 'SIM-TXN-1001', TRUE, TIMESTAMPADD(DAY, -2, CURRENT_TIMESTAMP)),
(2, 5, 2, 1250.00, 'SIMULATED_UPI', 'SIMULATED', 'PAID', 'SIM-TXN-1002', TRUE, TIMESTAMPADD(DAY, -1, CURRENT_TIMESTAMP));

INSERT INTO expenses (expense_code, apartment_id, booking_id, payment_id, category, description, amount, payment_method, payment_status, transaction_reference, expense_date, created_by) VALUES
('EXP-HYD-1001', 2, 1, 1, 'REGULAR_TANKER', '10,000L regular tanker delivery (Manjeera Express)', 1950.00, 'SIMULATED_UPI', 'PAID', 'SIM-TXN-1001', TIMESTAMPADD(DAY, -2, CURRENT_TIMESTAMP), 3),
('EXP-HYD-1002', 5, 2, 2, 'REGULAR_TANKER', '5,000L regular tanker delivery (Hyderabad Metro)', 1250.00, 'SIMULATED_UPI', 'PAID', 'SIM-TXN-1002', TIMESTAMPADD(DAY, -1, CURRENT_TIMESTAMP), 6),
('EXP-HYD-1003', 1, NULL, NULL, 'MUNICIPAL_CHARGE', 'HMWSSB monthly municipal water bill', 3200.00, 'BANK_TRANSFER', 'PAID', 'HMWSSB-APR-01', TIMESTAMPADD(DAY, -5, CURRENT_TIMESTAMP), 2);

-- Notifications & Announcements
INSERT INTO notifications (user_id, apartment_id, title, message, category, severity, event_key, is_read) VALUES
(2, 1, 'Critical Water Shortage Alert', 'Jubilee Crest Residency has 2,000L remaining (~4.0h at 500 L/hr). Immediate emergency tanker booking recommended.', 'SHORTAGE_CRITICAL', 'CRITICAL', 'SHORTAGE_CRITICAL_APT_1', FALSE),
(20, 1, 'Water Conservation Advisory', 'Tank reserve is critically low (~4 hours). Please minimize non-essential water usage.', 'SHORTAGE_CRITICAL', 'CRITICAL', 'RES_SHORTAGE_APT_1', FALSE),
(4, 3, 'High Water Shortage Warning', 'Madhapur Cyber Meadows has 3,200L remaining (~6.4h).', 'SHORTAGE_HIGH', 'WARNING', 'SHORTAGE_HIGH_APT_3', FALSE);

INSERT INTO announcements (apartment_id, created_by, title, content, target_role, active) VALUES
(1, 2, 'Emergency Tanker Dispatch Scheduled', 'Water reserve at Jubilee Crest dropped to 2,000L. An emergency 5,000L tanker is being arranged.', 'RESIDENT', TRUE),
(NULL, 1, 'Hyderabad Summer Water Advisory', 'All member communities are encouraged to coordinate shared 10,000L tanker orders to save up to 30% on delivery costs.', 'ALL', TRUE);
