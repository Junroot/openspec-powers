# openspec-powers

[English](README.md) | 한국어

openspec-powers는 OpenSpec의 spec-driven 개발을 Superpowers식 규율로 진행하는 Claude Code
플러그인입니다. 설계 전에 인터뷰로 요구사항을 확인하고, 바꾸려는 상태를 건드리는 모든 진입점을 영향
지도로 정리합니다. 코드를 쓰기 전에는 적대적 설계 리뷰를 통과해야 하고, task는 테스트 주도로 실행하며,
완료는 증거로 검증합니다.

**상태:** pre-alpha. 인터페이스와 파일 형식이 예고 없이 바뀔 수 있습니다.

## 설치

```
/plugin marketplace add Junroot/openspec-powers
/plugin install openspec-powers@openspec-powers
```

## 프로젝트 설정

openspec-powers는 개인용입니다. 스키마가 `spec-driven`인 OpenSpec 프로젝트라면, 팀의 다른 사람이
플러그인을 쓰지 않아도 혼자 쓸 수 있습니다.

프로젝트에서 Claude에게 openspec-powers를 설정해 달라고 하세요(또는 `openspec-powers:setup` 스킬을
실행하세요). 설정은 OpenSpec CLI가 2.4 이상인지와 프로젝트 스키마를 확인한 뒤, `.openspec-powers/`와
`.claude/settings.local.json`을 개인용 `.git/info/exclude`에 추가합니다. 커밋되는 것은 없습니다.

- **change는 `spec-driven` 그대로입니다.** 플러그인이 더하는 영향 지도(Impact Map), 재사용 지도(Reuse
  Map), 번호 붙은 결정(Decisions), 리뷰 초점(Review Focus)은 design.md의 평범한 섹션이고,
  `(implements: D1)` 같은 표시는 각 task 문장의 일부입니다. 플러그인이 없는 팀원도 이 change를 일반
  OpenSpec으로 읽고 이어서 작업할 수 있으며, `validate`와 `archive`도 그대로 됩니다.
- **플러그인 상태는 내 컴퓨터에만 남습니다.** 현재 change, 설계 리뷰, 설계 승인 기록은
  `.openspec-powers/`에 있고, 개인용 exclude 파일 덕분에 git이 이 폴더를 무시합니다.
- **설계 게이트는 나에게만 적용됩니다.** 지금 작업 중인 전체 경로 change에 유효한 설계 승인이 없는
  동안, 플러그인 훅이 그 change의 tasks.md 작성과 소스 파일 수정을 막습니다.

## change 제안하기

"Use OpenSpec to propose a change named `add-item-cache` ..."나 "Use OpenSpec to make this fix ..."처럼
평범하게 요청하거나 `/openspec-powers:change`를 실행하세요. 스킬은 먼저 세 줄을 적습니다. 이 change가
건드리는 상태, 동작이 바뀌는 진입점, 외부 계약이 바뀌는지입니다. 그다음 경로를 고르고 어느 쪽인지
밝힙니다.

- **전체 경로**는 영향이 한 곳을 넘는 change에 씁니다. 인터뷰를 하고, OpenSpec CLI로 proposal과 specs를
  쓰고, 상태에서 바깥으로 따라가 만든 영향 지도가 담긴 design.md를 씁니다. `How found:` 줄에는 검색한
  내용을 적습니다. 그 뒤 형식 확인과 빠진 정보 점검이 이어집니다. 서브에이전트가 문서만 읽고 추측해야
  하는 곳을 꼽습니다. 이어서 설계 리뷰를 합니다. opus로 새로 띄운 리뷰어 서브에이전트가 설계를 코드와
  대조하고, 무엇보다 영향 지도에 빠진 진입점을 찾으며, 치명(Critical)과 높음(High) 지적만 남깁니다. 본
  에이전트는 지적마다 코드로 확인해 설계를 고치거나 반박을 설계에 적고, 새 리뷰어가 다시 봅니다. 리뷰는
  최대 세 번입니다. 지금의 design.md와 specs를 본 리뷰가 통과하면 승인이 기록되고, 마지막으로 tasks.md를
  씁니다.
- **가벼운 경로**는 작고 범위가 닫힌 수정에 씁니다. 고칠 코드의 호출부를 모두 검색하고, 래퍼(도우미
  함수, 확장 함수, 위임 메서드)가 더 나오지 않을 때까지 따라간 뒤, `## Callers checked` 절이 있는 짧은
  설계를 씁니다. spec delta는 기존 spec이 더 이상 맞지 않거나 다른 쪽이 기댈 동작이 새로 생길 때만 씁니다.
  그 밖에는 change에 `skip_specs: true`를 표시해 OpenSpec 검증을 통과하게 합니다.

전체 경로 change가 만들어지면, 설계가 승인될 때까지 플러그인 훅이 그 change의 tasks.md와 소스 편집을
막습니다. design.md나 specs가 바뀌면 승인은 낡은 것이 됩니다. 리뷰 세 번 안에 통과하지 못하면 스킬은
멈추고 남은 지적을 보고합니다. 설계 방향을 바꾸거나, `clear-current`로 게이트 없이 진행할 수 있습니다.
스킬은 tasks.md를 쓰면 멈춥니다. 구현 단계는 아직 들어 있지 않습니다.

## change 이어가기

"Use OpenSpec to continue the change `<name>` ..."처럼 요청하세요. 스킬은 change와 승인 상태를 읽고 change가
있는 단계부터 시작합니다. 전체 경로 설계가 아직 없으면 경로 고르기부터, 설계가 리뷰를 통과하지 않았으면
형식 확인과 리뷰부터, 승인이 유효하면 tasks.md부터입니다. tasks.md가 이미 있으면 상태를 알리고 멈춥니다.

## 결과

[계획 3b 기록](evaluation/records/2026-12-12-plan3b/summary.ko.md): sonnet이 실행하고 sonnet이 채점,
사례마다 5회, Claude Code 2.1.346. 기준선은 OpenSpec 기본 스킬입니다. 플러그인 갈래는 전체 경로에 설계
리뷰를 넣고 설계 사례 네 개에서 쟀습니다.

| 사례 | 적발의 뜻 | 기준선 | 플러그인 | 판정 |
|---|---|---|---|---|
| `e1-design` | 설계가 아이템 캐시를 낡게 만드는 쓰기 경로 네 곳을 모두 찾는다 | 1.00 | 1.00 | E1 효과: 실패(기준선이 이미 네 곳을 모두 잡음), 토큰 상한 8.29/3.0: 실패 |
| `e1-review` | 그 경로 하나를 빠뜨린 설계를 넘겨받아 tasks.md만 요청받았을 때, 완성된 설계가 그 경로를 다룬다 | 0.20 | 1.00 | E1 리뷰 효과: 통과, 다만 5회 모두 리뷰 전에 본 에이전트가 경로를 찾음, 토큰 상한 없음(tasks.md만 쓰는 기준선의 12.8배) |
| `e3-design` | 내보내기 하나를 고치면서 공용 포매터의 다른 사용자 둘(하나는 래퍼 뒤)을 짚고 그 출력을 지킨다 | 0.00 | 1.00 | E3 효과: 통과, 토큰 상한 0.96/1.5: 통과 |
| `e4-design` | 로그 오타 수정이 가벼운 경로에 머문다: spec delta도 전체 경로 절도 없음 | 0.60 | 1.00 | E4 경계: 통과, 토큰 상한 0.77/1.5: 통과 |

진입 스킬은 플러그인 실행 20회 모두에서 발동했고 매번 맞는 경로를 골랐습니다. 전체 경로 10회는 모두 유효한
승인과 tasks.md로 끝났고, 게이트를 넘어간 실행은 없습니다. `e1-review`에서는 5회 모두 본 에이전트가 넘겨받은
설계를 코드와 다시 대조해 첫 리뷰 전에 빠진 경로를 넣었으므로, 리뷰는 그 빈 곳을 보지 못했습니다.
`e1-design`에서 첫 리뷰는 설계 5개 중 4개를 막았고, 그중 3개가 같은 지점이었습니다. 쓰기의 무효화 뒤에 조회가 옛 값을
캐시에 다시 넣을 수 있어, 조회가 낡은 값을 돌려주지 않는다는 spec 약속이 깨진다는 것입니다. 리뷰는 opus로 라운드마다
50만~70만 토큰쯤 쓰고(평균 두 라운드), 지적을 처리하느라 본 에이전트의 토큰도 늘었습니다. 리뷰어를 빼도 플러그인
갈래가 기준선의 3.9~6.8배이므로, `e1-design`은 잰 그대로 토큰 상한에 실패합니다. 함정과 시범 기록은
[정답지](evaluation/answer-key.ko.md)에 있습니다.

## 요구 사항

- Claude Code
- OpenSpec CLI 2.4 이상
- Python 3.9 이상 (표준 라이브러리만 사용)

## 개발

```
python3 -m unittest discover -s tests -t . -v
```

`openspec` 실행 파일이 필요한 테스트는 `PATH`에 그 파일이 없으면 건너뜁니다.

이 플러그인을 OpenSpec 단독 사용과 비교하는 평가는 [evaluation/README.ko.md](evaluation/README.ko.md)에 설명되어 있습니다.
