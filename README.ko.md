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
- **플러그인 상태는 내 컴퓨터에만 남습니다.** 현재 change와 설계 승인 기록은 `.openspec-powers/`에
  있고, 개인용 exclude 파일 덕분에 git이 이 폴더를 무시합니다.
- **설계 게이트는 나에게만 적용됩니다.** 지금 작업 중인 전체 경로 change에 유효한 설계 승인이 없는
  동안, 플러그인 훅이 그 change의 tasks.md 작성과 소스 파일 수정을 막습니다.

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
