-- 02. 서울시 표준링크 매핑정보(서비스링크 <-> 표준링크) 테이블
-- 입력: service_std_link_map.csv (서울특별시 교통소통 표준링크 매핑정보_20250306.xlsx에서 두 컬럼 추출)

USE traffic_db;

DROP TABLE IF EXISTS service_std_link_map;

CREATE TABLE service_std_link_map (
  service_link_id VARCHAR(32) NOT NULL,
  std_link_id     VARCHAR(32) NOT NULL,
  INDEX idx_service_link (service_link_id),
  INDEX idx_std_link (std_link_id)
) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

SET GLOBAL local_infile = 1;

LOAD DATA LOCAL INFILE '/path/to/data/service_std_link_map.csv'
INTO TABLE service_std_link_map
CHARACTER SET utf8mb4
FIELDS TERMINATED BY ','
OPTIONALLY ENCLOSED BY '"'
LINES TERMINATED BY '\n'
IGNORE 1 LINES
(service_link_id, std_link_id);

-- 11,535행 적재 여부 및 고유 키 개수 확인
SELECT
  COUNT(*) AS total_map_rows,
  COUNT(DISTINCT service_link_id) AS distinct_service_links,
  COUNT(DISTINCT std_link_id) AS distinct_std_links
FROM service_std_link_map;
