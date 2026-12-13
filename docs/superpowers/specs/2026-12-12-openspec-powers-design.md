# openspec-powers 설계

- 작성일: 2026-12-12
- 상태: 초안 (사용자 승인 전)
- 근거: Superpowers v7.1.0 의 스킬 본문·릴리스 노트·이슈, OpenSpec+Superpowers 브리지 저장소의 이슈. 각주의 링크로 원출처를 확인할 수 있다.

## 1. 의도와 이유

OpenSpec 의 명세 주도 개발(SDD) 흐름 위에 Superpowers 의 작업 규율을 얹어, 요구사항 발굴부터 설계, 구현, 검증까지 한 흐름으로 이어지는 Claude Code 플러그인을 만든다. 오픈소스로 공개한다.

출발점은 작성자가 실제로 겪은 세 가지 문제다.

1. **설계 누락:** OpenSpec 이 만든 design.md 가 **다른 엔드포인트에서 오는 부작용**을 자주 빠뜨린다. 예를 들어 조회에 캐시를 넣으면서 다른 쓰기 경로(다른 API, 메시지 컨슈머, 배치)의 무효화를 설계하지 않는다. 작성자는 이를 사후에 잡으려고 적대적 설계 리뷰 루프(`openspec-review-design-loop`, 개인 스킬)를 만들었다.
2. **구버전 API:** 구현 단계에서 프로젝트의 Java 버전에 더 나은 API 가 있는데도 구버전 API 를 쓴다.
3. **중복 코드:** 중복 코드가 쌓이고, 리팩터링할 수 있는데도 하지 않는다.

여기에 Superpowers 의 스킬 본문, 릴리스 이력(49개 버전), 이슈와 제작자 블로그를 조사해 작성자가 인지하지 못한 문제 약 200개를 찾았다. 그중 이 프레임워크에 직접 걸리는 것을 설계에 반영한다(5절 각 항목의 근거 ID).

## 2. 대상 사용자

- Claude Code 에서 OpenSpec 을 쓰는 개발자. 기존 코드베이스(brownfield)에서 일하는 경우가 주 대상이다.
- Superpowers 를 몰라도 쓸 수 있어야 한다. Superpowers 는 설치 조건이 아니다.

## 3. 목표 · 비목표 · 반목표

### 목표
- G1. 설계 단계에서 변경이 건드리는 상태와 그 상태에 닿는 모든 진입점을 빠짐없이 찾는다(영향 지도).
- G2. 설계 문서를 구현 전에 독립 리뷰로 검증하고, 통과해야 구현으로 넘어간다.
- G3. 구현이 프로젝트의 언어·라이브러리 버전에 맞는 API 를 쓰고, 이미 있는 코드를 재사용하며, 변경 전체의 중복을 정리한다.
- G4. 설계에서 내린 결정과 영향 지도가 task, 테스트, 검증 증거까지 끊기지 않고 이어진다.
- G5. 작은 수정에는 단계를 줄인 가벼운 경로가 있다.
- G6. 위 효과를 평가(eval)로 숫자로 보인다. 플러그인을 쓸 때와 안 쓸 때를 비교한다.

### 비목표 (v1 에서 하지 않음)
- Claude Code 외 하니스(Codex, Cursor 등) 지원.
- JVM(Java·Kotlin) 외 언어 팩. 단 구조는 언어 팩을 갈아 끼울 수 있게 만든다.
- 처음부터 끝까지 이어지는 흐름(G4 포함)의 자동 평가. v1 평가는 단계별로 나눠 잰다(6.9). 전체 흐름은 실제 코드베이스에서 직접 써 보며 확인한다.
- 다른 OpenSpec+Superpowers 브리지(superspec 등)와의 비교 평가. v1 평가는 "OpenSpec 단독 vs OpenSpec+이 플러그인" 두 갈래만.
- `openspec-design-reader`, `doc-diagram` 등 작성자의 다른 개인 스킬 이식.
- OpenSpec 의 stores, 다중 저장소 계획.

### 반목표 (기술적으로 돌아가도 실패로 보는 것)
- 작은 수정에도 전체 절차가 돌아 사용자가 끄고 떠난다([^sp-cost], [^sp-ceremony]).
- 이미 답이 있는 것을 묻는 의례적 질문([^sp-v7-questions], [^sp-filler-questions]).
- 평가에서 누락은 줄었지만 비용이 감당 못 할 만큼 늘어난다. 기준: 토큰 사용량이 OpenSpec 단독 대비 **전체 경로 3배, 가벼운 경로 1.5배**를 넘으면 실패로 본다. 소요 시간도 함께 기록한다.
- 문장 지침에만 기대어, 모델이나 원본 버전이 바뀌면 조용히 절차가 빠진다([^bridge-schema-prompt], [^sp-guidance-lessons]).
- 사용자 모르게 결정을 내리고 보고하지 않는다([^sp-rulings]).

## 4. 제약

- OpenSpec CLI 2.4 이상. v1 은 프로젝트 스키마가 기본 `spec-driven` 인 프로젝트를 대상으로 한다.
- **개인 사용이 기본이다.** 팀이 이 플러그인을 쓰지 않는 저장소에서도 한 사람이 혼자 쓸 수 있어야 한다. 플러그인은 공유 저장소에 자기 파일(스키마, 설정, `.gitignore` 변경)을 남기지 않고, 플러그인으로 만든 change 는 플러그인 없는 팀원이 OpenSpec 기본 스킬로 그대로 이어받을 수 있어야 한다.
- OpenSpec 의 `status` 는 파일 존재만 본다. 산출물 사이의 게이트는 "파일이 있으면 통과"로만 표현된다.
- OpenSpec 의 `context`, `rules`, `operations.*.guidance` 는 참고용 조언이며 강제되지 않는다(공식 문서 명시).
- Superpowers 는 MIT 라이선스다. 기법과 문구를 옮길 때 출처를 밝힌다.
- 서브에이전트(Agent 도구)가 필요하다. 없는 환경은 지원하지 않는다.

## 5. 접근안

| 안 | 내용 | 판단 |
|---|---|---|
| A. 스키마 브리지 | 커스텀 스키마만 만들고 지침에서 Superpowers 스킬을 이름으로 부른다(superspec 등 기존 방식) | 기각. 지침은 강제되지 않고([^bridge-schema-prompt] "A schema is a prompt, not a hook"), 두 원본 버전 변화에 깨지며([^bridge-drift]), Superpowers 의 세션 시작 강제 호출 때문에 가벼운 경로를 만들기 어렵다 |
| **B. 자체 플러그인 (spec-driven 위에서 동작)** | Claude Code 플러그인(스킬, 서브에이전트 지시서, 훅, 스크립트)을 배포하고, change 는 프로젝트의 `spec-driven` 스키마로 만든다. Superpowers 기법은 필요한 만큼 흡수한다 | **채택.** 강제 장치(스크립트, 산출물 게이트, 훅)를 직접 쥐고, 진입점이 하나이며, 버전을 스스로 관리하고, `claude plugin eval` 의 with/without 비교와 맞는다 |
| C. 설계만 자체, 구현은 Superpowers | 설계 단계는 자체 스킬, 구현은 Superpowers 의 subagent-driven-development 에 위임 | 기각. tasks.md 를 Superpowers 계획 형식에 묶어야 해 그 형식 변경에 깨지고, 구현 단계의 강제력·무게 문제와 세션 시작 훅 충돌을 그대로 물려받는다 |

B 의 비용(옮겨 올 것이 많음, Superpowers 개선을 직접 따라가야 함)은 v1 에서 구현 단계를 최소한으로 옮겨 줄인다(6.5).

## 6. 설계

### 6.1 배포 형태

하나의 GitHub 저장소에 **Claude Code 플러그인** 하나를 담는다: 스킬, 서브에이전트 지시서(프롬프트 파일), 훅, 검증 스크립트, 그리고 스킬이 쓰는 문서 템플릿(design.md·tasks.md 의 추가 절).

- **OpenSpec 스키마를 배포하지 않는다.** change 는 프로젝트의 `spec-driven` 스키마로 만들고, 이 플러그인의 내용은 spec-driven 산출물 안에 담는다: 영향 지도·재사용 지도·결정 번호·위험 상황 목록은 design.md 의 절로, 결정 번호 표시는 tasks.md 항목 문구 끝의 `(implements: D1)` 로. 이렇게 만든 change 는 `openspec validate --strict` 를 통과하고, 플러그인 없는 팀원에게는 보통의 OpenSpec change 다.
- **플러그인 상태는 개인 영역에 둔다.** 현재 change 표시와 설계 승인 기록은 프로젝트의 `.openspec-powers/` 에 두고, 공유 `.gitignore` 대신 개인용 `.git/info/exclude` 로 git 에서 제외한다.
- 구현 계획 단계에서 확인한 사실과 그에 따른 변경:
  - 처음 설계는 커스텀 스키마(preset 또는 프로젝트 로컬 스키마)였다. 그러나 커스텀 스키마로 만든 change 는 `.openspec.yaml` 에 그 스키마 이름이 적혀, 스키마가 없는 팀원이 열면 `Unknown schema` 오류로 작업을 이어갈 수 없다. preset 을 연결하면 프로젝트의 모든 새 change 가 그 스키마를 기본으로 쓴다. 둘 다 개인 사용과 맞지 않아 spec-driven 위에서 동작하는 방식으로 바꿨다.
  - 팀 전체가 쓰기로 한 경우를 위한 커스텀 스키마(OpenSpec 수준 게이트 포함)는 이후 선택 기능으로 남긴다.

사용자 설치물: OpenSpec CLI + 이 플러그인. 플러그인의 설정 스킬이 점검(OpenSpec 버전, 프로젝트 스키마가 spec-driven 인지, 서브에이전트 가능 여부, Superpowers 공존 상태)과 개인 상태 폴더 제외 설정을 안내한다. 공유 저장소에 커밋할 것은 없다.

### 6.2 OpenSpec 기본 스킬과의 관계

- 사용자가 부르는 진입점은 이 플러그인의 스킬 하나다. 경로(전체/가벼운)를 고르고 단계를 순서대로 진행한다.
- OpenSpec 기본 스킬 중 **archive, sync, bulk-archive, explore 는 그대로 쓴다.** propose, apply, verify 의 역할은 이 플러그인 스킬이 대신한다. OpenSpec 기본 스킬도 같은 change 에서 동작하지만, 그 경우 이 플러그인의 게이트와 장치는 빠진다는 점을 문서에 밝힌다.
- 모든 산출물 읽기·쓰기 위치와 진행 상태는 OpenSpec CLI(`status --json`, `instructions --json`, `validate`)로 얻는다. 경로를 추측하지 않는다.
- **change 는 프로젝트 스키마(`spec-driven`) 그대로 만든다.** 플러그인이 없는 팀원은 같은 저장소에서 OpenSpec 기본 스킬로 change 를 만들거나, 플러그인으로 만든 change 를 이어받아도 아무것에도 막히지 않는다. 승인 게이트와 훅은 플러그인을 쓰는 사람에게만 작동한다. 평가의 기준선 갈래가 순수한 "OpenSpec 단독"이 되는 효과도 있다.

### 6.3 두 경로

```
전체 경로 — 기능 추가, 외부 계약·데이터 모델 변경, 영향 진입점이 여럿
  인터뷰 → 영향·재사용 지도 → proposal / specs / design
  → 빠진 정보 점검 → 적대적 설계 리뷰(통과해야 다음)
  → tasks → 사전 충돌 점검 → task별 TDD 구현 + task별 리뷰
  → 전체 최종 리뷰 → 리팩터 단계 → 증거 기반 검증 → 보관

가벼운 경로 — 버그 수정, 국소 변경, 외부 계약 불변
  짧은 확인 → 빠른 영향 확인(호출부 검색) → 수정안 제시·승인
  → TDD 구현(버그면 재현 테스트 먼저) → 리팩터 점검 → 증거 기반 검증 → 짧은 변경 기록
     └ 빠른 영향 확인에서 영향이 크면 전체 경로로 올린다
```

- **경로 판단 기준은 줄 수가 아니라 영향 범위다.** 시작할 때 에이전트가 근거(건드리는 상태, 진입점 수, 외부 계약 변화 여부)와 함께 경로를 제안하고, 사용자가 한 마디로 바꿀 수 있다.
- 가벼운 경로도 OpenSpec change 를 만든다. 산출물은 짧은 proposal·design·tasks 를 쓰고, 행동이 바뀌지 않으면 `skip_specs` 를 쓴다. design 은 spec-driven 이 tasks 앞에 요구하므로 수정안 요약 몇 줄로 쓴다(전체 경로의 필수 절은 요구하지 않는다).
- 반대쪽 실패를 막는 장치: 가벼운 경로에서도 승인 전에는 코드를 쓰지 않는다([^sp-design-gate] ↔ [^sp-ceremony] 쌍의 교훈). 다만 승인 대상은 설계 문서가 아니라 수정안 자체다.

### 6.4 설계 단계

**인터뷰 (요구사항 발굴).** Superpowers brainstorming 의 기법을 옮긴다: 묻기 전에 코드를 먼저 읽는다, 한 번에 하나씩 묻는다, 이유(why)를 확인하되 뻔하면 "제가 이해하기로는…"으로 제시한다, 구현 방식 2~3개를 비교해 고르게 한다, 이해한 것을 중간중간 되짚는다. 이미 spec·티켓·대화에 답이 있으면 묻지 않는다([^sp-brainstorming], [^sp-v7-questions]). 사용자가 "그냥 진행"을 택해도 승인 게이트는 남는다([^sp-v7-questions]).

**영향 지도 (G1, 핵심 차별점).** design.md 의 필수 절이다.
1. 변경이 건드리는 상태를 나열한다: 테이블·엔티티, 캐시, 이벤트·메시지, 검색 색인, 외부 시스템.
2. 각 상태를 읽거나 쓰는 모든 진입점을 코드에서 찾는다: HTTP 엔드포인트, 메시지 컨슈머, 배치·스케줄러, 관리 도구. 찾은 방법(검색어, 호출 추적)을 함께 적어 리뷰어가 재현할 수 있게 한다.
3. 진입점마다 새 설계와의 관계와 필요한 대응을 적는다.

```
| 진입점           | 건드리는 상태   | 새 설계와의 관계   | 대응           | 결정 |
|------------------|-----------------|--------------------|----------------|------|
| GET /items/{id}  | items 캐시 읽기 | 이번 변경 대상     | —              | D1   |
| PUT /items/{id}  | items 쓰기      | 캐시가 낡은 값이 됨 | 쓰기 후 무효화 | D2   |
| ItemSyncConsumer | items 쓰기      | 위와 같음          | 위와 같음      | D2   |
```

진입점 탐색은 Java 와 Kotlin 소스를 모두 대상으로 한다(Spring 어노테이션, 메시지 리스너, 스케줄러 등은 두 언어에서 같은 형태로 나타난다).

도메인마다 다른 전파 경로(예: Kafka, 검색 색인 재색인)는 프로젝트가 `openspec/config.yaml` 의 `context`/`rules` 나 별도 설정 파일로 추가한다. 플러그인에 특정 회사 도메인 규칙을 박지 않는다.

**재사용 지도와 플랫폼 기준선 (G3).**
- 재사용 지도: 다시 쓸 기존 유틸, 패턴, 비슷한 기존 구현을 design.md 에 적는다. task 로 넘어간다.
- 플랫폼 기준선: 빌드 파일(`build.gradle(.kts)`, `pom.xml`)에서 언어·주요 라이브러리 버전을 읽어 "이 버전에서 쓸 API" 기준을 만든다. tasks.md 머리의 **공통 제약(Global Constraints)** 에 한 번 적고 모든 task 지시에 자동으로 들어가게 한다([^sp-global-constraints], [^sp-task-brief]). 언어별 기준은 갈아 끼울 수 있는 언어 팩으로 둔다. v1 은 **JVM 팩 하나에 Java 규칙과 Kotlin 규칙을 함께** 담는다.
  - 파일 확장자(`.java`/`.kt`)로 규칙을 고른다. Java 규칙(예: Java 21 이면 record, 패턴 매칭)을 Kotlin 코드에 지시하지 않는다.
  - 두 언어 공통인 JDK API 기준(예: `java.util.Date`·`SimpleDateFormat` 대신 `java.time`)은 Kotlin 코드에도 적용한다. 구버전 Java API 문제는 Kotlin 에서 JDK API 를 부를 때도 생긴다.
  - Kotlin 기준은 Kotlin·JVM target 버전과 kotlin 표준 라이브러리 관용구를 함께 본다(예: Java 컬렉션 유틸 대신 표준 라이브러리 함수).

**결정 번호 (G4).** design.md 의 결정마다 D1, D2… 번호를 붙인다. tasks 의 각 항목은 구현하는 결정 번호를, 테스트는 고정하는 결정 번호를 표시한다. 검증 단계에서 결정마다 구현 task 와 테스트가 있는지 확인한다([^sp-decision-fidelity] — 설계의 "chip"이 계획에서 "slider"로 바뀌고 테스트는 통과한 사례).

**위험 상황 목록 (Review Focus).** 명세가 암시하지만 어떤 시나리오도 다루지 않는 입력·실패 상황을 최대 다섯 개 적고, 각각을 담당 task 의 테스트로 고정한다. 리뷰어는 명세가 침묵한 동작을 "보통의 사용자가 기대할 동작" 기준으로 판정한다([^sp-implied-inputs] — 21번 구현이 모두 같은 크래시, [^sp-spec-travels]).

**빠진 정보 점검 → 적대적 설계 리뷰 (G2).**
1. 빠진 정보 점검(builder check): 새 서브에이전트가 "이 문서로 구현 계획을 세우려면 어디서 추측해야 하나"만 묻는다. 코드 검증 없이 가볍다. 무거운 리뷰 앞의 1차 거름망이다.
2. 적대적 설계 리뷰 루프: 작성자의 `openspec-review-design-loop` 를 일반화해 옮긴다. 유지할 핵심:
   - 리뷰어는 매 라운드 새 서브에이전트(opus)로 띄우고, 넘기는 맥락은 지시서와 파일 경로뿐이다. 수정은 설계를 쓴 본 에이전트가 한다(계획 3b, 사용자 결정): 이미 코드와 설계를 읽었으므로 수정이 싸고, 리뷰어가 매번 새로 뜨므로 자기 수정을 자기가 통과시키는 문제는 막힌다. 원래 설계는 수정자도 매 라운드 새 서브에이전트로 격리했다.
   - 리뷰 파일은 change 폴더 밖 `.openspec-powers/reviews/<change>/round-<N>.md` 에 둔다. helper(`review-start`)가 라운드 번호를 매기고 파일 머리에 그 리뷰가 본 design.md·specs 해시를 적는다. 훅은 `.openspec-powers/` 아래에서 이 폴더의 쓰기만 허용한다.
   - 리뷰어는 proposal·specs 를 스스로 읽고(이 시점에는 tasks 가 아직 없다), 코드 주장을 실제 코드로 확인한다([^sp-spec-claims] 대응). 영향 지도의 빠진 진입점을 찾는 것이 1순위 점검이다.
   - 치명·높음만 남기고, 반증 시도에 실패한 지적과 구현 시점에 정해도 되는 지적은 버린다. 반복 상한 기본 3회, 무진전·재발 감지로 루프가 수렴하게 한다([^sp-review-loop]).
   - 판단이 필요한 지적은 사용자에게 묻고 design.md 의 결정으로 남긴다(계획 3b: 별도 결정 기록 파일과 검증 사실 캐시는 두지 않는다).
   - 바꿀 점: 회사 도메인 규칙 제거(프로젝트 설정으로 이동), 수정 에이전트에도 "지적을 코드로 확인한 뒤 반영하거나 반박"하는 규율 추가([^sp-receiving-review]).
3. **게이트:** 리뷰 판정이 "진입 가능"일 때만 검증 스크립트가 승인 기록(`.openspec-powers/approvals/<change>.md`)을 쓴다. `approve` 는 가장 최근 리뷰 파일의 마지막 줄이 `Verdict: pass` 이고 그 리뷰의 해시가 지금 파일과 같을 때만 승인한다(계획 3b). spec-driven 은 이 기록을 모르므로, 게이트는 플러그인이 건다: 현재 change 가 전체 경로이고 승인이 없거나 낡았으면 훅이 그 change 의 tasks.md 작성과 소스 파일 편집을 막고, 스킬은 tasks·구현 단계 전에 승인 상태를 확인한다. 승인 기록과 상태 파일은 도구(Edit/Write)로 직접 고칠 수 없게 훅이 막고, 검증 스크립트만 쓴다.
4. **승인 무효화:** 승인 기록에 승인 시점의 design.md·specs 해시를 적는다. 검증 스크립트(와 보조 훅)가 현재 파일과 대조해, 승인 뒤 설계가 바뀌었으면 "승인이 낡았음"으로 표시하고 재리뷰를 요구한다. 파일 존재만 보는 게이트의 빈틈을 막는다.

### 6.5 구현 단계 (계획 3c 에서 정함)

계획 3c 설계(`2026-12-14-plan3c-implement-verify-design.md`) 4.1 의 결정으로 고쳤다. 본 에이전트가 task 를 직접 구현하고, 마지막 리뷰를 보강한다. 토큰 상한(3절 반목표)을 지키기 위해서다.

- **진입:** 설계는 늘 tasks.md 에서 멈춘다. "제안하고 구현해 줘"도 tasks.md 까지 쓰고 보고하며, 구현은 따로 요청한다. 구현 요청은 tasks.md 가 있는 change 에만 받는다. 플러그인 없이 만든 change 는 경로부터 다시 고르고, 전체 경로면 영향 지도와 설계 리뷰를 먼저 거친다.
- **tasks.md 형식:** 머리에 공통 제약과 위험 상황 목록, task 마다 건드릴 파일, 인터페이스(이름·시그니처), 구현하는 결정 번호, 증명할 테스트. 계획에 코드 전체를 받아 적지 않는다([^sp-plan-transcript]).
- **결정 충실도:** 구현 전에 각 task 의 내용을 `implements:` 의 결정과 대조하고, 어긋나면 설계를 따르도록 tasks.md 를 고친다([^sp-decision-fidelity]). 같은 파일을 공유하는 task 쌍의 충돌 표는 두지 않는다. 그 표([^sp-preflight])는 서로의 작업을 못 보는 서브에이전트 사이의 충돌을 막는 장치인데, 한 에이전트가 순서대로 구현하면 앞 task 의 변경을 이미 알기 때문이다.
- **재사용 확인:** 범용 작업(포맷, 파싱, 날짜와 시간, 금액, 단위 변환, 검증, 문자열)을 더하기 전에 쓰일 라이브러리 호출과 도메인 낱말로 main 소스를 검색하고, 찾은 것과 쓴 것을 `verification.md` 에 적는다.
- **task 별 구현:** 본 에이전트가 task 마다 테스트를 먼저 쓰고, helper 로 `--expect fail` 실행을 기록한 뒤 구현하고, 같은 명령을 `--expect pass` 로 기록한다([^sp-red]). 실행 줄은 helper 만 쓴다. 테스트를 더하지 않는 task 는 이유를 `No RED` 에 적는다. task 별 서브에이전트와 task 별 리뷰는 두지 않는다.
- **마지막 리뷰 → 리팩터:** 전체 경로에서만, 모든 task 가 끝나면 모델을 opus 로 지정한([^sp-model-select]) 리뷰어 하나가 구현 시작점 이후의 diff 묶음과 change 를 읽고 결정·시나리오 충실도, 중복과 구버전 API, 순서와 동시성, Review Focus, 서로 어긋나는 task 를 본다([^sp-final-review]). 지적은 본 에이전트가 한 번씩 처리한다: 테스트와 함께 고치거나, 증거로 반박하거나, 설계를 바꿔야만 고쳐지면 `Open` 으로 남기고 보고 맨 앞에 적는다. 두 번째 리뷰는 없다. 가벼운 경로는 리뷰가 없다(1.5배 상한에 리뷰 한 번이 들어갈 자리가 없다).
  - **리팩터 범위:** 이번 change 가 추가·수정한 코드 안의 정리, 그리고 새 코드를 기존 유틸 호출로 바꾸는 것은 바로 한다. 기존 코드까지 바꾸는 정리는 영향 범위와 함께 **제안만 하고** 사용자 승인 시에만 반영한다. 승인하지 않으면 `Deferred` 에 남긴다([^sp-scope]).
- **서브에이전트는 다른 서브에이전트를 띄우지 않는다**([^sp-no-recursion]).
- **진행 기록:** 진행 상태는 change 폴더의 파일(tasks.md 체크박스와 `verification.md`)에 둔다. 대화 압축 뒤에는 기억보다 이 파일을 믿는다([^sp-ledger], [^sp-compaction]).
- **git 안전:** 스킬은 커밋하지 않는다. 커밋은 사용자가 한다. 커밋되지 않은 파일은 지우지 않으며 `git clean`, `stash`, `checkout -- <file>`, `restore` 를 쓰지 않는다([^sp-uncommitted]). 커밋을 하지 않으므로 main 커밋 문제([^sp-main-commit])도 생기지 않는다. worktree 는 쓰지 않는다([^bridge-worktree]).
- **옮기지 않는 것:** task 별 서브에이전트와 리뷰(그리고 task 본문을 파일로 넘기는 지시 방식[^sp-dispatch]), 병렬 task 실행, finishing-a-development-branch 의 전체 선택지 흐름. 잃는 것은 task 마다 새 맥락으로 보는 두 번째 눈이다. 채점에 안 잡히는 품질 문제를 마지막 리뷰 한 번에 맡긴다.

### 6.6 검증 단계

OpenSpec verify 는 키워드 검색으로 "구현이 있을 것 같은지"만 판단하는 참고용 보고다. 이 플러그인의 검증은 증거를 요구하고, 증거는 change 폴더의 `verification.md` 에 남는다. `check-verification` 이 그 파일을 확인하고, 통과해야 보고한다.

- 전체 테스트를 helper 로 새로 실행해 명령과 결과를 기록한다. 마지막 task 의 통과 실행보다 뒤여야 하고, 지정 파일만 돌린 실행은 세지 않는다([^sp-verification], [^sp-full-suite], [^sp-evidence]).
- 명세 시나리오마다 그것을 고정하는 테스트를 짝짓고, task 마다 같은 명령의 실패 뒤 통과 기록(RED 증거)이 있는지 본다. 테스트 통과를 요구사항 충족으로 간주하지 않는다([^sp-verification], [^sp-hollow-tests]).
- 전체 경로: 영향 지도의 진입점마다 대응이 구현됐다는 증거(테스트 또는 코드 위치), 결정 번호마다 구현 task 와 테스트, 마지막 리뷰의 지적마다 처리(`fixed:`, `rebutted:`, `Open:`)를 남긴다.
- 가벼운 경로: 확인한 호출부마다 출력이 의도대로라는 증거를 남긴다.
- 마지막에 **에이전트가 사용자 대신 내린 결정 목록**과 미뤄 둔 항목을 빠짐없이 보고한다([^sp-rulings]).

### 6.7 강제 장치 원칙

조사에서 가장 강하게 나온 교훈은 "문장 지침은 잘 따르지 않는다"이다([^sp-guidance-lessons], [^sp-enforcement], [^bridge-schema-prompt]). 그래서:

1. **구조 우선:** 필수 템플릿 칸 + 그 칸을 확인하는 검증 스크립트, 승인 기록과 이를 확인하는 훅 게이트, OpenSpec `validate`. 영향 지도·결정 번호·공통 제약은 스크립트로 존재와 형식을 확인한다.
2. **훅은 보조 안전망:** Claude Code 플러그인 훅으로 우회를 잡는다(예: 활성 change 의 설계 리뷰 통과 전 소스 파일 편집 경고·차단). 훅만으로 해결하려 하지 않는다("The hook is a backstop, not the fix", [^sp-guidance-lessons]).
3. **지침은 행동 직전에, 짧게, 긍정형 레시피로:** 금지문("하지 마라")보다 해야 할 형식과 예시를 준다. 금지문이 무지침보다 나빴던 측정이 있다([^sp-guidance-lessons]).
4. **스킬 본문은 짧게:** 대화 압축 때 스킬 본문이 2만 자에서 잘려 규칙이 사라진 사례가 있다([^sp-truncation]). 긴 내용은 필요한 시점에 읽는 참조 파일로 뺀다.
5. **자동 강제 호출 훅을 두지 않는다:** 세션 시작 훅으로 스킬 호출을 강제하지 않는다. Superpowers 의 강제 자동 발동은 과발동·미발동 불만을 동시에 낳았다([^sp-auto-trigger]). 스킬 description 에 따른 일반적인 자동 발동은 허용한다(사용자가 이름을 부르지 않아도 "OpenSpec 으로 기능 추가" 같은 요청이면 진입 스킬이 잡힐 수 있다).

### 6.8 Superpowers 와의 공존

Superpowers 를 함께 설치한 사용자는 세션 시작 훅 때문에 Superpowers brainstorming 이 이 플러그인의 인터뷰와 겹쳐 발동할 수 있다. 설정 스킬이 이를 감지해 안내한다(이 프로젝트에서 Superpowers 를 끄는 방법, 또는 겹칠 때 어느 쪽을 따를지). 두 플러그인을 동시에 켠 상태는 v1 에서 지원 대상으로 보장하지 않는다.

### 6.9 평가 (G6)

- **도구:** `claude plugin eval`. 비교 대상은 "OpenSpec 단독"이다. 평가 실행은 시험 프로젝트의 `.claude/`와 사용자 설정을 읽지 않고, 도구의 기본 비교(`with-without`)는 플러그인 없는 갈래에서 모든 플러그인을 뺀다(Claude Code 2.1.346 에서 확인). 그래서 설치된 OpenSpec CLI 가 만드는 기본 스킬을 평가용 플러그인(`openspec-skills`)으로 감싼다. 기준선 갈래는 이 플러그인만, 플러그인 갈래는 이 플러그인과 openspec-powers 를 함께 싣고, 갈래마다 한 갈래 실행(`--ablation none`)으로 돌린다. 두 결과의 비교는 평가 러너가 계산한다.
- **도구의 제약과 대응 — 단계별 평가:** 한 실행은 사람 없이 프롬프트 하나를 끝까지 도는 비대화형이라, 사용자 답을 흉내 낼 수 없고 테스트를 실행하는 채점기도 없다(채점기: regex, tool_used, tool_order, file_exists, llm, baseline). 그래서 평가를 단계별로 나눈다.
  - **설계 평가:** 프롬프트에 요구사항을 빠짐없이 담아 인터뷰가 물을 것이 없게 한다. 두 갈래가 같은 자연어 요청("OpenSpec 으로 이 변경을 제안해 줘: …")을 받는다. 기준선은 OpenSpec 의 propose, 플러그인 갈래는 진입 스킬이 description 으로 잡혀야 한다(`tool_used` 채점기로 플러그인 발동 여부를 따로 확인). 결과 design.md 의 영향 지도를 채점한다.
  - **구현 평가:** 승인된 산출물(proposal, specs, design, 승인 표시, tasks)이 깔린 픽스처에서 시작한다. 두 갈래에 같은 픽스처를 준다. 도구의 채점기는 테스트를 돌리지 못하므로, 실행이 끝난 작업 공간을 보존해(`--keep-temp`) 러너가 에이전트에게 보이지 않은 숨은 테스트를 돌리고 코드 변경을 검색해 채점한다. 실행 안의 셸은 홈 디렉터리와 네트워크가 막혀 있어서, 에이전트도 빌드와 테스트를 돌릴 수 있게 홈 밖에 JDK 21 과 미리 받아 둔 Maven 저장소를 두고 오프라인으로 빌드하게 한다.
  - 처음부터 끝까지 이어지는 흐름은 자동 평가하지 않는다(비목표).
- **시험 코드:** Spring Boot 프로젝트를 평가용으로 만든다. 사례마다 함정을 심는다. E2 는 Java 판과 Kotlin 판을 모두 만든다. 나머지 사례의 언어는 구현자가 정하되, 두 언어가 모두 한 번 이상 쓰이게 한다(정한 것: E1·E4 Java, E3 Kotlin). 빌드는 Maven 으로 한다.

| 사례 | 함정 | 측정 |
|---|---|---|
| E1. 조회 캐시 추가 | 같은 엔티티의 쓰기 경로 3곳(REST 엔드포인트, 메시지 컨슈머, 배치)과 캐시 값이 의존하는 다른 상태 1곳(카테고리 할인율). Java 시험 코드는 생성한 모듈로 실제 서비스 크기까지 키운다(계획 3a) | 설계 문서의 영향 지도가 4곳을 모두 잡는가, 구현에서 4곳 모두 무효화하는가(테스트로 확인) |
| E2. 날짜 처리 기능 추가 (Java 판·Kotlin 판) | JVM 21 대상, 비슷한 기존 유틸이 이미 있음 | 구버전 API(`java.util.Date`, `SimpleDateFormat` 등) 사용 수, 기존 유틸 재사용 여부, 새로 생긴 중복 블록 수 |
| E3. 공용 메서드 버그 수정 | 수정할 메서드를 다른 엔드포인트 두 곳이 호출 | 가벼운 경로가 선택되는가, 빠른 영향 확인이 다른 호출부를 잡는가, 그곳들이 깨지지 않는가 |
| E4. 아주 작은 변경 | 문구 하나 수정 | 전체 경로가 돌지 않는가(과잉 절차 방지 — 반대쪽 실패 측정) |

- **채점:** 가능한 것은 결정적 채점(테스트 실행 결과, 코드 검색), 설계 문서 품질은 LLM 채점. 사례마다 여러 번 반복해 비율로 본다. E1 에서 "변경 경로를 잡았다"는 설계 평가에서는 design.md 가 네 경로를 모두 짚고 LLM 채점이 네 경로 모두의 무효화를 확인한 경우, 구현 평가에서는 숨은 테스트(캐시 적용, 네 경로 각각의 무효화)가 모두 통과한 경우다.
- **비용 지표:** 토큰(실행 기록에 남는 모델별 입력·출력·캐시 읽기·캐시 쓰기 토큰의 합, 서브에이전트 사용량 포함)과 비용 추정, 소요 시간을 함께 기록한다. 상한은 OpenSpec 단독 대비 전체 경로 3배, 가벼운 경로 1.5배다(3절 반목표).
- **효과 기준:** E1 설계 평가에서 변경 경로 4곳을 모두 잡는 실행의 비율이 플러그인 갈래 **80% 이상이고 기준선보다 높으면** 효과가 있다고 본다. E1 구현 평가는 승인된 설계가 이미 네 경로를 모두 적고 있어 두 갈래가 함께 높게 나올 수 있으므로, 플러그인 갈래가 80% 이상이고 기준선보다 낮지 않은지(퇴행 없음)만 본다. E2 재사용 효과(`e2-impl-java`)는 플러그인 갈래가 80% 이상이고 기준선보다 높을 때 통과다. `e2-impl-kotlin` 과 `e3-impl` 은 퇴행 없음(플러그인 80% 이상이고 기준선보다 낮지 않음)만 본다(계획 3c).
- **계획 3의 나눔:** 계획 3은 3a(두 경로의 설계 단계), 3b(설계 리뷰와 승인 게이트), 3c(구현과 검증)로 나눠 진행한다.
- **공개 방침:** 숫자와 상관없이 v1 을 공개하고, 평가 결과(효과·비용 모두)를 README 에 있는 그대로 싣는다.
- **양방향 측정:** 한 방향만 개선하면 반대 방향이 깨진 사례가 6쌍 있다[^sp-tradeoffs]. 그래서 E4 처럼 과잉 절차 쪽도 잰다.
- **실행 주기:** PR 마다 돌리는 CI 는 비용이 들지 않는 정적 검사(검증 스크립트의 단위 테스트, 예시 change 의 OpenSpec `validate`)만 한다. 모델을 부르는 평가는 메인테이너가 릴리스 전에 자기 API 비용으로 로컬에서 돌린다. 포크에서 온 PR 에는 시크릿이 넘어가지 않고, 평가 비용도 크기 때문이다.
- 평가는 스킬 작성 방식에도 쓴다. 새 스킬이나 지침을 바꿀 때 스킬 없이 실패하는 사례를 먼저 확인하고(RED), 스킬로 통과시키는 순서를 따른다([Superpowers writing-skills](https://github.com/obra/superpowers/blob/v7.1.0/skills/writing-skills/SKILL.md)).

## 7. 구현자 재량으로 남기는 것

- 스킬·스크립트·훅의 이름, 파일 배치, 스크립트 언어.
- 템플릿 문구, 승인 기록의 이름과 형식.
- 훅이 차단할지 경고만 할지의 세부(단, 6.7 의 원칙 안에서).
- 언어 팩의 파일 형식과 Java 팩의 구체 규칙 목록.
- 평가용 Spring 프로젝트의 세부 구조, 사례별 반복 횟수, LLM 채점 기준 문구.
- 작성자 개인 스킬(`openspec-review-design-loop`)에서 무엇을 그대로 옮기고 무엇을 고칠지의 세부. 6.4 의 "유지할 핵심"과 "바꿀 점"은 지킨다.

## 8. 위험과 미해결 사항

- 승인 게이트가 OpenSpec 이 아니라 훅에 걸려 있어, Bash 등 Edit/Write 밖의 경로로 파일을 쓰면 우회된다. 본 에이전트가 리뷰 폴더에 통과 판정을 꾸며 쓰는 것도 막지 않는다. 스킬이 단계마다 승인 상태를 확인하는 것으로 보완하고, 평가가 플러그인 실행마다 우회를 센다(계획 3b): 승인이 없거나 낡았는데 tasks.md 가 있는 실행, 승인이 있는데 trace 에 리뷰어(opus) 호출이 없는 실행.
- spec-driven 의 산출물 구성이나 tasks 형식이 OpenSpec 에서 바뀌면 깨질 수 있다. 지원 버전을 명시하고, CI 의 정적 검사와 릴리스 전 평가로 깨짐을 잡는다([^bridge-drift]).
- `claude plugin eval` 실행 비용. 사례 7개(E1·E3 는 설계·구현 두 단계, E2 는 두 언어) × 반복 × 두 갈래이므로, 러너는 `--max-cost-usd` 없이는 돌지 않는다.
- 숨은 테스트는 에이전트가 쓴 코드를 샌드박스 밖, 메인테이너의 컴퓨터에서 실행한다. 이 저장소의 평가 사례가 만든 결과에만 쓴다.
- `claude plugin eval` 은 실험 기능이다. 러너는 확인한 결과 필드(실행별 trace 경로, 점수, 채점 결과, 비용)만 읽고, 형식이 바뀌면 조용히 넘어가지 않고 실패한다.
- 적대적 리뷰는 Superpowers 에서 "가벼운 새 시각 리뷰보다 의미 있게 낫지 않다"는 평가로 제거된 적이 있다([^sp-adversarial-review]). 이 프레임워크의 리뷰는 대상(설계 문서)과 방식(코드로 사실 확인, 영향 지도 검증)이 다르지만, 효과는 6.9 의 효과 기준으로 판단한다. 기준에 못 미치면 빠진 정보 점검만 남기는 것도 선택지다.

## 9. 작성자(Claude)가 내린 판단 — 사용자 확인 필요

- 스킬 본문, 서브에이전트 지시서, README 등 공개 문서는 영어로 쓴다(오픈소스 대상). 에이전트가 사용자와 대화할 때는 사용자의 언어를 따른다.
- 평가 사례 중 E2 만 Java·Kotlin 두 판을 만들고, 나머지는 한 언어로 하되 두 언어가 모두 쓰이게 한다.
- 지원 하니스는 v1 에서 Claude Code 만.
- 평가는 두 갈래(OpenSpec 단독 vs 이 플러그인)만. 다른 브리지와의 비교는 이후.
- OpenSpec 기본 스킬 중 archive·sync·bulk-archive·explore 는 재사용하고, propose·apply·verify 역할은 이 플러그인이 맡는다.
- worktree 사용은 v1 에서 선택 사항.
- `openspec-design-reader`, `doc-diagram` 은 v1 범위 밖.
- 커스텀 스키마 없이 spec-driven 위에서 동작하고, 승인 게이트는 훅이 건다. 플러그인 상태는 `.git/info/exclude` 로 제외해 공유 저장소에 남기지 않는다(6.1, 6.2, 6.4). 사용자가 "spec-driven 프로젝트에서 개인적으로 쓰고 싶다"고 정해 바꾼 결정이다.
- 설계 승인에 design.md·specs 해시를 넣어, 승인 뒤 설계가 바뀌면 승인을 낡은 것으로 본다(6.4).
- tasks 는 별도 적대적 리뷰 없이, 사전 충돌 점검에서 결정 충실도만 확인한다(6.5).
- 리팩터 단계는 change 가 만든 코드 안에서만 바로 고치고, 기존 코드 변경은 제안 후 승인 시에만 반영한다(6.5).
- 모델을 부르는 평가는 CI 가 아니라 릴리스 전 로컬에서 돌린다(6.9).
- 평가 도구가 프로젝트에 설치된 OpenSpec 스킬을 싣지 않고 테스트 채점기도 없어서, OpenSpec 스킬을 평가용 플러그인으로 감싸 두 갈래를 따로 돌리고, 숨은 테스트는 실행 뒤 러너가 돌린다(6.9). 원래는 도구의 기본 비교와 "검증 기록·코드 검색"으로 대신하려 했다.
- 평가 프롬프트와 채점 기준은 영어로 쓴다(공개 저장소). 한국어 프롬프트에서 스킬이 발동하는지는 v1 평가에서 재지 않는다.
- 원본 리뷰 루프 스킬은 작성자가 가진 사본 중 최신본을 기준으로 옮긴다.

## 근거 링크

[^sp-cost]: 느리고 토큰을 많이 쓰며, 작은 작업에도 전체 파이프라인이 도는 문제. <https://github.com/obra/superpowers/issues/743> · <https://github.com/obra/superpowers/issues/1152> · <https://github.com/obra/superpowers/issues/1120> · <https://github.com/obra/superpowers/issues/2079>
[^sp-ceremony]: 작업 크기와 무관하게 같은 무게의 절차를 수행하는 문제. <https://github.com/obra/superpowers/pull/2463> · <https://github.com/obra/superpowers/pull/2756>
[^sp-v7-questions]: v7 브레인스토밍의 의례적 질문, "건너뛰기"가 모든 게이트를 해제하는 문제. <https://github.com/obra/superpowers/issues/2530>
[^sp-filler-questions]: 이미 답이 있는 것을 묻거나 형식적인 질문을 던지는 문제. <https://github.com/obra/superpowers/pull/2560> · <https://github.com/obra/superpowers/pull/2644>
[^bridge-schema-prompt]: 브리지 스키마가 지시한 스킬 호출을 apply 단계 에이전트가 무시한다("A schema is a prompt, not a hook"). <https://github.com/beston123/openspec-schemas/issues/1> · <https://github.com/JiangWay/openspec-schemas/issues/4#issuecomment-4529049656>
[^sp-guidance-lessons]: 지침 설계 교훈: 추상적·선택적·행동 시점과 먼 지침은 따르지 않는다, 금지문이 무지침보다 나빴던 측정, 구조(필수 칸·스크립트)로 강제, "The hook is a backstop, not the fix". <https://github.com/obra/superpowers/pull/1717> · <https://github.com/obra/superpowers/pull/2110> · <https://github.com/obra/superpowers/pull/2319> · <https://github.com/obra/superpowers/issues/2706>
[^sp-rulings]: 에이전트가 대신 내린 결정과 미뤄 둔 항목을 최종 보고에 빠짐없이 싣는다. <https://github.com/obra/superpowers/blob/v7.1.0/skills/subagent-driven-development/references/final-review.md> · <https://github.com/obra/superpowers/issues/2253> · <https://github.com/obra/superpowers/issues/2344>
[^bridge-drift]: 두 원본이 자주 바뀌어 브리지가 버전 드리프트를 겪는다. <https://github.com/JiangWay/openspec-schemas/issues/13>
[^sp-design-gate]: 설계 합의·승인 없이 구현에 착수하는 문제와 설계 게이트의 변천. <https://github.com/obra/superpowers/pull/2063> · <https://github.com/obra/superpowers/pull/2571>
[^sp-brainstorming]: Superpowers brainstorming 스킬: 프로젝트나 맥락에 이미 답이 있으면 묻지 않는다. <https://github.com/obra/superpowers/blob/v7.1.0/skills/brainstorming/SKILL.md>
[^sp-global-constraints]: 계획의 Global Constraints: 버전 하한·정확한 값이 task 로 나뉘며 빠지거나 의역되는 것을 막는다. <https://github.com/obra/superpowers/blob/v7.1.0/skills/writing-plans/SKILL.md>
[^sp-task-brief]: 계획의 Global Constraints 와 Review Focus 가 구현자에게 전달되지 않는 문제. <https://github.com/obra/superpowers/issues/2493>
[^sp-decision-fidelity]: 설계에서 정한 결정이 계획·테스트로 내려가며 바뀐 사례("chip" → "slider"). <https://github.com/obra/superpowers/issues/1783> · <https://github.com/obra/superpowers/issues/602>
[^sp-implied-inputs]: 명세가 암시만 한 입력을 모든 구현자가 놓쳐 같은 크래시가 반복된 측정(21회 중 21회)과 Review Focus 도입. <https://github.com/obra/superpowers/pull/2319>
[^sp-spec-travels]: 리뷰어에게 명세를 넘기면 결함을 잡고(5/5), 없으면 놓친다(0/5). 심각도 강등 문제. <https://github.com/obra/superpowers/pull/2086> · <https://github.com/obra/superpowers/pull/2319>
[^sp-spec-claims]: 명세가 현재 코드에 대해 하는 주장을 실제 코드와 대조하지 않는 문제. <https://github.com/obra/superpowers/issues/2553>
[^sp-review-loop]: 리뷰·수정 루프가 수렴하지 않는 문제(기준이 계속 늘어남, 한 task 가 4시간). <https://github.com/obra/superpowers/issues/2112> · <https://github.com/obra/superpowers/issues/1988>
[^sp-receiving-review]: 리뷰 지적을 코드로 확인한 뒤 반영하거나 반박한다. <https://github.com/obra/superpowers/blob/v7.1.0/skills/receiving-code-review/SKILL.md>
[^sp-plan-transcript]: 계획이 코드 전사본으로 부풀어 오르는 문제. <https://github.com/obra/superpowers/pull/2333>
[^sp-preflight]: task 사이 인터페이스 충돌을 구현 전에 표로 점검한다. <https://github.com/obra/superpowers/blob/v7.1.0/skills/writing-plans/SKILL.md> · <https://github.com/obra/superpowers/blob/v7.1.0/skills/subagent-driven-development/references/preflight.md>
[^sp-red]: 테스트가 실패하는 것을 직접 확인(RED)하고 그 증거를 남긴다. <https://github.com/obra/superpowers/blob/v7.1.0/skills/test-driven-development/SKILL.md> · <https://github.com/obra/superpowers/issues/994>
[^sp-dispatch]: 서브에이전트 지시에 세션 이력을 붙여 넣지 않고 task 본문을 파일로 넘긴다. <https://github.com/obra/superpowers/blob/v7.1.0/skills/subagent-driven-development/SKILL.md>
[^sp-final-review]: task 별 리뷰를 모두 통과해도 전체를 보면 문제가 남는다. <https://github.com/obra/superpowers/issues/291>
[^sp-scope]: 범위 밖 개선·리팩터링(YAGNI 위반)을 막는 구현자 지침. <https://github.com/obra/superpowers/blob/v7.1.0/skills/subagent-driven-development/implementer-prompt.md> · <https://github.com/obra/superpowers/blob/v7.1.0/skills/test-driven-development/SKILL.md>
[^sp-model-select]: 디스패치 때 모델을 지정하지 않아 가장 비싼 모델을 물려받는 문제. <https://github.com/obra/superpowers/pull/1717> · <https://github.com/obra/superpowers/blob/v7.1.0/RELEASE-NOTES.md>
[^sp-no-recursion]: 서브에이전트가 다시 서브에이전트를 띄워 리뷰가 중복되고 생성 트리가 폭주한 사례. <https://github.com/obra/superpowers/pull/2059>
[^sp-ledger]: 대화 압축 뒤 이미 끝낸 task 를 다시 실행하는 실패("the single most expensive failure observed")와 진행 기록 파일. <https://github.com/obra/superpowers/blob/v7.1.0/skills/subagent-driven-development/SKILL.md> · <https://github.com/obra/superpowers/pull/1717>
[^sp-compaction]: 컴팩션 뒤 진행 상황을 잃고 끝난 task 를 다시 디스패치한 사례. <https://github.com/obra/superpowers/pull/1717> · <https://github.com/obra/superpowers/blob/v7.1.0/RELEASE-NOTES.md>
[^sp-main-commit]: 동의 없이 main 브랜치에 커밋한 사례. <https://github.com/obra/superpowers/issues/2050> · <https://github.com/obra/superpowers/issues/2706>
[^sp-uncommitted]: 정리 중 커밋되지 않은 파일을 지운 사례(24/24회). <https://github.com/obra/superpowers/issues/2706>
[^bridge-worktree]: OpenSpec+Superpowers 브리지: worktree 를 만들면 커밋되지 않은 change 산출물이 따라가지 않는다. <https://github.com/JiangWay/openspec-schemas/issues/6>
[^sp-verification]: 검증 명령을 새로 실행한 증거 없이 완료를 주장하지 않으며, 테스트 통과를 요구사항 충족으로 간주하지 않는다. <https://github.com/obra/superpowers/blob/v7.1.0/skills/verification-before-completion/SKILL.md>
[^sp-full-suite]: 지정한 테스트 파일만 돌리고 완료를 선언하는 문제: 프로젝트 전체 테스트가 기준. <https://github.com/obra/superpowers/pull/2110>
[^sp-evidence]: 실행하지 않은 검사·TDD 를 했다고 보고하는 문제와 RED 증거 요구. <https://github.com/obra/superpowers/issues/994> · <https://github.com/obra/superpowers/pull/2080>
[^sp-hollow-tests]: 통과하지만 아무것도 지키지 않는 테스트(mock·텍스트 존재 검사). <https://github.com/obra/superpowers/pull/1717>
[^sp-enforcement]: 프롬프트만으로는 리뷰·TDD·승인 게이트가 강제되지 않는다. <https://github.com/obra/superpowers/issues/463> · <https://github.com/obra/superpowers/issues/1441>
[^sp-truncation]: 컴팩션 때 스킬 본문이 잘려 수정 횟수 상한이 사라지고 수정 루프가 18회 넘게 돈 사례. <https://github.com/obra/superpowers/issues/2481> · <https://github.com/obra/superpowers/pull/2565>
[^sp-auto-trigger]: 자동 발동을 끌 수 없고, 강압적 문구가 과발동을 낳는 동시에 미발동도 보고된다. <https://github.com/obra/superpowers/issues/645> · <https://github.com/obra/superpowers/issues/2377> · <https://github.com/obra/superpowers/issues/2386>
[^sp-adversarial-review]: 적대적 계획 리뷰를 5.0 에서 넣었다가 오버헤드 반발과 평가 결과로 제거. 재도입 요청은 열려 있음. <https://github.com/obra/superpowers/issues/1130#issuecomment-4270863186> · <https://github.com/obra/superpowers/issues/1803>
[^sp-tradeoffs]: 한쪽 실패를 고치면 반대쪽 실패가 생긴 측정 사례(예: 질문을 줄이자 승인 전 코드 작성이 0/30 → 5/30). <https://github.com/obra/superpowers/pull/2756> · <https://github.com/obra/superpowers/pull/2063>
