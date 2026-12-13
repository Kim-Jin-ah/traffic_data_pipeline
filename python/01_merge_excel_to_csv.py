# 01. 서울시 차량통행속도 월별 엑셀(2026년 1~4월)을 하나의 CSV로 통합
# 입력 : "2026년 *.xlsx" (월별 원본 엑셀, 링크아이디 컬럼 포함)
# 출력 : seoul_traffic_with_link.csv  -> sql/04_seoul_traffic_linked.sql 로 MySQL 적재

import pandas as pd
import glob

# 1. '2026년'으로 시작하는 모든 엑셀 파일 목록 가져오기
excel_files = glob.glob("2026년 *.xlsx")

combined_df = []
for file in excel_files:
    # 엑셀 파일 읽기
    df = pd.read_excel(file)
    combined_df.append(df)

# 2. 하나의 데이터프레임으로 통틀어 합치기
final_df = pd.concat(combined_df, ignore_index=True)

# 3. MySQL 테이블 컬럼 순서에 맞게 필요한 컬럼만 추출 (필요시)
# 4. UTF-8 인코딩의 CSV 파일로 저장 (인덱스 제외)
final_df.to_csv("seoul_traffic_with_link.csv", index=False, encoding="utf-8-sig")
print("CSV 변환 완료!")
