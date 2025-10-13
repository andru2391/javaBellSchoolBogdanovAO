CREATE TABLE IF NOT EXISTS clients (
    id SERIAL PRIMARY KEY,
    passport_number VARCHAR(10) UNIQUE NOT NULL,
    full_name VARCHAR(100) NOT NULL,
    telephone_number VARCHAR(20) NOT NULL
    );

CREATE TABLE IF NOT EXISTS cars (
    vin VARCHAR(17) PRIMARY KEY,
    brand VARCHAR(50) NOT NULL,
    model VARCHAR(50) NOT NULL,
    year_of_manufacture INTEGER NOT NULL,
    price DECIMAL(15,2) NOT NULL,
    status VARCHAR(20) DEFAULT 'AVAILABLE'
    );

CREATE TABLE IF NOT EXISTS payments (
    contract_number VARCHAR(20) NOT NULL,
    payment_number INTEGER NOT NULL,
    amount DECIMAL(15,2) NOT NULL,
    status VARCHAR(20) DEFAULT 'NOT_PAID',
    PRIMARY KEY (contract_number, payment_number)
    );