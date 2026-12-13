 반경 800m 조회에서 '디지털로10길'이 빠지는 문제를 확인한 쿼리 (트러블슈팅 3)
-- 결과: 두 서비스링크의 대표 좌표가 중심에서 803.2m / 804.6m 로 800m 경계 밖
--       (표준링크 개별 좌표 기준으로는 751.2m / 754.5m) -> 반경을 1km로 확장

SET @center_lat = 37.4816;
SET @center_lon = 126.8826;
SET @radius_km  = 0.8;
SET @lat_delta  = @radius_km / 111.0;
SET @lon_delta  = @radius_km / (111.0 * COS(RADIANS(@center_lat)));

-- 1) 반경 800m 내 서비스링크 수
SELECT
  COUNT(*) AS service_cnt_800m
FROM service_link_coord
WHERE lat BETWEEN (@center_lat - @lat_delta) AND (@center_lat + @lat_delta)
  AND lon BETWEEN (@center_lon - @lon_delta) AND (@center_lon + @lon_delta)
  AND (
    6371 * 2 * ASIN(SQRT(
      POWER(SIN(RADIANS(lat - @center_lat) / 2), 2) +
      COS(RADIANS(@center_lat)) * COS(RADIANS(lat)) *
      POWER(SIN(RADIANS(lon - @center_lon) / 2), 2)
    )) * 1000
  ) <= @radius_km * 1000;

-- 2) 반경 800m 내 서비스링크 요일·시간대별 평균 속도
WITH service_links_800m AS (
  SELECT
    service_link_id,
    road_name,
    lat,
    lon
  FROM service_link_coord
  WHERE lat BETWEEN (@center_lat - @lat_delta) AND (@center_lat + @lat_delta)
    AND lon BETWEEN (@center_lon - @lon_delta) AND (@center_lon + @lon_delta)
    AND (
      6371 * 2 * ASIN(SQRT(
        POWER(SIN(RADIANS(lat - @center_lat) / 2), 2) +
        COS(RADIANS(@center_lat)) * COS(RADIANS(lat)) *
        POWER(SIN(RADIANS(lon - @center_lon) / 2), 2)
      )) * 1000
    ) <= @radius_km * 1000
)
SELECT
  s.요일,
  REPLACE(c.road_name, ' ', '') AS road_name,
  COUNT(DISTINCT c.service_link_id) AS link_cnt,
  COUNT(*) AS record_cnt,
  ROUND(AVG(s.`~08시`), 2) AS avg_08h,
  ROUND(AVG(s.`~09시`), 2) AS avg_09h,
  ROUND(AVG(s.`~18시`), 2) AS avg_18h,
  ROUND(AVG(s.`~19시`), 2) AS avg_19h
FROM service_links_800m c
JOIN seoul_traffic_linked s
  ON c.service_link_id = TRIM(s.`링크아이디`)
GROUP BY s.요일, REPLACE(c.road_name, ' ', '')
ORDER BY FIELD(s.요일, '월', '화', '수', '목', '금', '토', '일'), avg_19h ASC;

-- 1170007700, 1170007800 대표 좌표 및 중심점 거리 확인
SET @center_lat = 37.4816;
SET @center_lon = 126.8826;

-- 1) 1170007700, 1170007800의 대표 좌표 및 역 중심점 거리 확인
SELECT
  TRIM(m.service_link_id) AS service_link_id,
  GROUP_CONCAT(DISTINCT TRIM(r.road_name) SEPARATOR ' / ') AS road_names,
  COUNT(DISTINCT r.link_id) AS std_cnt,
  ROUND(AVG(r.lat), 6) AS avg_lat,
  ROUND(AVG(r.lon), 6) AS avg_lon,
  ROUND(
    6371 * 2 * ASIN(SQRT(
      POWER(SIN(RADIANS(AVG(r.lat) - @center_lat) / 2), 2) +
      COS(RADIANS(@center_lat)) * COS(RADIANS(AVG(r.lat))) *
      POWER(SIN(RADIANS(AVG(r.lon) - @center_lon) / 2), 2)
    )) * 1000,
    1
  ) AS dist_m
FROM service_std_link_map m
JOIN road_link r
  ON TRIM(m.std_link_id) = TRIM(r.link_id)
WHERE TRIM(m.service_link_id) IN ('1170007700', '1170007800')
GROUP BY TRIM(m.service_link_id);
