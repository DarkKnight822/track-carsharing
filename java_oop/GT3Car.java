public class GT3Car extends RacingCar {
    private static final int RATE_PER_MIN = 10000;
    private static final int CRASH_FRANCHISE = 3000000;

    public GT3Car(int id, String model, int powerHp) {
        super(id, model, powerHp, RATE_PER_MIN);
    }

    @Override
    public String getCarClass() {
        return "GT3";
    }

    @Override
    public int getCrashFranchise() {
        return CRASH_FRANCHISE;
    }

    @Override
    public String checkAccess(Pilot pilot) {
        if (!pilot.hasDriverLicense())
            return "нет водительского удостоверения";
        if (pilot.getAge() < 21)
            return "возраст меньше 21 года";
        if (pilot.getExpYears() < 3)
            return "стаж вождения меньше 3 лет";
        if (!pilot.hasFiaLicense())
            return "нет гоночной лицензии FIA";
        return null;
    }
}