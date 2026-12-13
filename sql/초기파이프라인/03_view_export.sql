-- [초기 파이프라인] 가산디지털단지 도로 View 생성(3,840행)과 CSV 내보내기
-- ※ 초기 테이블(seoul_traffic, 컬럼 `08시속도`) 기준

# View 생성
CREATE VIEW v_gasan_traffic AS
SELECT 일자, 요일, 도로명, 시점명, 종점명, `08시속도`, `09시속도`, `18시속도`, `19시속도`
FROM seoul_traffic
WHERE 도로명 LIKE '%디지털로%'
OR 도로명 LIKE '%가산디지털2로%';
   
   
# View로 가공한 데이터 개수 확인   
SELECT COUNT(*) FROM v_gasan_traffic;

SELECT '일자', '요일', '도로명', '시점명', '종점명', '08시속도', '09시속도', '18시속도', '19시속도'
UNION ALL
SELECT 일자, 요일, 도로명, 시점명, 종점명, `08시속도`, `09시속도`, `18시속도`, `19시속도`
FROM v_gasan_traffic
INTO OUTFILE '/var/lib/mysql-files/gasan_digital_3complex.csv'
FIELDS TERMINATED BY ',' 
LINES TERMINATED BY '\n';
