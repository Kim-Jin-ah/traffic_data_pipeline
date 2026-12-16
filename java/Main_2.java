import java.util.List;
import java.util.Scanner;

public class Main_2 {
    public static void main(String[] args) {
        System.out.println("=========================================================================");
        System.out.println("실시간 데이터 기반 차량 개인화 콘텐츠 서비스 가동");
        System.out.println("=========================================================================");

        // 1. [4단계] Mock API 연동 및 데이터 수집/정제
        TrafficApiService apiService = new TrafficApiService();
        List<Road> realtimeRoadList = apiService.fetchRealtimeTrafficData();

        if (realtimeRoadList.isEmpty()) {
            System.out.println("실시간 교통 데이터를 불러올 수 없어 시스템을 종료합니다.");
            return;
        }

        // 2. 가상 시뮬레이션 환경 설정 (현재 가상 차량 생성 및 가산동 진입)
        Vehicle myCar = new Vehicle("CAR_HYUNDAI_01", "SUV", 1.5);
        int currentHour = 19;      // 퇴근 시간 피크 (금요일 19시 가정)
        int simulationSeconds = 75; // 신호등 주기 동기화 시간 (초)

        // 가상 로그인 운전자 프로필 세팅 (테스트를 위해 시뮬레이션 화면에서 직접 선택하도록 구현)
        System.out.println("\n[차량 인포테인먼트 시스템] 탑승자 프로필을 선택하세요.");
        System.out.println("1. 김내비 회원님 (안전/적은 사고위험 선호형)");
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

        // 3. 실시간 도로 통행 감시 및 개인화 서비스 매핑 로직
        for (Road road : realtimeRoadList) {
            // 현재 차량이 가산디지털단지 내 도로들을 순회 주행한다고 가정
            double totalDelay = myCar.calculateDelayTime(road, currentHour, simulationSeconds);
            
            // 시연용 설정: 지체 시간이 4분이 넘어가는 극심한 정체 구간을 시스템이 자동 격리(이슈 모니터링)
            if (totalDelay >= 4.0) {
                System.out.println("[위험 모니터링] 극심한 정체 구간 감지: " + road.getRoadName());
                System.out.println("현재 실시간 지체 시간: " + String.format("%.2f", totalDelay) + "분 누적 중!");
                
                TrafficLight tl = road.getTrafficLight();
                if (tl != null) {
                    tl.updateStatus(simulationSeconds);
                    System.out.println("현재 신호 상태: " + tl.getStatus());
                }

                System.out.println("-------------------------------------------------------------------------");
                System.out.println("[" + currentDriver.getName() + "] 회원님 맞춤형 실시간 차량 콘텐츠");
                
                // 4. 운전자 성향별 비즈니스 로직 분기 및 팝업 출력
                if (currentDriver.getPreferenceType().equals("SAFETY")) {
                    System.out.println("   [안전 안내]: 회원님은 조금 느리더라도 안전한 주행을 선호하시는 성향입니다.");
                    System.out.println("   [제안]: 현재 " + road.getRoadName() + "은 사고 위험이 높습니다.");
                    System.out.println("   [▶ 버튼1] 원래 경로 대신, 덜 막히고 정체 스트레스가 적은 '쾌적 우회 도로'로 가시겠습니까?");
                    System.out.println("   [▶ 버튼2] 위험을 감수하고 기존 경로 유지를 원하시나요?");
                } 
                else if (currentDriver.getPreferenceType().equals("FAST")) {
                    System.out.println("   [일정 가이드]: 회원님은 효율적인 시간 활용을 선호하시는 성향입니다.");
                    System.out.println("   [제안]: 금요일 저녁 퇴근 정체가 극심합니다. 마침 500m 이내에 기존 마트 장보기 일정이 있습니다.");
                    System.out.println("   [▶ 버튼1] 정체를 피해 마트에서 할 일을 먼저 해결하고 출발하는 스마트 스케줄링을 적용할까요?");
                    System.out.println("   [▶ 버튼2] 정체를 뚫고 바로 목적지로 직진하여 최적 경로를 탐색할까요?");
                }
                System.out.println("-------------------------------------------------------------------------");
                
                // 🚨 전과 바뀐 부분 🚨----------------------------
                // 🌟 운전자가 버튼을 선택할 때까지 기다리는 대기 로직
                System.out.print("차량 디스플레이에서 버튼을 선택하세요 (1 또는 2): ");
                int actionChoice = scanner.nextInt();
                
                System.out.println("\n [백엔드 처리 결과]");
                if (actionChoice == 1) {
                    if (currentDriver.getPreferenceType().equals("SAFETY")) {
                        System.out.println("[안전 케어 발동] 정체 완화 우회 도로 셋팅 완료! 사고 위험도가 감소할 경로로 안내합니다.");
                    } else {
                        System.out.println("[스마트 스케줄링 발동] 내비게이션 목적지가 인근 마트로 자동 전환됩니다. 예정 장보기 일정을 수행합니다.");
                    }
                } else {
                    System.out.println("[사용자 요청 반영] 기존 경로를 유지합니다. 정체 구간 주행을 계속합니다.");
                }
                System.out.println("=========================================================================\n");
                
                // 시뮬레이션 상 하나의 정체 구간에서 이벤트를 처리했으므로 루프를 종료하거나 다음 도로로 이동
                System.out.println("다음 도로 진입 중...\n");
            }
        }
        
        scanner.close();
        System.out.println("=========================================================================");
        System.out.println("시뮬레이션 로그 생성 및 정상 종료");
        System.out.println("=========================================================================");
    
    }
}
