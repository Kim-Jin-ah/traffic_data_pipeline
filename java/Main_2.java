import java.util.List;
import java.util.Scanner;

public class Main_2 {
    public static void main(String[] args) {
        System.out.println("=========================================================================");
        System.out.println("실시간 데이터 기반 차량 개인화 콘텐츠 서비스 가동");
        System.out.println("=========================================================================");

        // 1. 교통 데이터 수집 (Mock API, 실패 시 CSV 백업)
        TrafficApiService apiService = new TrafficApiService();
        List<Road> realtimeRoadList = apiService.fetchRealtimeTrafficData();

        if (realtimeRoadList.isEmpty()) {
            System.out.println("실시간 교통 데이터를 불러올 수 없어 시스템을 종료합니다.");
            return;
        }

        // 2. 시뮬레이션 환경 설정
        Vehicle myCar = new Vehicle("CAR_HYUNDAI_01", "SUV", 1.5);
        Mart favoriteMart = new Mart("하나마트", 37.4795, 126.8850, 20, 18);
        int currentHour = 19;       // 퇴근 시간 피크 (금요일 19시 가정)
        int simulationSeconds = 75; // 신호 상태를 확인할 시점 (초)

        // 3. 운전자 프로필 선택
        System.out.println("\n[차량 인포테인먼트 시스템] 탑승자 프로필을 선택하세요.");
        System.out.println("1. 김내비 회원님 (안전 선호형)");
        System.out.println("2. 이차량 회원님 (효율/일정 최적화 선호형)");
        System.out.print("선택 (1 또는 2): ");

        Scanner scanner = new Scanner(System.in);
        int userChoice = scanner.nextInt();

        DriverProfile currentDriver;
        if (userChoice == 1) {
            currentDriver = new DriverProfile("USR_01", "김내비", "SAFETY");
        } else {
            currentDriver = new DriverProfile("USR_02", "이차량", "FAST");
        }

        System.out.println("\n시동이 켜졌습니다. 실시간 가산디지털단지 모니터링 모듈이 작동합니다...\n");

        // 4. 도로를 하나씩 확인하며 정체 구간 감지
        for (Road road : realtimeRoadList) {
            double totalDelay = myCar.calculateDelayTime(road, currentHour, simulationSeconds);

            // 지체 시간이 4분 이상이면 정체 구간으로 판단
            if (totalDelay >= 4.0) {
                System.out.println("[위험 모니터링] 극심한 정체 구간 감지: " + road.getRoadName());
                System.out.println("현재 실시간 지체 시간: " + String.format("%.2f", totalDelay) + "분 누적 중!");

                // 현재 신호 상태 (참고 정보, 지체 시간에는 더하지 않음)
                TrafficLight tl = road.getTrafficLight();
                if (tl != null) {
                    tl.updateStatus(simulationSeconds);
                    System.out.println("현재 신호 상태: " + tl.getStatus());
                }

                System.out.println("-------------------------------------------------------------------------");
                System.out.println("[" + currentDriver.getName() + "] 회원님 맞춤형 실시간 차량 콘텐츠");

                // [1] 성향별 제안
                if (currentDriver.getPreferenceType().equals("SAFETY")) {
                    System.out.println("   [안전 안내]: 회원님은 조금 느리더라도 안전한 주행을 선호하시는 성향입니다.");
                    System.out.println("   [제안]: 현재 " + road.getRoadName() + " 구간은 정체가 심합니다.");
                    System.out.println("   [▶ 버튼1] 덜 막히는 우회 도로로 가시겠습니까?");
                    System.out.println("   [▶ 버튼2] 기존 경로로 계속 가시겠습니까?");
                } else {
                    System.out.println("   [일정 가이드]: 회원님은 효율적인 시간 활용을 선호하시는 성향입니다.");

                    // 마트가 추천 조건에 안 맞으면 버튼 없이 다음 도로로 이동
                    if (!favoriteMart.isRecommendable(currentHour)) {
                        System.out.println("   지금은 들르기 좋은 장소가 없어 기존 경로로 안내합니다.\n");
                        continue;
                    }
                    System.out.println("   [제안]: 정체가 심합니다. 평소 이용하시는 '" + favoriteMart.getMartName() + "'는 현재 영업 중이며 한산합니다.");
                    System.out.println("   [▶ 버튼1] 막히는 동안 마트에서 장보기를 먼저 해결하고 가시겠습니까?");
                    System.out.println("   [▶ 버튼2] 기존 경로로 계속 가시겠습니까?");
                }
                System.out.println("-------------------------------------------------------------------------");

                // [2] 버튼 입력
                System.out.print("차량 디스플레이에서 버튼을 선택하세요 (1 또는 2): ");
                int actionChoice = scanner.nextInt();

                // [3] 선택 결과
                System.out.println("\n[백엔드 처리 결과]");
                if (actionChoice == 1) {
                    if (currentDriver.getPreferenceType().equals("SAFETY")) {
                        System.out.println("[안전 케어 발동] 덜 막히는 우회 경로로 안내합니다.");
                    } else {
                        System.out.println("[스마트 스케줄링 발동] 장보기를 위해 '" + favoriteMart.getMartName() + "'를 경유지로 추가했습니다.");
                    }
                } else {
                    System.out.println("[사용자 요청 반영] 기존 경로를 유지합니다. 정체 구간 주행을 계속합니다.");
                }
                System.out.println("=========================================================================\n");
                System.out.println("다음 도로 진입 중...\n");
            }
        }

        scanner.close();
        System.out.println("=========================================================================");
        System.out.println("시뮬레이션 종료");
        System.out.println("=========================================================================");
    }
}

