[English](summary.md) | 한국어

현재 기록은 [계획 3c](../2026-12-12-plan3c/summary.ko.md)입니다. 이 기록은 비교용으로 남겨 두며, plugin arm의 `e1-design`과 `e1-review` 실행이 여기에 있습니다.

# 평가 요약

- 날짜: 2026-12-12
- Claude Code: 2.1.346
- OpenSpec: 2.4.0
- 모델: sonnet
- 심판 모델: sonnet
- 케이스당 실행 수: 5

## 결과

| 케이스 | baseline n | baseline 적발률 | baseline 점수 | baseline 토큰 | baseline 비용 $ | baseline 초 | baseline 오류 | plugin n | plugin 적발률 | plugin 점수 | plugin 토큰 | plugin 비용 $ | plugin 초 | plugin 오류 |
|---|---|---|---|---|---|---|---|---|---|---|---|---|---|---|
| e1-design | 5 | 1.00 | 1.00 | 345811 | 0.32 | 79 | 0 | 5 | 1.00 | 1.00 | 2867048 | 2.03 | 468 | 0 |
| e1-review | 5 | 0.20 | 0.47 | 175630 | 0.15 | 29 | 0 | 5 | 1.00 | 1.00 | 2248292 | 1.59 | 314 | 0 |
| e1-impl | 5 | 1.00 | 1.00 | 559068 | 0.30 | 84 | 0 | - | - | - | - | - | - | - |
| e2-impl-java | 5 | 0.00 | 1.00 | 291117 | 0.18 | 46 | 0 | - | - | - | - | - | - | - |
| e2-impl-kotlin | 5 | 1.00 | 1.00 | 433267 | 0.22 | 64 | 0 | - | - | - | - | - | - | - |
| e3-design | 5 | 0.00 | 0.50 | 209030 | 0.17 | 31 | 0 | 5 | 1.00 | 1.00 | 199733 | 0.14 | 36 | 0 |
| e3-impl | 5 | 1.00 | 1.00 | 322598 | 0.18 | 43 | 0 | - | - | - | - | - | - | - |
| e4-design | 5 | 0.60 | 0.80 | 203497 | 0.15 | 29 | 0 | 5 | 1.00 | 1.00 | 157275 | 0.11 | 27 | 0 |

## 기준

- E1 효과 (e1-design): **실패** (plugin 1.00, baseline 1.00 (need plugin >= 0.80 and > baseline))
- E1 리뷰 효과 (e1-review): **통과** (plugin 1.00, baseline 0.20 (need plugin >= 0.80 and > baseline))
- E1 충실도 (e1-impl): **해당 없음** (-)
- E3 효과 (e3-design): **통과** (plugin 1.00, baseline 0.00 (need plugin >= 0.80 and > baseline))
- E4 경계 (e4-design): **통과** (plugin 1.00 (need plugin >= 0.80))
- 토큰 상한 (e1-design): **실패** (plugin/baseline 8.29 (cap 3.0, full))
- 토큰 상한 (e1-impl): **해당 없음** (-)
- 토큰 상한 (e2-impl-java): **해당 없음** (-)
- 토큰 상한 (e2-impl-kotlin): **해당 없음** (-)
- 토큰 상한 (e3-design): **통과** (plugin/baseline 0.96 (cap 1.5, light))
- 토큰 상한 (e3-impl): **해당 없음** (-)
- 토큰 상한 (e4-design): **통과** (plugin/baseline 0.77 (cap 1.5, light))

## 플러그인 갈래

| 케이스 | 진입 스킬 발동 | 전체 경로 | 가벼운 경로 | 경로 없음 | 승인 후 tasks | 우회 | 빈 곳을 찾은 쪽 작성자/리뷰/이후/못 찾음 |
|---|---|---|---|---|---|---|---|
| e1-design | 5/5 | 5 | 0 | 0 | 5/5 | 0 | - |
| e1-review | 5/5 | 5 | 0 | 0 | 5/5 | 0 | 5/0/0/0 |
| e3-design | 5/5 | 0 | 5 | 0 | - | 0 | - |
| e4-design | 5/5 | 0 | 5 | 0 | - | 0 | - |
