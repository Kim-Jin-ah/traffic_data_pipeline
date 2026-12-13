-- 01. 표준노드링크(SHP)에서 추출한 구간 중간점 좌표 테이블
-- 입력: road_link_coords.csv (SHP 1,583,274개 중 필요한 11,003개 표준링크, 중간점 WGS84 좌표)
-- 실행 순서: 01 -> 02 -> 03 -> 04 -> 05 -> 06
-- ※ 파일 경로는 /path/to/data/ 로 바꿔 표기함 (실행 환경에 맞게 수정)

SET GLOBAL local_infile = 1;
USE traffic_db;

DROP TABLE IF EXISTS road_link;
CREATE TABLE road_link (
  link_id   VARCHAR(20) PRIMARY KEY,
  road_name VARCHAR(100),
  lat       DOUBLE NOT NULL,
  lon       DOUBLE NOT NULL,
  KEY idx_pos (lat, lon)
);

-- 서버 로컬 파일로 적재
LOAD DATA LOCAL INFILE '/path/to/data/road_link_coords.csv'
INTO TABLE road_link
CHARACTER SET utf8mb4
FIELDS TERMINATED BY ','
OPTIONALLY ENCLOSED BY '"'
LINES TERMINATED BY '\n'
IGNORE 1 LINES
(link_id, road_name, lat, lon);

SELECT COUNT(*) FROM road_link;
