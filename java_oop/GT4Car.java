public class GT4Car extends RacingCar {
    private static final int RATE_PER_MIN = 4000;
    private static final int CRASH_FRANCHISE = 1000000;

    public GT4Car(int id, String model, int powerHp) {
        super(id, model, powerHp, RATE_PER_MIN);
    }

    @Override
    public String getCarClass() {
        return "GT4";
    }

    @Override
    public int getCrashFranchise() {
        return CRASH_FRANCHISE;
    }

    @Override
    public String checkAccess(Pilot pilot) {
        if (!pilot.hasDriverLicense()) return "нет водительского удостоверения";
        if (pilot.getAge() < 18) return "возраст меньше 18 лет";
        return null;
    }
}