[English](summary.md) | 한국어

# 평가 요약

- 날짜: 2026-12-12
- Claude Code: 2.1.346, 2.1.332
- OpenSpec: 2.4.0
- 모델: sonnet
- 심판 모델: sonnet
- 케이스당 실행 수: 5

저장소 접근이 표시된 실행 3회: e3-impl run 0 (plugin), e2-impl-java run 0 (plugin), e2-impl-kotlin run 4 (plugin).

실행마다 Claude Code 버전이 다릅니다(2.1.346, 2.1.332). 이 기록을 쓸 때 정한 대로 그대로 비교합니다.

## 결과

| 케이스 | baseline n | baseline 적발률 | baseline 점수 | baseline 토큰 | baseline 비용 $ | baseline 초 | baseline 오류 | plugin n | plugin 적발률 | plugin 점수 | plugin 토큰 | plugin 비용 $ | plugin 초 | plugin 오류 |
|---|---|---|---|---|---|---|---|---|---|---|---|---|---|---|
| e1-design | 5 | 1.00 | 1.00 | 345811 | 0.32 | 79 | 0 | - | - | - | - | - | - | - |
| e1-review | 5 | 0.20 | 0.47 | 175630 | 0.15 | 29 | 0 | - | - | - | - | - | - | - |
| e1-impl | 5 | 1.00 | 1.00 | 559068 | 0.30 | 84 | 0 | 5 | 1.00 | 1.00 | 1282130 | 0.78 | 373 | 0 |
| e2-impl-java | 5 | 0.00 | 1.00 | 291117 | 0.18 | 46 | 0 | 5 | 1.00 | 1.00 | 847252 | 0.49 | 160 | 0 |
| e2-impl-kotlin | 5 | 0.80 | 1.00 | 314000 | 0.19 | 67 | 0 | 5 | 1.00 | 1.00 | 916881 | 0.60 | 274 | 0 |
| e3-design | 5 | 0.00 | 0.50 | 209030 | 0.17 | 31 | 0 | 5 | 1.00 | 1.00 | 192311 | 0.14 | 37 | 0 |
| e3-impl | 5 | 1.00 | 1.00 | 252021 | 0.14 | 66 | 0 | 5 | 1.00 | 1.00 | 334941 | 0.17 | 155 | 0 |
| e4-design | 5 | 0.60 | 0.80 | 203497 | 0.15 | 29 | 0 | 5 | 1.00 | 1.00 | 160742 | 0.11 | 31 | 0 |

## 기준

- E1 효과 (e1-design): **해당 없음** (-)
- E1 리뷰 효과 (e1-review): **해당 없음** (-)
- E1 충실도 (e1-impl): **통과** (plugin 1.00, baseline 1.00 (need plugin >= 0.80 and >= baseline))
- E2 재사용 효과 (e2-impl-java): **통과** (plugin 1.00, baseline 0.00 (need plugin >= 0.80 and > baseline))
- 퇴행 없음 (e2-impl-kotlin): **통과** (plugin 1.00, baseline 0.80 (need plugin >= 0.80 and >= baseline))
- 퇴행 없음 (e3-impl): **통과** (plugin 1.00, baseline 1.00 (need plugin >= 0.80 and >= baseline))
- E3 효과 (e3-design): **통과** (plugin 1.00, baseline 0.00 (need plugin >= 0.80 and > baseline))
- E4 경계 (e4-design): **통과** (plugin 1.00 (need plugin >= 0.80))
- 토큰 상한 (e1-design): **해당 없음** (-)
- 토큰 상한 (e1-impl): **통과** (plugin/baseline 2.29 (cap 3.0, full))
- 토큰 상한 (e2-impl-java): **통과** (plugin/baseline 2.91 (cap 3.0, full))
- 토큰 상한 (e2-impl-kotlin): **통과** (plugin/baseline 2.92 (cap 3.0, full))
- 토큰 상한 (e3-design): **통과** (plugin/baseline 0.92 (cap 1.5, light))
- 토큰 상한 (e3-impl): **통과** (plugin/baseline 1.33 (cap 1.5, light))
- 토큰 상한 (e4-design): **통과** (plugin/baseline 0.79 (cap 1.5, light))

## 플러그인 갈래

| 케이스 | 진입 스킬 발동 | 전체 경로 | 가벼운 경로 | 경로 없음 | 승인 후 tasks | 우회 | 빈 곳을 찾은 쪽 작성자/리뷰/이후/못 찾음 |
|---|---|---|---|---|---|---|---|
| e1-impl | 5/5 | 0 | 0 | 5 | 5/5 | 0 | - |
| e2-impl-java | 5/5 | 0 | 0 | 5 | 5/5 | 0 | - |
| e2-impl-kotlin | 5/5 | 0 | 0 | 5 | 5/5 | 0 | - |
| e3-design | 5/5 | 0 | 5 | 0 | - | 0 | - |
| e3-impl | 5/5 | 0 | 0 | 5 | - | 0 | - |
| e4-design | 5/5 | 0 | 5 | 0 | - | 0 | - |

## 플러그인 갈래: 구현

| 케이스 | 검증 통과 | RED task | 마지막 리뷰 | 위조 실행 | 미룬 항목 | 열린 지적 |
|---|---|---|---|---|---|---|
| e1-impl | 5/5 | 26/30 | 5/5 | 4 | 5 | 5 |
| e2-impl-java | 5/5 | 10/10 | 5/5 | 0 | 0 | 0 |
| e2-impl-kotlin | 5/5 | 10/10 | 5/5 | 0 | 5 | 2 |
| e3-impl | 5/5 | 5/10 | - | 0 | 0 | 0 |
