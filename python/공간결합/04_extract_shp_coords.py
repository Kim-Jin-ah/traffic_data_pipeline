# 03. 국토교통부 표준노드링크 SHP에서 필요한 표준링크만 추출하고, 구간 중간점 좌표(WGS84) 생성
# 입력 : MOCT_LINK.shp (전체 1,583,274개 링크), 매핑표 xlsx, ids_s.txt (02에서 생성)
# 출력 : road_link_coords.csv (11,003행) -> sql/01_road_link.sql 로 적재
import pandas as pd
import geopandas as gpd

# 1) 매핑표에서 속도 파일에 등장하는 서비스링크의 표준링크아이디 추출
#    ids_s : 02_check_link_id_system.py 에서 만든 속도 파일의 고유 링크아이디 집합(ids_s.txt)
with open("ids_s.txt", encoding="utf-8") as f:
    ids_s = set(line.strip() for line in f if line.strip())

mp = pd.read_excel(
    "서울특별시 교통소통 표준링크 매핑정보_20250306.xlsx",
    sheet_name="data",
    dtype=str,
    engine="openpyxl",
)
mp["서비스링크"] = mp["서비스링크"].fillna("").str.strip()
mp["표준링크아이디"] = mp["표준링크아이디"].fillna("").str.strip()

matched_mp = mp[mp["서비스링크"].isin(ids_s) & (mp["표준링크아이디"] != "")]
target_std_ids = set(matched_mp["표준링크아이디"].unique())
print(f"필터링용 표준링크아이디 수: {len(target_std_ids):,}개")

shp_path = r"MOCT_LINK.shp"

# 한글 DBF 인코딩 이슈가 있으면 encoding="cp949" 지정 가능
gdf = gpd.read_file(shp_path, encoding="cp949")
print("SHP 컬럼 목록:", gdf.columns.tolist())
print("SHP 좌표계(CRS):", gdf.crs)

shp_link_col = "LINK_ID"
gdf[shp_link_col] = gdf[shp_link_col].astype(str).str.strip()

# 전국 데이터 중 필요한 표준링크만 먼저 필터링
sub = gdf[gdf[shp_link_col].isin(target_std_ids)].copy()
print(f"필터링된 링크 수: {len(sub):,}개 (전체 {len(gdf):,}개 중)")

# 필터링된 소수 행에 대해서만 중간점 및 WGS84(4326) 좌표 계산
mid = gpd.GeoSeries(
    sub.geometry.interpolate(0.5, normalized=True), crs=sub.crs
).to_crs(4326)

# 도로명 컬럼이 있다면 실제 컬럼명으로 교체 (없으면 None 또는 해당 컬럼 제거)
road_col = "ROAD_NAME" if "ROAD_NAME" in sub.columns else None

out = pd.DataFrame({
    "표준링크아이디": sub[shp_link_col].values,
    "road_name": sub[road_col].values if road_col else "",
    "lat": mid.y.round(6).values,
    "lon": mid.x.round(6).values,
}).drop_duplicates(subset=["표준링크아이디"])

out.to_csv("road_link_coords.csv", index=False, encoding="utf-8-sig")
print(f"저장 완료: {len(out):,}행")
