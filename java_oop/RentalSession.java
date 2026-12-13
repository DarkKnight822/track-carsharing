import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class RentalSession implements TelemetryCapable {
    private final Pilot pilot;
    private final RacingCar car;
    private final int durationMin;
    private final List<TelemetryLap> laps = new ArrayList<>();
    private boolean active = false;

    public RentalSession(Pilot pilot, RacingCar car, int durationMin) {
        if (pilot == null) {
            throw new IllegalArgumentException("Пилот не может быть null");
        }
        if (car == null) {
            throw new IllegalArgumentException("Автомобиль не может быть null");
        }
        if (durationMin <= 0) {
            throw new IllegalArgumentException("Длительность аренды должна быть положительной");
        }
        this.pilot = pilot;
        this.car = car;
        this.durationMin = durationMin;
    }

    public boolean start() {
        System.out.printf("Заявка: %s -> %s (%s, %d мин)%n",
                pilot.getName(), car.getModel(), car.getCarClass(), durationMin);

        if (!car.isAvailable()) {
            System.out.println("Отказ: автомобиль сейчас занят на треке.");
            return false;
        }

        String denyReason = car.checkAccess(pilot);
        if (denyReason != null) {
            System.out.println("Отказ в допуске: " + denyReason + ".");
            return false;
        }

        car.setAvailable(false);
        active = true;
        System.out.println("Допуск одобрен. Болид выдан на пит-лейн.");
        return true;
    }

    @Override
    public void addLap(TelemetryLap lap) {
        if (lap == null) {
            throw new IllegalArgumentException("Запись телеметрии круга не может быть null");
        }
        if (active) {
            laps.add(lap);
        }
    }

    @Override
    public void printTelemetryReport() {
        int validCount = 0;
        double totalTime = 0;
        double maxSpeed = 0;
        TelemetryLap bestLap = null;

        for (TelemetryLap lap : laps) {
            if (!lap.isValid())
                continue; // срезка трассы не идет в зачет
            validCount++;
            totalTime += lap.getLapTimeSec();
            if (bestLap == null || lap.getLapTimeSec() < bestLap.getLapTimeSec()) {
                bestLap = lap;
            }
            if (lap.getMaxSpeedKmh() > maxSpeed) {
                maxSpeed = lap.getMaxSpeedKmh();
            }
        }

        System.out.println("Телеметрия заезда:");
        if (validCount == 0) {
            System.out.println("  Зачтенных кругов нет.");
            return;
        }

        double avgTime = totalTime / validCount;
        System.out.printf("  Кругов: %d (зачтено: %d)%n", laps.size(), validCount);
        System.out.printf("  Лучший круг: #%d (%s)%n",
                bestLap.getLapNumber(), TelemetryLap.formatTime(bestLap.getLapTimeSec()));
        System.out.printf("  Средний темп: %s%n", TelemetryLap.formatTime(avgTime));
        System.out.printf(Locale.US, "  Макс. скорость: %.1f км/ч%n", maxSpeed);
    }

    public void finish(boolean hasCrash) {
        if (!active)
            return;

        printTelemetryReport();

        int rentCost = car.calculateRent(durationMin);
        int damageFee = hasCrash ? car.getCrashFranchise() : 0;
        int total = rentCost + damageFee;

        System.out.println("Итог по аренде:");
        System.out.printf("  Аренда (%d мин * %d руб): %d руб.%n",
                durationMin, car.getRatePerMin(), rentCost);
        if (hasCrash) {
            System.out.printf("  Повреждение болида (франшиза %s): %d руб.%n",
                    car.getCarClass(), damageFee);
        } else {
            System.out.println("  Состояние авто: без повреждений (0 руб.)");
        }
        System.out.printf("  К оплате: %d руб.%n", total);

        car.setAvailable(true);
        active = false;
    }
}