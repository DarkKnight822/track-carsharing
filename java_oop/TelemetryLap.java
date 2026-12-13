import java.util.Locale;

public class TelemetryLap {
    private final int lapNumber;
    private final double lapTimeSec;
    private final double maxSpeedKmh;
    private final boolean valid;

    public TelemetryLap(int lapNumber, double lapTimeSec, double maxSpeedKmh, boolean valid) {
        if (lapNumber <= 0) {
            throw new IllegalArgumentException("Номер круга должен быть положительным");
        }
        if (lapTimeSec <= 0) {
            throw new IllegalArgumentException("Время круга должно быть положительным");
        }
        if (maxSpeedKmh < 0) {
            throw new IllegalArgumentException("Максимальная скорость не может быть отрицательной");
        }
        this.lapNumber = lapNumber;
        this.lapTimeSec = lapTimeSec;
        this.maxSpeedKmh = maxSpeedKmh;
        this.valid = valid;
    }

    public int getLapNumber() { return lapNumber; }
    public double getLapTimeSec() { return lapTimeSec; }
    public double getMaxSpeedKmh() { return maxSpeedKmh; }
    public boolean isValid() { return valid; }

    // Форматирование времени круга в вид М:СС.ммм
    public static String formatTime(double totalSec) {
        int minutes = (int) (totalSec / 60);
        double seconds = totalSec - minutes * 60;
        return String.format(Locale.US, "%d:%06.3f", minutes, seconds);
    }
}