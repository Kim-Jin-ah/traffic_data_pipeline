public class Mart {
    // 변수 ----------------------------------
    private String martName;
    private double latitude;
    private double longitude;
    private int closeHour;          // 마트 마감 시간 (예: 20 -> 오후 8시)
    private int peakCongestionHour;  // 마트가 가장 붐비는 시간 (예: 18 -> 오후 6시)

    // 생성자 ---------------------------------
    public Mart(String martName, double latitude, double longitude, int closeHour, int peakCongestionHour) {
        this.martName = martName;
        this.latitude = latitude;
        this.longitude = longitude;
        this.closeHour = closeHour;
        this.peakCongestionHour = peakCongestionHour;
    }

    // 메소드 ----------------------------------
    public String getMartName() { return martName; }
    public int getCloseHour() { return closeHour; }
    public int getPeakCongestionHour() { return peakCongestionHour; }
    // 영업 중이고 혼잡 시간이 아니면 추천 가능
    public boolean isRecommendable(int currentHour) {
        return currentHour < getCloseHour() && currentHour != getPeakCongestionHour();
    }
}
