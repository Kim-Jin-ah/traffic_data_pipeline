# [초기 파이프라인] 월별 엑셀을 통합해 seoul_traffic_data.csv 생성 (링크 ID 결합 이전 버전)

import pandas as pd
import glob

excel_files = glob.glob("2026년 *.xlsx")

combined_df = []
for file in excel_files:
	df = pd.read_excel(file)
	combined_df.append(df)

final_df = pd.concat(combined_df, ignore_index=True)

final_df.to_csv("seoul_traffic_data.csv", index=False, encoding="utf-8-sig")
