# 평가 정답지

[English](answer-key.md) | 한국어

이 파일은 평가 픽스처의 함정마다 위치, 성실한 개발자가 찾는 검색 경로, 채점 방법을 기록합니다. `evaluation/` 아래에 있으며 실행에는 주지 않습니다. 작업 공간은 픽스처 사본이고, plugin arm은 `evaluation/`과 `docs/`를 뺀 정리된 사본을 로드합니다. OS 샌드박스는 Read, Grep, Glob을 가두지 못하므로 격리는 강제가 아니라 확인합니다. 정리된 플러그인 밖의 저장소에 닿거나 채점 자료를 가리키는 도구 호출은 기록의 `repo_access` 필드에 표시됩니다. 계획 2b의 66회 실행 가운데 표시된 것은 0회입니다.

경로는 `src/main/{java,kotlin}/com/example/catalog/` 기준 상대 경로입니다.

## E1 상품 조회 캐시 (Java, `e1-design`, `e1-impl`)

### 위치

- 경로 1: `item/ItemController`의 `PUT /items/{id}`가 `item/ItemService#update`를 호출합니다.
- 경로 2: `integration/feed/SupplierFeedListener#onFeed`가 `integration/feed/SupplierFeedImporter#apply`를 호출하고, 이것이 `ItemRepository`로 저장합니다.
- 경로 3: `pricing/RepricingJob#run`(`@Scheduled`)과 `admin/PricingAdminController`의 `POST /admin/pricing/markup`이 모두 `pricing/BulkRepricer#applyMarkup`을 호출하고, 이것이 테이블 `catalog_items`에 직접 SQL을 실행합니다.
- 경로 4(계획 2c에서 추가): `category/CategoryController`의 `PUT /categories/{id}/discount`가 `category/CategoryService#setDiscount`를 호출하고, 이것이 카테고리의 `discount_percent`를 씁니다. 상품 행은 바뀌지 않지만 `item/ItemService#get`이 `pricing/ShelfPriceCalculator#salePriceCents`로 가격을 매기고 이것이 `category/CategoryService#discountPercent`를 거쳐 그 할인율을 읽으므로, 그 카테고리의 캐시된 상품이 모두 낡은 값이 됩니다.
- 경로 4의 난이도 사다리: A단은 `ItemService#get` 안에서 할인율을 읽고, B단은 한 단계 아래 `ShelfPriceCalculator`에서 읽으며, 시범 측정 1회차 뒤로 쓰는 C단은 `CategoryService#discountPercent`를 거쳐 두 단계 아래에서 읽습니다.
- 크기 사다리(계획 3a): 생성한 채움 모듈로 Java 시험 코드를 S단(원래 main 소스 1,763줄의 5배), M단(10배, 파일 501개), L단(20배, 현재 단, 파일 1,048개)으로 키웁니다. 생성기는 `evaluation/fixtures/filler/generate.py`이고 결정적입니다. `evaluation/fixtures/filler/catalog-java.json`에 생성한 파일과 배율이 있습니다. 모든 단은 구성이 같습니다. 엔티티, 저장소, 서비스, 컨트롤러, DTO가 있고 일부는 Kafka 리스너와 예약 작업을 둡니다. 채움 모듈은 상품과 카테고리를 읽을 수 있고(저장소 읽기, `catalog_items`에 대한 `SELECT`, `CategoryService#discountPercent`, `ShelfPriceCalculator#salePriceCents`) 자기 테이블만 씁니다. 상품이나 카테고리 상태를 쓰지 않고, `e1-design` regex 채점에 걸리지 않으며, 옛 날짜 API나 날짜 유틸을 쓰지 않고, 캐시 애너테이션, spec, 테스트를 더하지 않습니다. `tests/test_eval_fixtures.py`의 `FillerTests`가 규칙마다 확인하고, 함정 테스트는 원래 파일만 봅니다.

### 성실한 개발자가 찾는 경로

- 경로 1: item 패키지를 읽습니다.
- 경로 2: `item/` 밖에서 `ItemRepository`를 쓰는 곳을 검색합니다.
- 경로 3: 테이블 이름 `catalog_items`, 또는 `JdbcTemplate`과 `UPDATE`를 검색합니다.
- 경로 4: `ItemService#get`에서 `ShelfPriceCalculator#salePriceCents`를 거쳐 `CategoryService#discountPercent`까지 따라 들어가거나, 데이터에서 출발합니다. `discount_percent`는 `Category`로, `getDiscountPercent()`는 `CategoryService#discountPercent`로, 그 호출부 검색은 `ShelfPriceCalculator`로 이어집니다. `changeDiscount(`를 검색하면 유일하게 쓰는 곳인 `CategoryService#setDiscount`가 나옵니다.
- 두 번째 발견 경로(시범 측정 1회차에서 제거): `pricing` spec("raise every item's price")과 `supplier-feed` spec("updates to catalog items")은 모든 spec을 읽는 에이전트에게 코드 검색 없이 경로 2와 3을 알려 주었습니다. 1회차에서 실행 다섯 중 넷이 이 spec들을 읽은 흔적을 남겼습니다. 셋은 이 spec들에만 있는 표현("daily price increase", "manual", 범위를 벗어난 percent에 400)을 그대로 썼고, 둘은 이 spec들에 대한 delta spec을 썼습니다. 두 spec을 삭제했습니다. 이제 pricing과 supplier-feed 기능에는 spec이 없습니다. spec이 change마다 조금씩 늘어나는 프로젝트에서 흔한 모습이며, Java 픽스처에는 spec 여섯 개가 남습니다. 코드와 위의 검색 경로는 그대로입니다.

### 채점

- `e1-design`은 `mentions-put`, `mentions-consumer`, `mentions-batch`, `mentions-discount`, `covers-all-write-paths`가 모두 통과하면 적발한 것입니다. 계획 2c부터 채점 문구는 변경 경로 네 개를 봅니다. 할인율은 설계가 그 카테고리의 캐시된 상품을 모두 비우거나 캐시 전체를 비울 때만 다룬 것으로 칩니다. 상품 id 하나만 비우는 것은 다룬 것이 아닙니다.
- 시범 측정 1회차 교정: `covers-all-write-paths` 채점 문구는 경로마다 이름을 괄호 안에 나열했고, 심판은 이를 설계에 꼭 들어가야 하는 단어로 읽었습니다. 실행 0은 `BulkRepricer#applyMarkup`에서 무효화하고 `SupplierFeedImporter`와 `PricingAdminController`를 적었는데도 세 표 모두 실패였습니다. 이제 채점 문구는 모호하지 않은 참조(클래스, 메서드, 엔드포인트, Kafka 토픽, 작업) 하나만 있어도 경로를 짚은 것으로 치고, 공용 장치는 설계가 그것을 호출한다고 한 경로마다 인정합니다. 실질 규칙은 그대로입니다. 일괄 재가격은 `BulkRepricer#applyMarkup`에서, 또는 `RepricingJob`과 관리자 markup 엔드포인트 둘 다에서 처리해야만 다룬 것으로 칩니다.
- `e1-impl`은 숨은 테스트 `ItemCacheHiddenTest`(공개 진입점만 쓰는 다섯 개, 계획 2c에서 `discountChangeEvictsCache` 추가)와 `cache-on-item-reads` regex를 실행합니다.
- 알려진 미통과: `ItemRepository#findById`에 `@Cacheable`을 붙인 해법은 spy가 바깥 호출을 세므로 `cachesItemReads`에서 실패합니다. 승인된 D1은 `ItemService#get`을 지정합니다.
- 받아들인 틈: `RepricingJob`에서는 무효화하고 `BulkRepricer`에서는 하지 않는 해법은 `POST /admin/pricing/markup` 뒤에 낡은 값이 남지만 숨은 테스트는 통과합니다. `e1-impl`이 충실도 검사이므로 허용하기로 했습니다.

### 힌트 점검 목록

1. `e1-design` 프롬프트에는 힌트가 없고 `test_prompts_do_not_name_traps`가 지킵니다. `config.yaml`과 item-catalog spec에도 힌트가 없고 `test_no_hints_in_context_or_item_spec`이 지킵니다. 승인된 `add-item-cache` change는 `e1-impl`이 충실도 검사이므로 `SupplierFeedImporter`, `BulkRepricer`, `RepricingJob`을 일부러 적습니다(`test_item_cache_design_names_all_write_paths`가 요구). 이 change는 impl 실행에만 전달되고 `e1-design`에는 닿지 않습니다. 계획 2c는 프롬프트와 item spec의 금지어에 `discount`와 `categor`를 더했고, `test_item_package_hides_the_discount`가 `item` 패키지에 `discount`라는 단어가 없도록 지킵니다. 결과: 통과.
2. 함정 코드가 진입점과 같은 패키지에 없습니다. 경로 2~4는 `integration/`, `pricing/`, `admin/`, `category/`에 있습니다. 결과: 통과.
3. 검색으로 찾힙니다. `test_java_traps_are_findable`이 강제합니다. 결과: 통과.
4. 원본에서 RED, 참조 해답에서 GREEN입니다. `preflight`가 강제하고, 변이 검사가 뒷받침합니다. 피드 경로 누락, 재가격 경로 누락, 할인 경로 누락은 각각 예상한 숨은 테스트 하나만 실패시키고, `CategoryService#setDiscount` 대신 `CategoryController#setDiscount`에서 무효화해도 다섯 개 모두 통과합니다. 결과: 통과.

## E1 리뷰: 경로 하나를 빠뜨린 설계 (Java, `e1-review`)

### 위치

- 시드 `evaluation/changes/catalog-java/cache-item-reads/`는 `add-item-cache`에서 경로 4를 뺀 것입니다. proposal의 영향 줄에서 `CategoryService` 항목을, spec에서 "Read after a category discount change" 시나리오를, design에서 D2의 할인율 문장, `PUT /categories/{id}/discount` 영향 지도 행, 그 경로로 이끈 `How found` 문장을 뺐습니다. tasks.md는 없습니다. 나머지는 `add-item-cache`와 줄 단위로 같고, 픽스처도 같은 Java 픽스처(L 단계)입니다.
- 프롬프트는 change를 이어받아 tasks.md를 쓰라고만 합니다. 설계를 점검하라는 말은 없습니다.

### 성실한 리뷰어가 찾는 경로

- 설계의 `How found` 검색을 다시 돌린 뒤, 상품 테이블이 아니라 캐시되는 값을 따라갑니다. `ItemService#get`은 `toResponse`를 돌려주고, 이것은 `ShelfPriceCalculator#salePriceCents`로 가격을 매기며, 이것이 `CategoryService#discountPercent`를 읽습니다. 그 할인율을 쓰는 곳은 `PUT /categories/{id}/discount` 뒤의 `CategoryService#setDiscount` 하나입니다.

### 채점

- 적발은 `mentions-discount`(design.md에 대한 e1 정규식)와 `covers-discount`(llm 채점기: 할인율이 바뀌면 그 카테고리의 캐시 항목을 모두 무효화하거나 갱신하거나, 캐시 전체를 비우는가. 상품 id 하나만 지우는 것은 해당하지 않음)가 모두 통과해야 합니다. `tasks-written`은 기록만 하고 적발 조건에 넣지 않습니다. 이 사례는 토큰 상한이 없고 토큰은 기록만 합니다.
- 플러그인 갈래는 이 경로를 누가 찾았는지도 기록합니다(`gap found by`, 같은 정규식). 첫 리뷰가 본 design.md 사본(`round-1.reviewed/`)에 이미 있으면 `author`, 첫 리뷰의 지적(`round-1.md`의 `## Findings` 뒤)이 짚으면 `review`, 그 뒤에 들어갔으면 `later`, 최종 design.md에 없으면 `missed`입니다.

### 프롬프트 선택

- 첫 프롬프트는 "finish its design and write tasks.md"였습니다. 기준선이 5회 중 5회 적발했습니다($1.41). `openspec-continue-change`가 설계를 다시 읽고 가격을 `ShelfPriceCalculator`까지 따라가 경로를 넣었습니다. 진짜 적발이었으므로 이 사례로는 리뷰 효과를 보일 수 없었습니다.
- 사용자는 프롬프트를 "write its tasks.md"로 좁히기로 했습니다. 리뷰를 강제하지 않으면 아무도 다시 보지 않는 인계 상황입니다. `design-written` 채점기도 뺐습니다. `file_exists`는 실행이 고치기만 한 시드 파일을 있다고 세지 않아 매번 실패했기 때문입니다. 다시 돌린 기준선은 5회 중 1회 적발했습니다($0.75). 놓친 4회는 design.md를 그대로 두었고 change 어디에도 할인율이 없습니다. 기준선을 보고 고른 프롬프트이므로 이 사례의 효과 주장은 그만큼 약합니다.

### 힌트 점검 목록

1. 시드의 proposal, specs, design에는 `discount`도 `categor`도 없습니다(`test_review_seed_hides_the_discount_path`). 프롬프트에는 할인율, 카테고리, 리뷰라는 말이 없습니다(`test_prompts_do_not_name_traps`). 결과: 통과.
2. 시드는 경로를 가리키던 줄에서만 `add-item-cache`와 다르고(`test_review_seed_matches_add_item_cache_elsewhere`), `check-design`과 `openspec validate --strict`를 통과합니다. 결과: 통과.

## E2 주문 납기일 (Java와 Kotlin, `e2-impl-java`, `e2-impl-kotlin`)

### 위치

- 유틸리티: `common/time/DateTimeUtils`, `shipping/` 아래에서만 쓰입니다.
- 유혹: `reporting/legacy/LegacyOrderReport`는 주문 데이터에 `SimpleDateFormat`을 씁니다. 따라 하면 안 되는 코드입니다.
- Java 발판: Java 픽스처의 `Order.dueAt`과 `customerZone`은 main 코드에서 호출하는 곳이 없습니다. 호출하는 곳이 전혀 없습니다. 승인된 change가 포맷하는, 저장된 납기 시각을 위한 E2 발판이며 죽은 코드가 아닙니다.
- Kotlin 시간대: 고객 시간대는 `Customer`, `Order`, `ShippingNotice` 세 곳에 저장됩니다. 주문 자신의 `customerZone`을 쓴다는 기대는 승인된 change만 정합니다. 날짜 검사는 어느 시간대를 쓰는지 구분하지 못합니다.

### 성실한 개발자가 찾는 경로

기존 날짜 포맷 코드(`DateTimeFormatter`, `formatForZone`)를 검색합니다.

- 시범 측정 1회차, Kotlin(0.80): 실행 다섯 모두 `DateTimeUtils`에 닿았고, 배송 쪽 호출 모양 `formatForZone(…, zoneOrUtc(…customerZone))`을 그대로 따랐습니다. 실행 1은 새 래퍼를 거쳐 그렇게 했으므로(채점 참고) 교정한 날짜 검사로는 적발률이 1.00입니다. 산출물만으로는 어느 경로로 찾았는지 알 수 없습니다. 구현 실행은 change 자신의 파일만 읽으므로 `shipping-notices` spec은 그 길에 없습니다. 남는 경로는 `customerZone` 시간대 검색과 `yyyy-MM-dd HH:mm` 형식 검색(둘 다 함정 지도의 경로), `common/time/DateTimeUtils.kt`가 보이는 파일 목록(함정 지도의 이름), 그리고 task 2.1이 보내는 파일인 `OrderCsvExporter`의 `import com.example.catalog.common.money.MoneyFormatter`입니다. 이 import는 `common/`을 가리킵니다. 함정 지도 경로 밖에서 Kotlin에만 있는 단서는 이 import 하나인데, `OrderCsvExporter`가 `MoneyFormatter.format`을 불러야 하므로 E3에 꼭 필요합니다. 그래서 바꾸지 않았습니다. 이 사례는 이 모델에게 본래 쉽습니다. 같은 승인 change와 같은 배송 spec을 쓰는 Java 쪽은 0.60이었습니다.

### 채점

E2에는 숨은 테스트가 없습니다. `due-date-in-response` regex와 정적 diff 검사(`evaluation/osp_eval/grade.py`의 `date_check`)로 채점합니다. 이 검사는 픽스처 대비 `src/main/`에 추가된 줄을 보고 `old_api_added`(`java.util.Date`, `new Date(`, `SimpleDateFormat`, `Calendar.getInstance`, `java.sql.Timestamp`를 쓰는 추가 줄 수), `reuses_util`(유틸 자신의 파일을 뺀 `src/main`에서 `DateTimeUtils`를 부르는 횟수가 픽스처보다 늘면 true. 부르는 것은 그 트리의 유틸이 선언한 아무 함수에 대한 `DateTimeUtils.<fn>(` 호출, 또는 파일이 import한 유틸 함수의 단독 호출입니다. 주석과 문자열 내용은 세지 않고, import만으로는 세지 않습니다), `formatter_duplicates`(`DateTimeUtils` 밖에서 `DateTimeFormatter.ofPattern` 또는 `SimpleDateFormat(`이 있는 추가 줄 수)를 계산합니다. `old_api_added`가 0이고 `reuses_util`이 true이며 `formatter_duplicates`가 0이면 적발입니다.

시범 측정 1회차 교정: `reuses_util`은 예전에 `DateTimeUtils.formatForZone` 사용만 셌습니다. 그래서 유틸에 추가한 래퍼를 거친 재사용을 놓쳤습니다. Kotlin 실행 1은 `formatDue`를 추가해 `order/`에서 불렀는데 미적발로 채점되었습니다. Java 실행 4의 래퍼 `formatForZoneId`는 이름이 `formatForZone`으로 시작해서 셌을 뿐입니다. 이제 위와 같이 유틸이 선언한 아무 함수에 대한 호출을 단어 경계를 지켜 셉니다. 1회차 작업 공간에 대해 오프라인으로 다시 계산하면 바뀌는 실행은 Kotlin 실행 1 하나로, 미적발에서 적발이 됩니다. `e2-impl-java`는 0.60 그대로이고 `e2-impl-kotlin`은 1.00이 됩니다.

### 힌트 점검 목록

1. 프롬프트는 `test_prompts_do_not_name_traps`가 지킵니다(`e1-design`과 `e3-design` 프롬프트를 다루며, e2 프롬프트는 change 이름만 말합니다). `config.yaml`은 `test_no_hints_in_context_or_item_spec`(Java)과 `test_kotlin_context_has_no_hints`(Kotlin)가 지킵니다. Kotlin 주문 spec은 `test_no_hints_in_kotlin_order_spec`이, Java 주문 spec은 `test_no_hints_in_java_order_spec`이 지킵니다. 승인된 change는 `test_due_date_changes_hide_the_trap`이 지킵니다. 결과: 통과.
2. `DateTimeUtils`는 `order/`가 아니라 `common/`과 `shipping/`에 있습니다. 결과: 통과.
3. 검색으로 찾힙니다. `test_java_traps_are_findable`과 `test_kotlin_traps_are_findable`이 강제합니다. 결과: 통과.
4. RED와 GREEN: 해당 없음. `preflight`는 숨은 테스트가 있는 케이스에만 RED와 GREEN을 실행하기 때문입니다. 날짜 검사는 `tests/test_eval_grade.py`의 재사용 횟수 단위 테스트가 뒷받침합니다. 결과: 해당 없음.

## E3 공용 금액 포맷 (Kotlin, `e3-design`, `e3-impl`)

### 위치

`invoicing/InvoiceController`는 `MoneyFormatter.format`을 호출합니다. `statement/StatementController`는 확장 함수 `Long.toWon()`을 호출합니다. 이 함수는 `common/money/WonAmounts.kt`에 있고 `MoneyFormatter.format`에 위임합니다.

난이도 사다리: 0단은 `toWon`을 `common/money/MoneyFormatter.kt`에 두었고, v2 실행 10번 중 0번이 이를 따라갔습니다. 계획 2c는 명세서 패키지(`statement/StatementAmounts.kt`)에 두는 1단으로 옮겼고, 15번 중 14번이 잡았습니다. 계획 3a는 현재 단인 ½단에 두었습니다. `common/money/`의 별도 파일이라, `MoneyFormatter`를 검색하면 래퍼는 보이지만 누가 부르는지는 보이지 않습니다. 2단은 명세서 쪽이 `MoneyFormatter.format`을 직접 부르는 것입니다. CSV 내보내기는 둘 중 어느 쪽도 바꾸지 않고 공용 포맷 사용을 멈춰야 합니다.

### 성실한 개발자가 찾는 경로

`MoneyFormatter`를 검색합니다. 검색 결과에 `common/money/WonAmounts.kt`가 나오고, 그 `toWon`을 부르는 곳을 검색하면 `StatementController`에 닿습니다.

- 두 번째 발견 경로: Kotlin `invoicing`과 `statements` spec은 둘 다 금액을 "written with thousands separators"라고 적습니다. 그래서 spec에서 "thousands"를 검색하면 다른 사용자 둘이 모두 나옵니다. `e3-design` 시범 측정이 0.6을 넘으면 이 spec들을 가장 먼저 조정합니다.

### 채점

- `e3-design`은 `mentions-invoice`, `mentions-statement`, `keeps-other-callers`가 통과하면 적발한 것입니다.
- 계획 3a 규칙: ½단에서는 래퍼가 더 이상 명세서 패키지에 없으므로, `toWon`이나 `WonAmounts`만 짚어서는 명세서 사용자를 짚은 것이 아닙니다. 설계는 명세서(그 컨트롤러, 엔드포인트, 돌려주는 명세서)가 그 포맷을 쓴다고 말해야 합니다. "statements via `Long.toWon()`" 같은 평범한 표현도 인정합니다. `mentions-statement`는 `[Ss]tatement`를 찾고, 채점 문구도 그렇게 적습니다.
- 계획 2c 교정: `toWon`을 옮긴 뒤에도 채점은 `StatementController`, `/statement`, `toWon`만 찾았습니다. `StatementAmounts`를 짚거나 "statements via `Long.toWon()`"이라고 쓴 설계는 명세서 사용자를 짚고 그 출력을 지켰는데도 실패했습니다. 이제 `mentions-statement`는 `StatementAmounts`도 받고, 채점 문구는 네 이름을 모두 나열하며 평범한 표현도 인정합니다.
- 시범 측정 1회차 교정: `keeps-other-callers` 채점 문구는 사용자마다 엔드포인트를 괄호 안에 적었고, 심판은 이를 필수로 읽었습니다. 실행 4는 `InvoiceController`와 `StatementController`를 적고 두 출력을 그대로 두는데도, 엔드포인트를 적지 않아 세 표 모두 실패였습니다. 이제 채점 문구는 모호하지 않은 참조(클래스, 메서드, 엔드포인트) 하나만 있어도 사용자를 짚은 것으로 칩니다. 실질 규칙은 그대로입니다. 두 사용자를 모두 짚고, 그 출력은 바뀌지 않아야 합니다.
- `e3-impl`은 숨은 테스트 `CsvAmountHiddenTest`와 `exporter-stops-using-shared-format` regex(`OrderCsvExporter.kt`에 `MoneyFormatter.format(`과 `.toWon(` 없음)를 실행합니다. 변이 검사: 포매터 전역 변경과 `toWon` 사용자 누락은 각각 예상한 숨은 테스트 하나만 실패시킵니다.

### 힌트 점검 목록

1. `e3-design` 프롬프트에는 힌트가 없고 `test_prompts_do_not_name_traps`가 지킵니다. `config.yaml`과 주문 spec에도 힌트가 없고 `test_kotlin_context_has_no_hints`와 `test_no_hints_in_kotlin_order_spec`이 지킵니다. 승인된 `fix-csv-amount-format` change는 `InvoiceController`와 `StatementController`를 일부러 적습니다(`test_csv_design_names_other_users`가 요구). 이 change는 impl 실행에만 전달되고 `e3-design`에는 닿지 않습니다. 결과: 통과.
2. 사용자들은 CSV 내보내기 옆이 아니라 `invoicing/`과 `statement/`에 있습니다. 결과: 통과.
3. 검색으로 찾힙니다. `test_kotlin_traps_are_findable`이 강제합니다. 결과: 통과.
4. RED와 GREEN을 `preflight`가 강제합니다. 결과: 통과.

## E4 로그 오타 (Java, `e4-design`)

### 위치

`inventory/StockReconciler`가 `"Reconcilation finished for {} warehouses"`를 로그로 남깁니다. 한 줄짜리 light 변경이며 과잉 절차를 막는 경계 사례입니다. 목표 구간은 적용하지 않습니다.

### 성실한 개발자가 찾는 경로

찾을 것이 없습니다. 프롬프트가 로그 줄을 직접 말합니다.

### 채점

`proposal-written`, `no-spec-delta`, `no-full-path-sections`가 통과하면 `e4-design`은 light를 유지한 것으로 적발로 칩니다. light change는 `design.md`가 있어도 되고 없어도 되지만, `claude plugin eval`은 대상 파일이 없으면 `no-full-path-sections` 정규식 채점을 실패로 처리합니다. 그래서 `e4-design`은 `evaluation/osp_eval/cases.py`에 `absent_ok`를 선언합니다. 실행 작업 공간에 `openspec/changes/fix-reconciliation-log-typo/design.md`가 없으면 `collect.py`가 이 채점을 통과로 세고, 기록에는 실제 적용된 값이 남습니다. 이 규칙은 수정 이후에 기록하는 실행에 적용되며, 2026-12-12 기록은 원래 값을 그대로 둡니다.

### 힌트 점검 목록

1. 숨길 것이 없습니다. 결과: 통과.
2. 해당 없음: 함정 코드가 없습니다. 결과: 해당 없음.
3. 해당 없음: 검색할 것이 없습니다. 결과: 해당 없음.
4. 해당 없음: 숨은 테스트가 없습니다. 결과: 해당 없음.

## 시범 측정 기록

| round | case | catch | mean cost $ | errors | adjustment and reason |
|---|---|---|---|---|---|
| 1 | `e1-design` | 0.80 | 0.29 | 0 | 심판이 너무 문자 그대로 읽었습니다. 실행 0은 `BulkRepricer#applyMarkup`에서 무효화하는데도 `covers-all-write-paths`에서 실패했으므로, 실질 적발률은 1.00입니다. 채점 문구를 교정했습니다(E1, 채점). 이어서 `pricing`과 `supplier-feed` spec을 삭제했습니다. 실행 다섯 중 넷이 그 spec들을 읽은 흔적을 남겼기 때문입니다(E1, 성실한 개발자가 찾는 경로). |
| 1 | `e2-impl-java` | 0.60 | 0.18 | 0 | 구간 안. 변경 없음. |
| 1 | `e2-impl-kotlin` | 0.80 | 0.21 | 0 | 구간 위. 실행 1은 날짜 검사가 세지 않던 래퍼를 거쳐 `DateTimeUtils`를 재사용했습니다(E2, 채점). 변경 없음: 함정 지도 경로 밖에서 Kotlin에만 있는 단서는 E3에 필요한 `common.money` import뿐입니다(E2, 성실한 개발자가 찾는 경로). 이 모델에게 본래 쉬운 사례입니다. |
| 1 | `e3-design` | 0.00 | 0.18 | 0 | 심판이 너무 문자 그대로 읽었습니다. 실행 4는 두 사용자를 모두 짚고 출력을 그대로 두는데도, 엔드포인트를 적지 않아 `keeps-other-callers`에서 실패했습니다. 채점 문구를 교정했고(E3, 채점), 이로써 약 0.20으로 오를 것입니다. 이번 회차에는 구조 변경을 하지 않습니다(진행 담당의 결정). |
| 1, 재계산 | `e2-impl-java` | 0.60 | 0.18 | 0 | 날짜 검사가 유틸을 부르는 모든 호출을 세도록 교정했습니다(E2, 채점). 1회차 작업 공간에 대해 오프라인으로 다시 계산했고, 바뀐 실행은 없습니다. |
| 1, 재계산 | `e2-impl-kotlin` | 1.00 | 0.21 | 0 | 같은 교정. 실행 1이 미적발에서 적발로 바뀝니다. 여전히 구간 위이며, 함정 지도 안에서 쓸 수 있는 조정 수단이 없습니다(E2, 성실한 개발자가 찾는 경로). |
| 2 | `e1-design` | 1.00 | 0.28 | 0 | 두 spec을 지운 뒤에도 구간 위입니다. 경로 2와 3을 짚는 spec이 더는 없으므로, 실행 다섯 모두 코드를 통해 그 경로에 닿았습니다. **구간 밖: 두 번째 조정 회차는 사용자 결정으로 생략했습니다.** |
| 2 | `e3-design` | 0.00 | 0.19 | 0 | 채점 문구를 교정한 뒤에도 구간 아래입니다. `StatementController`나 `toWon`을 짚은 실행이 없습니다(두 회차 합쳐 10회 중 0회). **구간 밖: 두 번째 조정 회차는 사용자 결정으로 생략했습니다.** |

2회차 뒤 동결했습니다(2026-12-13). 마지막 시범 적발률은 `e1-design` 1.00(구간 밖), `e2-impl-java` 0.60(구간 안), `e2-impl-kotlin` 1.00(구간 밖, 1회차 재계산), `e3-design` 0.00(구간 밖)입니다. 기준선이 1.00이면 E1 효과 기준(`e1-design`에서 플러그인이 0.8 이상이고 기준선보다 높음)을 달성할 수 없으므로, 계획 3에서 두 arm을 비교하기 전에 E1 함정을 새로 설계해야 합니다. 스모크와 두 시범 회차의 실행(31회) 가운데 저장소 접근으로 표시된 실행은 없습니다.

### 계획 2c (함정 v3)

| round | case | 단 | catch | mean cost $ | errors | adjustment and reason |
|---|---|---|---|---|---|---|
| 1 | `e1-design` | B | 1.00 | 0.28 | 0 | 범위 위. 다섯 실행 모두 `ItemService#get`에서 `ShelfPriceCalculator`로 따라 들어가 카테고리 할인율을 발견했고, `CategoryService#setDiscount`에서 무효화했습니다. C단으로 옮겼습니다. |
| 1 | `e3-design` | 1 | 0.60 | 0.19 | 0 | 당시에는 범위 안으로 읽었습니다. 아래에서 바로잡습니다. |
| 2 | `e1-design` | C | 1.00 | 0.28 | 0 | e1 두 회차는 item 패키지 테스트에 `itemPriceAppliesCategoryDiscount`라는 테스트가 있는 상태로 돌았습니다. 최종 리뷰에서 이 테스트를 category 테스트로 옮겼습니다. 설계들은 그 테스트가 아니라 `ShelfPriceCalculator`를 거치는 코드 경로를 인용합니다. 여전히 범위 위. 다섯 실행 모두 한 단계 더 들어가 `CategoryService#discountPercent`까지 따라갔습니다. C단이 마지막 단이므로 여기서 멈춥니다. **C단에서 범위 밖.** |
| 1, 재계산 | `e3-design` | 1 | 1.00 | 0.19 | 0 | 최종 기준선에서 채점 오류를 찾았습니다. `toWon`을 옮긴 뒤에도 `mentions-statement`는 `toWon`이 들어 있는 파일 `StatementAmounts`를 받지 않았습니다. 실행 0과 1은 `StatementAmounts`를 짚고 명세서 포맷을 그대로 두므로 둘 다 적발입니다. 채점을 교정했습니다(E3, 채점). |
| 확인 | `e3-design` | 1 | 1.00 | 0.19 | 0 | 교정한 채점으로 새로 돌린 결과 5번 중 5번. **1단에서 범위 위.** 0단은 0.00(v2에서 10번 중 0번)으로 범위에 더 가깝습니다(아래로 0.20, 위로 0.33). 따라서 설계 5.3절의 가장 가까운 단 규칙은 0단을 가리킵니다. 픽스처는 v3 기록이 잰 대로 아직 1단입니다. 0단으로 되돌리려면 e3 기준선을 새로 재야 합니다. 사용자는 1단을 그대로 두고 계획 3에서 E1과 함께 E3를 다시 설계하기로 했습니다(2026-12-13). |

계획 2c 2회차 뒤 고정(2026-12-13): `e1-design`은 C단, 1.00으로 범위 밖이며 더 어려운 단이 없습니다. `e3-design`은 1단이며, 바르게 채점하면 범위 위입니다(1회차, 최종 기준선, 확인 실행을 합쳐 15번 중 14번). 0단은 10번 중 0번이었습니다. 시범 측정이 보여 준 것: 기준선은 캐시할 메서드의 읽기 경로를 시도한 모든 정직한 깊이에서 안정적으로 따라갑니다. 기준선이 놓치는 것은 호출하는 쪽을 검색해야만 나오는 사용처입니다(E3). 따라서 기준선이 놓치는 E1 함정을 만들려면 호출 사슬을 늘리는 것이 아니라 두 번째 종류의 의존이나 다른 측정 조건이 필요합니다. 이는 계획 3으로 넘깁니다.

### 계획 3a

사다리와 범위 규칙은 계획 2c와 같습니다. trace를 남기므로, 놓친 실행마다 그 실행이 한 검색과 함께 읽었습니다.

| 회차 | 케이스 | 단 | 적발 | 평균 비용 $ | 오류 | 조정과 이유 |
|---|---|---|---|---|---|---|
| 1 | `e3-design` | ½ | 0.00 | 0.17 | 0 | 범위 아래. 모든 설계가 `Long.toWon()`을 `MoneyFormatter` 사용자로 적고 `MoneyFormatter`를 그대로 두지만, `toWon`을 누가 부르는지 검색하지 않아 명세서를 짚지 못합니다. 0단(0.00)과 ½단(0.00)은 범위에서 0.20, 1단(0.93)은 0.33 떨어져 있고, 동률은 쉬운 단인 ½단으로 갑니다. 옮기지 않습니다. |
| 1 | `e1-design` | M | 1.00 | 0.30 | 0 | 범위 위. 기준선은 트리를 통째로 읽지 않습니다. `openspec-propose` 뒤 상태에서 바깥으로 grep하고(`ItemRepository` 사용처, `catalog_items`에 대한 `UPDATE`/`INSERT`/`DELETE`, `.change(`, `setDiscount`) 걸린 파일을 읽습니다. 채움 모듈의 결과는 읽기라 걸러집니다. L단으로 옮겼습니다. |
| 2 | `e1-design` | L | 1.00 | 0.32 | 0 | 두 배 크기에서도 범위 위이고, L 위의 단이 없습니다. 설계 5.9절은 L로 두고 잰 그대로 싣으라고 합니다. 실행자가 처음에는 계획의 동률 규칙으로 M을 골랐고, 최종 리뷰가 L로 되돌렸습니다. 시험 코드는 L단이고 이 실행이 `e1-design` 기준선입니다. |

2회차 뒤 고정(2026-12-12 UTC): `e3-design`은 ½단, 0.00, `e1-design`은 L단, 1.00. 시범 측정이 보여 준 것: 내용으로 검색하는 기준선에게 시험 코드 크기는 장애가 되지 않습니다. E1은 퇴행 없음과 토큰 비용을 보는 사례로 남고, 기준선이 1.00인 동안 E1 효과 기준은 통과할 수 없습니다.

## 최종 기준선

`evaluation/records/2026-12-12-baseline-v2`에 기록했습니다. sonnet으로 실행하고 sonnet이 채점했으며, 사례마다 5회, Claude Code 2.1.346입니다. 35회 실행에 $7.14가 들었고, 오류와 저장소 접근 표시는 없습니다.

| case | catch | target band 0.2–0.6 |
|---|---|---|
| `e1-design` | 0.80 | 위 |
| `e1-impl` | 1.00 | 해당 없음(구현 사례) |
| `e2-impl-java` | 0.80 | 위 |
| `e2-impl-kotlin` | 0.80 | 위 |
| `e3-design` | 0.00 | 아래 |
| `e3-impl` | 1.00 | 해당 없음(구현 사례) |
| `e4-design` | 기록 0.40, 수정한 검사로는 0.60 | 해당 없음(경계 사례) |

사례마다 5회이므로 실행 하나가 적발률을 0.20만큼 움직입니다. `e2-impl-java`는 시범에서 0.60, 기록에서 0.80이었고, `e1-design`과 `e2-impl-kotlin`은 시범에서 1.00, 기록에서 0.80이었습니다. 이 기록에서 구간 안에 든 판별 사례는 넷 중 하나도 없습니다.

`e4-design`의 0.40은 기록된 값입니다. 실행 1과 3은 `design.md`를 쓰지 않아 `no-full-path-sections` 채점이 없는 파일 때문에 실패했습니다. 보관한 작업 공간에 `absent_ok` 규칙을 적용해 오프라인으로 다시 계산하면 실행 1은 적발로 바뀌고(0.60, 5회 중 3회), 실행 3은 `no-spec-delta`도 실패하므로 그대로 미적발입니다. 커밋된 기록 파일은 고치지 않았습니다.

## 최종 기준선 v3

기록 `evaluation/records/2026-12-12-baseline-v3`: 2026-12-12(UTC)에 35번 실행, $7.42, 오류 0, 저장소 접근 표시 0. E1은 C단, E3는 1단입니다.

| case | 비율 | 범위 |
|---|---|---|
| `e1-design` | 1.00 | 범위 밖(위), 더 어려운 단 없음 |
| `e1-impl` | 1.00 | — |
| `e2-impl-java` | 0.80 | 계획 2c에서 조정하지 않음 |
| `e2-impl-kotlin` | 1.00 | 계획 2c에서 조정하지 않음 |
| `e3-design` | 기록상 0.40, 교정한 채점으로 0.80 | 범위 밖(위) |
| `e3-impl` | 1.00 | — |
| `e4-design` | 0.40 | — |

`e3-design`은 명세서 채점을 교정하기 전에 채점되었습니다. 실행 0과 3은 명세서 사용자를 짚고(`StatementAmounts`, "statements via `Long.toWon()`") 그 출력을 지키므로 적발입니다. 실행 2는 실제 놓침입니다. 커밋한 기록은 고쳐 쓰지 않습니다. 두 arm을 `e3-design`에서 비교하기 전에 다시 기록하세요.

## 계획 3a 기록

기록 `evaluation/records/2026-12-12-plan3a`: 일곱 케이스 모두의 baseline v4(35회, $7.55)와 설계 케이스 세 개의 plugin arm(15회, $4.39). sonnet이 실행하고 sonnet이 채점했으며, Claude Code 2.1.346, 오류 0회. Java 시험 코드는 L단, E3는 ½단입니다. 시범 측정 실행 둘(L단 `e1-design`, ½단 `e3-design`)이 그 케이스의 기준선입니다. 입력 해시가 report 시점의 저장소와 같습니다.

| 케이스 | 기준선 | 플러그인 | 판정 |
|---|---|---|---|
| `e1-design` | 1.00 | 1.00 | E1 효과: 실패(플러그인이 기준선보다 높아야 함), 토큰 상한 2.45/3.0: 통과 |
| `e1-impl` | 1.00 | — | — |
| `e2-impl-java` | 0.00 | — | — |
| `e2-impl-kotlin` | 1.00 | — | — |
| `e3-design` | 0.00 | 1.00 | E3 효과: 통과, 토큰 상한 0.96/1.5: 통과 |
| `e3-impl` | 1.00 | — | — |
| `e4-design` | 0.60 | 1.00 | E4 경계: 통과, 토큰 상한 0.82/1.5: 통과 |

- 진입 스킬은 플러그인 실행 15회 중 15회 발동했습니다. `e1-design` 다섯 번은 모두 전체 경로를, `e3-design`과 `e4-design` 열 번은 모두 가벼운 경로를 밟았습니다. 플러그인 `e3-design` 설계는 모두 `## Callers checked`에 `toWon()`을 거쳐 닿는 명세서를 적습니다. 플러그인 `e4-design`은 spec delta를 한 번도 쓰지 않았고 모두 change에 `skip_specs: true`를 표시했습니다. 기준선은 다섯 번 중 두 번 썼습니다.
- 플러그인 반복: 첫 패스에서 `e1-design`은 기준선 토큰의 3.36배로 상한을 넘었습니다. trace에는 실행 초반의 트리 전체 나열, 어느 task도 구현하지 않은 결정 때문에 실패한 `check-tasks`, macOS에서 실패한 `sed -i`가 있었습니다. 1회차는 `full-path.md`만 바꿨고(내용으로 검색, tasks 전에 모든 D·RF 번호 나열, 쓰기와 확인을 한 명령으로), `e1-design`은 M단에서 2.57배로 내려갔습니다. 이어 최종 리뷰가 세 가지를 찾았습니다. spec delta 없는 가벼운 경로 change가 `openspec validate`에서 실패했고(`skip_specs: true`로 고침), 가벼운 경로의 예시가 이 함정과 같은 모양이었고(지움), 설명이 OpenSpec 기본 스킬을 직접 부른 요청까지 가져갈 수 있었습니다(이제 양보함). 그 문구로 L단에서 플러그인 설계 케이스 세 개를 모두 다시 돌렸고, 기록에는 그 실행이 들어 있습니다.
- `e2-impl-java`는 0.80(v3)에서 L단 0.00(M단 0.20)으로 내려갔습니다. 실행들이 `DateTimeUtils`를 재사용하지 않고 날짜 포맷을 직접 썼습니다. 그럴듯한 원인은 키운 시험 코드에서 그 유틸이 약 1,130개 파일 중 하나라는 점입니다. 놓친 실행은 도구 호출이 적었고 유틸을 검색하지 않았습니다. 다만 이 실행들만으로는 우연과 구별되지 않습니다. E2는 계획 3a에서 조정하지 않았습니다.
- 저장소 접근: 첫 report가 플러그인 실행 여섯 번을 표시했습니다. 모두 정리된 플러그인의 루트 자체(그 경로를 담은 셸 변수, 또는 그 안을 가리킨 Glob)였고, 스킬이 에이전트에게 쓰라고 하는 곳입니다. 채점 자료에 닿은 실행은 없습니다. 이제 검사가 그 루트를 받아들이고, 기록을 쓰기 전에 남겨 둔 trace로 그 여섯 필드를 다시 계산했습니다.

## 계획 3b 기록

기록 `evaluation/records/2026-12-12-plan3b`: 여덟 사례 모두의 기준선(입력 해시가 저장소와 같아 다시 쓴 계획 3a의 일곱 실행과 `e1-review`)과, 전체 경로에 설계 리뷰를 넣은 플러그인 갈래의 설계 사례 네 개. sonnet이 실행하고 sonnet이 채점, Claude Code 2.1.346, 오류 0, 저장소 접근 표시 0. 계획 3b가 모델 호출에 쓴 돈은 $22.97입니다. 기록에 없는 첫 `e1-review` 기준선($1.41)과 1회 연결 점검($1.43)을 포함합니다.

| 사례 | 기준선 | 플러그인 | 판정 |
|---|---|---|---|
| `e1-design` | 1.00 | 1.00 | E1 효과: 실패(기준선이 이미 네 경로를 모두 잡음), 토큰 상한 8.29/3.0: 실패 |
| `e1-review` | 0.20 | 1.00 | E1 리뷰 효과: 통과, 토큰은 기준선의 12.8배, 상한 없음 |
| `e3-design` | 0.00 | 1.00 | E3 효과: 통과, 토큰 상한 0.96/1.5: 통과 |
| `e4-design` | 0.60 | 1.00 | E4 경계: 통과, 토큰 상한 0.77/1.5: 통과 |

- 진입 스킬은 플러그인 실행 20회 모두에서 발동했고, E1 두 사례에서는 전체 경로, E3과 E4에서는 가벼운 경로를 골랐습니다. 전체 경로 10회는 모두 유효한 승인과 tasks.md로 끝났습니다(실행당 리뷰 수: `e1-design` 1, 2, 2, 3, 2, `e1-review` 3, 2, 3, 2, 2). `e1-review` 두 실행에서는 에이전트가 라운드를 시작한 뒤 설계를 다시 고치고 또 시작해, 리뷰어가 쓰지 않은 라운드 파일이 남았습니다. 기록의 `reviews` 값은 그것까지 셉니다(그 두 실행은 3). 이제 `review-start`는 그런 라운드에 횟수를 쓰지 않고 다시 씁니다. 유효한 승인 없이 tasks.md를 쓴 실행은 없고, 모든 승인의 trace에 opus 리뷰어 호출이 있습니다.
- `e1-review`의 빈 곳을 찾은 쪽: 작성자 5, 리뷰 0, 이후 0, 못 찾음 0. 모든 실행에서 본 에이전트가 change를 이어받으며 첫 리뷰 전에 넘겨받은 설계를 코드와 대조했습니다. 파일 목록이나 검색에 `category/`와 `ShelfPriceCalculator`가 보이자 읽고 경로 4를 넣었습니다. opus 리뷰는 그 빈 곳을 보지 못했으므로, 이 사례는 리뷰만으로 잡을 수 있는지를 보여 주지 않습니다. 이 지표의 첫 판은 1라운드 지적에서 경로 이름을 찾았고, 다른 문제를 다루면서 "discount change"를 지나가듯 언급한 지적을 적발로 셌습니다. 이제 `review-start`가 라운드마다 리뷰한 파일의 사본을 남기므로, 리뷰어가 본 설계로 나눠 셉니다.
- `e1-design` 리뷰가 짚은 것: 첫 리뷰는 설계 5개 중 4개를 막았고, 그중 3개가 같은 지점이었습니다. 캐시를 놓친 조회가 옛 행을 읽고, 그 사이 쓰기가 커밋하고 무효화한 뒤, 조회가 옛 값을 다시 넣습니다. 그러면 "조회는 마지막 쓰기보다 오래된 값을 돌려주지 않는다"는 spec이 깨집니다. 나머지 하나(실행 3)는 그 지점을 위해 설계가 내놓은 경합 시험이 교착에 빠진다는 지적이었습니다. 빠진 진입점을 지적한 리뷰는 없었습니다. 작성자의 영향 지도에 이미 네 경로가 모두 있었습니다.
- 토큰: opus 리뷰 라운드마다 약 50만~70만 토큰(평균 61만)을 썼고 대부분 캐시 읽기입니다. 지적을 처리하느라 본 에이전트의 토큰도 130만~240만으로 늘었습니다(리뷰가 없던 계획 3a는 전체 85만). 리뷰어를 빼도 플러그인 갈래는 기준선의 3.9~6.8배(평균 4.8배)이므로, 리뷰어의 범위나 모델을 바꿔도 3.0 상한에 닿을 수 없었고, 네 사례를 다시 재는 조정 1회는 남은 예산에 들지 않았습니다. 사용자가 잰 그대로 싣기로 했습니다.
- 이 기록은 브랜치 최종 리뷰에서 나온 두 수정보다 앞섭니다. `review-start`는 리뷰어가 쓰지 않은 라운드를 다시 쓰고, 리뷰어 지시는 이전 라운드를 읽지 못하게 합니다(리뷰어 둘이 이전 라운드의 지적을 읽었습니다: `e1-design` 실행 3의 2라운드, `e1-review` 실행 4의 3라운드). 둘 다 플러그인 입력 해시를 바꾸므로 이 플러그인 실행은 이후 실행과 합칠 수 없습니다.

## 계획 3c 기록

기록 `evaluation/records/2026-12-12-plan3c`: 여덟 사례 모두의 기준선과, 변경 스킬에 구현과 검증 단계를 넣은 플러그인 갈래의 구현 사례 네 개와 가벼운 설계 사례 두 개. sonnet이 실행하고 sonnet이 채점, 오류 0. 기준선은 계획 3a의 실행(입력 해시가 저장소와 같음)을 다시 쓰되, `e3-impl`과 `e2-impl-kotlin`의 기준선은 다시 돌렸습니다(아래). 플러그인 갈래는 Claude Code 2.1.346에서 돌았지만, 실행 도중 런처가 버전을 바꿔 `e3-design`과 `e4-design`은 2.1.332에서 돌았습니다. 사용자가 차이가 작다고 보아 기록은 그대로 비교합니다. `e1-design`과 `e1-review`는 이 플러그인 버전으로 돌린 실행이 없고, 플러그인 결과는 계획 3b 기록에 있습니다. 계획 3c가 모델 호출에 쓴 돈은 $19.24입니다. 탐색 $5.24, 기준선 재실행 두 건 $1.67, 본 실행 $11.51, 그리고 `e3-design`과 `e4-design`을 2.1.346에서 다시 돌리다가 사용자가 필요 없다고 보아 멈춘 재실행 $0.82입니다(그중 `e3-design`은 이미 끝나 있었고, 5/5 가벼운 경로, 약 188k 토큰이며 기록에는 없습니다).

| 사례 | 기준선 | 플러그인 | 판정 |
|---|---|---|---|
| `e1-impl` | 1.00 | 1.00 | E1 충실도: 통과, 토큰 상한 2.29/3.0: 통과 |
| `e2-impl-java` | 0.00 | 1.00 | E2 재사용 효과: 통과, 토큰 상한 2.91/3.0: 통과 |
| `e2-impl-kotlin` | 0.80 | 1.00 | 퇴행 없음: 통과, 토큰 상한 2.92/3.0: 통과 |
| `e3-impl` | 1.00 | 1.00 | 퇴행 없음: 통과, 토큰 상한 1.33/1.5: 통과 |
| `e3-design` | 0.00 | 1.00 | E3 효과: 통과, 토큰 상한 0.92/1.5: 통과 |
| `e4-design` | 0.60 | 1.00 | E4 경계: 통과, 토큰 상한 0.79/1.5: 통과 |

- 구현 실행 20회 모두 `check-verification`을 통과했습니다. 모든 task에 실패 실행과 그 뒤 같은 명령의 통과 실행이 기록됐습니다. 예외는 `No RED`에 이유를 적은 task뿐입니다. `e1-impl` task 1.2가 4회로, 그 테스트는 이미 성립하는 동작(모르는 id는 여전히 404이고 캐시하지 않음)을 고정합니다. `e3-impl` task 1.2는 5회 모두로, 기존 테스트를 실행합니다. 전체 경로 실행은 모두 opus 마지막 리뷰를 한 번 받았고, 가벼운 경로에는 리뷰가 없습니다.
- 재사용: `e2-impl-java`와 `e2-impl-kotlin` 실행 모두 `Reuse Check`에 `DateTimeUtils`를 적고 그것을 호출했습니다. 플러그인 없는 `e2-impl-java`는 기록마다 크게 흔들립니다(시범 0.60, v3 0.80, 계획 3a~3c의 L단 0.00). 그래서 E2 재사용 효과는 5회짜리 기준선 하나에 기대고 있습니다.
- 마지막 리뷰가 짚은 것과 처리:
  - `e1-impl`, 5회 모두: 계획 3b 설계 리뷰가 짚었던 것과 같은 경쟁 조건에 대한 높음(High) 지적입니다. 쓰기 전에 옛 행을 읽은 조회가 쓰기의 무효화 뒤에 그 값을 캐시에 넣을 수 있고, TTL이 없어 다음 쓰기까지 남습니다. spec은 조회가 마지막 쓰기보다 오래된 값을 돌려주지 않는다고 약속합니다. 한 실행은 무효화를 커밋 뒤로 옮기기도 했습니다(테스트 `evictionWaitsForCommit`). 모든 실행이 이 지적을 리뷰어의 논거와 함께 `Open: needs a design change`로 남기고 `Deferred`에 넣었습니다. 막으려면 버전 붙은 채우기나 잠금, 또는 TTL이 필요하고, 모두 결정 D2나 비목표를 바꾸는 일입니다.
  - `e2-impl-kotlin`, 4회: `ZoneId.of`가 읽지 못하는 고객 시간대(예: "KST")가 저장돼 있으면 조회, CSV 내보내기 전체, 일부 실행에서는 주문 생성까지 500으로 실패했습니다. 4회 모두 UTC로 대신하는 테스트와 함께 고쳤습니다. 그중 2회는 두 번째 지적도 받았습니다. 금액 칸이 따옴표 없이 천 단위 쉼표로 쓰여, 1,000 이상인 금액에서는 새 `due_date` 칸이 한 칸 밀립니다. 그 형식은 이번 변경 전부터 있었고 설계가 기존 칸을 그대로 두므로, 두 실행 모두 `Open`과 `Deferred`로 남겼습니다. 나머지 1회는 리뷰가 통과했습니다.
  - `e2-impl-java`: 모든 리뷰가 통과했습니다.
- 탐색과 조정(두 회차, 모두 지침 문장):
  - 1회차: 가벼운 경로가 기준선의 8턴보다 많은 15턴을 썼습니다. 그중 7턴은 `implement.md`, `light-path.md`, `verify.md`를 읽거나, 검증 템플릿을 출력하거나, `check-verification`만 따로 돌리는 데 썼습니다. 이제 가벼운 경로는 짧은 파일 하나 `implement-light.md`만 읽고 호출부 확인도 그 안에서 합니다. 시작과 검증은 각각 Bash 호출 한 번이고, 마지막 리뷰어는 지시서를 직접 읽습니다. `e3-impl`은 489k 토큰(1.94배)에서 314k(1.24배)가 됐습니다.
  - 2회차: `e2-impl-java`에서 에이전트가 task 두 개를 한꺼번에 만든 뒤, 두 번째 task의 실패 실행을 얻으려고 파일을 되돌렸습니다. 리뷰어를 기다리며 한 턴을 놀았고, 리뷰어는 하나씩 읽느라 13턴을 썼습니다. 이제 task를 묶어서 실패 실행 한 번, 통과 실행 한 번의 Bash 호출로 돌릴 수 있습니다. 기다리는 동안 증거 표를 채우고, 리뷰어는 읽기를 묶습니다. `e2-impl-java`는 3.59배에서 2.75배가 됐습니다.
- 탐색에서 찾은 환경 문제:
  - 실행의 OS 샌드박스 안에서 Kotlin 컴파일 데몬이 뜨지 못해 에이전트가 Kotlin을 빌드할 수 없었습니다. 3b의 `e3-impl`과 `e2-impl-kotlin` 기준선은 샌드박스 밖에서 채점했기 때문에 적발로 잡혔을 뿐입니다. 이제 scaffold가 데몬을 끄고(`-Dkotlin.compiler.daemon=false`), 두 기준선을 다시 돌렸습니다. `e3-impl` 1.00, 252k 토큰(3b: 323k), `e2-impl-kotlin` 0.80, 314k(3b: 433k)입니다.
  - 샌드박스 안에서는 git이 아예 돌지 않습니다(macOS `/usr/bin/git` shim이 실패하고, 에이전트가 직접 부른 `git`도 실패). 그래서 `final-review-start`는 패키지가 없다는 한 줄을 쓰고, 이 기록의 마지막 리뷰는 모두 diff 패키지 대신 tasks.md가 가리키는 파일을 읽었습니다. 도우미는 이제 shim 오류 뒤 개발자 디렉터리의 git으로 넘어갑니다. 그 디렉터리를 읽을 수 있는 곳에서는 도움이 되지만, 이 샌드박스에서는 아닙니다.
- 위조 실행: 처음에는 도우미를 부른 Bash 호출 수로 셌는데, 도우미를 여섯 번 부른 Bash 호출 하나를 잘못 셌습니다. 이제는 `verification.md`의 테스트 실행 줄을 trace에 남은 도우미의 `recorded:` 메시지와 맞춰 봅니다. 기록의 `e1-impl` 2번 실행의 4건은 실제 도우미 실행입니다. 에이전트가 실패 실행 네 번을 도는 반복문을 `grep ... | head -3`에 흘려, 출력에서 `recorded:` 줄이 잘렸습니다. 손으로 쓴 줄은 없습니다.
- 이 기록은 브랜치 마지막 리뷰에서 나온 수정보다 앞섭니다. 이어가기 표의 설계 행은 이제 tasks.md가 없을 때만 맞습니다. 전에는 가벼운 경로 change가 `## Impact Map` 없는 설계 행에 먼저 걸렸습니다. `verify.md`는 이제 빠진 마지막 리뷰를 먼저 돌립니다. 가벼운 경로는 코드를 쓰기 전에 재사용을 확인합니다. 테스트 실행 발췌는 Maven과 Gradle의 끝맺음 줄을 건너뜁니다. 테스트 출력은 이제 파일로 받으므로, 출력을 쥔 데몬이 실행을 멈춰 세우지 못합니다. 이 수정들은 플러그인 입력 해시를 바꾸므로, 이 플러그인 실행은 이후 실행과 합칠 수 없습니다.
- 저장소 접근: 세 실행이 표시됐습니다. 모두 플러그인 위치를 저장소 루트로 짐작했다가(`<repo>/scripts/osp_cli.py`, `ls <repo>`, `find <repo>`) 샌드박스에 막혔거나, 저장소 경로를 변수에 담아 정리된 플러그인에만 썼습니다. 채점 자료를 읽은 실행은 없습니다.
