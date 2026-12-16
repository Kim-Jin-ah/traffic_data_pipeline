public class TrafficLight {
    // 멤버 변수 -------------------------------------------- 
    private String lightId;       // 신호등 고유 ID (예: TL_GASAN_01)
    private String status;        // 현재 신호 상태 ("GREEN" 또는 "RED")
    private int greenDuration;    // 초록불 유지 시간 (초)
    private int redDuration;      // 빨간불 유지 시간 (초)

    // 생성자 -----------------------------------------------
    public String getLightId() { return lightId; } public TrafficLight(String lightId, int greenDuration, int redDuration) {
        this.lightId = lightId;
        this.greenDuration = greenDuration;
        this.redDuration = redDuration;
        this.status = "GREEN";   // 초기 상태는 초록불로 시작
    }

    // 메서드 -----------------------------------------------
    /**
     * 시뮬레이션 진행 시간에 따라 신호등의 불빛을 자동으로 바꿔주는 메서드
     * @param totalSeconds 시뮬레이션이 시작된 후 흐른 총 시간 (초)
     */
    public void updateStatus(int totalSeconds) {
        int cycleLength = greenDuration + redDuration; // 전체 신호 주기 (예: 140초)
        int remainder = totalSeconds % cycleLength;

        // 주기가 도는 동안 초록불 시간이 지나면 빨간불로 변경
        if (remainder < greenDuration) {
            this.status = "GREEN";
        } else {
            this.status = "RED";
        }
    }

    // 3. Getter 메서드 ---------------------------------------
    public String getStatus() { return status; }
    public int getRedDuration() { return redDuration; }
}
