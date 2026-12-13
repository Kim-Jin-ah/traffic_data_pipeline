public class DriverProfile {
    private String driverId;
    private String name;
    private String preferenceType; // "SAFETY" (안전/덜 막히는 길) 또는 "FAST" (빠른길/일정 제안)

    public DriverProfile(String driverId, String name, String preferenceType) {
        this.driverId = driverId;
        this.name = name;
        this.preferenceType = preferenceType;
    }

    public String getName() { return name; }
    public String getPreferenceType() { return preferenceType; }
}

