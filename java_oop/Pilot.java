public class Pilot {
    private final String name;
    private final int age;
    private final int expYears;
    private final boolean hasDriverLicense;
    private final boolean hasFiaLicense;

    public Pilot(String name, int age, int expYears, boolean hasDriverLicense, boolean hasFiaLicense) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Имя пилота не может быть пустым");
        }
        if (age <= 0 || age > 120) {
            throw new IllegalArgumentException("Возраст пилота должен быть в диапазоне от 1 до 120 лет");
        }
        if (expYears < 0 || expYears > age) {
            throw new IllegalArgumentException("Стаж вождения не может быть отрицательным или превышать возраст");
        }
        this.name = name;
        this.age = age;
        this.expYears = expYears;
        this.hasDriverLicense = hasDriverLicense;
        this.hasFiaLicense = hasFiaLicense;
    }

    public String getName() { return name; }
    public int getAge() { return age; }
    public int getExpYears() { return expYears; }
    public boolean hasDriverLicense() { return hasDriverLicense; }
    public boolean hasFiaLicense() { return hasFiaLicense; }
}