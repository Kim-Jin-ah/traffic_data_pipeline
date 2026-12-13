-- 05. 가산디지털단지역 반경 1km 내 서비스링크 조회 + '디지털로10길' 요일·시간대별 평균 속도
-- 위·경도 범위(bounding box)로 선필터링 후 하버사인 거리로 반경 판정 (공간 인덱스 미사용)
-- 중심 좌표는 예시값이며, 지도에서 확인 후 사용할 것
-- 도로명은 SHP의 road_name이 아니라 교통 데이터의 실제 도로명(s.도로명) 기준으로 집계
-- 컬럼 `~19시`는 원본 컬럼명 기준

SET @center_lat = 37.4816;
SET @center_lon = 126.8826;
SET @radius_km  = 1.0;
SET @lat_delta  = @radius_km / 111.0;
SET @lon_delta  = @radius_km / (111.0 * COS(RADIANS(@center_lat)));

WITH service_coords AS (
  SELECT
    TRIM(m.service_link_id) AS service_link_id,
    AVG(r.lat) AS lat,
    AVG(r.lon) AS lon,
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
  GROUP BY TRIM(m.service_link_id)
),
expanded_links AS (
  SELECT *
  FROM service_coords
  WHERE lat BETWEEN (@center_lat - @lat_delta) AND (@center_lat + @lat_delta)
    AND lon BETWEEN (@center_lon - @lon_delta) AND (@center_lon + @lon_delta)
    AND dist_m <= @radius_km * 1000
)
SELECT
  s.요일,
  REPLACE(s.도로명, ' ', '') AS 도로명,
  COUNT(DISTINCT e.service_link_id) AS link_cnt,
  COUNT(*) AS record_cnt,
  ROUND(MIN(e.dist_m), 1) AS min_dist_m,
  ROUND(AVG(s.`~08시`), 2) AS avg_08h,
  ROUND(AVG(s.`~09시`), 2) AS avg_09h,
  ROUND(AVG(s.`~18시`), 2) AS avg_18h,
  ROUND(AVG(s.`~19시`), 2) AS avg_19h
FROM expanded_links e
JOIN seoul_traffic_linked s
  ON e.service_link_id = TRIM(s.`링크아이디`)
WHERE REPLACE(s.도로명, ' ', '') LIKE '%디지털로10길%'
GROUP BY s.요일, REPLACE(s.도로명, ' ', '')
ORDER BY FIELD(s.요일, '월', '화', '수', '목', '금', '토', '일');
