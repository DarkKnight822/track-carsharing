-- Запрос 1: Список свободных болидов по классам
SELECT car_class AS "Класс",
       model_name AS "Модель болида",
       power_hp AS "Мощность, л.с.",
       CAST(rate_per_min AS INTEGER) AS "Тариф, руб/мин"
FROM Car
WHERE tech_status = 'Свободен'
ORDER BY car_class, car_id;

-- Запрос 2: Лучший валидный круг и средняя скорость каждого пилота (без срезок)
SELECT p.full_name AS "Пилот",
       c.car_class AS "Класс",
       COUNT(t.lap_id) AS "Зачтено",
       ROUND(MIN(t.lap_time_sec), 3) AS "Лучший, с",
       ROUND(AVG(t.lap_time_sec), 3) AS "Средний, с",
       ROUND(AVG(t.max_speed_kmh), 1) AS "Ср. скор., км/ч",
       ROUND(MAX(t.max_speed_kmh), 1) AS "Пик, км/ч"
FROM Pilot p
JOIN RentalBooking rb ON rb.pilot_id = p.pilot_id
JOIN Car c ON c.car_id = rb.car_id
JOIN TelemetryLap t ON t.booking_id = rb.booking_id
WHERE t.is_valid_lap = 1
GROUP BY p.pilot_id, p.full_name, c.car_class
ORDER BY MIN(t.lap_time_sec) ASC;

-- Запрос 3: Выручка автодрома по бронированиям с учётом франшизы
SELECT rb.booking_id AS "Бронь",
       p.full_name AS "Пилот",
       c.model_name AS "Болид",
       ts.duration_min AS "Мин",
       CAST(ts.duration_min * c.rate_per_min AS INTEGER) AS "Аренда, руб",
       CAST(rb.total_amount - (ts.duration_min * c.rate_per_min) AS INTEGER) AS "Франшиза, руб",
       CAST(rb.total_amount AS INTEGER) AS "Итого, руб"
FROM RentalBooking rb
JOIN Pilot p ON p.pilot_id = rb.pilot_id
JOIN Car c ON c.car_id = rb.car_id
JOIN TrackSlot ts ON ts.slot_id = rb.slot_id
ORDER BY rb.booking_id;

-- Запрос 4: Свободные слоты расписания автодрома
SELECT slot_id AS "Слот",
       session_date AS "Дата",
       start_time AS "Начало",
       end_time AS "Конец",
       duration_min AS "Длительность, мин"
FROM TrackSlot
WHERE is_available = 1
ORDER BY start_time;
