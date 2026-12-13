PRAGMA foreign_keys = ON;

DROP TABLE IF EXISTS TelemetryLap;
DROP TABLE IF EXISTS RentalBooking;
DROP TABLE IF EXISTS TrackSlot;
DROP TABLE IF EXISTS Car;
DROP TABLE IF EXISTS Pilot;

CREATE TABLE Pilot (
    pilot_id INTEGER PRIMARY KEY,
    full_name VARCHAR(100) NOT NULL,
    age INTEGER NOT NULL CHECK (age >= 18),
    driver_license VARCHAR(20) NOT NULL UNIQUE,
    racing_license VARCHAR(20) UNIQUE,
    experience_years INTEGER NOT NULL CHECK (experience_years >= 0),
    access_rating VARCHAR(10) NOT NULL CHECK (access_rating IN ('GT3', 'GT4'))
);

CREATE TABLE Car (
    car_id INTEGER PRIMARY KEY,
    model_name VARCHAR(80) NOT NULL,
    car_class VARCHAR(10) NOT NULL CHECK (car_class IN ('GT3', 'GT4')),
    power_hp INTEGER NOT NULL CHECK (power_hp > 0),
    rate_per_min NUMERIC(10, 2) NOT NULL CHECK (rate_per_min > 0),
    tech_status VARCHAR(20) NOT NULL CHECK (tech_status IN ('Свободен', 'На треке', 'Обслуживание'))
);

CREATE TABLE TrackSlot (
    slot_id INTEGER PRIMARY KEY,
    session_date DATE NOT NULL,
    start_time TIME NOT NULL,
    end_time TIME NOT NULL,
    duration_min INTEGER NOT NULL CHECK (duration_min > 0),
    is_available INTEGER NOT NULL DEFAULT 1 CHECK (is_available IN (0, 1))
);

CREATE TABLE RentalBooking (
    booking_id INTEGER PRIMARY KEY,
    pilot_id INTEGER NOT NULL REFERENCES Pilot(pilot_id) ON DELETE RESTRICT,
    car_id INTEGER NOT NULL REFERENCES Car(car_id) ON DELETE RESTRICT,
    slot_id INTEGER NOT NULL REFERENCES TrackSlot(slot_id) ON DELETE RESTRICT,
    franchise_type VARCHAR(30) NOT NULL CHECK (franchise_type IN ('GT3', 'GT4')),
    franchise_limit NUMERIC(12, 2) NOT NULL CHECK (franchise_limit >= 0),
    total_amount NUMERIC(10, 2) NOT NULL CHECK (total_amount >= 0),
    booking_status VARCHAR(20) NOT NULL CHECK (booking_status IN ('Оформлено', 'Активно', 'Завершено', 'Отменено'))
);

CREATE TABLE TelemetryLap (
    lap_id INTEGER PRIMARY KEY AUTOINCREMENT,
    booking_id INTEGER NOT NULL REFERENCES RentalBooking(booking_id) ON DELETE CASCADE,
    lap_number INTEGER NOT NULL CHECK (lap_number > 0),
    lap_time_sec REAL NOT NULL CHECK (lap_time_sec > 0),
    max_speed_kmh REAL NOT NULL CHECK (max_speed_kmh >= 0),
    tire_temp_c REAL NOT NULL CHECK (tire_temp_c >= 0),
    is_valid_lap INTEGER NOT NULL CHECK (is_valid_lap IN (0, 1)),
    UNIQUE (booking_id, lap_number)
);
