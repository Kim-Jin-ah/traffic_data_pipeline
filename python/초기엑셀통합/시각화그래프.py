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
