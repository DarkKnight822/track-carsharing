# Трековый каршеринг «Москва-Nurgburg» (FIA GT3 / GT4)

Учебный проект информационной системы краткосрочной аренды гоночных автомобилей классов FIA GT3 и GT4 на автодроме «Москва-Nurgburg». Проект включает процедурный прототип на Python, объектно-ориентированную модель на Java, базу данных SQLite и набор модульных тестов.

## Структура проекта

```text
track-carsharing/
├─ README.md                 # Описание проекта и инструкции запуска
├─ .gitignore                # Исключения для временных файлов, БД и байт-кода
├─ python_procedural/        # Процедурный прототип
│  └─ main.py
├─ java_oop/                 # Объектно-ориентированная реализация на Java
│  ├─ Billable.java
│  ├─ TelemetryCapable.java
│  ├─ RacingCar.java
│  ├─ GT3Car.java
│  ├─ GT4Car.java
│  ├─ Pilot.java
│  ├─ TelemetryLap.java
│  ├─ RentalSession.java
│  └─ Main.java
├─ sql/                      # Модель БД и аналитические запросы
│  ├─ schema.sql
│  ├─ seed.sql
│  ├─ queries.sql
│  └─ run_db.py
└─ tests/                    # Модульные тесты
   └─ TrackCarsharingTest.java
```

## Запуск компонентов

1. **Процедурный прототип (Python):**
   ```powershell
   py python_procedural/main.py
   ```

2. **База данных SQLite (инициализация и запросы):**
   ```powershell
   py sql/run_db.py --init
   py sql/run_db.py --queries
   ```

3. **Компиляция и запуск Java-приложения:**
   ```powershell
   javac -encoding UTF-8 -d out java_oop/*.java
   java -cp out Main
   ```

4. **Запуск модульных тестов Java:**
   ```powershell
   javac -encoding UTF-8 -d out java_oop/*.java tests/TrackCarsharingTest.java
   java -cp out TrackCarsharingTest
   ```
