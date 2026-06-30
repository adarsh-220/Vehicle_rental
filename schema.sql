-- ============================================================
-- schema.sql  —  Vehicle Rental Management System
-- Run this file once to create the schema and seed data.
-- ============================================================

-- Create (or reset) the database
CREATE DATABASE IF NOT EXISTS vehicle_rental
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE vehicle_rental;

-- ----------------------------------------
-- vehicles table
-- ----------------------------------------
CREATE TABLE IF NOT EXISTS vehicles (
    id           INT          NOT NULL AUTO_INCREMENT,
    name         VARCHAR(100) NOT NULL,
    type         ENUM('Car','Bike','Truck') NOT NULL,
    rate_per_day DECIMAL(10,2) NOT NULL,
    available    TINYINT(1)   NOT NULL DEFAULT 1,
    PRIMARY KEY (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ----------------------------------------
-- rentals table  (FK → vehicles.id)
-- ----------------------------------------
CREATE TABLE IF NOT EXISTS rentals (
    id            INT          NOT NULL AUTO_INCREMENT,
    vehicle_id    INT          NOT NULL,
    customer_name VARCHAR(100) NOT NULL,
    days          INT          NOT NULL,
    total_amount  DECIMAL(10,2) NOT NULL,
    rent_date     DATE         NOT NULL,
    return_date   DATE         DEFAULT NULL,
    PRIMARY KEY (id),
    CONSTRAINT fk_vehicle
        FOREIGN KEY (vehicle_id) REFERENCES vehicles (id)
        ON DELETE RESTRICT
        ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ----------------------------------------
-- Seed data  —  5 vehicles (all three types)
-- ----------------------------------------
INSERT INTO vehicles (name, type, rate_per_day, available) VALUES
    ('Toyota Camry',    'Car',   1500.00, 1),
    ('Honda City',      'Car',   1200.00, 1),
    ('Royal Enfield',   'Bike',   400.00, 1),
    ('Bajaj Pulsar',    'Bike',   300.00, 1),
    ('Tata Ace Truck',  'Truck', 2500.00, 1);
