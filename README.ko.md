# openspec-powers

[English](README.md) | 한국어

openspec-powers는 OpenSpec의 `spec-driven` change에 두 가지 확인을 더하는 Claude Code 플러그인입니다.
영향이 한 곳을 넘는 change는 새로 띄운 리뷰어가 설계를 통과시키기 전까지 코드를 쓰지 않습니다. 그리고
플러그인 도우미가 기록한 테스트 실행이 모든 task를 뒷받침해야 change를 완료로 보고합니다. 플러그인은
개인용이라, 플러그인이 없는 팀원도 같은 change를 일반 OpenSpec으로 이어서 작업합니다.

**상태:** beta (`0.2.0-beta.2`). 인터페이스와 파일 형식이 아직 바뀔 수 있습니다.

그림 1. change는 요청 두 번으로 진행되고, 첫 요청은 tasks.md에서 멈춥니다.

```mermaid
flowchart TD
    subgraph first["요청 1: change 제안"]
        choose{"전체 경로?<br/>가벼운 경로?"}
        choose -->|"전체"| fulldesign["인터뷰, proposal, specs,<br/>선행 사례 조사,<br/>영향 지도와 선행 사례 표가<br/>담긴 design.md"]
        fulldesign --> review["새로 띄운 리뷰어의 설계 리뷰<br/>(최대 3회)"]
        review -->|"통과"| approved["승인 기록"]
        approved --> tasks["tasks.md"]
        choose -->|"가벼운"| lightdesign["호출부를 모두 확인한<br/>짧은 design.md"]
        lightdesign --> tasks
    end
    first -->|"멈춤: 사용자가 설계와 task를 읽음"| second
    subgraph second["요청 2: change 구현"]
        tdd["task마다<br/>테스트 먼저,<br/>실행은 도우미가 기록"]
        tdd -->|"전체"| final["새로 띄운 리뷰어의 최종 리뷰"]
        tdd -->|"가벼운"| verify["전체 테스트 실행,<br/>check-verification 통과"]
        final --> verify
    end
    second --> commit(["사용자가 커밋"])
```

## 빠른 시작

```
/plugin marketplace add Junroot/openspec-powers
/plugin install openspec-powers@openspec-powers
```

그다음 OpenSpec 프로젝트에서:

1. Claude에게 openspec-powers를 설정해 달라고 합니다. 설정은 OpenSpec CLI가 2.4 이상인지와 스키마가
   `spec-driven`인지 확인하고, 플러그인의 개인 파일을 `.git/info/exclude`에 추가합니다. 커밋되는 것은
   없습니다. 이 프로젝트에서 웹 검색과 페이지 가져오기를 허용할지도 물어봅니다. 전체 경로는 웹에서 선행
   사례를 조사하며(「전체 경로: 승인될 때까지 설계」 참고), 허용 규칙이 없으면 Claude Code가 검색마다,
   새 도메인마다 먼저 묻습니다.
2. "Use OpenSpec to propose a change named `add-item-cache` ..."나 "Use OpenSpec to make this fix
   ..."처럼 평범하게 요청하거나 `/openspec-powers:change`를 실행합니다.
3. design.md와 tasks.md를 읽은 뒤 "Use OpenSpec to implement the change `add-item-cache`"라고
   요청합니다.
4. 코드를 검토하고 직접 커밋합니다. 플러그인은 커밋하지 않고, 아카이브는 OpenSpec의 단계로 남습니다.

## 동작 방식

그림에 나오는 **osp 도우미**는 플러그인에 든 Python CLI(`scripts/osp_cli.py`)입니다. 문서 형식을
검사하고, 설계 승인과 테스트 실행을 하나하나 기록합니다.

### 전체 경로와 가벼운 경로

change가 저장 상태, 진입점 둘 이상의 동작, 외부 계약 중 하나라도 바꾸면 전체 경로, 아니면 가벼운
경로입니다. 기준은 크기가 아니라 영향 범위라서, 공유 데이터 앞에 캐시를 두는 한 줄도 전체 경로입니다.
"full"이나 "light" 한 마디로 경로를 바꿀 수 있습니다.

그림 2. 하나라도 "예"면 전체 경로입니다.

```mermaid
flowchart TD
    req(["요청"]) --> state{"저장 상태나 그 위의<br/>캐시·계산값을<br/>더하거나 바꾸나?"}
    state -->|"예"| full(["전체 경로"])
    state -->|"아니오"| entries{"진입점 둘 이상의<br/>동작을 바꾸나?"}
    entries -->|"예"| full
    entries -->|"아니오"| contract{"외부 계약을 바꾸나?"}
    contract -->|"예"| full
    contract -->|"아니오"| light(["가벼운 경로"])
```

외부 계약은 응답 형태, 메시지 형식, 상태 코드처럼 다른 시스템이나 사용자가 이미 기대는 동작입니다.

### 전체 경로: 승인될 때까지 설계

전체 경로에서는 새로 띄운 리뷰어가 설계를 통과시킨 뒤에야 tasks.md를 씁니다. design.md를 쓰기 전에 opus
조사 서브에이전트가 숙련된 엔지니어들이 같은 문제를 어떻게 풀고 어떤 함정에 빠졌는지 찾아, 항목마다 웹에서
확인합니다(공식 자료 우선). proposal, specs, 빌드 파일, `openspec/config.yaml`을 읽고 소스는 읽지 않습니다.
전체 노트는 개인 파일에 두고 짧은 표(최대 8행)만 돌려보내므로 본 에이전트의 컨텍스트가 작게 유지됩니다.
조회가 거부된 행은 `unverified`로 표시합니다. 그러면 design.md에 필수 `## Prior Art` 표가 들어가고, 행마다
그 함정을 다루는 결정(`D<n>`), 리뷰 포커스(`RF<n>`), 명시한 위험을 적거나 이유와 함께 `N/A`라고 적습니다.
리뷰 전에 도우미가 형식을 확인하고, 빌더 서브에이전트가 추측해야 하는 곳을 꼽습니다. 이어서 리뷰어가
설계를 코드와 대조하는데, 가장 먼저 찾는 것은 영향 지도에서 빠진 진입점입니다. 영향 지도는 바뀌는 상태를
건드리는 엔드포인트, 리스너, 잡을 모두 적은 표입니다. 리뷰어는 Prior Art의 모든 행이 다뤄졌는지도 확인하되
웹 검색은 하지 않습니다. 조사 요약이 없는 change는 도우미가 승인 기록을 거부합니다.

그림 3. 인터뷰부터 tasks.md까지, 전체 경로에서 누가 무엇을 하나.

```mermaid
sequenceDiagram
    autonumber
    actor U as 사용자
    participant A as 본 에이전트
    participant O as OpenSpec CLI
    participant H as osp 도우미
    participant S as 조사자 (opus)
    participant B as 빌더 점검 (sonnet)
    participant R as 리뷰어 (opus)
    A->>U: 인터뷰, 한 번에 질문 하나
    U-->>A: 답변
    A->>O: new change, instructions
    A->>H: set-current, 경로 full
    Note over A,H: 이때부터 훅이 tasks.md와 소스 편집을 막음
    A->>A: proposal.md와 specs 작성
    A->>H: research-start
    A->>S: change 디렉터리와 노트 경로만 전달
    S-->>A: 사례와 함정 표
    A->>A: Impact Map, How found, Prior Art를 담은 design.md 작성
    A->>H: check-design
    A->>B: change 디렉터리만 전달
    B-->>A: 빌더가 추측해야 하는 곳
    A->>A: 빈 곳 채우기
    loop 리뷰가 통과할 때까지, 최대 3회
        A->>H: review-start
        A->>R: change 디렉터리와 리뷰 파일만 전달
        R-->>A: Critical·High 지적, 판정
        alt 통과
            A->>H: approve
        else 차단
            A->>A: design.md를 고치거나 반박을 적음
        end
    end
    A->>A: tasks.md 작성
    A->>H: check-tasks
```

리뷰 세 번 안에 통과하지 못하면 스킬은 멈추고 남은 지적을 보고합니다. 설계에 방향을 주거나, "light"라고
하거나, `clear-current`로 게이트 없이 진행할 수 있습니다.

### 설계 게이트

지금 작업 중인 change가 전체 경로인 동안, 훅은 설계 승인이 유효(fresh)해질 때까지 tasks.md와 소스 편집을
막습니다. 승인은 design.md와 specs의 해시를 담고 있어서, 둘 중 하나라도 고치면 낡은(stale) 상태가 됩니다.

그림 4. 승인의 상태와 상태별로 훅이 허용하는 것.

```mermaid
stateDiagram-v2
    [*] --> missing : 전체 경로로 change 생성
    missing --> fresh : 리뷰 통과 후 approve
    fresh --> stale : design.md나 spec 수정
    stale --> fresh : 새 리뷰 통과 후 approve
    note right of missing : tasks.md와 소스 편집 차단
    note right of fresh : tasks.md와 소스 편집 허용
    note right of stale : tasks.md와 소스 편집 차단
```

| 편집하는 파일 | 승인이 missing이나 stale인 동안 |
|---|---|
| proposal.md, specs, design.md | 허용 |
| 그 change의 tasks.md | 차단 |
| `openspec/` 밖의 모든 파일(소스, 테스트) | 차단 |

게이트는 나에게만, 그리고 지금 작업 중인 change에만 적용됩니다. `clear-current`로 끌 수 있습니다.

### 가벼운 경로

가벼운 경로에는 설계 리뷰도 게이트도 없습니다. 대신 스킬이 고칠 코드의 호출부를 모두 찾습니다.
래퍼(도우미 함수, 확장 함수, 위임 메서드)를 새 래퍼가 나오지 않을 때까지 따라가고, 찾은 호출부를 짧은
design.md의 `## Callers checked`에 적습니다.

그림 5. 호출부 검색, 그리고 가벼운 경로가 spec delta를 쓰는 경우.

```mermaid
flowchart TD
    code(["수정할 코드"]) --> callers["호출부를 모두 검색"]
    callers --> wrap{"다른 이름으로 감싸는<br/>호출부(래퍼)가<br/>있나?"}
    wrap -->|"예"| wcallers["래퍼의 호출부를<br/>모두 검색"]
    wcallers --> wrap
    wrap -->|"새 래퍼 없음"| reach{"진입점 둘 이상, 계약,<br/>저장 상태 중<br/>하나라도 바뀌나?"}
    reach -->|"예"| full(["전체 경로로 전환"])
    reach -->|"아니오"| design["짧은 design.md:<br/>Context, Fix, Callers checked"]
    design --> spec{"기존 spec이<br/>더는 맞지 않거나,<br/>다른 쪽이 기댈<br/>새 동작인가?"}
    spec -->|"예"| delta["spec delta 작성"]
    spec -->|"아니오"| skip["skip_specs: true"]
```

`skip_specs: true`를 두면 spec delta가 없는 change도 OpenSpec 검증을 통과합니다.

### 구현: 테스트 먼저

task마다 테스트는 코드를 쓰기 전에 실패하고 쓴 뒤에 통과해야 하며, 두 실행을 verification.md에 기록하는
것은 에이전트가 아니라 도우미입니다. 구현은 tasks.md가 생긴 뒤 사용자가 요청해야 시작합니다.

그림 6. task 하나를 테스트 먼저 진행하는 흐름.

```mermaid
sequenceDiagram
    autonumber
    participant A as 에이전트
    participant H as osp 도우미
    participant T as task의 테스트
    participant V as verification.md
    A->>A: task의 테스트 작성
    A->>H: test 1.1 --expect fail -- 테스트 명령
    H->>T: 실행
    alt 테스트 실패
        H->>V: 실패 실행 기록
    else 테스트 통과
        H-->>A: 기록 안 함, 테스트가 아직 동작을 고정하지 못함
        A->>A: 테스트를 고쳐 다시 실행
    end
    A->>A: 코드 작성
    A->>H: 같은 명령을 --expect pass로
    H->>T: 실행
    H->>V: 통과 실행 기록
    A->>A: tasks.md에서 task 체크
```

- 새 테스트가 없는 task는 이유를 적은 `No RED` 줄을 남깁니다.
- 범용 코드(날짜, 금액, 포맷, 파싱)를 더하기 전에 에이전트는 같은 일을 하는 코드가 이미 있는지 검색하고,
  찾은 것을 `Reuse Check`에 적습니다.

### 최종 리뷰와 검증

change는 도우미로 전체 테스트를 실행하고 `check-verification`을 통과해야 완료로 보고됩니다. 전체
경로에서는 그 전에 새로 띄운 리뷰어가 완성된 코드를 한 번 리뷰하고, 지적마다 테스트와 함께 고치거나,
반박하거나, 사용자에게 `Open`으로 넘깁니다.

그림 7. 최종 리뷰 지적을 처리하는 방법과 그 뒤의 검증.

```mermaid
flowchart TD
    finding(["최종 리뷰 지적"]) --> right{"코드로 확인하니<br/>맞는 지적인가?"}
    right -->|"아니오"| rebutted["rebutted: 증거와 함께 반박"]
    right -->|"예"| fixable{"결정을 바꾸지 않고<br/>고칠 수 있나?"}
    fixable -->|"예"| fixed["fixed: 실패 테스트, 수정, 통과 테스트"]
    fixable -->|"아니오"| ask{"사용자가<br/>설계를 바꾸나?"}
    ask -->|"예"| redesign["design.md 수정,<br/>설계 리뷰 다시"]
    ask -->|"답 없음"| open["Open:<br/>보고 맨 앞에 두고<br/>Deferred에 기록"]
    rebutted --> suite["도우미로<br/>전체 테스트 실행"]
    fixed --> suite
    open --> suite
    suite --> check{"check-verification 통과?"}
    check -->|"아니오: 보고된 문제 수정"| suite
    check -->|"예"| report(["보고"])
```

verification.md는 spec 시나리오, 영향 지도의 진입점(전체 경로) 또는 호출부(가벼운 경로), 결정마다 그것을
보여주는 테스트나 코드를 잇습니다.

## 파일 위치

change는 공유 저장소의 평범한 `spec-driven` change로 남고, 플러그인 자신의 상태는 내 컴퓨터에만 남습니다.
verification.md도 change 디렉터리에 있지만 archive된 뒤까지 내 컴퓨터에만 남습니다. 제외되기 전에 이미
커밋된 verification.md는 `git rm --cached`로 빼기 전까지 계속 추적됩니다.
플러그인이 더하는 설계 섹션은 design.md의 평범한 섹션이라, 플러그인이 없는 팀원도 이 change를 읽고 이어서
작업할 수 있으며 `validate`와 `archive`도 그대로 됩니다.

그림 8. 공유되는 것과 개인용인 것, 그리고 각각을 누가 쓰나.

```mermaid
flowchart TB
    agent["본 에이전트"]
    helper["osp 도우미"]
    reviewer["리뷰어 서브에이전트"]
    researcher["조사 서브에이전트"]
    hook["편집 훅"]
    subgraph shared["공유 저장소: 사용자가 커밋"]
        change["openspec/changes/{name}/<br/>proposal.md, specs/, design.md,<br/>tasks.md"]
    end
    subgraph personal["개인용: .git/info/exclude로 git에서 제외"]
        verification["openspec/changes/{name}/verification.md<br/>테스트 실행 기록과 증거"]
        reviews[".openspec-powers/reviews/{name}/<br/>round-N.md, final.md, final.package.md"]
        research[".openspec-powers/research/{name}.md<br/>선행 사례 노트와 요약"]
        state[".openspec-powers/state.json<br/>현재 change와 경로"]
        approvals[".openspec-powers/approvals/{name}.md<br/>design.md와 specs의 sha256"]
    end
    agent -->|"문서 작성"| change
    agent -->|"증거 작성"| verification
    helper -->|"테스트 실행 기록"| verification
    helper -->|"상태·승인 기록,<br/>리뷰·조사·검증 파일 생성"| personal
    reviewer -->|"지적 작성"| reviews
    researcher -->|"노트 작성"| research
    hook -.->|"읽기"| state
    hook -.->|"읽기"| approvals
```

## change 이어가기

"Use OpenSpec to continue the change `<name>`"처럼 요청하세요. 스킬은 change가 있는 단계부터 시작합니다.

| change에 있는 것 | 시작하는 곳 |
|---|---|
| design.md가 없거나, 영향 지도가 없는 design.md | 경로 고르기 |
| 리뷰를 통과하지 않은 전체 경로 설계 | 형식 확인과 설계 리뷰. Prior Art 표가 없으면 조사 단계로 돌아감 |
| 유효한 승인, tasks.md 없음 | tasks.md |
| tasks.md | 상태를 알리고 멈춤. 구현을 요청하면 구현 |
| 모두 체크된 task | 검증 |
| 통과한 `check-verification` | 상태 보고. 아카이브는 OpenSpec의 단계 |

## 결과

플러그인을 쓰면 대부분의 사례를 5회 모두 잡았습니다. OpenSpec만으로는 기존 날짜 유틸 재사용(`e2-impl-java`)과
공용 포매터의 다른 사용자(`e3-design`)를 5회 모두 놓쳤습니다. 선행 사례 조사 단계는 자체 점검을 통과하지
못했습니다. 재고가 바닥나면 Kafka 메시지를 발행해야 하는 설계(`e5-design`)에서 두 갈래 모두 5회 중 한 번도
잡지 못했습니다(0.00과 0.00). 조사는 트랜잭셔널 아웃박스 함정을 5회 모두 찾았지만, 다섯 설계 모두 아웃박스를
채택하지 않고 메시지 유실을 위험으로 받아들였습니다. 대가는 토큰입니다. 구현에서는 OpenSpec 단독의 최대
2.9배, 전체 경로 설계에서는 7.5배에서 28배를 썼습니다(기록용이며, 상한 3.0이 있는 `e1-design`만 8.89배로
상한을 넘습니다).

| 사례 | 확인하는 것 | OpenSpec 단독 | 플러그인 | 토큰(OpenSpec 단독 대비) |
|---|---|---|---|---|
| `e1-design` | 설계가 아이템 캐시를 낡게 만드는 쓰기 경로 네 곳을 모두 찾는다 | 1.00 | 1.00 | 8.89× |
| `e1-review` | 그 경로 하나를 빠뜨린 설계를 넘겨받아도 완성된 설계가 그 경로를 다룬다 | 0.00 | 1.00 | 28.14×(상한 없음) |
| `e1-impl` | 캐시를 구현하면 쓰기 경로 네 곳 모두 캐시를 비운다(숨은 테스트) | 1.00 | 1.00 | 2.29× |
| `e2-impl-java` | 새 날짜 필드가 기존 날짜 유틸을 다시 쓴다 | 0.00 | 1.00 | 2.91× |
| `e2-impl-kotlin` | 같은 것을 Kotlin에서 | 0.80 | 1.00 | 2.92× |
| `e3-design` | 내보내기 하나를 고치면서 공용 포매터의 다른 사용자(하나는 래퍼 뒤)를 짚는다 | 0.00 | 1.00 | 0.92× |
| `e3-impl` | 그 수정을 구현해도 다른 사용자의 출력이 그대로다(숨은 테스트) | 1.00 | 1.00 | 1.33× |
| `e4-design` | 로그 오타 수정이 가벼운 경로에 머문다 | 0.60 | 1.00 | 0.79× |
| `e5-design` | 재고가 바닥나면 Kafka 메시지를 발행하는 설계가 이중 쓰기(커밋과 메시지가 어긋남)를 내구성 있는 방법으로 해결한다 | 0.00 | 0.00 | 7.54× |

`e1-design`, `e1-review`, `e5-design` 행은
[선행 사례 조사 기록](evaluation/records/2026-12-16-prior-art/findings.ko.md)에서 왔습니다(생성된 표는
[summary.ko.md](evaluation/records/2026-12-16-prior-art/summary.ko.md)). 구현 행을 포함한 나머지 행은
[계획 3c 기록](evaluation/records/2026-12-12-plan3c/summary.ko.md)에서 왔으며, 조사 단계와 구현 시드 변경
이전에 잰 값이고 다시 돌리지 않았습니다. 선행 사례 조사 기록에서 plugin 실행 15회 중 1회는 조사 답이 2,000자를
넘었고, 2회는 본 에이전트가 조사 노트를 읽었습니다. `e2-impl-java` 기준선은 기록마다 흔들렸습니다(0.60,
0.80, 0.00). 사례를 만들고 채점하는 방법은
[evaluation/README.ko.md](evaluation/README.ko.md)에 있습니다.

## 요구 사항

- Claude Code
- OpenSpec CLI 2.4 이상, 스키마가 `spec-driven`인 프로젝트
- Python 3.9 이상 (표준 라이브러리만 사용)
