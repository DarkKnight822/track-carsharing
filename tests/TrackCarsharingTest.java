import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;

public class TrackCarsharingTest {

    private static int passed = 0;
    private static int failed = 0;

    @FunctionalInterface
    interface TestCase {
        void run() throws Exception;
    }

    private static String captureOutput(Runnable action) {
        PrintStream original = System.out;
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        try (PrintStream ps = new PrintStream(baos, true, StandardCharsets.UTF_8)) {
            System.setOut(ps);
            action.run();
        } finally {
            System.setOut(original);
        }
        return baos.toString(StandardCharsets.UTF_8);
    }

    private static void assertTrue(boolean cond, String message) {
        if (!cond) {
            throw new AssertionError(message);
        }
    }

    private static void assertThrowsIAE(Runnable action, String message) {
        try {
            action.run();
        } catch (IllegalArgumentException expected) {
            return;
        }
        throw new AssertionError(message + " (исключение IllegalArgumentException не выброшено)");
    }

    private static void runTest(String id, String title, TestCase tc) {
        try {
            tc.run();
            passed++;
            System.out.printf("%-5s | %-58s | %s%n", id, title, "Пройден");
        } catch (Throwable t) {
            failed++;
            System.out.printf("%-5s | %-58s | %s (%s)%n", id, title, "Провален", t.getMessage());
        }
    }

    public static void main(String[] args) {
        System.setOut(new PrintStream(System.out, true, StandardCharsets.UTF_8));

        System.out.println("Запуск модульных тестов системы трекового каршеринга (12 сценариев):");
        System.out.println("--------------------------------------------------------------------------------");

        runTest("ТК-01", "Допуск на GT4 и освобождение машины после завершения", () -> {
            Pilot pilot = new Pilot("Лукас Вебер", 23, 4, true, false);
            GT4Car car = new GT4Car(6, "Porsche 718 Cayman GT4 Clubsport", 425);
            RentalSession session = new RentalSession(pilot, car, 20);
            captureOutput(() -> {
                assertTrue(session.start(), "Ожидался допуск на GT4");
                assertTrue(!car.isAvailable(), "Машина должна быть занята во время сессии");
                session.finish(false);
            });
            assertTrue(car.isAvailable(), "Машина должна освободиться после finish()");
        });

        runTest("ТК-02", "Допуск на GT3 и расчёт базовой аренды (30 мин = 300 000)", () -> {
            Pilot pilot = new Pilot("Кевин Эстре", 37, 18, true, true);
            GT3Car car = new GT3Car(1, "Porsche 911 GT3 R", 565);
            assertTrue(car.checkAccess(pilot) == null, "Ожидался допуск на GT3");
            assertTrue(car.calculateRent(30) == 300000, "Ожидалась стоимость 300000 руб.");
        });

        runTest("ТК-03", "Расчёт аренды и франшизы при повреждении GT3 и GT4", () -> {
            Pilot p3 = new Pilot("Марко Росси", 26, 6, true, true);
            GT3Car gt3 = new GT3Car(3, "Ferrari 296 GT3", 600);
            RentalSession s3 = new RentalSession(p3, gt3, 30);
            String out3 = captureOutput(() -> {
                assertTrue(s3.start(), "Ожидался допуск GT3");
                s3.finish(true);
            });
            assertTrue(out3.contains("3300000 руб."), "Итог GT3 с франшизой должен быть 3300000 руб.");

            Pilot p4 = new Pilot("Лукас Вебер", 23, 4, true, false);
            GT4Car gt4 = new GT4Car(6, "Porsche 718 Cayman GT4 Clubsport", 425);
            RentalSession s4 = new RentalSession(p4, gt4, 20);
            String out4 = captureOutput(() -> {
                assertTrue(s4.start(), "Ожидался допуск GT4");
                s4.finish(true);
            });
            assertTrue(out4.contains("1080000 руб."), "Итог GT4 с франшизой должен быть 1080000 руб.");
        });

        runTest("ТК-04", "Фильтрация срезки трассы и формат времени M:CC.mmm", () -> {
            Pilot pilot = new Pilot("Кевин Эстре", 37, 18, true, true);
            GT3Car car = new GT3Car(1, "Porsche 911 GT3 R", 565);
            RentalSession session = new RentalSession(pilot, car, 30);
            String out = captureOutput(() -> {
                session.start();
                session.addLap(new TelemetryLap(1, 95.802, 256.0, false));
                session.addLap(new TelemetryLap(2, 96.905, 253.4, true));
                session.finish(false);
            });
            assertTrue(out.contains("Кругов: 2 (зачтено: 1)"), "Срезка не должна идти в зачёт");
            assertTrue(out.contains("Лучший круг: #2 (1:36.905)"), "Неверный формат лучшего круга");
        });

        runTest("ТК-05", "Отказ в допуске без водительского удостоверения", () -> {
            Pilot noDl = new Pilot("Без ВУ", 25, 5, false, true);
            GT4Car gt4 = new GT4Car(7, "BMW M4 GT4", 450);
            GT3Car gt3 = new GT3Car(2, "BMW M4 GT3", 590);
            assertTrue("нет водительского удостоверения".equals(gt4.checkAccess(noDl)), "Ожидался отказ GT4");
            assertTrue("нет водительского удостоверения".equals(gt3.checkAccess(noDl)), "Ожидался отказ GT3");
        });

        runTest("ТК-06", "Отказ по возрасту (17 лет для GT4, 20 лет для GT3)", () -> {
            Pilot young17 = new Pilot("Юниор", 17, 0, true, false);
            GT4Car gt4 = new GT4Car(8, "Aston Martin Vantage GT4", 430);
            assertTrue("возраст меньше 18 лет".equals(gt4.checkAccess(young17)), "Ожидался отказ GT4 по возрасту");

            Pilot young20 = new Pilot("Кандидат", 20, 2, true, true);
            GT3Car gt3 = new GT3Car(4, "Mercedes-AMG GT3 Evo", 550);
            assertTrue("возраст меньше 21 года".equals(gt3.checkAccess(young20)), "Ожидался отказ GT3 по возрасту");
        });

        runTest("ТК-07", "Отказ на GT3 при стаже менее 3 лет или без лицензии FIA", () -> {
            Pilot lowExp = new Pilot("Малый стаж", 24, 2, true, true);
            Pilot noFia = new Pilot("Лукас Вебер", 23, 4, true, false);
            GT3Car gt3 = new GT3Car(5, "McLaren 720S GT3", 570);
            assertTrue("стаж вождения меньше 3 лет".equals(gt3.checkAccess(lowExp)), "Ожидался отказ по стажу");
            assertTrue("нет гоночной лицензии FIA".equals(gt3.checkAccess(noFia)), "Ожидался отказ по FIA");
        });

        runTest("ТК-08", "Запрет повторной аренды уже занятого болида", () -> {
            Pilot p1 = new Pilot("Марко Росси", 26, 6, true, true);
            Pilot p2 = new Pilot("Кевин Эстре", 37, 18, true, true);
            GT3Car car = new GT3Car(1, "Porsche 911 GT3 R", 565);
            RentalSession s1 = new RentalSession(p1, car, 20);
            RentalSession s2 = new RentalSession(p2, car, 20);
            captureOutput(() -> {
                assertTrue(s1.start(), "Первая сессия должна стартовать");
                assertTrue(!s2.start(), "Повторная аренда занятого болида должна быть отклонена");
                s1.finish(false);
            });
        });

        runTest("ТК-09", "Граничная проверка RentalSession при durationMin <= 0", () -> {
            Pilot pilot = new Pilot("Кевин Эстре", 37, 18, true, true);
            GT3Car car = new GT3Car(1, "Porsche 911 GT3 R", 565);
            assertThrowsIAE(() -> new RentalSession(pilot, car, 0), "Длительность 0 мин недопустима");
            assertThrowsIAE(() -> new RentalSession(pilot, car, -10), "Отрицательная длительность недопустима");
        });

        runTest("ТК-10", "Граничная проверка TelemetryLap при некорректных числах", () -> {
            assertThrowsIAE(() -> new TelemetryLap(0, 95.0, 220.0, true), "Номер круга 0 недопустим");
            assertThrowsIAE(() -> new TelemetryLap(1, -5.0, 220.0, true), "Отрицательное время круга недопустимо");
        });

        runTest("ТК-11", "Граничная проверка Pilot при некорректном возрасте/стаже", () -> {
            assertThrowsIAE(() -> new Pilot("Тест", -3, 0, true, false), "Отрицательный возраст недопустим");
            assertThrowsIAE(() -> new Pilot("Тест", 22, -1, true, false), "Отрицательный стаж недопустим");
            assertThrowsIAE(() -> new Pilot("Тест", 20, 25, true, false), "Стаж больше возраста недопустим");
        });

        runTest("ТК-12", "Граничная проверка RentalSession.addLap(null)", () -> {
            Pilot pilot = new Pilot("Кевин Эстре", 37, 18, true, true);
            GT3Car car = new GT3Car(1, "Porsche 911 GT3 R", 565);
            RentalSession session = new RentalSession(pilot, car, 20);
            captureOutput(session::start);
            assertThrowsIAE(() -> session.addLap(null), "Добавление null-круга недопустимо");
            captureOutput(() -> session.finish(false));
        });

        System.out.println("--------------------------------------------------------------------------------");
        System.out.printf("Итого сценариев: %d | Пройден: %d | Провален: %d%n",
                passed + failed, passed, failed);
        if (failed > 0) {
            System.exit(1);
        }
    }
}
