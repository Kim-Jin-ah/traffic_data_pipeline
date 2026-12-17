# 서울시 교통 데이터 수집·정제 파이프라인 및 개인화 안내 로직

서울시 차량통행속도 데이터(2026년 1–4월, 609,278행)를 Linux VM의 MySQL에 적재하고, 요약 데이터를 Java 서비스 로직(운전자 성향별 안내)에 연결한 프로젝트입니다.
이후, 초기 과정에서 국토교통부 표준노드링크 좌표와 결합해 가산디지털단지역 주변 도로의 요일·시간대별 평균 속도를 조회해보았습니다.
작업 과정과 결과 해석은 노션 포트폴리오에 정리했습니다.

## 폴더 구성
```
python/   데이터 통합·ID 확인·좌표 추출·EDA
sql/      테이블 생성, 적재, 좌표 결합, 반경 조회, 검증
java/     Mock API 수집 + CSV 폴백, 개인화 안내 엔진
lib/      Java 실행에 필요한 org.json jar
```
`sql/README.md`와 `python/` 안의 스크립트 주석에 단계별 설명이 있습니다.

## 실행 순서
1. `python/01_merge_excel_to_csv.py` : 월별 엑셀을 `seoul_traffic_with_link.csv`로 통합
2. `python/02_check_link_id_system.py` : 속도 파일 링크아이디가 서비스링크 체계임을 확인 (99.55% 일치)
3. `python/04_make_mapping_csv.py` : 매핑표에서 서비스링크/표준링크 두 컬럼 추출
4. `python/03_extract_shp_coords.py` : SHP에서 표준링크 11,003개의 중간점 좌표 추출
5. `sql/01` – `sql/04` : 테이블 생성과 적재
6. `sql/05`, `sql/06` : 반경 1km 조회와 검증
7. `python/05_eda_summary.py` : 가산디지털단지 구간 요약(28행) 생성 → `gasan_traffic_master_summary.csv`
8. `java/` : 요약 CSV와 Mock API로 개인화 안내 로직 실행

## 결과 (노션 포트폴리오 기록)
- 적재 609,278행, 좌표 매칭 600,501행 (98.56%), 미매칭 8,777행 (1.44%)
- 가산 4개 도로 3,840행, 반경 1km 내 서비스링크 50개
- 디지털로10길 금요일 19시(원본 컬럼명 `~19시`) 평균 13.19km/h

## Java 실행
`TrafficApiService`는 `org.json` 라이브러리를 사용하며, jar는 `lib/`에 있습니다.
(없으면 아래 주소에서 내려받아 `lib/`에 넣습니다.)
```
https://repo1.maven.org/maven2/org/json/json/20240303/json-20240303.jar
```
```powershell
cd java
javac -cp ".;..\lib\json-20240303.jar" *.java
java  -cp ".;..\lib\json-20240303.jar" Main_2 //Main_3
```

- 정상 응답(200) 시 [mock-api](https://github.com/Kim-Jin-ah/mock-api)의 JSON을 수집·파싱합니다.
- 응답이 200이 아니면 `gasan_traffic_master_summary.csv`로 자동 전환합니다.
  이 CSV는 저장소에 포함하지 않았으므로, 7번 단계로 생성한 파일을 **실행하는 폴더(`java/`)에 넣어야** 폴백이 동작합니다.
- API는 직접 만든 테스트용(Mock)이며 실제 서울시 실시간 API와 연동한 것이 아닙니다.

## 데이터 출처 (원본은 저장소에 포함하지 않음)
| 데이터 | 출처 | 기준 |
|---|---|---|
| 서울시 차량통행속도 | 서울 열린데이터광장 | 2026년 1–4월 |
| 표준링크 매핑정보 | 서울 열린데이터광장 | 2025-03-06 |
| 표준노드링크(SHP) | 국토교통부(공공데이터포털) | 2026-12-01 |
