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
