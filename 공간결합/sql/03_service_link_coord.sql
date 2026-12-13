-- 03. 서비스링크 대표 좌표 테이블
-- 한 서비스링크에 여러 표준링크가 연결될 수 있어, 구성 표준링크 중간점의 단순 평균(AVG)을 대표 좌표로 사용
-- std_link_cnt: 서비스링크에 연결된 표준링크 수 (대표 좌표 오차 가능성 판단용)

DROP TABLE IF EXISTS service_link_coord;

CREATE TABLE service_link_coord (
  service_link_id VARCHAR(32)  NOT NULL PRIMARY KEY,
  road_name       VARCHAR(100) NULL,
  lat             DOUBLE       NOT NULL,
  lon             DOUBLE       NOT NULL,
  std_link_cnt    INT          NOT NULL,
  INDEX idx_lat_lon (lat, lon)
) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

INSERT INTO service_link_coord (service_link_id, road_name, lat, lon, std_link_cnt)
SELECT
  TRIM(m.service_link_id) AS service_link_id,
  MIN(r.road_name)        AS road_name,
  AVG(r.lat)              AS lat,
  AVG(r.lon)              AS lon,
  COUNT(DISTINCT r.link_id) AS std_link_cnt
FROM service_std_link_map m
JOIN road_link r
  ON TRIM(m.std_link_id) = TRIM(r.link_id)
GROUP BY TRIM(m.service_link_id);

SELECT COUNT(*) AS service_link_coord_cnt FROM service_link_coord;
