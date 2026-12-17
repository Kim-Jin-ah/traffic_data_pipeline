import java.util.List;
import java.util.Scanner;

public class Main_3 {
    public static void main(String[] args) {
        System.out.println("=========================================================================");
        System.out.println("커넥티드 카 상황 인지형(Context-Aware) 서비스 엔진 가동");
        System.out.println("=========================================================================");

        // 1. 교통 데이터 수집 (Mock API, 실패 시 CSV 백업)
        TrafficApiService apiService = new TrafficApiService();
        List<Road> realtimeRoadList = apiService.fetchRealtimeTrafficData();

        if (realtimeRoadList.isEmpty()) {
            System.out.println("교통 데이터를 불러올 수 없어 안내를 종료합니다.");
            return;
        }

        // 2. 운전자 프로필 선택
        Scanner scanner = new Scanner(System.in);
        System.out.println("\n[차량 인포테인먼트 시스템] 탑승자 프로필을 선택하세요.");
        System.out.println("1. 김내비 회원님 (안전 선호형)");
        System.out.println("2. 이차량 회원님 (효율 선호형)");
        int userChoice = readChoice(scanner, "선택 (1 또는 2): ");

        DriverProfile currentDriver;
        if (userChoice == 1) {
            currentDriver = new DriverProfile("USR_01", "김내비", "SAFETY");
        } else {
            currentDriver = new DriverProfile("USR_02", "이차량", "FAST");
        }

        // 3. 시뮬레이션 상황 설정
        String usualRouteRoad = "디지털로10길"; // 평소 퇴근 경로에 있는 도로
        int currentHour = 19;                   // 시동을 건 시각 (오후 7시)
        Mart favoriteMart = new Mart("하나마트", 37.4795, 126.8850, 20, 18);
        Vehicle myCar = new Vehicle("CAR_HYUNDAI_01", "SUV", 1.5);

        // 4. 평소 경로 분석
        boolean isCongested = false;
        int estimatedExtraMinutes = 0;

        for (Road road : realtimeRoadList) {
            if (road.getRoadName().equals(usualRouteRoad)) {
                // 4-1. 구간 정체 감지 (1.5km 구간의 지체가 4분 이상이면 정체)
                double delayTime = myCar.calculateDelayTime(road, currentHour, 75);

                // 4-2. 정체라면 퇴근길 전체 지체 시간 계산
                // 가정: 퇴근길 10km 전체의 통행 속도가 이 구간과 같음
                if (delayTime >= 4.0) {
                    isCongested = true;
                    Vehicle commuteCar = new Vehicle("CAR_HYUNDAI_01", "SUV", 10.0);
                    estimatedExtraMinutes = (int) Math.round(commuteCar.calculateDelayTime(road, currentHour, 75));
                }
                break;
            }
        }

        System.out.println("\n[시동 감지] 내비게이션 목적지('집')가 자동으로 설정되었습니다.");
        System.out.println("[" + currentDriver.getName() + "] 회원님의 퇴근 경로를 분석합니다...\n");

        // 5. 정체 여부 확인 후, 프로필에 맞는 안내 제공
        if (!isCongested) {
            System.out.println("[정상 주행] 평소 경로로 안내를 시작합니다.");
        } else {
            System.out.println("-------------------------------------------------------------------------");
            System.out.println("[맞춤 알림] 퇴근길 예상 시간이 평소보다 " + estimatedExtraMinutes + "분 증가했습니다.");

            if (currentDriver.getPreferenceType().equals("SAFETY")) {
                recommendSafeRoute(scanner, usualRouteRoad);
            } else {
                recommendMart(scanner, favoriteMart, currentHour);
            }
        }

        scanner.close();
        System.out.println("=========================================================================");
        System.out.println("시뮬레이션 종료");
        System.out.println("=========================================================================");
    }

    // 안전 선호형: 정체 구간을 피하는 우회 경로 제안
    private static void recommendSafeRoute(Scanner scanner, String congestedRoad) {
        System.out.println("   안전 선호 회원님께 정체 구간을 피하는 경로를 제안합니다.");
        System.out.println("   " + congestedRoad + " 대신 조금 돌아가더라도 덜 막히는 길로 안내할 수 있습니다.");
        System.out.println("-------------------------------------------------------------------------");

        int choice = readChoice(scanner, "[경로 제안] 우회 경로로 변경하시겠습니까? (1: 예 / 2: 아니오): ");
        if (choice == 1) {
            System.out.println("\n[경로 변경] " + congestedRoad + " 구간을 피하는 우회 경로로 안내합니다.");
        } else {
            System.out.println("\n[경로 유지] 기존 퇴근 경로로 안내합니다. 앞차와의 간격에 유의하세요.");
        }
    }

    // 효율 선호형: 정체 시간에 마트를 들르는 일정 제안
    private static void recommendMart(Scanner scanner, Mart mart, int currentHour) {
        // 마트가 영업 중이고 한산할 때만 추천
        if (!mart.isRecommendable(currentHour)) {
            System.out.println("   지금은 들르기 좋은 장소가 없어 기존 경로로 안내합니다.");
            System.out.println("-------------------------------------------------------------------------");
            return;
        }

        System.out.println("   효율 선호 회원님께 정체 시간을 활용하는 일정을 제안합니다.");
        System.out.println("   평소 이용하시는 '" + mart.getMartName() + "'는 현재 한산하며 오후 "
                + (mart.getCloseHour() - 12) + "시까지 영업합니다.");
        System.out.println("-------------------------------------------------------------------------");

        int choice = readChoice(scanner, "[일정 제안] " + mart.getMartName() + "에서 장보기를 먼저 해결하고 가시겠습니까? (1: 예 / 2: 아니오): ");
        if (choice == 1) {
            System.out.println("\n[경유지 추가] 장보기를 위해 '" + mart.getMartName() + "'를 거쳐 집으로 안내합니다.");
        } else {
            System.out.println("\n[경로 유지] 기존 퇴근 경로로 안내합니다.");
        }
    }

    // 1 또는 2가 입력될 때까지 다시 묻는 메서드
    private static int readChoice(Scanner scanner, String message) {
        while (true) {
            System.out.print(message);
            String input = scanner.next();
            if (input.equals("1") || input.equals("2")) {
                return Integer.parseInt(input);
            }
            System.out.println("1 또는 2만 입력해 주세요.");
        }
    }
}
