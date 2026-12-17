 // 정상: `[외부 API] 실시간 교통 데이터 동적 수집 완료.`
 // 폴백: `[API 통신 경고] … 404` → `[백업 로드 완료]`

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import java.util.StringTokenizer;
import org.json.JSONArray;
import org.json.JSONObject;

public class TrafficApiService {
    /**
     * Mock API 연동 및 데이터 가공/정제 메서드
     * @return 교통 정보가 반영된 가공된 Road 객체 리스트
     */
    public List<Road> fetchRealtimeTrafficData() {
        List<Road> realTimeRoads = new ArrayList<>();
        
        // 연습용 실시간 교통정보 Mock API 주소 (실제 JSON 데이터가 수신되는 엔드포인트)
        String apiUrl = "https://raw.githubusercontent.com/Kim-Jin-ah/mock-api/refs/heads/main/gasan_traffic.json";
        
        try {
            URL url = new URL(apiUrl);
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("GET");
            conn.setRequestProperty("Accept", "application/json");
            conn.setConnectTimeout(3000); 
            
            int responseCode = conn.getResponseCode();
            
            // 정상 응답(200)일 때만 JSON 파싱 수행
            if (responseCode == 200) {
                BufferedReader br = new BufferedReader(new InputStreamReader(conn.getInputStream(), "UTF-8"));
                StringBuilder response = new StringBuilder();
                String line;
                while ((line = br.readLine()) != null) {
                    response.append(line);
                }
                br.close();
                conn.disconnect();
                
                JSONObject jsonObject = new JSONObject(response.toString());
                JSONObject serviceResult = jsonObject.getJSONObject("SeoulTrafficService");
                JSONArray rowArray = serviceResult.getJSONArray("row");
                
                for (int i = 0; i < rowArray.length(); i++) {
                    JSONObject row = rowArray.getJSONObject(i);
                    String roadName = row.getString("road_name");
                    double currentSpeed = row.getDouble("current_speed");
                    
                    TrafficLight tl = roadName.contains("10길") ? 
                        new TrafficLight("TL_10GIL", 40, 100) : new TrafficLight("TL_MAIN", 60, 80);
                    
                    Road roadObj = new Road(roadName, "금", currentSpeed, currentSpeed, currentSpeed, currentSpeed, tl);
                    realTimeRoads.add(roadObj);
                }
                System.out.println("[외부 API] 실시간 교통 데이터 동적 수집 완료.");
                return realTimeRoads;
            } else {
                System.out.println("[API 통신 경고] HTTP 응답 코드: " + responseCode + " (서버 연결 불가)");
            }
        
        // 🚨 전과 바뀐 부분 🚨----------------------------
        } catch (Exception e) {
            System.out.println("[내외 통신 에러] API 서버 예외 발생: " + e.getMessage());
        }
        
        // 🌟 [Fallback 로직] API가 404 등으로 터졌을 때, 기존의 CSV 마스터 백업본을 읽어와 서비스 연속성 유지!
        System.out.println("[시스템 복구] 가용한 로컬 마스터 데이터베이스(gasan_traffic_master_summary.csv) 백업본으로 전환합니다.");
        String backupPath = "gasan_traffic_master_summary.csv";
        
        try (BufferedReader br = new BufferedReader(new FileReader(backupPath))) {
            String line;
            br.readLine(); // 헤더 패스
            while ((line = br.readLine()) != null) {
                StringTokenizer st = new StringTokenizer(line, ",");
                String roadName = st.nextToken();
                String dayOfWeek = st.nextToken();
                double s08 = Double.parseDouble(st.nextToken());
                double s09 = Double.parseDouble(st.nextToken());
                double s18 = Double.parseDouble(st.nextToken());
                double s19 = Double.parseDouble(st.nextToken()ㄹ);
                
                TrafficLight tl = roadName.contains("10길") ? 
                    new TrafficLight("TL_10GIL", 40, 100) : new TrafficLight("TL_MAIN", 60, 80);
                
                if (dayOfWeek.equals("금")) {
                    // 19시 퇴근 정체 패턴 데이터를 실시간 데이터 대용으로 맵핑
                    Road roadObj = new Road(roadName, dayOfWeek, s08, s09, s18, s19, tl);
                    realTimeRoads.add(roadObj);
                }
            }
            System.out.println("[백업 로드 완료] 로컬 마스터 데이터를 기반으로 차량 컨텐츠 서비스를 정상 구동합니다.");
        } catch (Exception ex) {
            System.out.println("백업 데이터 로드 실패");
            System.out.println("현재 실행 위치: " + System.getProperty("user.dir"));
        }
        
        return realTimeRoads;
    }
}

// 컴파일 실행 때 jar 알려주기
// cd C:\Users\ASUS\.vscode\GasanTrafficSimulator\src
// javac -cp ".;..\lib\json-20240303.jar" *.java
// java  -cp ".;..\lib\json-20240303.jar" Main_3 또는 Main_2
