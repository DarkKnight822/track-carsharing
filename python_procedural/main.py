def validate_access(age: int, exp: int, car_class: str) -> bool:
    return not (age < 21 or (car_class == "GT3" and exp < 3))


def calculate_billing(car_class: str, duration: int, franchise: str) -> dict:
    rates = {"GT4": 1200, "GT3": 2500}
    base_cost = rates.get(car_class, 1200) * duration
    insurance = 35000 if franchise == "full" else 15000
    deposit = 150000 if car_class == "GT3" else 80000
    return {
        "base": base_cost,
        "insurance": insurance,
        "deposit": deposit,
        "total": base_cost + insurance,
    }


def analyze_laps(laps: list) -> dict:
    valid = [lap for lap in laps if lap["is_valid"]]
    if not valid:
        return {"valid_cnt": 0, "best_time": 0.0, "avg_time": 0.0, "max_spd": 0.0}

    best_lap = min(valid, key=lambda x: x["time"])
    avg_time = round(sum(lap["time"] for lap in valid) / len(valid), 2)
    max_spd = max(lap["speed"] for lap in valid)
    return {
        "valid_cnt": len(valid),
        "best_lap": best_lap["num"],
        "best_time": best_lap["time"],
        "avg_time": avg_time,
        "max_spd": max_spd,
    }


if __name__ == "__main__":
    allowed = validate_access(age=24, exp=4, car_class="GT3")
    bill = calculate_billing(car_class="GT3", duration=30, franchise="full") if allowed else {}

    laps_data = [
        {"num": 1, "time": 102.4, "speed": 244.5, "is_valid": True},
        {"num": 2, "time": 98.15, "speed": 251.2, "is_valid": True},
        {"num": 3, "time": 95.8, "speed": 256.0, "is_valid": False},  # срезка трассы
        {"num": 4, "time": 96.9, "speed": 253.4, "is_valid": True},
    ]
    telemetry = analyze_laps(laps_data)

    print(f"Допуск: {allowed} | Чек: {bill.get('total')} руб.")
    print(f"Зачтено кругов: {telemetry['valid_cnt']} | Лучший: {telemetry['best_time']} с | Скорость: {telemetry['max_spd']} км/ч")