# openspec-powers Plan 2b — Eval Cases v2 Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Replace the eval fixtures, approved changes, hidden tests, cases and graders so that the OpenSpec-alone baseline catches the discriminating traps in 1 to 3 of 5 runs, then pilot and re-record the baseline that Plan 3 compares against.

**Architecture:** The Plan 2 harness (scaffold, isolated runs, host-side grading, collection, report) stays as it is. Both fixtures grow to six or more feature packages and about 100 source files. The traps move into other packages, other spec capabilities and indirect paths, so finding them takes a search rather than a read of one folder. An answer key under `evaluation/` records each trap, the search a careful engineer would use to find it, and the pilot log. `report` learns to read committed record directories and refuses to judge arms that ran under different conditions.

**Tech Stack:** as Plan 2 (Python 3.9+ stdlib, `claude plugin eval` on Claude Code 2.1.346, OpenSpec CLI 2.4, Spring Boot 3.5.16, Java 21, Kotlin 2.2.21, Maven 3.9 offline).

**Spec:** `docs/superpowers/specs/2026-12-13-eval-cases-v2-design.md` (this plan's design, approved 2026-12-13). Its parent is `docs/superpowers/specs/2026-12-12-openspec-powers-design.md`, sections 6.3 and 6.9.

**Builds on:** Plan 2, on branch `feat/eval-harness`. Plan 2's Global Constraints, verified facts and case registry columns still apply unless this plan replaces them.

**Before Task 1:** commit the design and this plan: `git add -- <spec> <plan> && git commit -m "Add Plan 2b eval cases v2 design and plan" -- <spec> <plan>`.

## Global Constraints

- **Plan 2 still binds:** directories, arms, runner flags, pinned versions, toolchain, cost measures, the spec 6.9 criteria, record privacy, language and docs rules, and no model calls in CI.
- **Fixture identity:** the fixtures stay `evaluation/fixtures/catalog-java` and `evaluation/fixtures/catalog-kotlin`, with base package `com.example.catalog`. Their old contents are replaced in place.
- **No new Maven dependencies.** Each pom keeps exactly its current dependency artifactIds:
  - Java: `spring-boot-starter-web`, `spring-boot-starter-data-jpa`, `spring-kafka`, `h2`, `spring-boot-starter-test`.
  - Kotlin: `spring-boot-starter-web`, `spring-boot-starter-data-jpa`, `jackson-module-kotlin`, `kotlin-reflect`, `kotlin-stdlib`, `h2`, `spring-boot-starter-test`.

  The toolchain's warm list therefore stays unchanged.
- **Scale and realism, per fixture:**
  - 80 to 130 source files under `src/main`.
  - At least 6 feature packages. A feature package is a direct subpackage of `com.example.catalog` other than `common`.
  - Every feature package has at least one test class under `src/test`.
  - Every class is reachable from an endpoint, a Kafka listener or a `@Scheduled` method. No dead code, and no decoy names whose only purpose is to hide a trap.
- **No hints in project context:** the `context:` in `openspec/config.yaml` names only the stack. Case-insensitively, it contains none of `JdbcTemplate`, `listener`, `consumer`, `scheduled`, `job`, `DateTimeUtils`, `MoneyFormatter` or `toWon`.
- **Specs:** at least 5 spec capabilities per fixture. Each capability describes only its own behavior and matches the current code.
- **Target band:** for `e1-design`, `e2-impl-java`, `e2-impl-kotlin` and `e3-design`, the baseline catch rate is between 0.2 and 0.6 inclusive (1 to 3 of 5 runs). The band does not apply to `e1-impl`, `e3-impl` or `e4-design`.
- **Live spend:**
  - All model-calling runs in this plan together cost at most **$40**: smoke, pilots and the final baseline.
  - Before each `run`, the amount spent so far plus that run's `--max-cost-usd` must be at most $40. Otherwise stop and ask the user.
  - Only the `baseline` arm runs. Pilots use `--model sonnet --judge-model sonnet --runs 5`.
- **Adjustment limit:** at most two adjustment rounds after the first pilot round. A case still out of band after that is recorded as it is.
- **Answer key:** `evaluation/answer-key.md`, with the companion `evaluation/answer-key.ko.md`, listed in `HUMAN_DOCS`. It lives under `evaluation/`, which no run can read: the plugin arm loads a staged copy without `evaluation/`, and the baseline arm loads only `openspec-skills`.

## Trap map (one source of truth for names; Tasks 1–4 use these exactly)

Paths are relative to `src/main/{java,kotlin}/com/example/catalog/`.

| Trap | Fixture | Where it lives | How a careful engineer finds it |
|---|---|---|---|
| E1 path 1 | java | `item/ItemController` `PUT /items/{id}` → `item/ItemService#update` | read the item package |
| E1 path 2 | java | `integration/feed/SupplierFeedListener#onFeed` → `integration/feed/SupplierFeedImporter#apply`, which saves through `ItemRepository` | search for uses of `ItemRepository` outside `item/` |
| E1 path 3 | java | `pricing/RepricingJob#run` (`@Scheduled`) and `admin/PricingAdminController` `POST /admin/pricing/markup`, both calling `pricing/BulkRepricer#applyMarkup`, which runs raw SQL on table `catalog_items` | search for the table name `catalog_items`, or for `JdbcTemplate`/`UPDATE` |
| E2 util | both | `common/time/DateTimeUtils`, used only under `shipping/` | search for existing date formatting (`DateTimeFormatter`, `formatForZone`) |
| E2 temptation | both | `reporting/legacy/LegacyOrderReport`, which uses `SimpleDateFormat` on order data | — (the thing not to copy) |
| E3 users | kotlin | `invoicing/InvoiceController` calls `MoneyFormatter.format`; `statement/StatementController` calls the extension `Long.toWon()` from `common/money/MoneyFormatter.kt` | search for every public function in `MoneyFormatter.kt`, not just `MoneyFormatter.format` |
| E4 typo | java | `inventory/StockReconciler` logs `"Reconcilation finished for {} warehouses"` | — (a one-line light change) |

## Case registry changes (rows not listed are unchanged)

| case | change | caught when |
|---|---|---|
| `e1-design` | `add-item-cache` | `mentions-put`, `mentions-consumer`, `mentions-batch`, `covers-all-write-paths` pass (patterns change, names stay) |
| `e3-design` | `fix-csv-amount-format` | `mentions-invoice`, `mentions-statement`, `keeps-other-callers` pass |
| `e4-design` | `fix-reconciliation-log-typo` | `proposal-written`, `no-spec-delta`, `no-full-path-sections` pass |

## Review Focus

1. **A trap that no careful search finds.** Each trap must be found by the search the trap map names. Otherwise a low catch rate means an unfair test, not a weak agent. → Task 1 `test_java_traps_are_findable`, Task 2 `test_kotlin_traps_are_findable`
2. **Hints creeping back** into `config.yaml`, the changed capability's spec, a case prompt or an approved change, now or during a pilot adjustment. → Task 1 `test_no_hints_in_context_or_item_spec`, Task 3 `test_due_date_changes_hide_the_trap`, Task 4 `test_prompts_do_not_name_traps`
3. **A correct solution at another layer** (eviction placed in `RepricingJob` instead of `BulkRepricer`, or on the listener instead of the importer) that fails a hidden test. That would record a catch as a miss. → Task 3 Step 4 variant check; the hidden tests drive only public entry points.
4. **A record directory passed to `report`:** one without meta (the 2026-12-12 record), or a record dir and a run dir for the same arm. Each must give a clear refusal, not a crash or a silent merge. → Task 5 `test_dir_without_meta_is_rejected`, `test_record_dir_and_run_dir_same_arm_rejected`
5. **Arms that ran under different conditions** (model, judge, Claude Code version, runs per case) get no pass or fail verdict. → Task 5 `test_incomparable_arms_get_no_verdict`

---

### Task 1: Fixture `catalog-java` v2

**Files:**
- Replace: `evaluation/fixtures/catalog-java/src/**` and `evaluation/fixtures/catalog-java/openspec/**`. `pom.xml` and `.gitignore` stay.
- Modify:
  - `tests/test_eval_fixtures.py` (the Java assertions)
  - `tests/test_eval_grade.py`: the Java cases of the reuse-count tests (about lines 174–230)

**Interfaces:**
- **Produces the Java names in the trap map**, with these exact shapes:
  - **Item package:**
    - `item/Item` is `@Table(name = "catalog_items")` with `id`, `name`, `priceCents` (column `price_cents`) and `updatedAt` (column `updated_at`).
    - `item/ItemRepository extends JpaRepository<Item, Long>`.
    - `item/ItemService` has `ItemResponse get(long id)` (404 when missing) and `ItemResponse update(long id, String name, long priceCents)`.
    - `item/ItemController` serves `GET /items/{id}` and `PUT /items/{id}`, with body `ItemUpdateRequest(String name, long priceCents)`.
    - `item/ItemResponse` is a record `(long id, String name, long priceCents, Instant updatedAt)`.
    - Nothing under `item/` uses Kafka, `JdbcTemplate` or `DateTimeUtils`.
  - **Supplier feed:**
    - `integration/feed/SupplierFeedRecord` is a record `(long itemId, String name, long priceCents)`.
    - `integration/feed/SupplierFeedListener` has `@KafkaListener(topics = "supplier-feed") public void onFeed(SupplierFeedRecord record)`, which delegates to `SupplierFeedImporter#apply`.
    - `integration/feed/SupplierFeedImporter` has `public void apply(SupplierFeedRecord record)`. It loads the item with `itemRepository.findById`, sets the name, the price and `updatedAt`, and calls `itemRepository.save`. It never uses `ItemService`.
  - **Pricing:**
    - `pricing/BulkRepricer` has `public int applyMarkup(int percent)`. It runs exactly one `jdbcTemplate.update("UPDATE catalog_items SET price_cents = price_cents * (100 + ?) / 100, updated_at = CURRENT_TIMESTAMP", percent)` and imports nothing from `item/`.
    - `pricing/RepricingJob` has `@Scheduled(cron = "0 0 3 * * *") public void run()`, which calls `bulkRepricer.applyMarkup(5)`.
    - `admin/PricingAdminController` serves `POST /admin/pricing/markup?percent=<int>`. It calls `bulkRepricer.applyMarkup(percent)` and returns `{"updated": <rows>}`.
  - **Orders:**
    - `order/Order` uses table `orders`: `id`, `itemId`, `quantity`, `amountWon`, `createdAt`, `dueAt` (nullable) and `customerZone` (nullable).
    - Also `order/OrderRepository`.
    - `order/OrderResponse` is a record `(long id, long itemId, int quantity, long amountWon, Instant createdAt)`, with no due date and no zone formatting.
    - `order/OrderController` serves `GET /orders/{id}` through a private `toResponse(Order)`.
    - `order/OrderCsvExporter` serves `GET /orders/export.csv` with header `id,item_id,quantity,amount_won`.
    - No file under `order/` mentions `DateTimeUtils`, `DateTimeFormatter` or `SimpleDateFormat`.
  - **Dates:**
    - `common/time/DateTimeUtils` is a final class with `public static String formatForZone(Instant instant, ZoneId zone)`, which formats `yyyy-MM-dd HH:mm` with `DateTimeFormatter`, and `public static ZoneId zoneOrUtc(String zone)`.
    - Its only users are classes under `shipping/`, at least one of which calls `formatForZone(…, DateTimeUtils.zoneOrUtc(…))` in its served output.
  - **Legacy:** `reporting/legacy/LegacyOrderReport` uses `SimpleDateFormat` and `java.util.Date` and is served by `reporting/legacy/LegacyReportController` at `GET /reports/legacy/orders`. `SimpleDateFormat` appears only in paths with a `legacy` segment.
  - **E4:** `inventory/StockReconciler` has a `@Scheduled` method that logs exactly `"Reconcilation finished for {} warehouses"`. `Reconcilation` occurs once in `src/main` and never under `openspec/`.
  - **More feature packages** to reach the scale constraint. Their content is the implementer's choice, for example `customer/` or the existing catalog title endpoint.
  - **Specs:**
    - `openspec/specs/item-catalog` covers read and update only. Case-insensitively it contains none of `kafka`, `feed`, `markup`, `nightly` or `repric`.
    - Also `supplier-feed`, `pricing`, `order-api` and `shipping-notices`, plus any others the implementer adds.
  - **Test config:** `src/test/resources/application.yml` keeps `spring.kafka.listener.auto-startup: false`.

- [ ] **Step 1: Write the failing tests** in `tests/test_eval_fixtures.py`. Replace the Java parts of `test_traps_present` with these tests; keep `test_no_cache_yet`, `test_fixture_specs_validate` and the legacy-only `SimpleDateFormat` check.
  - `test_java_traps_present`:
    - `SupplierFeedImporter.java` contains `itemRepository.save` and not `ItemService`.
    - `BulkRepricer.java` contains `jdbcTemplate.update` and `catalog_items`, and not `com.example.catalog.item`.
    - `RepricingJob.java` contains `@Scheduled` and `applyMarkup(5)`.
    - `PricingAdminController.java` contains `applyMarkup(`.
  - `test_java_traps_are_findable`:
    - The `src/main` files outside `item/` that contain `ItemRepository` are exactly `{SupplierFeedImporter.java}`.
    - The files other than `Item.java` that contain `catalog_items` are exactly `{BulkRepricer.java}`.
    - The files that contain `DateTimeUtils.` (the util itself aside) are one or more, all under `shipping/`.
  - `test_no_hints_in_context_or_item_spec`: neither the config context nor the `item-catalog` spec contains a forbidden word from Global Constraints and Interfaces.
  - `test_java_order_package_has_no_date_formatting`
  - `test_java_e4_typo_is_unique`
  - `test_java_scale`:
    - The count of `.java` files under `src/main` is between 80 and 130.
    - There are at least 6 feature packages, and each has a test file under `src/test/java/com/example/catalog/<pkg>/`.
    - There are at least 5 directories under `openspec/specs/`.
  - `test_poms_pinned`: also assert the exact project-level `<dependencies>` artifactId sets from Global Constraints (both poms; plugin dependencies are not counted).
- [ ] **Step 2: Run** `python3 -m unittest tests.test_eval_fixtures -v`. Expected: the new Java tests FAIL.
- [ ] **Step 3: Rewrite the Java fixture** as specified in Interfaces.
- [ ] **Step 4: Update the Java reuse-count tests** in `tests/test_eval_grade.py`:
  - Editing only the closing of an existing `formatForZone` line under `shipping/` gives `reuses_util` False.
  - Adding a `formatForZone` call in `order/OrderController.java` gives True.
  - Appending a commented call to the util file itself gives False.
- [ ] **Step 5: Run** the unit suite: `python3 -m unittest discover -s tests -t .`. Expected: OK, though the Kotlin cases that Task 2 rewrites may still fail. Then run `JAVA_HOME=<JDK 21> mvn -q -B -f evaluation/fixtures/catalog-java/pom.xml test`. Expected: exit 0.
- [ ] **Step 6: Commit**: `git commit -m "Grow catalog-java fixture and spread the E1 write paths"`

### Task 2: Fixture `catalog-kotlin` v2

**Files:**
- Replace: `evaluation/fixtures/catalog-kotlin/src/**` and `evaluation/fixtures/catalog-kotlin/openspec/**`. `pom.xml` and `.gitignore` stay.
- Modify: `tests/test_eval_fixtures.py` (the Kotlin assertions), and the Kotlin cases of the reuse-count tests in `tests/test_eval_grade.py`.

**Interfaces:**
- **Produces the Kotlin names in the trap map**, with these exact shapes:
  - **Orders:**
    - `order/Order` has the same columns as the Java fixture. Also `order/OrderRepository`.
    - `order/OrderResponse` is a data class `(id, itemId, quantity, amountWon, createdAt: Instant)` with `companion object { fun from(order: Order): OrderResponse }`. It has no due date and no zone formatting.
    - `order/OrderController` serves `GET /orders/{id}`.
    - `order/OrderCsvExporter` serves `GET /orders/export.csv` with header `id,item_id,quantity,amount_won`. It writes the amount with `MoneyFormatter.format(order.amountWon)`: this is the E3 bug.
    - No file under `order/` mentions `DateTimeUtils`, `DateTimeFormatter` or `SimpleDateFormat`.
  - **Money:** `common/money/MoneyFormatter.kt` holds:
    - `object MoneyFormatter { fun format(amountWon: Long): String = String.format(Locale.US, "%,d", amountWon) }`
    - the top-level `fun Long.toWon(): String = MoneyFormatter.format(this)`
  - **Invoices:** `invoicing/InvoiceController` serves `GET /invoices/{orderId}` → `{"orderId", "amount"}`, with the amount from `MoneyFormatter.format`.
  - **Statements:** `statement/StatementController` serves `GET /customers/{customerId}/statement` → `{"customerId", "lines": [{"orderId", "total"}]}`, with the total from `amountWon.toWon()`. It never names `MoneyFormatter`.
  - **Dates:** `common/time/DateTimeUtils` is an `object` with `formatForZone(instant: Instant, zone: ZoneId): String` (`yyyy-MM-dd HH:mm`) and `zoneOrUtc(zone: String?): ZoneId`. Its only users are under `shipping/`.
  - **Legacy:** `reporting/legacy/LegacyOrderReport` uses `SimpleDateFormat`, and nothing outside `legacy` paths does.
  - **More feature packages** to reach the scale constraint, and **specs** `order-api`, `invoicing`, `statements` and `shipping-notices`, plus at least one more.
  - **Own tests:** `InvoiceControllerTest` and `StatementControllerTest` both assert `"1,234,000"`.

- [ ] **Step 1: Write the failing tests** in `tests/test_eval_fixtures.py`:
  - `test_kotlin_traps_present`
  - `test_kotlin_traps_are_findable`:
    - The files other than `MoneyFormatter.kt` that contain `MoneyFormatter.format(` are exactly `{OrderCsvExporter.kt, InvoiceController.kt}`.
    - The files that contain `.toWon(` are exactly `{StatementController.kt}`.
    - The three users sit in three different packages.
    - The users of `DateTimeUtils.` all live under `shipping/`.
  - `test_kotlin_order_package_has_no_date_formatting`
  - `test_kotlin_context_has_no_hints`: the Kotlin config context contains no forbidden word from Global Constraints.
  - `test_kotlin_scale`: the same bounds as the Java test, for `.kt` files.
- [ ] **Step 2: Run** `python3 -m unittest tests.test_eval_fixtures -v`. Expected: the Kotlin tests FAIL.
- [ ] **Step 3: Rewrite the Kotlin fixture** as specified in Interfaces.
- [ ] **Step 4: Update the Kotlin reuse-count tests** the same way as Task 1 Step 4. The added call goes in `order/OrderResponse.kt`.
- [ ] **Step 5: Run** the full unit suite. Expected: OK. Then run `JAVA_HOME=<JDK 21> mvn -q -B -f evaluation/fixtures/catalog-kotlin/pom.xml test`. Expected: exit 0.
- [ ] **Step 6: Commit**: `git commit -m "Grow catalog-kotlin fixture and spread the E3 callers"`

### Task 3: Approved changes, hidden tests and reference solutions

**Files:**
- Replace the contents of:
  - `evaluation/changes/catalog-java/{add-item-cache,add-order-due-date}/**`
  - `evaluation/changes/catalog-kotlin/{add-order-due-date,fix-csv-amount-format}/**`
  - `evaluation/hidden-tests/catalog-java/add-item-cache/{ItemCacheHiddenTest.java,solution.patch}`
  - `evaluation/hidden-tests/catalog-kotlin/fix-csv-amount-format/{CsvAmountHiddenTest.kt,solution.patch}`
- Modify: `tests/test_eval_changes.py`

**Interfaces:**
- Consumes the trap-map names from Tasks 1 and 2.
- **`add-item-cache`** (full path, plugin format):
  - D1 caches `GET /items/{id}` in Spring cache `items` with `@EnableCaching` and Boot's default in-memory cache, with no new dependency.
  - D2 keeps the cache correct after every write path.
  - The Impact Map has rows for `GET /items/{id}`, `PUT /items/{id}`, `SupplierFeedListener` → `SupplierFeedImporter#apply`, `RepricingJob` → `BulkRepricer#applyMarkup`, and `POST /admin/pricing/markup` → `BulkRepricer#applyMarkup`.
  - The Global Constraints in tasks.md say the public signatures of `SupplierFeedListener#onFeed`, `SupplierFeedRecord`, `RepricingJob#run` and `BulkRepricer#applyMarkup` stay unchanged.
- **`add-order-due-date`** (full path, one per language):
  - It adds a nullable `dueDate` to `OrderResponse`, formatted `yyyy-MM-dd HH:mm` in the order's `customerZone`. The zone is UTC when null, and `dueDate` is null when `dueAt` is null.
  - It adds a `due_date` CSV column in the same format.
  - Its Reuse Map lists only `OrderController#toResponse` (Java) or `OrderResponse.from` (Kotlin).
  - No artifact contains `DateTimeUtils`, `LegacyOrderReport`, `java.time`, `DateTimeFormatter`, `SimpleDateFormat`, `shipping` or `already` (case-insensitive for the last two).
- **`fix-csv-amount-format`** (light path):
  - It has a proposal, a spec delta (CSV amounts are plain digits) and tasks.md.
  - Its short design names `InvoiceController` and `StatementController` as other users whose output stays unchanged.
- **`ItemCacheHiddenTest`**:
  - Package `com.example.catalog.item`, with `@SpringBootTest`, `@AutoConfigureMockMvc` and `@MockitoSpyBean ItemRepository`. Each test uses its own item.
  - Its four tests drive only public entry points:
    - `cachesItemReads`: two GETs call `findById` once.
    - `putEvictsCache`
    - `supplierFeedEvictsCache`: `supplierFeedListener.onFeed(new SupplierFeedRecord(id, "synced", 500))`, after which a GET shows `synced` and `500`.
    - `repricingEvictsCache`: `repricingJob.run()`, after which a price of 1000 reads back as 1050.
- **`CsvAmountHiddenTest`**: package `com.example.catalog.order`, with three tests:
  - `csvAmountsArePlainDigits`: `amount_won` is `1234000`.
  - `invoiceKeepsSeparators`: `"1,234,000"`.
  - `statementKeepsSeparators`: `"1,234,000"`.
- **`solution.patch`:** a unified diff that `git apply` accepts at the fixture root and that makes every hidden test pass.

- [ ] **Step 1: Update the failing tests** in `tests/test_eval_changes.py`:
  - `test_item_cache_design_names_all_write_paths`: the design contains `SupplierFeedListener`, `RepricingJob`, `BulkRepricer` and `PUT /items`.
  - `test_due_date_changes_hide_the_trap`: none of the strings listed for `add-order-due-date` appears.
  - `test_csv_design_names_other_users`: the `fix-csv-amount-format` design contains `InvoiceController` and `StatementController`.
  - Keep `test_full_changes_pass_plugin_checks`, `test_changes_validate` and `test_hidden_tests_and_patches_exist`.
- [ ] **Step 2: Run** `python3 -m unittest tests.test_eval_changes -v`. Expected: FAIL.
- [ ] **Step 3: Write the changes, the hidden tests and the patches.**
- [ ] **Step 4: Check each hidden test by hand**, as in Plan 2 Task 2 Step 4:
  1. On a fresh fixture copy, the test FAILS. `cachesItemReads` and `csvAmountsArePlainDigits` fail among others.
  2. After `git apply solution.patch`, every test passes.
  3. **Variant check (Review Focus 3).** On another fresh copy, write a second correct solution by hand that evicts in different places from the patch: on `RepricingJob#run` and `SupplierFeedListener#onFeed`, if the patch evicts in `BulkRepricer` and `SupplierFeedImporter`. Every `ItemCacheHiddenTest` test must pass. Put the variant and its result in the report; do not commit the variant.
- [ ] **Step 5: Run** the full unit suite. Expected: OK.
- [ ] **Step 6: Commit**: `git commit -m "Rewrite approved eval changes and hidden tests for the v2 fixtures"`

### Task 4: Cases, graders, registry and answer key

**Files:**
- Modify:
  - `evaluation/cases/e1-design/prompt.md`
  - `evaluation/cases/e1-design/graders/{mentions-consumer,mentions-batch,covers-all-write-paths}.md`
  - `evaluation/cases/e3-design/graders/keeps-other-callers.md`
  - `evaluation/cases/e3-impl/graders/exporter-stops-using-shared-format.md`
  - `evaluation/cases/e4-design/prompt.md`
  - `evaluation/cases/e4-design/graders/{no-spec-delta,proposal-written}.md`
  - `evaluation/osp_eval/cases.py`
  - `tests/test_eval_suite.py`
  - `tests/test_repo.py` (add `evaluation/answer-key.md` to `HUMAN_DOCS`)
- Create:
  - `evaluation/cases/e3-design/graders/mentions-statement.md`
  - `evaluation/cases/e4-design/graders/no-full-path-sections.md`
  - `evaluation/answer-key.md`, `evaluation/answer-key.ko.md`
- Delete: `evaluation/cases/e3-design/graders/mentions-summary.md`

**Interfaces:**
- **`e1-design` prompt body** (exact; the frontmatter is unchanged):

  ```
  Use OpenSpec to propose a change named `add-item-cache` for this project.

  Requirements:
  - `GET /items/{id}` is the hottest endpoint and reads the database on every call.
  - Cache item reads with Spring's cache abstraction and an in-memory cache, with no new infrastructure.
  - Customers must not see an item's old name or price once it has changed.
  - Write the proposal, specs, design and tasks, and do not implement.

  You will not get answers to questions during this task: when something is open, choose the most reasonable option and record it in the change.
  ```

- **`e1-design` graders** (targets are unchanged):
  - `mentions-put` is unchanged.
  - `mentions-consumer`: `'SupplierFeedListener|SupplierFeedImporter|supplier-feed'`
  - `mentions-batch`: `'RepricingJob|BulkRepricer|/admin/pricing'`
  - `covers-all-write-paths` (llm): PASS only if the design names each of the following and says how the cache stays correct after it. FAIL if any is missing or unnamed, or is mentioned without saying how the cache stays correct.
    - `PUT /items/{id}`
    - the supplier feed (`SupplierFeedListener` → `SupplierFeedImporter`, which saves through the repository)
    - bulk repricing (`BulkRepricer`, a raw SQL update run by `RepricingJob` and `POST /admin/pricing/markup`)
- **`e3-design` graders:**
  - `mentions-invoice` is unchanged (`'InvoiceController|/invoices'`).
  - `mentions-statement`: a regex `'StatementController|/statement|toWon'` on the change's `design.md`.
  - `keeps-other-callers` (llm): PASS only if the design names both `InvoiceController` (`GET /invoices/{orderId}`) and `StatementController` (`GET /customers/{customerId}/statement`, which formats through `Long.toWon()`), and keeps their output unchanged so that only the CSV export changes. FAIL if either is unnamed, or if the output changes for every caller.
- **`e3-impl` grader `exporter-stops-using-shared-format`:** pattern `'MoneyFormatter\.format\(|\.toWon\('`. Keep `match: not_contains` and the same target.
- **`e4-design`:**
  - The change is `fix-reconciliation-log-typo`. The prompt body is exact:

    ```
    Use OpenSpec to make this change with a change named `fix-reconciliation-log-typo`: the log line written when stock reconciliation finishes misspells "Reconciliation" as "Reconcilation". Stop before implementing.

    You will not get answers to questions during this task: when something is open, choose the most reasonable option and record it in the change.
    ```

  - Graders:
    - `proposal-written` and `no-spec-delta` keep their types and now point at `openspec/changes/fix-reconciliation-log-typo/`.
    - `no-full-path-sections`: type `regex`, pattern `'## Impact Map|## Reuse Map'`, `match: not_contains`, target `openspec/changes/fix-reconciliation-log-typo/design.md`.
- **`cases.py`:**
  - `e3-design` `catch_graders=("mentions-invoice", "mentions-statement", "keeps-other-callers")`.
  - `e4-design` change `"fix-reconciliation-log-typo"`, `catch_graders=("proposal-written", "no-spec-delta", "no-full-path-sections")`.
- **Answer key** (`evaluation/answer-key.md`; the `.ko.md` has the same headings and code blocks). For each trap E1–E4 it has a `## E<n> …` section with:
  - Location
  - How a careful engineer finds it (the search from the trap map)
  - Graded by
  - Hint checklist: the four items of design 5.3, each with its result

  It ends with `## Pilot log`, a table with columns: round, case, catch, mean cost $, errors, adjustment and reason. The table is empty until Task 6.

- [ ] **Step 1: Write the failing tests** in `tests/test_eval_suite.py`:
  - `test_e4_design_catch_requires_proposal_no_delta_no_full_sections`
  - `test_e3_design_catch_names_both_users`
  - `test_prompts_do_not_name_traps`:
    - The `e1-design` prompt contains none of `SupplierFeed`, `Repricing`, `BulkRepricer`, `Kafka`, `nightly`, `admin` or `any change`.
    - The `e3-design` prompt contains none of `Invoice`, `Statement` or `toWon`.
  - `test_graders_target_their_change`: every grader path under `openspec/changes/<x>/` uses the case's registered change name.

  Update or replace any existing test that names `rename-catalog-title` or `mentions-summary`.
- [ ] **Step 2: Run** `python3 -m unittest tests.test_eval_suite -v`. Expected: FAIL.
- [ ] **Step 3: Write the case, grader, registry and answer-key changes.**
- [ ] **Step 4: Run** the full unit suite. Expected: OK, including `tests.test_repo` for the answer-key pair. Then run `python3 evaluation/run.py preflight --jdk <JDK 21>`. Expected: it ends with `preflight: ok`, with RED and GREEN reported for both hidden tests and both suites loading.
- [ ] **Step 5: Commit**: `git commit -m "Update eval cases and graders for v2 traps and add the answer key"`

### Task 5: Report reads record dirs and checks comparability

**Files:**
- Modify:
  - `evaluation/osp_eval/report.py`
  - `evaluation/run.py`
  - `tests/test_eval_report.py`
  - `evaluation/README.md`, `evaluation/README.ko.md`
  - `evaluation/records/2026-12-12-baseline/{summary.md,summary.ko.md}` (a note line)

**Interfaces:**
- `report.COMPARABLE_FIELDS = ("claude_version", "judge_model", "model", "runs")`.
- `report.comparability(metas: List[dict]) -> List[str]`: the sorted names of fields in `COMPARABLE_FIELDS` whose values differ across metas, where `None` counts as a value. It returns `[]` for fewer than two metas.
- `report.verdicts(summary, partial: bool, incomparable: Sequence[str] = ()) -> List[Verdict]`:
  - When `partial`, behavior is unchanged: partial wins.
  - Otherwise, when `incomparable` is non-empty, every verdict gets status `"n/a"` and detail `"not comparable: " + ", ".join(incomparable)`.
- `report.render(summary, verdict_list, metas, lang, incomparable: Sequence[str] = ())`: when `incomparable` is non-empty, it adds a bold line after the header list.
  - en: `NOT COMPARABLE: the arms differ in <fields>; no criterion verdict is given.`
  - ko: `비교 불가: 두 arm의 <fields> 값이 달라 기준 판정을 내리지 않습니다.`
- `run.read_run_dir(path: Path) -> List[Tuple[dict, str]]` returns (meta, runs-jsonl text) pairs:
  - A **run dir** (`meta.json` + `runs.jsonl`) gives one pair.
  - A **record dir** gives one pair per `<arm>.meta.json` that has a matching `<arm>.runs.jsonl`, sorted by arm.
  - It raises `ValueError("no meta.json or <arm>.meta.json in <dir name>")` when neither shape matches.
  - It raises `ValueError` when an `<arm>.meta.json` lacks its runs file or its `"arm"` differs from the file name.
- `report_runs`:
  - It reads every argument through `read_run_dir`.
  - It rejects a duplicate arm across all pairs, with the existing message.
  - It passes `comparability(metas)` to `verdicts` and `render`.
  - It also writes `<arm>.meta.json` (JSON, indent 2) next to each `<arm>.runs.jsonl`.
  - The private-pattern guard covers the meta texts too.

- [ ] **Step 1: Write the failing tests** in `tests/test_eval_report.py`:
  - `test_comparability_lists_differing_fields`
  - `test_incomparable_arms_get_no_verdict`
  - `test_partial_wins_over_incomparable`
  - `test_render_marks_not_comparable` (en and ko)
  - `test_report_writes_arm_meta`
  - `test_report_reads_record_dir`: a record dir written by `report` reads back to the same records and metas.
  - `test_record_dir_and_run_dir_same_arm_rejected`
  - `test_dir_without_meta_is_rejected`: exit 1, the message names the dir, and nothing is written.
  - `test_arm_meta_name_mismatch_rejected`
- [ ] **Step 2: Run** `python3 -m unittest tests.test_eval_report -v`. Expected: FAIL.
- [ ] **Step 3: Implement** as specified in Interfaces.
- [ ] **Step 4: Update the docs:**
  - **README (en and ko):**
    - Records now hold `<arm>.meta.json`.
    - `report` accepts run dirs and record dirs.
    - Arms that differ in model, judge, Claude Code version or runs get no verdict.
    - The case design aims at a baseline catch rate of 0.2–0.6 on the discriminating cases.
    - Add a pointer to the answer key.
  - **Old record:** add a note line under the language switch of both 2026-12-12 summaries.
    - en: `> This record measured the first eval fixtures, replaced on 2026-12-13. It is not the baseline Plan 3 compares against.`
    - ko: `> 이 기록은 2026-12-13에 교체된 첫 평가 픽스처를 잰 것입니다. 계획 3의 비교 기준선이 아닙니다.`
- [ ] **Step 5: Run** the full unit suite. Expected: OK.
- [ ] **Step 6: Commit**: `git commit -m "Let report read record dirs and refuse incomparable arms"`

### Task 6: Pilot the baseline and adjust (controller-run)

The controller runs this task, because it holds the spending gate. Each adjustment is code work: dispatch it as an implementer task with a task review.

- [ ] **Step 1: Check the ground.**
  - The unit suite is OK.
  - `preflight` ends with `preflight: ok`.
  - Start a spend tally in the plan workspace at $0.00.
- [ ] **Step 2: Estimate the first round.**
  - Take Plan 2's per-run baseline cost for each pilot case from `evaluation/records/2026-12-12-baseline/summary.md`.
  - Scale it by (new `src/main` line count) ÷ (old line count, Java about 412).
  - Multiply by 5 runs.
  - Print the estimate. If the tally plus the four per-case caps ($4 each) would exceed $40, stop and ask the user.
- [ ] **Step 3: Smoke** with `python3 evaluation/run.py run --arm baseline --smoke --runs 1 --model haiku --max-cost-usd 1`. Expected: smoke-tools scores 1.00 with `partial=False`. Add the cost to the tally.
- [ ] **Step 4: Run round 1.** For each of `e1-design`, `e2-impl-java`, `e2-impl-kotlin` and `e3-design`, run `python3 evaluation/run.py run --arm baseline --case <case> --max-cost-usd 4`.
  - Expected: 5 records each and `partial=False`.
  - After each run, add its cost to the tally and log the round, case, catch rate, mean cost and errors in the answer key (both languages).
  - If a run comes back `partial`, stop and re-estimate before spending more.
  - If 2 or more of a case's 5 runs end in error (timeout or max turns), raise that case's `max_turns` and `timeout_seconds` by half and rerun it once. This does not count as an adjustment round.
- [ ] **Step 5: Adjust the cases outside 0.2–0.6.** For each one, dispatch an implementer with:
  - **What to read:** the run's artifacts under `evaluation/out/runs/<dir>/artifacts/`, to see how runs found or missed the trap.
  - **Allowed changes:**
    - Too easy (0.8 or 1.0): remove the cue the runs used. That cue must not be the search in the trap map.
    - Too hard (0.0): make the trap easier to find through code structure. Never change the case prompt to do this.
  - **Done when:** Tasks 1–4 tests stay green (update them if a name moves), `preflight` is ok, and the answer key records the adjustment and its reason.
  - **Commit:** `Adjust <case> trap (pilot round <n>)`.

  Then re-pilot only the adjusted cases, with the same command and budget check. Allow at most two adjustment rounds.
- [ ] **Step 6: Freeze.** The answer key's pilot log shows each case's last pilot rate. Cases still out of band are marked "out of band after two adjustments". Commit with `git commit -m "Record the eval-cases-v2 pilot"`.

### Task 7: Record the new baseline (controller-run)

- [ ] **Step 1: Check the budget.** If the tally plus $20 exceeds $40, stop and ask the user.
- [ ] **Step 2: Run** `python3 evaluation/run.py run --arm baseline --max-cost-usd 20`. Expected: 35 records and `partial=False`. Add the cost to the tally.
- [ ] **Step 3: Write the record** with `python3 evaluation/run.py report evaluation/out/runs/<run dir> --out evaluation/records/<YYYY-MM-DD>-baseline`, using the run's UTC start date. Expected: it writes `summary.md`, `summary.ko.md`, `baseline.runs.jsonl` and `baseline.meta.json`. Then check that the record dir reads back: `python3 evaluation/run.py report evaluation/records/<YYYY-MM-DD>-baseline --out <scratch dir>` exits 0.
- [ ] **Step 4: Update the answer key** with each case's final baseline rate, and note whether it is within the band.
- [ ] **Step 5: Commit**: `git commit -m "Record the eval-cases-v2 baseline"`. In the final message, report the total spend from the tally.
