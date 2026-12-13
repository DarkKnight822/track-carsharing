PRAGMA foreign_keys = ON;

INSERT INTO Pilot (pilot_id, full_name, age, driver_license, racing_license, experience_years, access_rating) VALUES
(1, 'Лукас Вебер', 23, 'DL-7701-DE', NULL, 4, 'GT4'),
(2, 'Марко Росси', 26, 'DL-8842-IT', 'FIA-IT-4091', 6, 'GT3'),
(3, 'Кевин Эстре', 37, 'DL-9910-FR', 'FIA-FR-1024', 18, 'GT3');

INSERT INTO Car (car_id, model_name, car_class, power_hp, rate_per_min, tech_status) VALUES
(1, 'Porsche 911 GT3 R', 'GT3', 565, 10000.00, 'Свободен'),
(2, 'BMW M4 GT3', 'GT3', 590, 10000.00, 'Свободен'),
(3, 'Ferrari 296 GT3', 'GT3', 600, 10000.00, 'Обслуживание'),
(4, 'Mercedes-AMG GT3 Evo', 'GT3', 550, 10000.00, 'Свободен'),
(5, 'McLaren 720S GT3', 'GT3', 570, 10000.00, 'Свободен'),
(6, 'Porsche 718 Cayman GT4 Clubsport', 'GT4', 425, 4000.00, 'Свободен'),
(7, 'BMW M4 GT4', 'GT4', 450, 4000.00, 'Свободен'),
(8, 'Aston Martin Vantage GT4', 'GT4', 430, 4000.00, 'Свободен');

INSERT INTO TrackSlot (slot_id, session_date, start_time, end_time, duration_min, is_available) VALUES
(1, '2026-11-24', '10:00', '10:20', 20, 0),
(2, '2026-11-24', '10:30', '11:00', 30, 0),
(3, '2026-11-24', '11:15', '11:45', 30, 0),
(4, '2026-11-24', '12:00', '12:20', 20, 1),
(5, '2026-11-24', '12:30', '13:00', 30, 1);

INSERT INTO RentalBooking (booking_id, pilot_id, car_id, slot_id, franchise_type, franchise_limit, total_amount, booking_status) VALUES
(1, 1, 6, 1, 'GT4', 1000000.00, 80000.00, 'Завершено'),
(2, 2, 3, 2, 'GT3', 3000000.00, 3300000.00, 'Завершено'),
(3, 3, 1, 3, 'GT3', 3000000.00, 300000.00, 'Завершено');

-- Сессия 1: Лукас Вебер (Porsche 718 Cayman GT4 Clubsport)
INSERT INTO TelemetryLap (booking_id, lap_number, lap_time_sec, max_speed_kmh, tire_temp_c, is_valid_lap) VALUES
(1, 1, 111.420, 219.3, 74.5, 1),
(1, 2, 108.845, 224.8, 78.2, 1),
(1, 3, 106.110, 227.0, 81.0, 0),
(1, 4, 107.930, 225.4, 80.4, 1),

-- Сессия 2: Марко Росси (Ferrari 296 GT3)
(2, 1, 102.410, 244.5, 82.0, 1),
(2, 2, 98.155, 251.2, 86.5, 1),
(2, 3, 95.802, 256.0, 89.1, 0),
(2, 4, 96.905, 253.4, 90.2, 1),
(2, 5, 97.210, 250.8, 91.0, 1),

-- Сессия 3: Кевин Эстре (Porsche 911 GT3 R)
(3, 1, 91.850, 261.2, 84.0, 1),
(3, 2, 90.412, 263.8, 87.5, 1),
(3, 3, 89.940, 264.5, 89.0, 1),
(3, 4, 90.105, 264.1, 89.6, 1),
(3, 5, 89.725, 265.4, 90.1, 1);
