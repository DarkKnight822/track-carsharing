import argparse
from pathlib import Path
import sqlite3
import sys

SQL_DIR = Path(__file__).resolve().parent
DB_PATH = SQL_DIR / "track_carsharing.db"
SCHEMA_PATH = SQL_DIR / "schema.sql"
SEED_PATH = SQL_DIR / "seed.sql"
QUERIES_PATH = SQL_DIR / "queries.sql"


def connect_db() -> sqlite3.Connection:
    conn = sqlite3.connect(DB_PATH)
    conn.execute("PRAGMA foreign_keys = ON;")
    return conn


def print_table(headers: list[str], rows: list[tuple]) -> None:
    str_rows = [[str(val) if val is not None else "NULL" for val in row] for row in rows]
    widths = [len(h) for h in headers]
    for row in str_rows:
        for i, val in enumerate(row):
            if len(val) > widths[i]:
                widths[i] = len(val)

    sep = "+-" + "-+-".join("-" * w for w in widths) + "-+"
    header_line = "| " + " | ".join(h.ljust(widths[i]) for i, h in enumerate(headers)) + " |"
    print(sep)
    print(header_line)
    print(sep)
    for row in str_rows:
        print("| " + " | ".join(row[i].ljust(widths[i]) for i in range(len(headers))) + " |")
    print(sep)


def init_db() -> None:
    if DB_PATH.exists():
        DB_PATH.unlink()

    conn = connect_db()
    try:
        conn.executescript(SCHEMA_PATH.read_text(encoding="utf-8"))
        conn.executescript(SEED_PATH.read_text(encoding="utf-8"))
        conn.commit()
        print("База данных успешно создана и заполнена: sql/track_carsharing.db")

        tables = ["Pilot", "Car", "TrackSlot", "RentalBooking", "TelemetryLap"]
        counts = []
        for tbl in tables:
            cnt = conn.execute(f"SELECT COUNT(*) FROM {tbl};").fetchone()[0]
            counts.append((tbl, cnt))
        print("\nКоличество записей в таблицах:")
        print_table(["Таблица", "Записей"], counts)

        print("\nПроверка ограничений целостности:")
        try:
            conn.execute(
                "INSERT INTO Pilot (pilot_id, full_name, age, driver_license, racing_license, experience_years, access_rating) "
                "VALUES (99, 'Тест Возраст', 16, 'DL-TEST-01', NULL, 0, 'GT4');"
            )
            print("ОШИБКА: ограничение CHECK (age >= 18) не сработало")
        except sqlite3.IntegrityError as exc:
            print(f"CHECK (age >= 18) сработало: {exc}")

        try:
            conn.execute(
                "INSERT INTO RentalBooking (booking_id, pilot_id, car_id, slot_id, franchise_type, franchise_limit, total_amount, booking_status) "
                "VALUES (99, 999, 1, 4, 'GT3', 3000000, 300000, 'Оформлено');"
            )
            print("ОШИБКА: ограничение FOREIGN KEY не сработало")
        except sqlite3.IntegrityError as exc:
            print(f"FOREIGN KEY (pilot_id) сработало: {exc}")
    finally:
        conn.close()


def run_queries() -> None:
    if not DB_PATH.exists():
        print("База данных не найдена. Сначала выполните: py sql/run_db.py --init")
        sys.exit(1)

    conn = connect_db()
    try:
        raw_sql = QUERIES_PATH.read_text(encoding="utf-8")
        blocks = [b.strip() for b in raw_sql.split(";") if b.strip()]
        for idx, block in enumerate(blocks, start=1):
            lines = [ln for ln in block.splitlines() if ln.strip()]
            title = lines[0].lstrip("- ").strip() if lines and lines[0].startswith("--") else f"Запрос {idx}"
            print(f"\n[{title}]")
            cur = conn.execute(block)
            headers = [desc[0] for desc in cur.description]
            rows = cur.fetchall()
            print_table(headers, rows)

        total_rev = conn.execute("SELECT CAST(SUM(total_amount) AS INTEGER) FROM RentalBooking;").fetchone()[0]
        print(f"\nСуммарная выручка автодрома по всем бронированиям: {total_rev} руб.")
    finally:
        conn.close()


def main() -> None:
    if hasattr(sys.stdout, "reconfigure"):
        sys.stdout.reconfigure(encoding="utf-8")

    parser = argparse.ArgumentParser(description="Инициализация и запросы к БД трекового каршеринга")
    parser.add_argument("--init", action="store_true", help="Создать и заполнить БД, проверить ограничения")
    parser.add_argument("--queries", action="store_true", help="Выполнить аналитические SELECT-запросы")
    args = parser.parse_args()

    if args.init:
        init_db()
    if args.queries:
        run_queries()
    if not args.init and not args.queries:
        parser.print_help()


if __name__ == "__main__":
    main()
