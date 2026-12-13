-- [초기 파이프라인] 원본 CSV에서 08/09/18/19시 속도만 남기고 적재

USE traffic_db;

-- 이전에 했던 시도들이 있었기 때문에 깨끗하게 비우기(테이블 초기화)
TRUNCATE seoul_traffic;

LOAD DATA INFILE '/var/lib/mysql-files/seoul_traffic_data.csv'
INTO TABLE seoul_traffic
FIELDS TERMINATED BY ',' 
LINES TERMINATED BY '\n'
IGNORE 1 LINES
(
  일자, 
  요일, 
  도로명, 
  @dummy_link_id,   -- 링크아이디 버림
  시점명, 
  종점명, 
  @dummy_direction, -- 방향 버림
  @dummy_distance,  -- 거리 버림
  @dummy_lanes,     -- 차선수 버림
  @dummy_type,      -- 기능유형구분 버림
  @dummy_area,      -- 도심/외곽 버림
  @dummy_district,  -- 권역구분 버림
  @dummy_01, @dummy_02, @dummy_03, @dummy_04, @dummy_05, @dummy_06, @dummy_07, -- 01시~07시 버림
  @v_08,             -- ⭐ 08시 임시 변수 보관
  @v_09,             -- ⭐ 09시 임시 변수 보관
  @dummy_10, @dummy_11, @dummy_12, @dummy_13, @dummy_14, @dummy_15, @dummy_16, @dummy_17, -- 10시~17시 버림
  @v_18,             -- ⭐ 18시 임시 변수 보관
  @v_19,             -- ⭐ 19시 임시 변수 보관
  @dummy_20, @dummy_21, @dummy_22, @dummy_23, @dummy_24 -- 20시~24시 데이터 버림
)
SET 
  -- 08시 데이터가 빈 값이면 NULL을 넣고, 값이 있으면 숫자로 변환
  `08시속도` = IF(@v_08 = '', NULL, @v_08),
  
  -- 09시 데이터가 빈 값이면 NULL을 넣고, 값이 있으면 숫자로 변환
  `09시속도` = IF(@v_09 = '', NULL, @v_09),
  
  -- 18시 데이터가 빈 값이면 NULL을 넣고, 값이 있으면 숫자로 변환
  `18시속도` = IF(@v_18 = '', NULL, @v_18),
  
  -- 19시 데이터가 빈 값이면 NULL을 넣고, 값이 있으면 숫자로 변환
  `19시속도` = IF(@v_19 = '', NULL, @v_19),
  
  -- 시작시각속도는 결측치 처리가 완료된 '08시속도' 값을 안전하게 매핑
  시작시각속도 = IF(@v_08 = '', NULL, @v_08);

-- 성공 후 전체 행 개수 확인해보기
SELECT COUNT(*) FROM seoul_traffic;
