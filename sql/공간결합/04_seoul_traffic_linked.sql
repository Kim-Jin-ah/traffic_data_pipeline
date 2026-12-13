-- 04. 서울시 차량통행속도(링크아이디 포함) 재적재
-- 입력: seoul_traffic_with_link.csv (2026년 1~4월 엑셀 통합, 36열 = 앞 12열 + 시간대별 속도 24열)
-- 앞 12열 중 방향/거리/차선수/기능유형/도심외곽/권역 6개는 변수(@)로 받아 버리고,
-- 빈 값은 NULLIF로 NULL 처리 (처음 적재에서 이 6개를 건너뛰지 않아 속도가 6칸 밀렸던 문제의 수정본)

-- 테이블 구조 (서버의 SHOW CREATE TABLE 결과 기준)
-- 속도 컬럼은 소수점 값이 있어 DECIMAL(6,2), `~NN시`는 원본 컬럼명 그대로 사용
DROP TABLE IF EXISTS seoul_traffic_linked;

CREATE TABLE seoul_traffic_linked (
  `일자`       VARCHAR(16)  NOT NULL,
  `요일`       VARCHAR(8)   NOT NULL,
  `도로명`     VARCHAR(100) NOT NULL,
  `링크아이디` VARCHAR(32)  NOT NULL,
  `시점명`     VARCHAR(100) DEFAULT NULL,
  `종점명`     VARCHAR(100) DEFAULT NULL,
  `~01시` DECIMAL(6,2) DEFAULT NULL,
  `~02시` DECIMAL(6,2) DEFAULT NULL,
  `~03시` DECIMAL(6,2) DEFAULT NULL,
  `~04시` DECIMAL(6,2) DEFAULT NULL,
  `~05시` DECIMAL(6,2) DEFAULT NULL,
  `~06시` DECIMAL(6,2) DEFAULT NULL,
  `~07시` DECIMAL(6,2) DEFAULT NULL,
  `~08시` DECIMAL(6,2) DEFAULT NULL,
  `~09시` DECIMAL(6,2) DEFAULT NULL,
  `~10시` DECIMAL(6,2) DEFAULT NULL,
  `~11시` DECIMAL(6,2) DEFAULT NULL,
  `~12시` DECIMAL(6,2) DEFAULT NULL,
  `~13시` DECIMAL(6,2) DEFAULT NULL,
  `~14시` DECIMAL(6,2) DEFAULT NULL,
  `~15시` DECIMAL(6,2) DEFAULT NULL,
  `~16시` DECIMAL(6,2) DEFAULT NULL,
  `~17시` DECIMAL(6,2) DEFAULT NULL,
  `~18시` DECIMAL(6,2) DEFAULT NULL,
  `~19시` DECIMAL(6,2) DEFAULT NULL,
  `~20시` DECIMAL(6,2) DEFAULT NULL,
  `~21시` DECIMAL(6,2) DEFAULT NULL,
  `~22시` DECIMAL(6,2) DEFAULT NULL,
  `~23시` DECIMAL(6,2) DEFAULT NULL,
  `~24시` DECIMAL(6,2) DEFAULT NULL,
  KEY idx_link_id (`링크아이디`),
  KEY idx_road_day (`도로명`, `요일`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

TRUNCATE TABLE seoul_traffic_linked;

LOAD DATA LOCAL INFILE '/path/to/data/seoul_traffic_with_link.csv'
INTO TABLE seoul_traffic_linked
CHARACTER SET utf8mb4
FIELDS TERMINATED BY ',' OPTIONALLY ENCLOSED BY '"'
LINES TERMINATED BY '\n'
IGNORE 1 LINES
(일자, 요일, 도로명, 링크아이디, 시점명, 종점명,
  @방향, @거리, @차선수, @기능유형, @도심외곽, @권역,
  @h01, @h02, @h03, @h04, @h05, @h06, @h07, @h08, @h09, @h10, @h11, @h12,
  @h13, @h14, @h15, @h16, @h17, @h18, @h19, @h20, @h21, @h22, @h23, @h24)
SET `~01시` = NULLIF(@h01, ''), `~02시` = NULLIF(@h02, ''), `~03시` = NULLIF(@h03, ''),
    `~04시` = NULLIF(@h04, ''), `~05시` = NULLIF(@h05, ''), `~06시` = NULLIF(@h06, ''),
    `~07시` = NULLIF(@h07, ''), `~08시` = NULLIF(@h08, ''), `~09시` = NULLIF(@h09, ''),
    `~10시` = NULLIF(@h10, ''), `~11시` = NULLIF(@h11, ''), `~12시` = NULLIF(@h12, ''),
    `~13시` = NULLIF(@h13, ''), `~14시` = NULLIF(@h14, ''), `~15시` = NULLIF(@h15, ''),
    `~16시` = NULLIF(@h16, ''), `~17시` = NULLIF(@h17, ''), `~18시` = NULLIF(@h18, ''),
    `~19시` = NULLIF(@h19, ''), `~20시` = NULLIF(@h20, ''), `~21시` = NULLIF(@h21, ''),
    `~22시` = NULLIF(@h22, ''), `~23시` = NULLIF(@h23, ''), `~24시` = NULLIF(@h24, '');

-- 적재 후 확인 (n = 609,278, 금요일 19시 평균 13.19)
SELECT COUNT(*) AS n,
       MIN(`~02시`) AS min_02, MAX(`~02시`) AS max_02,
       MAX(`~19시`) AS max_19, SUM(`~19시` IS NULL) AS null_19, SUM(`~19시` = 0) AS zero_19
FROM seoul_traffic_linked;

SELECT 요일, COUNT(*) AS n, ROUND(AVG(`~19시`), 2) AS avg_19h
FROM seoul_traffic_linked
WHERE TRIM(`링크아이디`) IN ('1170007700','1170007800') AND 요일 = '금'
GROUP BY 요일;
