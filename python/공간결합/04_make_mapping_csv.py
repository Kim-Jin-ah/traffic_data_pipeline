# 04. 서울시 표준링크 매핑정보 엑셀에서 서비스링크/표준링크아이디 두 컬럼만 추출
# 입력 : 서울특별시 교통소통 표준링크 매핑정보_20250306.xlsx
# 출력 : service_std_link_map.csv -> sql/02_service_std_link_map.sql 로 적재

import pandas as pd

xls = pd.ExcelFile("서울특별시 교통소통 표준링크 매핑정보_20250306.xlsx")
df = pd.read_excel(xls, sheet_name="data", dtype=str)

out_df = pd.DataFrame({
    "service_link_id": df["서비스링크"].fillna("").str.strip(),
    "std_link_id": df["표준링크아이디"].fillna("").str.strip(),
})
out_df = out_df[(out_df["service_link_id"] != "") & (out_df["std_link_id"] != "")]
out_df.to_csv("service_std_link_map.csv", index=False, encoding="utf-8", lineterminator="\n")
