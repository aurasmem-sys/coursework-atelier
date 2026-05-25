-- DDL скрипт для курсового проєкту "Ательє" (SQLite)

CREATE TABLE users (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    first_name VARCHAR(50) NOT NULL,
    last_name VARCHAR(50) NOT NULL,
    email VARCHAR(100) UNIQUE NOT NULL,
    password VARCHAR(255) NOT NULL,
    role VARCHAR(20) NOT NULL DEFAULT 'RECEPTIONIST',
    is_email_verified BOOLEAN DEFAULT 0
);

CREATE TABLE clients (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    first_name VARCHAR(50) NOT NULL,
    last_name VARCHAR(50) NOT NULL,
    phone_number VARCHAR(20) UNIQUE NOT NULL,
    email VARCHAR(100),
    notes TEXT
);

CREATE TABLE services (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    service_name VARCHAR(100) NOT NULL,
    description TEXT,
    base_price DECIMAL(10, 2) NOT NULL CHECK (base_price >= 0)
);

CREATE TABLE materials (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    material_name VARCHAR(100) NOT NULL,
    unit VARCHAR(20) NOT NULL,
    price_per_unit DECIMAL(10, 2) NOT NULL CHECK (price_per_unit >= 0),
    stock_quantity DECIMAL(10, 2) NOT NULL DEFAULT 0 CHECK (stock_quantity >= 0)
);

CREATE TABLE measurement_sets (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    client_id INTEGER NOT NULL,
    chest DECIMAL(5, 2),
    waist DECIMAL(5, 2),
    hips DECIMAL(5, 2),
    height DECIMAL(5, 2),
    notes TEXT,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (client_id) REFERENCES clients(id) ON DELETE CASCADE
);

CREATE TABLE orders (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    client_id INTEGER NOT NULL,
    assigned_master_id INTEGER,
    order_date DATETIME DEFAULT CURRENT_TIMESTAMP,
    status VARCHAR(50) NOT NULL DEFAULT 'NEW',
    total_price DECIMAL(10, 2) DEFAULT 0 CHECK (total_price >= 0),
    notes TEXT,
    FOREIGN KEY (client_id) REFERENCES clients(id) ON DELETE RESTRICT,
    FOREIGN KEY (assigned_master_id) REFERENCES users(id) ON DELETE SET NULL
);

CREATE TABLE order_items (
    order_id INTEGER NOT NULL,
    service_id INTEGER NOT NULL,
    quantity INTEGER NOT NULL DEFAULT 1 CHECK (quantity > 0),
    actual_price DECIMAL(10, 2) NOT NULL CHECK (actual_price >= 0),
    PRIMARY KEY (order_id, service_id),
    FOREIGN KEY (order_id) REFERENCES orders(id) ON DELETE CASCADE,
    FOREIGN KEY (service_id) REFERENCES services(id) ON DELETE RESTRICT
);

CREATE TABLE material_usage (
    order_id INTEGER NOT NULL,
    material_id INTEGER NOT NULL,
    quantity_used DECIMAL(10, 2) NOT NULL CHECK (quantity_used > 0),
    PRIMARY KEY (order_id, material_id),
    FOREIGN KEY (order_id) REFERENCES orders(id) ON DELETE CASCADE,
    FOREIGN KEY (material_id) REFERENCES materials(id) ON DELETE RESTRICT
);

CREATE INDEX idx_orders_client_id ON orders(client_id);
CREATE INDEX idx_clients_phone ON clients(phone_number);
CREATE INDEX idx_users_email ON users(email);

CREATE TABLE audit_logs (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    table_name VARCHAR(50),
    action_type VARCHAR(50),
    action_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    description TEXT
);

CREATE TRIGGER trg_after_client_insert
AFTER INSERT ON clients
BEGIN
    INSERT INTO audit_logs (table_name, action_type, description)
    VALUES ('clients', 'INSERT', 'Додано клієнта: ' || NEW.first_name || ' ' || NEW.last_name);
END;
