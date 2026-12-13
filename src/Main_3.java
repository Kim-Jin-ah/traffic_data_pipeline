import java.util.List;
import java.util.Scanner;

public class Main_3 {
    public static void main(String[] args) {
        System.out.println("=========================================================================");
        System.out.println("커넥티드 카 상황 인지형(Context-Aware) 서비스 엔진 가동");
        System.out.println("=========================================================================");

        // 1. 실시간 교통 데이터 수집 (Fallback 아키텍처 포함)
        TrafficApiService apiService = new TrafficApiService();
        List<Road> realtimeRoadList = apiService.fetchRealtimeTrafficData();

        // 2. 가상 모빌리티 컨텍스트(Context) 데이터 설정
        double currentVehicleLat = 37.4812; // 사용자의 현재 위치 (가산디지털단지역 인근 위도)
        double currentVehicleLng = 126.8824; // 사용자의 현재 위치 (경도)
        
        // 사용자가 평소 퇴근하는 기본 경로에 있는 주요 도로 지정
        String usualRouteRoad = "디지털로10길"; 
        int currentHour = 19; // 퇴근 후 시동을 건 현재 시각 (오후 7시)

        // 사용자의 마스터 데이터 (자주 가는 마트 정보)
        Mart favoriteMart = new Mart("하나마트", 37.4795, 126.8850, 20, 18);

        // 3. 엣지 분석 엔진 가동: 평소 경로의 지체 시간 분석
        double delayTime = 0.0;
        for (Road road : realtimeRoadList) {
            // 사용자의 평소 퇴근 경로상에 있는 도로를 필터링
            if (road.getRoadName().equals(usualRouteRoad)) {
                Vehicle myCar = new Vehicle("CAR_HYUNDAI_01", "SUV", 1.5);
                // 실시간 교통량을 기반으로 증가한 예상 지체 시간 연산
                delayTime = myCar.calculateDelayTime(road, currentHour, 75);
            }
        }

        // 시나리오 구현을 위해 데이터 가공 (지체 시간이 심할 경우 가산 연산 - 예시로 35분 증가 상황 시뮬레이션)
        int estimatedExtraMinutes = (delayTime > 4.0) ? 35 : 0;

        System.out.println("\n[시동 감지] 내비게이션 목적지('집')가 자동으로 설정되었습니다.");
        System.out.println("실시간 차량 주변 인프라 및 정체 분석을 시작합니다...\n");

        // 4. 비즈니스 로직 연산 (스마트 팝업 트리거 조건)
        // 조건: 평소 퇴근길 정체가 심함(30분 이상 증가) AND 마트 영업 종료 전(현재 시각 < 마감 시간) AND 마트가 현재 한산함(현재 시각 != 혼잡 피크 시간)
        if (estimatedExtraMinutes >= 30 
            && currentHour < favoriteMart.getCloseHour() 
            && currentHour != favoriteMart.getPeakCongestionHour()) {
            
            System.out.println("-------------------------------------------------------------------------");
            System.out.println(" [맞춤 알림]");
            System.out.println(" \"퇴근길 예상 시간이 평소보다 " + estimatedExtraMinutes + "분 증가했습니다.");
            System.out.println("   평소 이용하시는 '" + favoriteMart.getMartName() + "'는 현재 한산하며 오후 " + (favoriteMart.getCloseHour() - 12) + "시까지 영업합니다.");
            System.out.println("   지금 들리시면 귀가 시간을 추가로 늘리지 않고 장을 보실 수 있습니다.\"");
            System.out.println("-------------------------------------------------------------------------");
            
            // 5. 사용자의 실시간 동적 피드백 수신
            System.out.print("[경로 최적화] " + favoriteMart.getMartName() + "을 경유지로 추가하시겠습니까? (1: 예 / 2: 아니오): ");
            Scanner scanner = new Scanner(System.in);
            int choice = scanner.nextInt();
            
            
            if (choice == 1) {
                System.out.println("\n[경로 재탐색 성공] '" + favoriteMart.getMartName() + "' 경유 경로가 반영되었습니다. 마트 주차장 진입로로 안내합니다.");
            } else {
                System.out.println("\n[사용자 의사 반영] 기존 퇴근 경로를 유지합니다. 정체 구간 주행 안내를 시작합니다.");
            }
            scanner.close();
        } else {
            System.out.println("[정상 주행] 평소 경로로 안내를 시작합니다.");
        }

        System.out.println("=========================================================================");
        System.out.println("시뮬레이션 종료");
        System.out.println("=========================================================================");
    }
}
