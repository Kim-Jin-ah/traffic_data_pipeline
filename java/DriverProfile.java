public class DriverProfile {
    private String driverId;
    private String name;
    private String preferenceType;

    public DriverProfile(String driverId, String name, String preferenceType) {
        this.driverId = driverId;
        this.name = name;
        this.preferenceType = preferenceType;
    }

    public String getName() { return name; }
    public String getPreferenceType() { return preferenceType; }
}

