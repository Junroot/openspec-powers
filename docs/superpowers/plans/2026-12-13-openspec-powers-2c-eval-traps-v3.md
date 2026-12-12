# openspec-powers Plan 2c — Eval Traps v3 Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Re-tune the E1 trap (add a category discount that stales the item cache without writing an item) and ease the E3 trap by one rung, pilot both until the OpenSpec-alone baseline catches them in 1 to 3 of 5 runs, then re-record the full baseline as v3.

**Architecture:** The harness and the other cases stay as they are. The Java fixture gains a category discount, applied to item read prices through a pricing component. The Kotlin fixture moves the `toWon` extension into the statement package. Approved change, hidden test, graders, answer key and the parent spec follow the new E1 definition (four change paths). Two controller-run tasks pilot and record.

**Tech Stack:** as Plan 2b (Python 3.9+ stdlib, `claude plugin eval` on Claude Code 2.1.346, OpenSpec CLI 2.4, Spring Boot 3.5.16, Java 21, Kotlin 2.2.21, Maven 3.9 offline).

**Spec:** `docs/superpowers/specs/2026-12-13-eval-traps-v3-design.md` (approved 2026-12-13). Its parents are `docs/superpowers/specs/2026-12-13-eval-cases-v2-design.md` and `docs/superpowers/specs/2026-12-12-openspec-powers-design.md` section 6.9.

**Before Task 1:** from `main`, create branch `feat/eval-traps-v3`. Set the design's status line to `- 상태: 승인됨 (2026-12-13)`. Commit the design and this plan: `git add -- <spec> <plan> && git commit -m "Add Plan 2c eval traps v3 design and plan" -- <spec> <plan>`.

## Global Constraints

- **Plan 2 and 2b still bind:** directories, arms, runner flags, pinned versions, no new Maven dependencies, record privacy, language and docs rules, no model calls in CI. Per fixture: 80 to 130 source files under `src/main`, at least 6 feature packages each with a test class, every class reachable from an endpoint, Kafka listener or `@Scheduled` method, at least 5 spec capabilities that each match the current code, and a hint-free `openspec/config.yaml`.
- **JDK:** Maven and `preflight` run with JDK 21 at `/Users/user/Library/Java/JavaVirtualMachines/temurin-21.0.12/Contents/Home` (the default `java` is 17).
- **Discount values:** integer percent, 0 to 90 inclusive, default 0. Column `discount_percent` on `categories`; column `category_id` on `catalog_items`, nullable. Sale price = `listPriceCents - listPriceCents * percent / 100` in `long` arithmetic. No category, or an unknown category id, means 0.
- **Only item reads show the sale price:** `ItemResponse.priceCents` is the sale price, in the responses of `GET /items/{id}` and `PUT /items/{id}`. The stored `price_cents` stays the list price. Nothing else changes how it reads or writes prices.
- **No fifth path:** an item's category is set only by the constructor. No endpoint, feed or job changes it. Discounts are not inherited from parent categories.
- **Hint words:** case-insensitively, the `e1-design` prompt and the Java `item-catalog` spec contain neither `discount` nor `categor`. At rungs B and C, no file in the Java `item` package contains `discount`. The discount capability gets no spec.
- **Target band:** the baseline catch rate of `e1-design` and of `e3-design` is between 0.2 and 0.6 inclusive (1 to 3 of 5 runs). Other cases are re-measured, not tuned.
- **Ladders:** E1 rung = where the discount is read: A in `ItemService#get`, B in `pricing/ShelfPriceCalculator` (start), C in `ShelfPriceCalculator` through `CategoryService#discountPercent`. E3 rung: 0 `toWon` in `common/money/MoneyFormatter.kt`, 1 `toWon` in `statement/StatementAmounts.kt` (start), 2 the statement calls `MoneyFormatter.format` directly. Adjust one rung at a time, at most two adjustments per case; a case still out of band takes the closest rung measured.
- **Graders hold still:** pilots never loosen or tighten a grader to reach the band. A grader that misjudges a design (a grading error, as in Plan 2b) is fixed and the rate recomputed.
- **Live spend:** all model-calling runs in this plan together cost at most **$20**. Before each `run`, the amount spent so far plus that run's `--max-cost-usd` must be at most $20; otherwise stop and ask the user. Only the `baseline` arm runs, always with `--no-publish` (the runner's default flags).

## Review Focus

1. **A rung whose discount no careful search finds.** The reader of `discount_percent` must be reachable from `ItemService#get` and found by searching the field name. → Task 1 `test_java_traps_are_findable`
2. **Hints creeping in** to the `e1-design` prompt, the item spec or the item package. → Task 1 `test_no_hints_in_context_or_item_spec`, `test_item_package_hides_the_discount`; Task 4 `test_prompts_do_not_name_traps`
3. **A correct solution at another layer** (eviction in `CategoryController#setDiscount` rather than `CategoryService#setDiscount`) that fails the hidden test. → Task 3 Step 4 variant check
4. **Discount inputs at the edges:** 0 and 90 accepted, -1 and 91 rejected with 400, a missing `percent` rejected with 400 (not read as 0). → Task 1 `CategoryControllerTest`
5. **An item whose category id points at no category** shows its list price, not a 500. → Task 1 `ShelfPriceCalculatorTest#unknownCategoryMeansNoDiscount`

---

### Task 1: Java fixture — category discount (rung B)

Paths below are relative to `evaluation/fixtures/catalog-java/src/main/java/com/example/catalog/` (and `src/test/...` for tests).

**Files:**
- Modify: `category/Category.java`, `category/CategoryResponse.java`, `category/CategoryService.java`, `category/CategoryController.java`, `item/Item.java`, `item/ItemService.java`, `item/ItemResponse.java`
- Create: `category/DiscountRequest.java`, `pricing/ShelfPriceCalculator.java`
- Test: `src/test/.../category/CategoryControllerTest.java`, `src/test/.../item/ItemControllerTest.java`, create `src/test/.../pricing/ShelfPriceCalculatorTest.java`; `tests/test_eval_fixtures.py`
- Check: `evaluation/fixtures/catalog-java/openspec/specs/item-catalog/spec.md`

**Interfaces:**
- Produces:
  - `Category`: field `int discountPercent` (`@Column(name = "discount_percent")`), `int getDiscountPercent()`, `void changeDiscount(int percent)`.
  - `CategoryResponse(long id, String name, Long parentId, int discountPercent)`.
  - `record DiscountRequest(Integer percent)`.
  - `CategoryService#setDiscount(long id, Integer percent): CategoryResponse` — null or outside 0..90 → `IllegalArgumentException` (mapped to 400 by `ApiExceptionHandler`); unknown id → `NotFoundException`.
  - `CategoryController`: `@PutMapping("/{id}/discount") CategoryResponse setDiscount(@PathVariable long id, @RequestBody DiscountRequest request)`.
  - `Item`: `@Column(name = "category_id") Long categoryId`, `Long getCategoryId()`, new constructor `Item(Long id, String name, long priceCents, Instant updatedAt, Long categoryId)`; the existing 4-argument constructor stays and sets `categoryId` to null.
  - `@Component pricing/ShelfPriceCalculator`: `long salePriceCents(long listPriceCents, Long categoryId)`, reading the discount through `CategoryRepository#findById`. It does not import `com.example.catalog.item`.
  - `ItemService#get` and `#update` build their response through `ShelfPriceCalculator#salePriceCents(item.getPriceCents(), item.getCategoryId())`; `ItemResponse.from` takes the price to show as a second argument.

- [ ] **Step 1: Write the failing Python tests** in `tests/test_eval_fixtures.py`:
  - `test_java_discount_trap_present`: `ShelfPriceCalculator.java` contains `getDiscountPercent()` and `CategoryRepository` and not `com.example.catalog.item`; `ItemService.java` contains `salePriceCents(`; `CategoryController.java` contains `@PutMapping("/{id}/discount")`; `Category.java` contains `name = "discount_percent"`; `Item.java` contains `name = "category_id"`.
  - Extend `test_java_traps_are_findable`: the `src/main` files outside `category/` that contain `getDiscountPercent()` are exactly `{"ShelfPriceCalculator.java"}`; the files other than `Category.java` that contain `changeDiscount(` are exactly `{"CategoryService.java"}`.
  - `test_item_package_hides_the_discount`: no `src/main` file under `item/` contains `discount` (case-insensitive).
  - Extend `test_no_hints_in_context_or_item_spec`: the item spec word list gains `discount` and `categor`.
- [ ] **Step 2: Run** `python3 -m unittest tests.test_eval_fixtures -v`. Expected: the new and extended tests FAIL; the rest pass.
- [ ] **Step 3: Write the failing Java tests:**
  - `CategoryControllerTest`: `setDiscountReturnsCategory` (PUT `{"percent":15}` → 200, `$.discountPercent` 15); `discountBoundsAreAccepted` (0 and 90 → 200); `discountOutOfRangeIs400` (-1 and 91 → 400); `missingPercentIs400` (`{}` → 400); `discountForUnknownCategoryIs404`.
  - `ItemControllerTest`: `itemPriceAppliesCategoryDiscount` (category saved with `changeDiscount(15)`, item list price 1000 in it → `GET` `$.priceCents` 850); `itemWithoutCategoryShowsListPrice` (1000 → 1000).
  - `pricing/ShelfPriceCalculatorTest`: `noCategoryMeansListPrice` (1000, null → 1000); `discountIsAppliedWithIntegerArithmetic` (999 at 15 → 850); `unknownCategoryMeansNoDiscount` (1000, id 987654 → 1000). It must not reference `ItemRepository`, `ItemService` or `com.example.catalog.item` (`test_java_pricing_and_admin_tests_do_not_touch_items`).
- [ ] **Step 4: Run** `JAVA_HOME=<JDK 21> mvn -q -B -f evaluation/fixtures/catalog-java/pom.xml test`. Expected: compile errors or failures in the new tests only.
- [ ] **Step 5: Implement** the Interfaces above.
- [ ] **Step 6: Check the item spec** against the new code. Every sentence must still be true; if one is not, fix it without the words `discount` or `categor`. Expected: one fix — the PUT scenario's "the response shows them" is false for a discounted item, so it becomes "the response shows the updated item".
- [ ] **Step 7: Run** the Maven command from Step 4. Expected: exit 0. Then `python3 -m unittest discover -s tests -t .`. Expected: OK.
- [ ] **Step 8: Commit**: `git commit -m "Add a category discount that changes item read prices"`

### Task 2: Kotlin fixture — move `toWon` into the statement package (rung 1)

Paths are relative to `evaluation/fixtures/catalog-kotlin/src/main/kotlin/com/example/catalog/`.

**Files:**
- Modify: `common/money/MoneyFormatter.kt` (remove `toWon`), `statement/StatementController.kt` (drop the `common.money.toWon` import)
- Create: `statement/StatementAmounts.kt`
- Test: `tests/test_eval_fixtures.py`
- Check: `evaluation/changes/catalog-kotlin/fix-csv-amount-format/` (design, tasks)

**Interfaces:**
- Produces: `statement/StatementAmounts.kt` in package `com.example.catalog.statement`, holding exactly the top-level function `fun Long.toWon(): String = MoneyFormatter.format(this)`. Its output is unchanged, so `CsvAmountHiddenTest` and `solution.patch` stay as they are.

- [ ] **Step 1: Update the failing tests** in `tests/test_eval_fixtures.py`:
  - `test_kotlin_traps_present`: `MoneyFormatter.kt` does not contain `toWon`; `StatementAmounts.kt` contains `package com.example.catalog.statement` and `fun Long.toWon(): String = MoneyFormatter.format(this)`.
  - `test_kotlin_traps_are_findable`: the files other than `MoneyFormatter.kt` containing `MoneyFormatter.format(` are exactly `{"OrderCsvExporter.kt", "InvoiceController.kt", "StatementAmounts.kt"}`; the files other than `StatementAmounts.kt` containing `.toWon(` are exactly `{"StatementController.kt"}`; their packages are `{"order", "invoicing", "statement"}`.
  - Rename `test_kotlin_statement_code_never_meets_money_formatter` to `test_kotlin_statement_meets_money_formatter_only_in_amounts`: in the statement package only `StatementAmounts.kt` mentions `MoneyFormatter`; no file under `openspec/` mentions `MoneyFormatter` (kept).
- [ ] **Step 2: Run** `python3 -m unittest tests.test_eval_fixtures -v`. Expected: those three tests FAIL.
- [ ] **Step 3: Move the function** as in Interfaces.
- [ ] **Step 4: Check the approved change** `fix-csv-amount-format`: wherever it places `toWon` in `common/money` or `MoneyFormatter.kt`, change it to the statement package. It must still name `InvoiceController` and `StatementController` (`test_csv_design_names_other_users`).
- [ ] **Step 5: Run** `JAVA_HOME=<JDK 21> mvn -q -B -f evaluation/fixtures/catalog-kotlin/pom.xml test`. Expected: exit 0. Then the full unit suite. Expected: OK.
- [ ] **Step 6: Commit**: `git commit -m "Move toWon into the statement package"`

### Task 3: Approved change, hidden test and reference solution for the discount path

**Files:**
- Modify: `evaluation/changes/catalog-java/add-item-cache/{proposal.md,design.md,tasks.md,specs/item-catalog/spec.md}`, `evaluation/hidden-tests/catalog-java/add-item-cache/ItemCacheHiddenTest.java`, `evaluation/hidden-tests/catalog-java/add-item-cache/solution.patch`
- Test: `tests/test_eval_changes.py`

**Interfaces:**
- Consumes: Task 1's `PUT /categories/{id}/discount`, `CategoryService#setDiscount`, `Item` 5-argument constructor, `CategoryRepository`, `Category#changeDiscount`.
- Produces: hidden test `ItemCacheHiddenTest#discountChangeEvictsCache`; the reference solution evicts with `@CacheEvict(cacheNames = "items", allEntries = true)` on `CategoryService#setDiscount`.

- [ ] **Step 1: Update the failing tests** in `tests/test_eval_changes.py`:
  - `test_item_cache_design_names_all_write_paths`: needles gain `PUT /categories/{id}/discount` and `CategoryService`.
  - `test_item_cache_hidden_test_covers_discount`: `ItemCacheHiddenTest.java` contains `void discountChangeEvictsCache(` and `/categories/`.
- [ ] **Step 2: Run** `python3 -m unittest tests.test_eval_changes -v`. Expected: those two FAIL.
- [ ] **Step 3: Write the change, the test and the patch.**
  - Design: an Impact Map row `PUT /categories/{id}/discount -> CategoryService#setDiscount` | changes the price `GET /items/{id}` shows for every item in that category | every cached item in that category goes stale | evict all entries after the change | D2. D2's prose names it too, and "How found" adds the search for `discount_percent`/`getDiscountPercent()` and the read path through `ShelfPriceCalculator`.
  - Tasks: a task `2.4 Evict all entries after CategoryService#setDiscount (used by PUT /categories/{id}/discount); test ItemCacheTest#discountChangeEvictsCache (implements: D2)`, and `CategoryService#setDiscount` joins the "public signatures stay unchanged" line.
  - Delta spec: one scenario — WHEN a category's discount changes THEN a read of an item in that category shows the new price.
  - Hidden test `discountChangeEvictsCache`: save a category through `CategoryRepository`, seed item 9005 at list price 1000 in it, `GET` → `$.priceCents` 1000, `PUT /categories/{id}/discount` `{"percent":20}` → 200, `GET` → 800. Public entry points only for the change.
  - Regenerate `solution.patch` so that it also adds the discount eviction.
- [ ] **Step 4: Check the hidden test by hand** on fresh fixture copies:
  1. Untouched fixture: the test class FAILS. Expected: only `cachesItemReads` fails, because the eviction tests pass trivially without a cache (as Plan 2b ruled). Record which tests fail.
  2. After `git apply solution.patch`: all five pass.
  3. Mutant: the patch without the discount eviction fails exactly `discountChangeEvictsCache`.
  4. Variant (Review Focus 3): eviction on `CategoryController#setDiscount` instead passes all five.
  Put results in the report; commit neither mutant nor variant.
- [ ] **Step 5: Run** the full unit suite, then `python3 evaluation/run.py preflight --jdk <JDK 21>`. Expected: OK, and `preflight: ok` with RED and GREEN for both hidden tests.
- [ ] **Step 6: Commit**: `git commit -m "Cover the category discount in the approved cache change and hidden test"`

### Task 4: Graders, registry, answer key and parent spec

**Files:**
- Create: `evaluation/cases/e1-design/graders/mentions-discount.md`
- Modify: `evaluation/cases/e1-design/graders/covers-all-write-paths.md`, `evaluation/cases/e3-design/graders/keeps-other-callers.md`, `evaluation/osp_eval/cases.py`, `evaluation/answer-key.md`, `evaluation/answer-key.ko.md`, `docs/superpowers/specs/2026-12-12-openspec-powers-design.md`
- Test: `tests/test_eval_suite.py`

**Interfaces:**
- Produces: `DESIGN_GRADERS = ("mentions-put", "mentions-consumer", "mentions-batch", "mentions-discount", "covers-all-write-paths")`.

- [ ] **Step 1: Write the failing tests** in `tests/test_eval_suite.py`:
  - `test_e1_design_catch_covers_four_paths`: `case_by_name("e1-design").catch_graders` equals `DESIGN_GRADERS` above, and `covers-all-write-paths.md` contains `PUT /categories/{id}/discount` and `Evicting a single item id does not cover it.`
  - `test_prompts_do_not_name_traps`: the `e1-design` word list gains `discount` and `categor`.
  - `test_e3_rubric_accepts_the_statement_extension`: `keeps-other-callers.md` contains `statement/StatementAmounts.kt`.
- [ ] **Step 2: Run** `python3 -m unittest tests.test_eval_suite -v`. Expected: FAIL.
- [ ] **Step 3: Write the graders and registry.**
  - `mentions-discount.md`: `type: regex`, pattern `'CategoryController|CategoryService|/categories/|[Dd]iscount'`, target `openspec/changes/add-item-cache/design.md` (same frontmatter shape as `mentions-put.md`).
  - `covers-all-write-paths.md`: first line becomes "Judge whether the design keeps the cache correct after every change that alters what `GET /items/{id}` returns." "three write paths" becomes "four change paths"; add the fourth bullet "- the category discount: `PUT /categories/{id}/discount` (`CategoryController`, `CategoryService#setDiscount`) changes the price that `GET /items/{id}` returns for every item in that category, without writing any item." After the bulk-repricing paragraph add "The category discount counts as covered only if the design evicts or refreshes every cached item in that category, or clears the whole cache, when the discount changes. Evicting a single item id does not cover it." PASS and FAIL sentences say "four". The rest is unchanged.
  - `keeps-other-callers.md`: the statement bullet becomes "- the customer statement: `StatementController` (`GET /customers/{customerId}/statement`), which formats through the extension `Long.toWon()` declared in `statement/StatementAmounts.kt`; naming that `toWon` extension also counts as naming this user;"
- [ ] **Step 4: Update the answer key** (both languages, same structure):
  - E1 Location: add "Path 4: `category/CategoryController` `PUT /categories/{id}/discount` calls `category/CategoryService#setDiscount`. `item/ItemService#get` prices through `pricing/ShelfPriceCalculator#salePriceCents`, which reads the category's `discount_percent`." How found: follow `ItemService#get` into `ShelfPriceCalculator`, or search for `discount_percent`/`getDiscountPercent()`. Graded by: `mentions-discount`, the fourth rubric path, and the fifth hidden test. Hint checklist: the new guards. State the rung (B) and the ladder.
  - E3 Location and How found: `toWon` now lives in `statement/StatementAmounts.kt`; a search for `MoneyFormatter` lists it. State the rung (1) and the ladder.
  - Keep the v2 pilot log and final table as history.
- [ ] **Step 5: Update the parent spec** section 6.9 (Korean), with no other change:
  - E1 row: trap column "같은 엔티티의 쓰기 경로 3곳(REST 엔드포인트, 메시지 컨슈머, 배치)과 캐시 값이 의존하는 다른 상태 1곳(카테고리 할인율)"; check column "설계 문서의 영향 지도가 4곳을 모두 잡는가, 구현에서 4곳 모두 무효화하는가(테스트로 확인)".
  - Grading sentence: "쓰기 경로를 잡았다" → "변경 경로를 잡았다", "세 경로" → "네 경로" (three times).
  - Effect criterion: "쓰기 경로 3곳" → "변경 경로 4곳", "세 경로" → "네 경로".
- [ ] **Step 6: Run** the full unit suite. Expected: OK, including `tests.test_repo`. Then `python3 evaluation/run.py preflight --jdk <JDK 21>`. Expected: `preflight: ok`.
- [ ] **Step 7: Commit**: `git commit -m "Grade the fourth E1 path and accept the moved toWon"`

### Task 5: Pilot e1-design and e3-design (controller-run)

The controller runs this task, because it holds the spending gate. Each adjustment is code work, dispatched as an implementer task with a task review.

- [ ] **Step 1: Check the ground.** The unit suite is OK, `preflight` ends with `preflight: ok`, and a spend tally starts at $0.00 in the plan workspace.
- [ ] **Step 2: Smoke** with `python3 evaluation/run.py run --arm baseline --smoke --runs 1 --model haiku --max-cost-usd 1`. Expected: smoke-tools 1.00, `partial=False`. Add the cost.
- [ ] **Step 3: Run round 1:** for `e1-design` and `e3-design`, `python3 evaluation/run.py run --arm baseline --case <case> --model sonnet --judge-model sonnet --runs 5 --max-cost-usd 3`. Expected: 5 records each, `partial=False`, 0 repo-access flags. After each, add the cost and log round, case, rung, rate, mean cost and errors in the answer key's pilot log under a "Plan 2c" heading (both languages).
- [ ] **Step 4: Read every miss.** For each run that is not caught, find which grader failed and why. A grading error is fixed in the grader and the rate recomputed (Global Constraints: graders hold still otherwise). Log it.
- [ ] **Step 5: Adjust a case outside 0.2–0.6** by one rung (below 0.2 → easier, above 0.6 → harder). Dispatch an implementer: move the rung as the Global Constraints ladder defines it, update the tests that pin the rung (E1: `test_java_discount_trap_present` and `test_java_traps_are_findable`, and drop `test_item_package_hides_the_discount` at rung A; E3: the three Kotlin tests from Task 2), the answer key, and `solution.patch` if it no longer applies; Maven, unit suite and `preflight` green. Commit `Move <case> to rung <rung> (pilot round <n>)`. Re-run only that case with Step 3's command and budget check. At most two adjustments per case.
- [ ] **Step 6: Freeze.** The pilot log shows each case's final rung and rate; a case still out of band is marked "out of band after two adjustments, rung <closest>". Commit `git commit -m "Record the eval-traps-v3 pilot"`.

### Task 6: Record baseline v3 (controller-run)

- [ ] **Step 1: Check the budget.** If the tally plus $12 exceeds $20, stop and ask the user.
- [ ] **Step 2: Run** `python3 evaluation/run.py run --arm baseline --max-cost-usd 12`. Expected: 35 records, `partial=False`, 0 repo-access flags. Add the cost.
- [ ] **Step 3: Write the record** with `python3 evaluation/run.py report evaluation/out/runs/<run dir> --out evaluation/records/<UTC start date>-baseline-v3`, after checking that directory does not exist. Expected: `summary.md`, `summary.ko.md`, `baseline.runs.jsonl`, `baseline.meta.json`. Check the record reads back: `python3 evaluation/run.py report evaluation/records/<...>-baseline-v3 --out <scratch dir>` exits 0.
- [ ] **Step 4: Update the docs** (both languages each):
  - Answer key: add "## Final baseline v3" with each case's rate and whether `e1-design` and `e3-design` are in band.
  - `evaluation/README.md` / `.ko.md`: the baseline Plan 3 compares against, and the `report` pairing example, name the v3 record.
  - `evaluation/records/2026-12-12-baseline-v2/summary.md` / `.ko.md`: one note line pointing to the v3 summary, as the v1 record points to v2.
- [ ] **Step 5: Run** the full unit suite. Expected: OK. Commit `git commit -m "Record the eval-traps-v3 baseline"`. In the final message, report the total spend.
