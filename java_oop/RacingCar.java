public abstract class RacingCar implements Billable {
    private final int id;
    private final String model;
    private final int powerHp;
    private final int ratePerMin;
    private boolean available = true;

    public RacingCar(int id, String model, int powerHp, int ratePerMin) {
        this.id = id;
        this.model = model;
        this.powerHp = powerHp;
        this.ratePerMin = ratePerMin;
    }

    public abstract String getCarClass();

    // Возвращает причину отказа или null, если пилот допущен
    public abstract String checkAccess(Pilot pilot);

    @Override
    public int calculateRent(int durationMin) {
        return ratePerMin * durationMin;
    }

    public String getModel() { return model; }
    public int getRatePerMin() { return ratePerMin; }
    public boolean isAvailable() { return available; }
    public void setAvailable(boolean available) { this.available = available; }

    @Override
    public String toString() {
        String status = available ? "свободен" : "на треке";
        return String.format("#%d %-32s | %-3s | %d л.с. | %d руб/мин | %s",
                id, model, getCarClass(), powerHp, ratePerMin, status);
    }
}