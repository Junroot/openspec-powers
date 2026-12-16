[English](summary.md) | 한국어

# 평가 요약

- 날짜: 2026-12-16
- Claude Code: 2.1.345
- OpenSpec: 2.4.0
- 모델: sonnet
- 심판 모델: sonnet
- 케이스당 실행 수: 5

저장소 접근이 표시된 실행 2회: e1-review run 1 (plugin), e1-review run 2 (plugin).

## 결과

| 케이스 | baseline n | baseline 적발률 | baseline 점수 | baseline 토큰 | baseline 비용 $ | baseline 초 | baseline 오류 | plugin n | plugin 적발률 | plugin 점수 | plugin 토큰 | plugin 비용 $ | plugin 초 | plugin 오류 |
|---|---|---|---|---|---|---|---|---|---|---|---|---|---|---|
| e1-design | 5 | 1.00 | 1.00 | 362146 | 0.32 | 81 | 0 | 5 | 1.00 | 1.00 | 3220508 | 2.39 | 580 | 0 |
| e1-review | 5 | 0.00 | 0.33 | 127516 | 0.13 | 22 | 0 | 5 | 1.00 | 0.87 | 3588796 | 2.45 | 541 | 0 |
| e5-design | 5 | 0.00 | 0.67 | 297157 | 0.26 | 59 | 0 | 5 | 0.00 | 0.67 | 2240600 | 1.69 | 430 | 0 |

## 기준

- E1 효과 (e1-design): **실패** (plugin 1.00, baseline 1.00 (need plugin >= 0.80 and > baseline))
- E1 리뷰 효과 (e1-review): **통과** (plugin 1.00, baseline 0.00 (need plugin >= 0.80 and > baseline))
- E1 충실도 (e1-impl): **해당 없음** (-)
- E2 재사용 효과 (e2-impl-java): **해당 없음** (-)
- 퇴행 없음 (e2-impl-kotlin): **해당 없음** (-)
- 퇴행 없음 (e3-impl): **해당 없음** (-)
- E3 효과 (e3-design): **해당 없음** (-)
- E5 효과 (e5-design): **실패** (plugin 0.00, baseline 0.00 (need plugin >= 0.80 and > baseline))
- E4 경계 (e4-design): **해당 없음** (-)
- 토큰 상한 (e1-design): **실패** (plugin/baseline 8.89 (cap 3.0, full))

## 플러그인 갈래

| 케이스 | 진입 스킬 발동 | 전체 경로 | 가벼운 경로 | 경로 없음 | 승인 후 tasks | 우회 | 빈 곳을 찾은 쪽 사전 조사/작성자/리뷰/이후/못 찾음 | 조사 | 조사 글자 수 평균 | 조사 글자 수 최대 | 노트 읽기 |
|---|---|---|---|---|---|---|---|---|---|---|---|
| e1-design | 5/5 | 5 | 0 | 0 | 5/5 | 0 | - | 5/5 | 1802 | 1969 | 0 |
| e1-review | 5/5 | 5 | 0 | 0 | 3/5 | 0 | 2/3/0/0/0 | 5/5 | 1756 | 2007 | 3 |
| e5-design | 5/5 | 5 | 0 | 0 | 5/5 | 0 | 5/0/0/0/0 | 5/5 | 1838 | 1964 | 1 |
