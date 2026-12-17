public class Road {
    // 멤버 변수 -----------------------------------------------------
    private String roadName;      // 도로명
    private String dayOfWeek;     // 요일
    private double speed08;       // 08시 평균 속도 (km/h)
    private double speed09;       // 09시 평균 속도 (km/h)
    private double speed18;       // 18시 평균 속도 (km/h)
    private double speed19;       // 19시 평균 속도 (km/h)

    // ⭐ [추가] 이 도로의 끝에 서 있는 신호등 객체
    private TrafficLight trafficLight;

    // 생성자 -------------------------------------------------------
    // ⭐ [추가] 마지막에 신호등 주입으로 생성자 업데이트
    public Road(String roadName, String dayOfWeek, double speed08, double speed09, double speed18, double speed19, TrafficLight trafficLight) {
        this.roadName = roadName;
        this.dayOfWeek = dayOfWeek;
        this.speed08 = speed08;
        this.speed09 = speed09;
        this.speed18 = speed18;
        this.speed19 = speed19;
        
        this.trafficLight = trafficLight;
    }

    // 메서드 -------------------------------------------------------------
    public double getSpeedByTime(int hour) {
        switch (hour) {
            case 8:  return this.speed08;
            case 9:  return this.speed09;
            case 18: return this.speed18;
            case 19: return this.speed19;
            default: return 50.0; // 출퇴근 시간 외 기본 제한 속도 (시속 50km)
        }
    }

    // Getter -------------------------------------------------------
    // ⭐ [추가] 외부에서 이 도로의 신호등 상태를 확인할 수 있는 Getter 주입하여 Getter 업데이트
    public TrafficLight getTrafficLight() { return trafficLight; }
    public String getRoadName() { return roadName; }
    public String getDayOfWeek() { return dayOfWeek; }
}
