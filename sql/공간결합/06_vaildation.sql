-- 06. 검증 쿼리 모음 (좌표 매칭률, 미매칭 원인, 대표 좌표 신뢰도)

-- 1) 교통 데이터 행 기준 좌표 매칭률 (기록: 609,278행 중 600,501행, 98.56%)

SELECT
  COUNT(*) AS total_rows,
  COUNT(c.service_link_id) AS matched_rows,
  COUNT(*) - COUNT(c.service_link_id) AS unmatched_rows,
  ROUND(COUNT(c.service_link_id) * 100.0 / NULLIF(COUNT(*), 0), 2) AS match_rate_pct
FROM seoul_traffic_linked s
LEFT JOIN service_link_coord c
  ON TRIM(s.`링크아이디`) = c.service_link_id;

-- 2) 가산 4개 도로 행 수 확인 (기록: 3,840행)
SELECT COUNT(*) FROM seoul_traffic_linked
WHERE REPLACE(도로명,' ','') IN ('가산디지털2로','디지털로','디지털로10길','디지털로9길');

-- 3) 위 4개 도로 중 좌표가 붙지 않은 행 (기록: 0행)
SELECT COUNT(*) AS total_rows, SUM(c.service_link_id IS NULL) AS no_coord_rows
FROM seoul_traffic_linked s
LEFT JOIN service_link_coord c ON TRIM(s.`링크아이디`) = c.service_link_id
WHERE REPLACE(s.도로명,' ','') IN ('가산디지털2로','디지털로','디지털로10길','디지털로9길');

-- 4) 미매칭 원인 분류 (기록: 매핑표 미등재 23개 링크/2,657행, SHP 좌표 없음 52개 링크/6,120행)
SELECT IF(m.service_link_id IS NULL, '매핑표에 없음', 'SHP에 좌표 없음') AS reason,
       COUNT(DISTINCT TRIM(s.`링크아이디`)) AS link_cnt, COUNT(*) AS row_cnt
FROM seoul_traffic_linked s
LEFT JOIN service_link_coord c ON TRIM(s.`링크아이디`) = c.service_link_id
LEFT JOIN (SELECT DISTINCT service_link_id FROM service_std_link_map) m
       ON TRIM(s.`링크아이디`) = m.service_link_id
WHERE c.service_link_id IS NULL
GROUP BY reason;

-- 5) 서비스링크당 표준링크 수 분포
SELECT std_link_cnt, COUNT(*) AS service_links
FROM service_link_coord GROUP BY std_link_cnt ORDER BY std_link_cnt;

-- 6) 디지털로10길 서비스링크 대표 좌표 확인 (기록: 두 링크 모두 std_link_cnt = 2)
SELECT service_link_id, std_link_cnt, lat, lon
FROM service_link_coord WHERE service_link_id IN ('1170007700','1170007800');
