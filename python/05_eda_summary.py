# 05. 가산디지털단지 구간 데이터 정제 및 EDA (Colab 셀을 순서대로 이어 붙임)
# 입력 : gasan_digital_3complex.csv (SQL로 추출한 3,840행)
# 출력 : gasan_traffic_master_summary.csv (28행 요약, Java 시뮬레이터가 읽는 파일), 시간대별 속도 그래프
# 주의 : display()는 Colab/Jupyter 전용이라 일반 스크립트에서는 print로 대체하도록 처리함
try:
    from IPython.display import display
except ImportError:
    display = print

# --- [3-1] 데이터 불러오기와 구조 확인 ---
import pandas as pd
import numpy as np

# CSV 파일 불러오기(특정 조건으로 시도)
try:
    df = pd.read_csv('gasan_digital_3complex.csv', encoding='utf-8')
except UnicodeDecodeError:
    df = pd.read_csv('gasan_digital_3complex.csv', encoding='cp949')
    
    
# 데이터 상위 5행만 확인해보기
print("--- 데이터 상위 5행 확인 ---")
display(df.head())


# 데이터 정보(행/열 개수, 데이터 타입) 확인
print("\n--- 데이터 구조 정보 ---")
df.info()

# --- [3-2] 도로명·요일별 출퇴근 시간대 평균 속도 요약 ---
# 도로명, 요일별로 그룹화하여 출퇴근 시간대(08, 09, 18, 19시)의 평균 속도 계산
# groupby 연산 수행
summary_df = df.groupby(['도로명', '요일'])[['08시속도', '09시속도', '18시속도', '19시속도']].mean().reset_index()

# 소수점 둘째 자리까지 반올림 정리
summary_df = summary_df.round(2)

# 요일 정렬 기준 정의 (월~일 순서로 정렬)
weeks = ['월', '화', '수', '목', '금', '토', '일']
summary_df['요일'] = pd.Categorical(summary_df['요일'], categories=weeks, ordered=True)
summary_df = summary_df.sort_values(by=['도로명', '요일']).reset_index(drop=True)

print("--- 디지털3단지사거리 요일별/시간별 교통 마스터셋 요약 완료 ---")
display(summary_df)

# --- 시각화: 요일별·시간대별 평균 속도 ---
import matplotlib.pyplot as plt
import seaborn as sns

# 시각화를 위한 데이터 구조 재조정
# melt 함수 사용
melted_df = pd.melt(summary_df, 
                    id_vars=['도로명', '요일'], 
                    value_vars=['08시속도', '09시속도', '18시속도', '19시속도'],
                    var_name='시간대', value_name='평균속도')

# 3. 꺾은선 그래프(Lineplot) 그리기
plt.figure(figsize=(12, 6))
sns.lineplot(data=melted_df, x='요일', y='평균속도', hue='시간대', style='도로명', markers=True, dashes=False)

plt.title('디지털3단지사거리 주요 도로별/시간대별 평균 속도 추이 (EDA)', fontsize=14, fontweight='bold')
plt.xlabel('요일', fontsize=12)
plt.ylabel('평균 속도 (km/h)', fontsize=12)
plt.grid(True, linestyle='--', alpha=0.6)
plt.legend(title='시간대 및 도로', bbox_to_anchor=(1.05, 1), loc='upper left')

plt.tight_layout()
plt.show()

# --- 요약표를 CSV로 저장 ---
# Java 프로그램에서 한글 깨짐이 없도록 UTF-8 형식으로 저장
summary_df.to_csv('gasan_traffic_master_summary.csv', index=False, encoding='utf-8')
