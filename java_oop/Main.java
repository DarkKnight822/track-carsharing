import java.util.List;

public class Main {
    public static void main(String[] args) {
        List<RacingCar> fleet = List.of(
            new GT3Car(1, "Porsche 911 GT3 R", 565),
            new GT3Car(2, "BMW M4 GT3", 590),
            new GT3Car(3, "Ferrari 296 GT3", 600),
            new GT3Car(4, "Mercedes-AMG GT3 Evo", 550),
            new GT3Car(5, "McLaren 720S GT3", 570),
            new GT4Car(6, "Porsche 718 Cayman GT4 Clubsport", 425),
            new GT4Car(7, "BMW M4 GT4", 450),
            new GT4Car(8, "Aston Martin Vantage GT4", 430)
        );

        System.out.println("[Автопарк автодрома]");
        for (RacingCar car : fleet) {
            System.out.println(car);
        }

        // Сценарий 1: отказ по GT3 без лицензии FIA, пересадка на GT4
        System.out.println("\n[Сессия 1]");
        Pilot pilot1 = new Pilot("Лукас Вебер", 23, 4, true, false);
        RentalSession attempt1 = new RentalSession(pilot1, fleet.get(1), 20);
        if (!attempt1.start()) {
            System.out.println("Переход к доступному классу GT4:");
            RentalSession session1 = new RentalSession(pilot1, fleet.get(5), 20);
            if (session1.start()) {
                session1.addLap(new TelemetryLap(1, 111.420, 219.3, true));
                session1.addLap(new TelemetryLap(2, 108.845, 224.8, true));
                session1.addLap(new TelemetryLap(3, 106.110, 227.0, false)); // срезка
                session1.addLap(new TelemetryLap(4, 107.930, 225.4, true));
                session1.finish(false);
            }
        }

        // Сценарий 2: любитель с лицензией на GT3, возврат с повреждением
        System.out.println("\n[Сессия 2]");
        Pilot pilot2 = new Pilot("Марко Росси", 26, 6, true, true);
        RentalSession session2 = new RentalSession(pilot2, fleet.get(2), 30);
        if (session2.start()) {
            session2.addLap(new TelemetryLap(1, 102.410, 244.5, true));
            session2.addLap(new TelemetryLap(2, 98.155, 251.2, true));
            session2.addLap(new TelemetryLap(3, 95.802, 256.0, false)); // срезка
            session2.addLap(new TelemetryLap(4, 96.905, 253.4, true));
            session2.addLap(new TelemetryLap(5, 97.210, 250.8, true));
            session2.finish(true);
        }

        // Сценарий 3: профи-пилот на Porsche 911 GT3 R, чистый быстрый заезд
        System.out.println("\n[Сессия 3]");
        Pilot pilot3 = new Pilot("Кевин Эстре", 37, 18, true, true);
        RentalSession session3 = new RentalSession(pilot3, fleet.get(0), 30);
        if (session3.start()) {
            session3.addLap(new TelemetryLap(1, 91.850, 261.2, true));
            session3.addLap(new TelemetryLap(2, 90.412, 263.8, true));
            session3.addLap(new TelemetryLap(3, 89.940, 264.5, true));
            session3.addLap(new TelemetryLap(4, 90.105, 264.1, true));
            session3.addLap(new TelemetryLap(5, 89.725, 265.4, true));
            session3.finish(false);
        }
    }
}