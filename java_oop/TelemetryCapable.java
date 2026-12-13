public interface TelemetryCapable {
    void addLap(TelemetryLap lap);
    void printTelemetryReport();
}