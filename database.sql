CREATE DATABASE IF NOT EXISTS car_rental_db;
USE car_rental_db;

CREATE TABLE users (
  id INT AUTO_INCREMENT PRIMARY KEY,
  full_name VARCHAR(100) NOT NULL,
  email VARCHAR(120) NOT NULL UNIQUE,
  password VARCHAR(100) NOT NULL,
  role ENUM('ADMIN','CUSTOMER') NOT NULL DEFAULT 'CUSTOMER',
  phone VARCHAR(25)
);

CREATE TABLE cars (
  id INT AUTO_INCREMENT PRIMARY KEY,
  brand VARCHAR(60) NOT NULL,
  model VARCHAR(60) NOT NULL,
  registration_no VARCHAR(30) NOT NULL UNIQUE,
  category VARCHAR(40) NOT NULL,
  daily_rate DECIMAL(10,2) NOT NULL,
  available BOOLEAN NOT NULL DEFAULT TRUE
);

CREATE TABLE bookings (
  id INT AUTO_INCREMENT PRIMARY KEY,
  customer_id INT NOT NULL,
  car_id INT NOT NULL,
  pickup_date DATE NOT NULL,
  return_date DATE NOT NULL,
  total_amount DECIMAL(10,2) NOT NULL,
  status ENUM('CONFIRMED','CANCELLED','COMPLETED') NOT NULL DEFAULT 'CONFIRMED',
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  FOREIGN KEY (customer_id) REFERENCES users(id),
  FOREIGN KEY (car_id) REFERENCES cars(id)
);

INSERT INTO users(full_name,email,password,role,phone) VALUES
('System Administrator','admin@carrental.com','admin123','ADMIN','9999999999'),
('Aarav Sharma','aarav@example.com','customer123','CUSTOMER','9876543210');
INSERT INTO cars(brand,model,registration_no,category,daily_rate,available) VALUES
('Toyota','Innova Crysta','KA01AB1234','SUV',3500,TRUE),
('Maruti','Swift','KA02CD5678','Hatchback',1800,TRUE),
('Honda','City','KA03EF9012','Sedan',2500,TRUE),
('Mahindra','Thar','KA04GH3456','SUV',4000,TRUE);
