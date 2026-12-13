-- [초기 파이프라인] 링크 ID 없이 필요한 컬럼만 적재했던 첫 버전 (공간 결합 이전)
-- 이후 링크아이디·전 시간대 속도를 포함한 seoul_traffic_linked 로 재적재함 (../04_seoul_traffic_linked.sql)

-- 1. 교통 데이터 전용 DB 생성
CREATE DATABASE traffic_db DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

-- 2. 생성한 DB 선택
USE traffic_db;

CREATE TABLE seoul_traffic (
    일자 VARCHAR(8) NOT NULL,
    요일 VARCHAR(3) NOT NULL,
    도로명 VARCHAR(50) NOT NULL,
    시점명 VARCHAR(50),
    종점명 VARCHAR(50),
    `시작시각속도` INT,
    `08시속도` INT, -- 출근 시간대
    `09시속도` INT,
    `18시속도` INT, -- 퇴근 시간대
    `19시속도` INT
);

-- 만들어진 테이블 확인
SHOW TABLES;
DESC seoul_traffic;
