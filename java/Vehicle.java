public class Vehicle {
    // 멤버 변수 ---------------------------------
    private String vehicleId;     // 차량 고유 ID (예: CAR_001)
    private String vehicleType;   // 차량 종류 (Sedan, Bus, Truck 등)
    private double travelDistance; // 주행해야 할 도로의 길이 (단위: km)

    // 생성자 -------------------------------------
    public Vehicle(String vehicleId, String vehicleType, double travelDistance) {
        this.vehicleId = vehicleId;
        this.vehicleType = vehicleType;
        this.travelDistance = travelDistance;
    }

    // 메서드 --------------------------------------
    /**
     * ⭐ 핵심 로직: 지체 시간(Delay Time) 연산 메서드
     * @param currentRoad 현재 차량이 달리고 있는 Road 객체
     * @param currentHour 현재 시뮬레이션 시간대 (8, 9, 18, 19시 등)
     * @param simulationSeconds 시뮬레이션 경과 시간(초), 현재 지체 계산에는 사용하지 않음
     * @return 정체로 인해 추가로 소모된 지체 시간 (단위: 분)
     */
    public double calculateDelayTime(Road currentRoad, int currentHour, int simulationSeconds) {
        // 기존 도로 정체로 인한 기본 지체 시간 계산
        double realSpeed = currentRoad.getSpeedByTime(currentHour);
        double freeFlowSpeed = 50.0;
        double idealTimeHours = this.travelDistance / freeFlowSpeed;
        double realTimeHours = this.travelDistance / realSpeed;
        double baseDelayMinutes = (realTimeHours - idealTimeHours) * 60;
        if (baseDelayMinutes < 0) baseDelayMinutes = 0;

    // ⭐ 평균 속도에 신호 대기가 이미 반영되어 있다고 보고, 중복을 피하려고 더하지 않음
    return baseDelayMinutes;
    }

    // Getter 메서드 ----------------------------------------------------------
    public String getVehicleId() { return vehicleId; }
    public String getVehicleType() { return vehicleType; }

}
