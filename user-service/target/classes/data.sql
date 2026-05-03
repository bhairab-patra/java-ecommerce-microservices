-- ─── Seed Users ───
INSERT INTO users (first_name, last_name, email, password, phone, address_line, city, state, zip_code, country, role, created_at, updated_at) VALUES
('John', 'Doe', 'john@example.com', 'password123', '+1-555-0101', '123 Main Street', 'New York', 'NY', '10001', 'USA', 'CUSTOMER', NOW(), NOW()),
('Jane', 'Smith', 'jane@example.com', 'password123', '+1-555-0102', '456 Oak Avenue', 'Los Angeles', 'CA', '90001', 'USA', 'CUSTOMER', NOW(), NOW()),
('Admin', 'User', 'admin@example.com', 'admin123', '+1-555-0100', '789 Admin Blvd', 'San Francisco', 'CA', '94101', 'USA', 'ADMIN', NOW(), NOW());
