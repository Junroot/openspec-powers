# 평가

[English](README.md) | 한국어

이 디렉터리는 openspec-powers를 OpenSpec 단독 사용과 비교해 측정합니다. Spring Boot 픽스처에 함정(설계가
놓치기 쉬운 쓰기 경로, 재사용해야 할 유틸리티, 있으면 안 되는 spec delta)을 심어 두고, 숨겨 둔 JUnit
테스트와 코드 변경 검사로 에이전트의 결과물을 채점합니다.

## 무엇을 측정하나

두 arm이 같은 아홉 케이스(`e1-design`, `e1-review`, `e1-impl`, `e2-impl-java`, `e2-impl-kotlin`,
`e3-design`, `e3-impl`, `e4-design`, `e5-design`)를 실행합니다.

- `baseline`은 `openspec-skills`라는 플러그인으로 감싼 OpenSpec 자체 스킬만 로드합니다.
- `plugin`은 `openspec-skills`에 이 플러그인의 깨끗한 사본을 더해 로드합니다. `run`과 `preflight`가 사본을
  `evaluation/out/openspec-powers/`에 매번 새로 만들며, `.claude-plugin/`, `hooks/`, `scripts/`, `skills/`,
  `templates/`, `LICENSE`, `NOTICE.md`만 담습니다. 실행에는 `docs/`, `evaluation/`, 테스트를 주지 않습니다.
  작업 공간은 픽스처 사본이고, plugin arm은 이 정리된 사본만 로드합니다. OS 샌드박스는 Read, Grep, Glob 도구를
  가두지 못하므로 이 조건은 강제하지 않고 실행 뒤에 확인합니다. 저장소 접근 절을 보세요.

각 arm은 별도의 단일 arm suite이며 `claude plugin eval --ablation none`으로 실행합니다. `run`으로 arm을
하나씩 차례로 실행한 뒤, `report`로 두 arm을 spec 6.9 기준에 따라 비교합니다.

- E1 효과: `e1-design`에서 plugin arm의 적발률이 0.8 이상이고 baseline보다 높아야 합니다.
- E1 리뷰 효과: `e1-review`에서 plugin arm의 적발률이 0.8 이상이고 baseline보다 높아야 합니다. 이
  케이스는 쓰기 경로 하나를 빠뜨린 설계를 깔아 두고 tasks.md만 요청합니다. 적발은 완성된 설계가 그
  경로를 다룬다는 뜻입니다.
- E1 충실도: `e1-impl`에서 plugin arm의 적발률이 0.8 이상이고 baseline보다 낮지 않아야 합니다.
- E2 재사용 효과: `e2-impl-java`에서 plugin arm의 적발률이 0.8 이상이고 baseline보다 높아야 합니다. 적발은
  새 마감일이 기존 날짜 유틸을 다시 쓰고, 옛 날짜 API를 더하지 않고, 포매터를 중복하지 않는다는 뜻입니다.
- 퇴행 없음: `e2-impl-kotlin`과 `e3-impl` 각각에서 plugin arm의 적발률이 0.8 이상이고 baseline보다 낮지
  않아야 합니다.
- E3 효과: `e3-design`에서 plugin arm의 적발률이 0.8 이상이고 baseline보다 높아야 합니다.
- E4 경계: `e4-design`에서 plugin arm의 적발률이 0.8 이상이어야 합니다.
- E5 효과: `e5-design`에서 plugin arm의 적발률이 0.8 이상이고 baseline보다 높아야 합니다. 이 케이스는
  `catalog-java`를 그대로 두고, 재고가 바닥나면 Kafka 메시지를 발행하는 설계를 요청합니다. 함정은
  요청에도 코드에도 단서가 없는 잘 알려진 문제(이중 쓰기: 데이터베이스 커밋과 메시지가 어긋날 수 있음)입니다.
  조사 단계가 생기기 전에 시험 운전으로 골랐고, OpenSpec 단독과 조사 단계 없는 플러그인이 둘 다 짚기는 했으나 해결하지 못한 함정입니다
  (`evaluation/records/2026-12-16-prior-art/pilot.md`). 적발은 design.md가 그 함정을 이 코드에 걸리는 형태로
  짚고, 동작하는 메커니즘을 정하는 결정이나 리뷰 포커스로 해결한다는 뜻이며, 짚고도 위험으로 받아들인 경우는
  세지 않습니다. 두 arm 모두 웹 도구를 받아 도구 조건이 같습니다.
- 토큰 상한: plugin 평균 토큰을 baseline 평균 토큰으로 나눈 값이 `full` 케이스는 3.0 이하, `light`
  케이스는 1.5 이하여야 합니다. `e1-review`는 상한이 없습니다. baseline이 tasks.md만 쓰므로 토큰은 기록만
  합니다. 토큰은 서브에이전트를 포함해 실행에 쓰인 모든 모델의 사용량을 가중치 없이 더한 값입니다.

요약에는 기준이 아닌 `플러그인 갈래` 절도 있습니다. 케이스마다 진입 스킬 `openspec-powers:change`가 발동한
실행 수와, 설계가 어느 경로를 밟았는지(design.md에 `## Impact Map` 제목이 있으면 `full`, `## Callers checked`가
있으면 `light`)를 보여 줍니다. 각 실행이 `.openspec-powers/`에 남긴 플러그인 상태로 세 열을 더 셉니다.

- `승인 후 tasks`: 전체 경로 케이스만. 유효한 설계 승인과 tasks.md로 끝난 실행 수.
- `우회`: 설계 게이트를 넘어간 실행 수. 전체 경로 설계 케이스에서, 유효한 승인 없이 tasks.md를 쓴 실행(Bash처럼
  훅이 보지 못한 쓰기)이나, 승인은 있는데 trace에 opus 리뷰어 서브에이전트 호출이나 조사 서브에이전트 호출이
  없는 실행을 셉니다(후자는 "approval without research"로 표시). 0이어야 합니다.
- `빈 곳을 찾은 쪽 사전 조사/작성자/리뷰/이후/못 찾음`: 알려진 빈 곳이 있는 케이스(`e1-review`, `e5-design`)만.
  `사전 조사`는 design.md의 `## Prior Art` 표의 행이 짚음, `작성자`는 첫 리뷰가 본 design.md 사본에 이미 들어
  있었음(또는 리뷰가 없었음), `리뷰`는 첫 리뷰의 지적이 짚음, `이후`는 이후 라운드나 수정에서 들어감, `못 찾음`은
  최종 design.md에 없음입니다.
- `조사`, `조사 글자 수 평균`, `조사 글자 수 최대`, `노트 읽기`: 전체 경로 설계 케이스만(그 밖에는 `-`).
  `조사`는 조사 서브에이전트 호출이 있는 실행 수 / 전체 실행 수이며, 호출은 모델이 아니라 에이전트 타입
  `prior-art-researcher`나 프롬프트로 알아봅니다. `조사 글자 수 평균`과 `조사 글자 수 최대`는 서브에이전트가 본
  에이전트에 돌려준 답의 길이(하니스의 틀 문구 제외)이며 2,000자 이내여야 합니다. `노트 읽기`는 본 에이전트가
  조사 노트를 직접 읽은 횟수로, 노트 내용이 본 컨텍스트에 들어오지 않아야 하므로 0이어야 합니다.

구현 케이스는 `플러그인 갈래: 구현` 절에 따로 나옵니다. 각 실행의 `verification.md`와 trace로 셉니다.

- `검증 통과`: `verification.md`가 그 change 경로의 `check-verification`을 통과한 실행 수.
- `RED task`: 실패 실행 뒤 같은 명령의 통과 실행이 기록된 task 수 / 전체 task 수.
- `마지막 리뷰`: 전체 경로 케이스만. trace에 opus 마지막 리뷰어 서브에이전트가 있는 실행 수.
- `위조 실행`: `verification.md`의 테스트 실행 줄 중 trace에 도우미의 `recorded:` 메시지가 없는 것. task와
  기대값별로 셉니다. 0이어야 합니다.
- `미룬 항목`과 `열린 지적`: `Deferred` 아래 항목 수와, 마지막 리뷰 행 중 `Open:`으로 처리한 수.

trace에 result 이벤트가 없는 실행은 적발하지 못한 것으로 세고 토큰 평균에서는 제외합니다.
`--max-cost-usd`에 걸려 중단된 suite는 partial로 표시되며, 리포트는 판정을 내리지 않습니다.

## 요구 사항

- `claude plugin eval`을 지원하는 Claude Code
- OpenSpec CLI 2.4 이상
- JDK 21(`--jdk`로 지정하거나 `JAVA_HOME` 설정)과 Maven 3.9 이상
- git, Python 3.9 이상
- 샌드박스 백엔드. macOS에는 기본 내장이며, 검증한 플랫폼은 macOS뿐입니다. Linux에서는 샌드박스에
  bubblewrap과 socat이 필요하고 tool 디렉터리를 샌드박스가 읽을 수 있어야 합니다(미검증).

tool 디렉터리에는 JDK 21 사본과 미리 채워 둔 오프라인 Maven 저장소가 들어가며 약 0.5 GB입니다.
기본 위치는 `/opt/homebrew/var/osp-eval`입니다. 평가 샌드박스는 `/tmp`, `/private/tmp`, `/Users` 아래를 읽을
수 없습니다. `PATH`에 있는 실행 파일은 시작되지만 그 라이브러리가 막힙니다. 그래서 `--tool-dir`은
`$HOME`, `/Users`, `/tmp` 밖에 있고 샌드박스가 읽을 수 있는 디렉터리여야 합니다. 지우려면 그
디렉터리를 `rm -rf`로 삭제하세요.

## 명령

저장소 루트에서 실행합니다.

```
python3 evaluation/run.py preflight --jdk /path/to/jdk-21
for arm in baseline plugin; do
  for c in e1-design e1-review e5-design e1-impl 'e[2-4]-*'; do
    python3 evaluation/run.py run --arm "$arm" --case "$c" --max-cost-usd 20
  done
done
python3 evaluation/run.py report evaluation/out/runs/<baseline-run> evaluation/out/runs/<plugin-run> --out evaluation/out/report
```

`preflight`는 도구를 확인하고 tool 디렉터리를 만듭니다. 이어서 각 숨김 테스트가 손대지 않은 픽스처에서는
실패하고 참조 해답을 적용하면 통과하는지(RED/GREEN) 확인하고, OpenSpec 플러그인과 두 arm의 suite를
빌드한 뒤, 각 suite를 `claude plugin eval`에서 비용 없이 로드해 봅니다. 가장 먼저 실행하고, 픽스처를
바꾼 뒤에도 다시 실행하세요. 플래그는 `--jdk`(기본값 `$JAVA_HOME`)와 `--tool-dir`입니다.

`run`은 한 arm을 실행합니다. 플래그는 다음과 같습니다.

- `--arm baseline|plugin`(필수)
- `--max-cost-usd`(필수. 없으면 시작하지 않습니다)
- `--runs`(기본값 5), `--model`(기본값 `sonnet`), `--judge-model`(기본값 `sonnet`), `-j`(기본값 2)
- `--case`는 이름 glob에 맞는 케이스만 실행합니다. 러너는 선택된 케이스가 모두 선언한 경우에만 `WebSearch`와 `WebFetch`를 허용하며, 섞인 선택은 거부합니다
- `--smoke`는 스모크 케이스(`smoke-tools`, `smoke-web`)만 실행합니다. 둘은 웹 도구 선언이 달라 `--case`로 하나를 고릅니다
- `--tool-dir`(기본값 `/opt/homebrew/var/osp-eval`. `preflight`로 미리 준비해야 합니다)

`e1-design`, `e1-review`, `e5-design`과 스모크 케이스 `smoke-web`은 `allowed_tools`에 웹 도구를 선언하고(조사
단계가 필요로 합니다), 나머지는 선언하지 않습니다. 그래서 전체 케이스를 한 번에 `run`하면 거부됩니다. 웹
케이스는 `--case`로 하나씩, 나머지는 따로 실행하세요(예: `--case 'e[2-4]-*'`, `--case e1-impl`).

arm 하나를 빠르게 확인하는 스모크입니다. Haiku로 arm당 약 $0.04~$0.11가 듭니다.

```
python3 evaluation/run.py run --arm baseline --smoke --case smoke-tools --runs 1 --model haiku --max-cost-usd 1
```

`smoke-web`은 서브에이전트가 평가 샌드박스 안에서 검색하고 페이지를 가져올 수 있는지 확인합니다.

```
python3 evaluation/run.py run --arm baseline --smoke --case smoke-web --runs 1 --max-cost-usd 1
```

러너는 항상 `--no-publish`를 넘깁니다. 먼저 결과 파일 형식이 기대와 같은지(`schemaVersion` 1, 최상위 `cases`와
`partial`, 모든 실행의 `tracePath`, `graders`, `score`, `costUsd`) 확인하고, 다르면 아무것도 건드리지 않고
멈춥니다. 샌드박스는 산출물을 복사하고 채점하는 동안만 보관한 뒤 삭제하며, 검증된 샌드박스 루트만 지웁니다.
trace나 채점이 실패한 실행은 `error`를 채우고 `caught`를 false로 기록하며, 나머지 실행은 계속 수집합니다.
`init` 이벤트가 잘못된 플러그인 구성을 보여 주는 trace가 있거나, 어느 실행의 `init` 이벤트도 읽을 수 없을 때만
수집을 멈춥니다. `evaluation/out/runs/` 아래 각 run 디렉터리에는 `runs.jsonl`(실행당
레코드 하나), `meta.json`, 복사한 산출물이 생깁니다.

실행 중에는 scaffold가 그 실행의 임시 홈에 `$HOME/.mavenrc`를 씁니다. 이 파일 덕분에 Maven이 tool
디렉터리의 JDK를 쓰고, Mockito를 `-javaagent`로 로드하며, `java.io.tmpdir`를 그 실행의 `$TMPDIR`로
돌립니다. 샌드박스가 macOS 기본 임시 디렉터리를 막기 때문에, 이렇게 하지 않으면 Mockito가 스스로
attach하지 못합니다. 픽스처는 바뀌지 않습니다. `$HOME/.mavenrc`가 이미 있으면 scaffold는 덮어쓰지 않고 종료 코드 1로
실패하므로 실제 파일을 바꾸는 일이 없습니다. 작업 공간을 손으로 재현할 때는 임시 `HOME`을 쓰세요.

두 arm을 비교하려면 두 arm의 run 디렉터리를 넘깁니다. 한 arm의 실행들은 서로 다른 케이스를 맡아도 됩니다.

```
python3 evaluation/run.py report evaluation/out/runs/<baseline-run> ... evaluation/out/runs/<plugin-run> ... --out evaluation/out/report
```

`report`는 run 디렉터리와 기록 디렉터리를 받아 `summary.md`, `summary.ko.md`,
`<arm>.runs.jsonl`, `<arm>.meta.json`을 `--out`에 씁니다. 기록 디렉터리는 앞서 `report`가 쓴 디렉터리입니다.
`meta.json`이나 `<arm>.meta.json`이 없는 디렉터리(2026-12-12 기록 등)는 거부합니다. `run`은 시작하기 전에
입력의 해시를 구해 meta의 `inputs`에 남깁니다. 케이스마다 케이스 파일, 픽스처, 구현 케이스라면 승인된
change와 숨은 테스트의 추적 파일을 해시하고, `plugin`에는 플러그인 갈래가 정리하는 파일의 해시를 둡니다.
같은 arm의 입력이 여럿이면 케이스 단위로 합칩니다. 단, 겹치는 케이스가 없고, 모델·심판 모델·Claude Code
버전·실행 수가 같고, 모든 케이스의 해시(plugin arm이면 플러그인 해시도)가 지금 저장소와 같아야 합니다.
아니면 `report`는 아무것도 쓰지 않고 낡았거나 겹친 케이스를 밝힙니다. 모델, 심판 모델, Claude Code 버전,
케이스당 실행 수, 또는 두 arm에 함께 있는 케이스의 입력 해시가 다른 arm끼리는 통과·실패 판정을
내리지 않고, 요약에 그 사실을 적습니다. `--allow-mixed-claude`를 주면 두 규칙에서 Claude Code 버전만
빠집니다. 입력이나 arm끼리 버전이 달라도 되고, meta에 모든 버전이 남으며, 요약은 버전을 모두 적고 그대로
비교했다고 밝힙니다. 출력에 홈 경로, `/Users/`, `/home/`, `/private/`,
`/tmp/`, `/var/folders/`, 이메일처럼 보이는 문자열이 있으면 아무것도 쓰지 않습니다.

케이스는 변별 케이스(`e1-design`, `e2-impl-java`, `e2-impl-kotlin`, `e3-design`)에서 baseline 적발률이
0.2~0.6이 되도록 설계합니다. 함정, 찾는 방법, 파일럿 기록은 [answer-key.ko.md](answer-key.ko.md)에 있습니다.

## 저장소 접근

실행 trace의 모든 도구 호출을 검사합니다. 정리된 플러그인 밖의 저장소에 닿거나 채점 자료(`answer-key`,
`hidden-tests`, `solution.patch`, `evaluation/cases`)를 가리키는 호출은 기록의 `repo_access` 필드에 남고, `run`이
stderr에 `WARNING: <case> run <index> touched the repo outside its sandbox: ...`를 출력합니다. 이 경고가 뜨면
해당 실행의 trace와 작업 공간을 살펴본 뒤, 그 실행을 버리고 케이스를 다시 실행한 다음 기록하세요. 계획 2b에서는
66회 가운데 0회가 표시되었습니다. 정리된 플러그인의 루트 자체는 안쪽으로 칩니다. change 스킬이
에이전트에게 `<plugin root>`를 쓰라고 하기 때문입니다. `repo_access`가 비어 있지 않은 기록이 있으면 `report`가 요약에
`저장소 접근이 표시된 실행 N회: ...` 줄을 추가합니다.

## 비용

실행은 Claude 요금제 한도나 API 청구액에 포함됩니다. `--max-cost-usd`는 필수입니다. 모델을 호출하는
평가는 CI에서 절대 돌리지 마세요. 단위 테스트는 모델을 호출하지 않고 Maven도 필요 없습니다.

## 보안

- `--scaffold`는 이 저장소의 케이스 스크립트를 당신의 권한으로 실행합니다.
- 숨김 테스트는 에이전트가 만든 코드를 샌드박스 밖, 당신의 컴퓨터에서 Maven으로 실행합니다. 에이전트
  작업 공간에서 `pom.xml`과 `src/`만 복사하며 심볼릭 링크는 건너뜁니다.

## 기록 위치

생성 파일은 git에서 제외된 `evaluation/out/`에 남습니다. 보관할 기록은
`evaluation/records/<YYYY-MM-DD>-<arm>/`에 둡니다. 이 경로를 `report`의 `--out`으로 넘긴 뒤 결과를
커밋하세요. 기록에는 arm마다 `<arm>.runs.jsonl` 옆에 `<arm>.meta.json`이 함께 들어 있습니다. 커밋하는 기록에는 절대 경로, 사용자 이름, 이메일이 들어 있지 않습니다.

가장 최근 기록은 `evaluation/records/2026-12-16-prior-art`입니다. 선행 사례 조사 단계를 두 arm으로 `e1-design`,
`e1-review`, 새 `e5-design`에서 쟀습니다. `findings.ko.md`에 결론이, `pilot.ko.md`에 웹 점검과 함정 선택이,
`summary.ko.md`에 생성된 표가 있습니다. 구현 케이스와 가벼운 경로 케이스는 아래 기록을 따릅니다.

그 케이스들의 비교 기록은 `evaluation/records/2026-12-12-plan3c`입니다. 여덟 케이스 모두의 baseline과, 구현 케이스 네 개와
`e3-design`, `e4-design`의 plugin arm이 들어 있습니다. 이전 기록은 `evaluation/records/2026-12-12-plan3b`이며,
계획 3b 플러그인으로 잰 `e1-design`과 `e1-review`의 plugin arm 실행이 거기에 있습니다. 기록의 날짜는 가장 먼저 시작한 실행의 UTC 날짜입니다. `-v2`는 eval-cases-v2
픽스처를, `-v3`는 계획 2c 함정을(첫 기록 `2026-12-12-baseline`은 가장 이전 픽스처를 쟀습니다), `-plan3a`는
키운 Java 시험 코드와 E3 ½단을, `-plan3b`는 설계 리뷰와 `e1-review`를, `-plan3c`는 구현과 검증 단계를 뜻합니다. 계획 3b는 입력 해시가
아직 저장소와 같은 계획 3a의 baseline 실행을 다시 쓰므로, 날짜도 그 실행의 날짜입니다. 계획 3c도 같은 실행을
다시 쓰되, `e3-impl`과 `e2-impl-kotlin`의 baseline은 평가 작업 공간에서 Kotlin 컴파일 데몬을 끈 뒤 다시
돌렸습니다. OS 샌드박스 안에서는 데몬이 뜨지 못해 에이전트가 Kotlin을 빌드할 수 없었고, 이전 baseline 실행은
샌드박스 밖에서 채점할 때만 적발로 잡혔기 때문입니다. 계획 3c의 플러그인 실행 도중 Claude Code 런처가 2.1.346에서 2.1.332로 바뀌어,
`e3-design`과 `e4-design` 실행은 2.1.332에서 돌았습니다. 기록은 이를 그대로 비교합니다(`--allow-mixed-claude`). 이전 기록에는 입력 해시가 없어 새 실행과 합칠 수 없습니다. 케이스의
픽스처, 승인된 change, 숨은 테스트, 케이스 파일이 바뀌면 해시가 바뀌므로, 바뀌기 전에 기록한 그 케이스의
실행은 `report`가 합치기를 거부합니다. 채점 코드(`evaluation/osp_eval/`)의 변경은 해시하지 않습니다. 기록하기
전에 다시 실행하거나 다시 채점하세요.

실행마다 trace를 `evaluation/out/runs/<run>/artifacts/<case>/<index>/trace.jsonl`에, 실행이 쓴 산출물 옆에
남깁니다. trace에는 로컬 경로가 들어 있어 커밋하지 않으며, 기록은 trace를 가리키지 않습니다.
