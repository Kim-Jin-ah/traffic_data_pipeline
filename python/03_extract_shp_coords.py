# 03. 국토교통부 표준노드링크 SHP에서 필요한 표준링크만 추출하고, 구간 중간점 좌표(WGS84) 생성
# 입력 : MOCT_LINK.shp (전체 1,583,274개 링크), target_std_ids (매핑표에 있는 표준링크 ID 집합)
# 출력 : road_link_coords.csv (11,003행) -> sql/01_road_link.sql 로 적재
import pandas as pd
import geopandas as gpd

# TODO(작성자 확인 필요): 아래 target_std_ids 를 만든 코드는 노션에 기록되어 있지 않음.
#   Colab에서 실제로 실행한 코드로 교체할 것. (매핑표의 표준링크아이디를 문자열로 정리해 set으로 만든 값)
# target_std_ids = set(...)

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
