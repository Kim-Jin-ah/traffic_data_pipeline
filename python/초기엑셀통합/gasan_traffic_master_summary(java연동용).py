# Java 프로그램에서 한글 깨짐이 없도록 UTF-8 형식으로 저장
summary_df.to_csv('gasan_traffic_master_summary.csv', index=False, encoding='utf-8')
