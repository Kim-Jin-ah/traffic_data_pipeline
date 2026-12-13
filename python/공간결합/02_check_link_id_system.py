# 02. 속도 파일의 '링크아이디'가 어떤 ID 체계인지 확인
# 속도 파일(1월)의 링크아이디를 매핑표의 각 컬럼과 대조해 일치율을 계산
# 기록된 결과: 서비스링크 체계와 99.55% 일치 (표준링크아이디 컬럼과는 30.04%)
# 큰 엑셀을 메모리에 다 올리지 않으려고 sheet1.xml을 스트리밍으로 파싱함 (iterparse + elem.clear())

import xml.etree.ElementTree as ET
import zipfile
import pandas as pd

sp_path = "2026년 1월 서울시 차량통행속도.xlsx"  # 또는 "2026년 1월 서울시 차량통행속도.xlsx"
mp_path = "서울특별시 교통소통 표준링크 매핑정보_20250306.xlsx"
target_col_name = "링크아이디"

def col_ref_to_idx(cell_ref: str) -> int:
  """'A1', 'AB12' 같은 셀 주소를 0부터 시작하는 열 인덱스로 변환"""
  letters = "".join(ch for ch in cell_ref if ch.isalpha())
  idx = 0
  for ch in letters:
    idx = idx * 26 + (ord(ch.upper()) - ord("A") + 1)
  return idx - 1

def extract_link_ids_from_xlsx_xml(xlsx_zip_path: str, col_name: str) -> set[str]:
  with zipfile.ZipFile(xlsx_zip_path, "r") as zf:
    names = set(zf.namelist())

    # 1) 공유 문자열(sharedStrings.xml) 로드
    shared_strings = []
    if "xl/sharedStrings.xml" in names:
      with zf.open("xl/sharedStrings.xml") as f:
        for _, elem in ET.iterparse(f, events=("end",)):
          if elem.tag.endswith("}si"):
            texts = [t.text or "" for t in elem.iter() if t.tag.endswith("}t")]
            shared_strings.append("".join(texts))
            elem.clear()

    # 2) sheet1.xml 스트리밍 파싱
    link_ids = set()
    target_col_idx = None

    with zf.open("xl/worksheets/sheet1.xml") as f:
      for _, elem in ET.iterparse(f, events=("end",)):
        if elem.tag.endswith("}row"):
          row_num = int(elem.attrib.get("r", "0"))
          row_values = {}

          for c in elem:
            if not c.tag.endswith("}c"):
              continue
            ref = c.attrib.get("r", "")
            c_idx = col_ref_to_idx(ref)
            cell_type = c.attrib.get("t", "")

            val = ""
            if cell_type == "s":
              v_elem = next(
                  (child for child in c if child.tag.endswith("}v")), None
              )
              if v_elem is not None and v_elem.text is not None:
                s_idx = int(v_elem.text)
                if 0 <= s_idx < len(shared_strings):
                  val = shared_strings[s_idx]
            elif cell_type == "inlineStr":
              val = "".join(
                  t.text or "" for t in c.iter() if t.tag.endswith("}t")
              )
            else:
              v_elem = next(
                  (child for child in c if child.tag.endswith("}v")), None
              )
              if v_elem is not None and v_elem.text is not None:
                val = v_elem.text

            row_values[c_idx] = val.strip()

          if row_num == 1:
            for idx, header_val in row_values.items():
              if header_val == col_name:
                target_col_idx = idx
                break
            if target_col_idx is None:
              raise ValueError(
                  f"첫 행에서 '{col_name}' 컬럼을 찾지 못했습니다. 발견된 헤더:"
                  f" {list(row_values.values())[:15]}"
              )
          else:
            v = row_values.get(target_col_idx, "")
            if v:
              link_ids.add(v)

          elem.clear()

  return link_ids

ids_s = extract_link_ids_from_xlsx_xml(sp_path, target_col_name)
print(f"속도 파일 고유 '{target_col_name}' 수: {len(ids_s):,}개")

mp = pd.read_excel(mp_path, dtype=str, engine="openpyxl")
for col in mp.columns:
  ids_m = set(mp[col].dropna().astype(str).str.strip())
  ids_m.discard("")
  hit = len(ids_s & ids_m)
  if hit > 0:
    print(f"[{col}] 매칭: {hit:,}개 ({hit / len(ids_s):.2%})")

# 03_extract_shp_coords.py 에서 이어서 쓸 수 있도록 속도 파일의 고유 링크아이디를 저장
with open("ids_s.txt", "w", encoding="utf-8") as f:
    f.write("\n".join(sorted(ids_s)))
