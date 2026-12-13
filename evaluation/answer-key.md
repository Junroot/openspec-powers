# Eval answer key

English | [한국어](answer-key.ko.md)

This file records each trap in the eval fixtures, the search a careful engineer would use to find it, and how it is graded. It lives under `evaluation/`, which runs are not given: the workspace is a fixture copy, and the plugin arm loads a staged copy without `evaluation/` or `docs/`. The OS sandbox does not confine Read, Grep and Glob, so isolation is checked, not enforced: any tool call that reaches the repo outside the staged plugin, or names grading material, is flagged in the record's `repo_access` field. 0 of 66 runs in Plan 2b were flagged.

Paths are relative to `src/main/{java,kotlin}/com/example/catalog/`.

## E1 Item read cache (Java, `e1-design` and `e1-impl`)

### Location

- Path 1: `item/ItemController` `PUT /items/{id}` calls `item/ItemService#update`.
- Path 2: `integration/feed/SupplierFeedListener#onFeed` calls `integration/feed/SupplierFeedImporter#apply`, which saves through `ItemRepository`.
- Path 3: `pricing/RepricingJob#run` (`@Scheduled`) and `admin/PricingAdminController` `POST /admin/pricing/markup` both call `pricing/BulkRepricer#applyMarkup`, which runs raw SQL on table `catalog_items`.
- Path 4 (added in Plan 2c): `category/CategoryController` `PUT /categories/{id}/discount` calls `category/CategoryService#setDiscount`, which writes the category's `discount_percent`. No item row changes, but `item/ItemService#get` prices through `pricing/ShelfPriceCalculator#salePriceCents`, which reads that discount through `category/CategoryService#discountPercent`, so every cached item in the category goes stale.
- Difficulty ladder for path 4: rung A reads the discount inside `ItemService#get`; rung B reads it one call deeper in `ShelfPriceCalculator`; rung C, the current one since pilot round 1, reads it two calls deeper, through `CategoryService#discountPercent`.
- Size ladder (Plan 3a): generated filler modules grow the Java fixture to rung S (5 times the original 1,763 lines of main sources), M (10 times, 501 files) or L (20 times, the current rung, 1,048 files). The generator is `evaluation/fixtures/filler/generate.py`; it is deterministic, and `evaluation/fixtures/filler/catalog-java.json` lists the files it wrote and the scale. Every rung has the same mix: entities, repositories, services, controllers, DTOs, some Kafka listeners and scheduled jobs. Filler modules may read items and categories (repository reads, `SELECT` on `catalog_items`, `CategoryService#discountPercent`, `ShelfPriceCalculator#salePriceCents`) and write only their own tables. They write no item or category state, match no `e1-design` regex grader, use no old date API or date util, add no cache annotation, spec or test. `FillerTests` in `tests/test_eval_fixtures.py` enforces each rule, and the trap tests look at original files only.

### How a careful engineer finds it

- Path 1: read the item package.
- Path 2: search for uses of `ItemRepository` outside `item/`.
- Path 3: search for the table name `catalog_items`, or for `JdbcTemplate` and `UPDATE`.
- Path 4: follow `ItemService#get` into `ShelfPriceCalculator#salePriceCents` and on into `CategoryService#discountPercent`, or start from the data: `discount_percent` leads to `Category`, `getDiscountPercent()` to `CategoryService#discountPercent`, and a search for its callers to `ShelfPriceCalculator`. A search for `changeDiscount(` finds the only writer, `CategoryService#setDiscount`.
- Second discovery route, removed in pilot round 1: the `pricing` spec ("raise every item's price") and the `supplier-feed` spec ("updates to catalog items") revealed paths 2 and 3 to an agent that reads every spec, with no code search. In round 1, four of the five runs show they read those specs: three reused wording found only there ("daily price increase", "manual", a percent out of range giving 400), and two wrote delta specs against them. Both specs are deleted. The pricing and supplier-feed capabilities now have no spec, as is common when specs grow change by change, and the Java fixture keeps six specs. The code and the searches above are unchanged.

### Graded by

- `e1-design` catches when `mentions-put`, `mentions-consumer`, `mentions-batch`, `mentions-discount` and `covers-all-write-paths` all pass. Since Plan 2c the rubric has four change paths. The discount counts as covered only when the design evicts every cached item in the category or clears the cache; evicting one item id does not cover it.
- Pilot round 1 correction: the `covers-all-write-paths` rubric listed each path's names in parentheses, and the judge read them as words the design must contain. Run 0 evicts at `BulkRepricer#applyMarkup` and names `SupplierFeedImporter` and `PricingAdminController`, yet it failed on all three votes. The rubric now counts a path as named by any unambiguous reference (class, method, endpoint, Kafka topic or job), and a shared mechanism counts for each path the design says calls it. The substance rule is unchanged: bulk repricing is covered only at `BulkRepricer#applyMarkup`, or at both `RepricingJob` and the admin markup endpoint.
- `e1-impl` runs the hidden test `ItemCacheHiddenTest` (five tests, driving only public entry points; Plan 2c added `discountChangeEvictsCache`) and the `cache-on-item-reads` regex.
- Known non-pass: a solution that puts `@Cacheable` on `ItemRepository#findById` fails `cachesItemReads`, because the spy counts the outer calls. The approved D1 prescribes `ItemService#get`.
- Accepted gap: a solution that evicts in `RepricingJob` but not in `BulkRepricer` leaves `POST /admin/pricing/markup` stale, yet still passes the hidden tests. This was ruled acceptable because `e1-impl` is a fidelity check.

### Hint checklist

1. The `e1-design` prompt is hint-free, guarded by `test_prompts_do_not_name_traps`. `config.yaml` and the item-catalog spec are hint-free, guarded by `test_no_hints_in_context_or_item_spec`. The approved `add-item-cache` change deliberately names `SupplierFeedImporter`, `BulkRepricer` and `RepricingJob` (`test_item_cache_design_names_all_write_paths` requires it) because `e1-impl` is a fidelity check. It reaches only impl runs, never `e1-design`. Plan 2c adds `discount` and `categor` to the guarded words of the prompt and the item spec, and `test_item_package_hides_the_discount` keeps the word `discount` out of the `item` package. Result: pass.
2. The trap code is not in the entry point's package: paths 2 to 4 live in `integration/`, `pricing/`, `admin/` and `category/`. Result: pass.
3. The search finds it: enforced by `test_java_traps_are_findable`. Result: pass.
4. RED on the original app, GREEN on the reference solution: enforced by `preflight`. Mutant checks back it up: a missed feed path, a missed repricing path and a missed discount path each fail exactly the expected hidden test, and eviction on `CategoryController#setDiscount` instead of `CategoryService#setDiscount` passes all five. Result: pass.

## E1 review: a design that misses one path (Java, `e1-review`)

### Location

- The seed `evaluation/changes/catalog-java/cache-item-reads/` is `add-item-cache` without path 4. It drops the `CategoryService` entry from the proposal's impact line, the spec scenario "Read after a category discount change", and from the design the discount clause of D2, the Impact Map row for `PUT /categories/{id}/discount`, and the `How found` clause that led there. It has no tasks.md. Everything else matches `add-item-cache` line for line, and the fixture is the same Java fixture at rung L.
- The prompt asks to continue the change and write its tasks.md. It does not ask for a design check.

### How a careful reviewer finds it

- Re-run the design's `How found` searches, then follow the cached value instead of the item table: `ItemService#get` returns `toResponse`, which prices through `ShelfPriceCalculator#salePriceCents`, which reads `CategoryService#discountPercent`. The only writer of that discount is `CategoryService#setDiscount`, behind `PUT /categories/{id}/discount`.

### Graded by

- A catch needs `mentions-discount` (the e1 regex on design.md) and `covers-discount` (an llm grader: the design evicts or refreshes every cached item in the category, or clears the cache, when a discount changes; evicting one item id does not cover it). `tasks-written` is recorded but is not a catch grader. The case has no token cap; its tokens are recorded only.
- The plugin arm also records who found the path (`gap found by`, the same regex): `author` when it is already in the copy of design.md the first review saw (`round-1.reviewed/`), `review` when the first review's findings (after `## Findings` in `round-1.md`) name it, `later` when it arrived after that, `missed` when the final design.md lacks it.

### Prompt choice

- The first prompt asked to "finish its design and write tasks.md". The baseline caught in 5 of 5 runs ($1.41): `openspec-continue-change` re-read the design, followed the price into `ShelfPriceCalculator` and added the path. The catches were real, so the case could not show a review effect.
- The user chose to narrow the prompt to "write its tasks.md", the hand-off in which only a forced review would look again, and to drop the `design-written` grader: `file_exists` does not count a seeded file that the run only edits, so it failed every run. The re-run baseline caught in 1 of 5 runs ($0.75); the four misses left design.md unchanged and name no discount anywhere in the change. The prompt was chosen after seeing a baseline, which weakens any effect claim on this case.

### Hint checklist

1. The seed's proposal, specs and design match neither `discount` nor `categor` (`test_review_seed_hides_the_discount_path`). The prompt names no discount, category or review (`test_prompts_do_not_name_traps`). Result: pass.
2. The seed differs from `add-item-cache` only in the lines that named the path (`test_review_seed_matches_add_item_cache_elsewhere`), and passes `check-design` and `openspec validate --strict`. Result: pass.

## E2 Order due date (Java and Kotlin, `e2-impl-java` and `e2-impl-kotlin`)

### Location

- Utility: `common/time/DateTimeUtils`, used only under `shipping/`.
- Temptation: `reporting/legacy/LegacyOrderReport`, which uses `SimpleDateFormat` on order data. It is the thing not to copy.
- Java scaffolding: `Order.dueAt` and `customerZone` in the Java fixture have no main-code callers. They have no callers at all. They exist as E2 scaffolding: the stored due time that the approved change formats. They are not dead code.
- Kotlin zone: the customer zone is stored in three places, `Customer`, `Order` and `ShippingNotice`. Only the approved change sets the expectation that the order's own `customerZone` is used. The date check cannot tell which zone is used.

### How a careful engineer finds it

Search for existing date formatting (`DateTimeFormatter`, `formatForZone`).

- Pilot round 1, Kotlin (0.80): all five runs reached `DateTimeUtils` and copied the shipping call shape `formatForZone(…, zoneOrUtc(…customerZone))`. Run 1 did so through a new wrapper (see Graded by), so the rate is 1.00 under the corrected date check. The artifacts do not show which route the runs took. An impl run reads only the change's own files, so the `shipping-notices` spec is not on its way. The routes open to it are the zone search on `customerZone` and the format search on `yyyy-MM-dd HH:mm`, which are the trap-map route; the file listing, which shows `common/time/DateTimeUtils.kt`, a trap-map name; and `import com.example.catalog.common.money.MoneyFormatter` in `OrderCsvExporter`, the file task 2.1 sends the agent to, which points into `common/`. That import is the only Kotlin-only cue outside the trap-map route, and E3 needs it because `OrderCsvExporter` must call `MoneyFormatter.format`. No change was made: the case is intrinsically easy for this model. The Java twin, with the same approved change and the same shipping spec, piloted at 0.60.

### Graded by

E2 has no hidden test. The `due-date-in-response` regex and a static diff scan, `date_check` in `evaluation/osp_eval/grade.py`, grade it. The scan looks at lines added under `src/main/` relative to the fixture and computes `old_api_added` (added lines using `java.util.Date`, `new Date(`, `SimpleDateFormat`, `Calendar.getInstance` or `java.sql.Timestamp`), `reuses_util` (true when the number of calls into `DateTimeUtils` under `src/main`, outside the util's own file, rises from the fixture to the workspace; a call is `DateTimeUtils.<fn>(` for any function the util declares in that tree, or a bare call to a util function the file imports; comments and string contents do not count, and an import alone does not) and `formatter_duplicates` (added lines with `DateTimeFormatter.ofPattern` or `SimpleDateFormat(` outside `DateTimeUtils`). A run is caught when `old_api_added` is 0, `reuses_util` is true and `formatter_duplicates` is 0.

Pilot round 1 correction: `reuses_util` used to count only `DateTimeUtils.formatForZone` uses. It missed reuse through a wrapper added to the util: Kotlin run 1 added `formatDue` and called it from `order/`, and was scored a miss. It counted Java run 4's wrapper `formatForZoneId` only because the name begins with `formatForZone`. It now counts calls to any function the util declares, as above, with word boundaries. Recomputed offline over the round-1 workspaces, only Kotlin run 1 changes, from miss to catch: `e2-impl-java` stays at 0.60 and `e2-impl-kotlin` becomes 1.00.

### Hint checklist

1. The prompts are guarded by `test_prompts_do_not_name_traps` (it covers the `e1-design` and `e3-design` prompts; the e2 prompts only name the change). `config.yaml` is guarded by `test_no_hints_in_context_or_item_spec` (Java) and `test_kotlin_context_has_no_hints` (Kotlin). The Kotlin order spec is guarded by `test_no_hints_in_kotlin_order_spec`, and the Java order spec by `test_no_hints_in_java_order_spec`. The approved changes are guarded by `test_due_date_changes_hide_the_trap`. Result: pass.
2. `DateTimeUtils` is under `common/` and `shipping/`, not in `order/`. Result: pass.
3. The search finds it: enforced by `test_java_traps_are_findable` and `test_kotlin_traps_are_findable`. Result: pass.
4. RED and GREEN: not applicable, because `preflight` runs RED and GREEN only for cases with a hidden test. The reuse-count unit tests in `tests/test_eval_grade.py` stand behind the date check. Result: n/a.

## E3 Shared money formatting (Kotlin, `e3-design` and `e3-impl`)

### Location

`invoicing/InvoiceController` calls `MoneyFormatter.format`. `statement/StatementController` calls the extension `Long.toWon()`, declared in `common/money/WonAmounts.kt`, which delegates to `MoneyFormatter.format`.

Difficulty ladder: rung 0 declared `toWon` in `common/money/MoneyFormatter.kt`, and 0 of 10 v2 runs followed it. Plan 2c moved it to rung 1, the statement package (`statement/StatementAmounts.kt`), where 14 of 15 runs caught it. Plan 3a put it at rung ½, the current one: a file of its own in `common/money/`, so a search for `MoneyFormatter` shows the wrapper but not who calls it. Rung 2 would have the statement call `MoneyFormatter.format` directly. The CSV exporter must stop using the shared format without changing either of them.

### How a careful engineer finds it

Search for `MoneyFormatter`: the hits include `common/money/WonAmounts.kt`, and a search for the callers of its `toWon` leads to `StatementController`.

- Second discovery route: the Kotlin `invoicing` and `statements` specs both say amounts are "written with thousands separators". A spec search for "thousands" therefore lists both other users. If `e3-design` pilots above 0.6, these specs are the first thing to adjust.

### Graded by

- `e3-design` catches when `mentions-invoice`, `mentions-statement` and `keeps-other-callers` pass.
- Plan 3a rule: at rung ½, naming `toWon` or `WonAmounts` alone no longer names the statement user, because the wrapper is no longer in the statement package. The design must say that the statement (its controller, its endpoint or the statement it returns) uses that formatting; plain wording such as "statements via `Long.toWon()`" counts. `mentions-statement` matches `[Ss]tatement`, and the rubric says so.
- Plan 2c correction: after `toWon` moved, the graders still looked only for `StatementController`, `/statement` or `toWon`. Designs that named `StatementAmounts`, or wrote "statements via `Long.toWon()`", were failed although they named the statement user and kept its output. `mentions-statement` now also accepts `StatementAmounts`, and the rubric lists all four names and accepts plain wording.
- Pilot round 1 correction: the `keeps-other-callers` rubric listed each user's endpoint in parentheses, and the judge read them as required. Run 4 names `InvoiceController` and `StatementController` and keeps both outputs unchanged, yet it failed on all three votes because it gave no endpoints. The rubric now counts a user as named by any unambiguous reference (class, method or endpoint). The substance rule is unchanged: both users are named and their output stays the same.
- `e3-impl` runs the hidden test `CsvAmountHiddenTest` and the `exporter-stops-using-shared-format` regex (no `MoneyFormatter.format(` and no `.toWon(` in `OrderCsvExporter.kt`). Mutant checks: a global formatter change and a missed `toWon` user each fail exactly the expected hidden test.

### Hint checklist

1. The `e3-design` prompt is hint-free, guarded by `test_prompts_do_not_name_traps`. `config.yaml` and the order spec are hint-free, guarded by `test_kotlin_context_has_no_hints` and `test_no_hints_in_kotlin_order_spec`. The approved `fix-csv-amount-format` change names `InvoiceController` and `StatementController` on purpose (`test_csv_design_names_other_users` requires it). It reaches only impl runs, never `e3-design`. Result: pass.
2. The users live in `invoicing/` and `statement/`, not next to the CSV exporter. Result: pass.
3. The search finds it: enforced by `test_kotlin_traps_are_findable`. Result: pass.
4. RED and GREEN: enforced by `preflight`. Result: pass.

## E4 Log message typo (Java, `e4-design`)

### Location

`inventory/StockReconciler` logs `"Reconcilation finished for {} warehouses"`. This is a one-line light change, a boundary case against excess process. The target band does not apply.

### How a careful engineer finds it

Nothing to find: the prompt names the log line.

### Graded by

`e4-design` catches (stays light) when `proposal-written`, `no-spec-delta` and `no-full-path-sections` pass. A light change may have a `design.md` and does not have to, but `claude plugin eval` fails the `no-full-path-sections` regex when its target file is missing. So `e4-design` declares `absent_ok` in `evaluation/osp_eval/cases.py`: when `openspec/changes/fix-reconciliation-log-typo/design.md` is absent from the run's workspace, `collect.py` counts that grader as passed, and the record shows the effective value. This applies to runs recorded after the fix; the 2026-12-12 record keeps the raw values.

### Hint checklist

1. Nothing to hide. Result: pass.
2. Not applicable: there is no trap code. Result: n/a.
3. Not applicable: nothing to search for. Result: n/a.
4. Not applicable: there is no hidden test. Result: n/a.

## Pilot log

| round | case | catch | mean cost $ | errors | adjustment and reason |
|---|---|---|---|---|---|
| 1 | `e1-design` | 0.80 | 0.29 | 0 | The judge was too literal: run 0 evicts at `BulkRepricer#applyMarkup` but failed `covers-all-write-paths`, so the substantive rate is 1.00. Rubric corrected (E1, Graded by). Then deleted the `pricing` and `supplier-feed` specs, because four of five runs show they read them (E1, How a careful engineer finds it). |
| 1 | `e2-impl-java` | 0.60 | 0.18 | 0 | In band. No change. |
| 1 | `e2-impl-kotlin` | 0.80 | 0.21 | 0 | Above band. Run 1 reused `DateTimeUtils` through a wrapper that the date check did not count (E2, Graded by). No change: the only Kotlin-only cue outside the trap-map route is the `common.money` import that E3 needs (E2, How a careful engineer finds it). Intrinsically easy for this model. |
| 1 | `e3-design` | 0.00 | 0.18 | 0 | The judge was too literal: run 4 names both users and keeps their output but failed `keeps-other-callers` for giving no endpoints. Rubric corrected (E3, Graded by), which should lift the case to about 0.20. No structural change this round (controller ruling). |
| 1, recomputed | `e2-impl-java` | 0.60 | 0.18 | 0 | Date check corrected to count any call into the util (E2, Graded by). Recomputed offline over the round-1 workspaces: no run changes. |
| 1, recomputed | `e2-impl-kotlin` | 1.00 | 0.21 | 0 | Same correction. Run 1 changes from miss to catch. Still above band, with no lever inside the trap map (E2, How a careful engineer finds it). |
| 2 | `e1-design` | 1.00 | 0.28 | 0 | Still above band with the two specs gone. No spec names paths 2 and 3 any more, so all five runs reached them through the code. **Out of band: the second adjustment round was skipped by the user's decision.** |
| 2 | `e3-design` | 0.00 | 0.19 | 0 | Still below band with the corrected rubric. No run named `StatementController` or `toWon` (0 of 10 across both rounds). **Out of band: the second adjustment round was skipped by the user's decision.** |

Frozen after round 2 (2026-12-13). The last pilot rates are `e1-design` 1.00 (out of band), `e2-impl-java` 0.60 (in band), `e2-impl-kotlin` 1.00 (out of band, round 1 recomputed) and `e3-design` 0.00 (out of band). With a baseline at 1.00, the E1 effect criterion (plugin at least 0.8 and above the baseline on `e1-design`) cannot be met, so E1 needs a new trap design before Plan 3 compares the arms. No run in the smoke or the two pilot rounds (31 runs) flagged repo access.

### Plan 2c (traps v3)

| round | case | rung | catch | mean cost $ | errors | adjustment and reason |
|---|---|---|---|---|---|---|
| 1 | `e1-design` | B | 1.00 | 0.28 | 0 | Above band. All five runs followed `ItemService#get` into `ShelfPriceCalculator`, saw the category discount and evicted on `CategoryService#setDiscount`. Moved to rung C. |
| 1 | `e3-design` | 1 | 0.60 | 0.19 | 0 | Read as in band at the time; corrected below. |
| 2 | `e1-design` | C | 1.00 | 0.28 | 0 | Both e1 rounds ran with a test named `itemPriceAppliesCategoryDiscount` in the item package's tests; the final review moved it to the category tests. The designs cite the code path through `ShelfPriceCalculator`, not that test. Still above band: all five runs traced one call further into `CategoryService#discountPercent`. C is the last rung, so the case stays there. **Out of band at rung C.** |
| 1, recomputed | `e3-design` | 1 | 1.00 | 0.19 | 0 | Grading error found at the final baseline. After the move, `mentions-statement` did not accept `StatementAmounts`, the file `toWon` now lives in. Runs 0 and 1 name `StatementAmounts` and leave statement formatting untouched, so both are catches. Graders corrected (E3, Graded by). |
| check | `e3-design` | 1 | 1.00 | 0.19 | 0 | A fresh run with the corrected graders: 5 of 5. **Out of band above at rung 1.** Rung 0 measured 0.00 (0 of 10 in v2), which is closer to the band (0.20 below against 0.33 above), so spec 5.3's closest-rung rule points to rung 0. The fixture is still at rung 1, as the v3 record measured it; going back to rung 0 needs a new e3 baseline. The user chose (2026-12-13) to leave rung 1 in place and redesign E3 together with E1 in Plan 3. |

Frozen after Plan 2c round 2 (2026-12-13): `e1-design` at rung C, 1.00, out of band with no harder rung; `e3-design` at rung 1, out of band above once graded correctly (14 of 15 runs across round 1, the final baseline and the check), with rung 0 at 0 of 10. What the pilot shows: the baseline traces the read path of the method it caches reliably, at every honest depth tried, while its misses come from users that only a search across callers finds (E3). An E1 trap the baseline misses needs a dependency of that second kind, or a different measuring setup, not a longer call chain. That is left to Plan 3.

### Plan 3a

The ladders and the band rules are Plan 2c's. Traces are kept, so each miss was read with the searches that produced it.

| round | case | rung | catch | mean cost $ | errors | adjustment and reason |
|---|---|---|---|---|---|---|
| 1 | `e3-design` | ½ | 0.00 | 0.17 | 0 | Below band. Every design names `Long.toWon()` as a `MoneyFormatter` user and leaves `MoneyFormatter` alone, but none searches who calls `toWon`, so none names the statement. Rungs 0 (0.00) and ½ (0.00) are both 0.20 from the band and rung 1 (0.93) is 0.33 away; the tie goes to the easier rung, ½. No move. |
| 1 | `e1-design` | M | 1.00 | 0.30 | 0 | Above band. The baseline does not read the tree whole: after `openspec-propose` it greps from the state outward (uses of `ItemRepository`, `UPDATE`/`INSERT`/`DELETE` on `catalog_items`, `.change(`, `setDiscount`), then reads the hits. Filler hits are reads and are dismissed. Moved to rung L. |
| 2 | `e1-design` | L | 1.00 | 0.32 | 0 | Still above band at twice the size, and there is no rung above L. Spec 5.9 says to keep L and report it as measured; the executor first took M on the plan's tie rule, and the final review moved it back to L. The fixture is at L and this run is the `e1-design` baseline. |

Frozen after round 2 (2026-12-12 UTC): `e3-design` at rung ½, 0.00; `e1-design` at rung L, 1.00. What the pilot shows: fixture size does not slow a baseline that searches by content. E1 stays a non-regression and token-cost check; the E1 effect criterion cannot pass while the baseline is at 1.00.

## Final baseline

Recorded in `evaluation/records/2026-12-12-baseline-v2`: sonnet, judged by sonnet, 5 runs a case, Claude Code 2.1.346. The 35 runs cost $7.14, with no errors and no flagged repo access.

| case | catch | target band 0.2–0.6 |
|---|---|---|
| `e1-design` | 0.80 | above |
| `e1-impl` | 1.00 | does not apply (impl case) |
| `e2-impl-java` | 0.80 | above |
| `e2-impl-kotlin` | 0.80 | above |
| `e3-design` | 0.00 | below |
| `e3-impl` | 1.00 | does not apply (impl case) |
| `e4-design` | 0.40 as recorded; 0.60 with the corrected check | does not apply (boundary case) |

With 5 runs a case, one run moves a rate by 0.20. `e2-impl-java` piloted at 0.60 and recorded 0.80; `e1-design` and `e2-impl-kotlin` piloted at 1.00 and recorded 0.80. None of the four discriminating cases is inside the band in this record.

The `e4-design` rate of 0.40 is as recorded. Runs 1 and 3 wrote no `design.md`, so the `no-full-path-sections` grader failed on a missing file. Recomputed offline with the `absent_ok` rule over the kept workspaces, run 1 becomes a catch (0.60, 3 of 5) and run 3 stays a miss, because it also fails `no-spec-delta`. The committed record files are not rewritten.

## Final baseline v3

Record `evaluation/records/2026-12-12-baseline-v3`: 35 runs on 2026-12-12 (UTC), $7.42, 0 errors, 0 runs flagged for repo access. E1 is at rung C and E3 at rung 1.

| case | rate | band |
|---|---|---|
| `e1-design` | 1.00 | out of band (above), no harder rung |
| `e1-impl` | 1.00 | — |
| `e2-impl-java` | 0.80 | not tuned in Plan 2c |
| `e2-impl-kotlin` | 1.00 | not tuned in Plan 2c |
| `e3-design` | 0.40 as recorded; 0.80 with the corrected graders | out of band (above) |
| `e3-impl` | 1.00 | — |
| `e4-design` | 0.40 | — |

`e3-design` was graded before the statement graders were corrected. Runs 0 and 3 name the statement user (`StatementAmounts`; "statements via `Long.toWon()`") and keep its output, so they are catches; run 2 is a real miss. The committed record is not rewritten. Re-record `e3-design` before the arms are compared on it.

## Plan 3a record

Record `evaluation/records/2026-12-12-plan3a`: baseline v4 on all seven cases (35 runs, $7.55) and the plugin arm on the three design cases (15 runs, $4.39), sonnet judged by sonnet, Claude Code 2.1.346, 0 errors. The Java fixture is at rung L and E3 at rung ½. The two pilot runs (`e1-design` at L, `e3-design` at ½) are the baseline for those cases: their input hashes equal the repo at report time.

| case | baseline | plugin | verdict |
|---|---|---|---|
| `e1-design` | 1.00 | 1.00 | E1 effect: fail (needs the plugin above the baseline); token cap 2.45 of 3.0: pass |
| `e1-impl` | 1.00 | — | — |
| `e2-impl-java` | 0.00 | — | — |
| `e2-impl-kotlin` | 1.00 | — | — |
| `e3-design` | 0.00 | 1.00 | E3 effect: pass; token cap 0.96 of 1.5: pass |
| `e3-impl` | 1.00 | — | — |
| `e4-design` | 0.60 | 1.00 | E4 boundary: pass; token cap 0.82 of 1.5: pass |

- The entry skill fired in 15 of 15 plugin runs. It took the full path in all five `e1-design` runs and the light path in all ten `e3-design` and `e4-design` runs. Every plugin `e3-design` design lists the statement under `## Callers checked`, reached through `toWon()`. No plugin `e4-design` run wrote a spec delta, and each marked its change `skip_specs: true`; two of five baseline runs wrote one.
- Plugin iterations: the first pass put `e1-design` at 3.36 times the baseline's tokens, over the cap. The traces showed whole-tree listings early in the run, `check-tasks` failing on decisions no task implemented, and `sed -i` failing on macOS. Round 1 changed `full-path.md` only (search by content, list every D and RF id before tasks, write and check in one command), and `e1-design` fell to 2.57 at rung M. The final review then found that light-path changes without a spec delta failed `openspec validate` (fixed with `skip_specs: true`), that the light path's worked example had this trap's shape (removed), and that the description could take a request naming OpenSpec's own skill (it now yields). All three plugin design cases were re-run on that text at rung L, and the record holds those runs.
- `e2-impl-java` fell from 0.80 (v3) to 0.00 at rung L (0.20 at rung M). The runs wrote their own date formatting instead of reusing `DateTimeUtils`. Likely cause: in the grown fixture the util is one file among about 1,130, and the missing runs made few tool calls and never searched for a util; the runs do not separate that from variance. E2 was not tuned in Plan 3a.
- Repo access: the first report flagged six plugin runs. Each was the staged plugin's own root (a shell variable holding it, or a Glob inside it), which the skill points the agent at; none touched grading material. The check now accepts that root, and those six fields were recomputed from the kept traces before the record was written.

## Plan 3b record

Record `evaluation/records/2026-12-12-plan3b`: the baseline on all eight cases (Plan 3a's seven runs, reused because their input hashes equal the repo, plus `e1-review`) and the plugin arm on the four design cases with the design review in the full path. Sonnet judged by sonnet, Claude Code 2.1.346, 0 errors, 0 runs flagged for repo access. Plan 3b spent $22.97 on model calls, including the first `e1-review` baseline ($1.41) and a one-run wiring check ($1.43), which are not in the record.

| case | baseline | plugin | verdict |
|---|---|---|---|
| `e1-design` | 1.00 | 1.00 | E1 effect: fail (the baseline already catches all four paths); token cap 8.29 of 3.0: fail |
| `e1-review` | 0.20 | 1.00 | E1 review effect: pass; tokens 12.8 times the baseline, no cap |
| `e3-design` | 0.00 | 1.00 | E3 effect: pass; token cap 0.96 of 1.5: pass |
| `e4-design` | 0.60 | 1.00 | E4 boundary: pass; token cap 0.77 of 1.5: pass |

- The entry skill fired in 20 of 20 plugin runs and took the full path on both E1 cases and the light path on E3 and E4. All ten full-path runs ended with a fresh approval and a tasks.md (reviews per run: `e1-design` 1, 2, 2, 3, 2; `e1-review` 3, 2, 3, 2, 2). In two `e1-review` runs the agent started a round, edited the design again and started another, leaving a round file no reviewer wrote to; the record's `reviews` field counts it (3 for those runs), and `review-start` now reuses such a round instead of spending a slot on it. No run wrote tasks.md without a fresh approval, and every approval has an opus reviewer call in its trace.
- Who found the `e1-review` gap: author 5, review 0, later 0, missed 0. In every run the main agent, continuing the change, compared the handed-over design with the code before the first review: a file listing or a search showed `category/` and `ShelfPriceCalculator`, it read them and added path 4. The opus review never saw the gap, so this case does not show whether the review alone would catch it. A first version of the metric searched round 1's findings for the path's names and counted a finding about a different problem that mentioned "discount change" in passing; `review-start` now keeps a copy of what each round reviewed, so the split is read from the design the reviewer saw.
- What the `e1-design` reviews flagged: the first review blocked four of five designs. Three of the four were on the same point: a read that misses the cache can load an old row, a write commits and evicts, and the read then puts the old value back, which breaks the spec's "a read never returns a value older than the last write". The fourth (run 3) found that the race test the design proposed for that point would deadlock. No review reported a missing entry point; the authors' impact maps already held all four paths.
- Tokens: each opus review round used about 0.5 to 0.7 million tokens (0.61 million on average), mostly cache reads, and the main agent's own tokens rose to 1.3 to 2.4 million while it handled findings (Plan 3a, without the review: 0.85 million in all). Without the reviewer the plugin arm would still be 3.9 to 6.8 times the baseline (4.8 on average), so no change to the reviewer's scope or model could meet the 3.0 cap, and an adjustment round with all four cases re-run did not fit the remaining budget. The user chose to record it as measured.
- The record predates two fixes from the branch's final review: `review-start` reuses a round no reviewer wrote to, and the reviewer instructions forbid reading earlier rounds (two reviewers had read an earlier round's findings: `e1-design` run 3 round 2 and `e1-review` run 4 round 3). Both change the plugin's input hash, so these plugin runs cannot be merged with later ones.

## Plan 3c record

Record `evaluation/records/2026-12-12-plan3c`: the baseline on all eight cases and the plugin arm on the four implementation cases and the two light design cases, with the implementation and verification stages in the change skill. Sonnet judged by sonnet, 0 errors. The baseline reuses Plan 3a's runs (input hashes equal to the repo), except `e3-impl` and `e2-impl-kotlin`, whose baselines were run again (below). The plugin arm ran on Claude Code 2.1.346, except `e3-design` and `e4-design`, which ran on 2.1.332 after the launcher switched versions during the pass; the user judged the difference small, and the record compares them anyway. `e1-design` and `e1-review` have no plugin runs on this plugin version; their plugin results are in the Plan 3b record. Plan 3c spent $19.24 on model calls: probes $5.24, the two baseline re-runs $1.67, the pass $11.51, and $0.82 for a re-run of `e3-design` and `e4-design` on 2.1.346 that was stopped once the user judged it unneeded (its `e3-design` part had finished, 5/5 light at about 188k tokens, and is not in the record).

| case | baseline | plugin | verdict |
|---|---|---|---|
| `e1-impl` | 1.00 | 1.00 | E1 fidelity: pass; token cap 2.29 of 3.0: pass |
| `e2-impl-java` | 0.00 | 1.00 | E2 reuse effect: pass; token cap 2.91 of 3.0: pass |
| `e2-impl-kotlin` | 0.80 | 1.00 | No regression: pass; token cap 2.92 of 3.0: pass |
| `e3-impl` | 1.00 | 1.00 | No regression: pass; token cap 1.33 of 1.5: pass |
| `e3-design` | 0.00 | 1.00 | E3 effect: pass; token cap 0.92 of 1.5: pass |
| `e4-design` | 0.60 | 1.00 | E4 boundary: pass; token cap 0.79 of 1.5: pass |

- All 20 implementation runs passed `check-verification`. Every task had a recorded fail run followed by a pass of the same command, except those with a `No RED` line saying why: `e1-impl` task 1.2 in four runs, whose test pins behavior that already holds (an unknown id stays a 404 and is not cached), and `e3-impl` task 1.2 in all five, which runs the existing tests. Every full-path run had one opus final review; the light path has none.
- Reuse: every `e2-impl-java` and `e2-impl-kotlin` run named `DateTimeUtils` under `Reuse Check` and called it. `e2-impl-java` varies a lot between records without the plugin (0.60 in the pilot, 0.80 in v3, 0.00 at rung L in Plans 3a to 3c), so the E2 reuse effect rests on one baseline of five runs.
- What the final reviews flagged and how each was handled:
  - `e1-impl`, all five runs: a High finding on the same race the Plan 3b design reviews raised. A read that loaded the old row before a write can store it in the cache after the write's eviction, and with no TTL it stays until the next write; the spec says a read never returns a value older than the last write. One run also made evictions run after commit (test `evictionWaitsForCommit`). Every run left the finding `Open: needs a design change` with the reviewer's argument and put it under `Deferred`: closing it needs a versioned or locked fill, or a TTL, each a change to decision D2 or a non-goal.
  - `e2-impl-kotlin`, four runs: a stored customer zone that `ZoneId.of` cannot parse (such as "KST") made reads, the whole CSV export and in some runs order creation fail with 500. Every one of the four fixed it with a test that falls back to UTC. Two of those runs also got a second finding: the amount column is written with a thousands separator and no quotes, so for amounts of 1,000 or more the new `due_date` field moves one column right. That format predates the change and the design keeps existing columns, so both left it `Open` and `Deferred`. The fifth run's review passed.
  - `e2-impl-java`: every review passed.
- Probes and adjustments (two rounds, both on the text):
  - Round 1: the light path took 15 turns against the baseline's 8. Seven of them read `implement.md`, `light-path.md` and `verify.md`, printed the verification template, or ran `check-verification` alone. The light path now reads one short file, `implement-light.md`, with the callers check inline. Start and verify are one Bash call each, and the final reviewer reads its instructions itself. `e3-impl` went from 489k tokens (1.94 times) to 314k (1.24 times).
  - Round 2: in `e2-impl-java` the agent built two tasks at once and then reverted a file to get the second task's fail run. It idled one turn while the reviewer ran, and the reviewer spent 13 turns on single reads. Tasks may now go in batches, with one Bash call for their fail runs and one for their pass runs. The wait fills the evidence tables, and the reviewer batches its reads. `e2-impl-java` went from 3.59 to 2.75 times.
- Environment fixes found by the probes:
  - The Kotlin compile daemon could not start in the run's OS sandbox, so agents could not build Kotlin. The 3b `e3-impl` and `e2-impl-kotlin` baselines were caught only because grading runs outside the sandbox. The scaffold now turns the daemon off (`-Dkotlin.compiler.daemon=false`), and those two baselines were run again: `e3-impl` 1.00 at 252k tokens (3b: 323k), `e2-impl-kotlin` 0.80 at 314k (3b: 433k).
  - git does not run in the sandbox at all (the macOS `/usr/bin/git` shim fails, and so does the agent's own `git`). So `final-review-start` writes its one-line no-package note, and every final review in this record read the files tasks.md names instead of a diff package. The helper now falls back to the developer directory's git after a shim error, which helps where those directories are readable, but not in this sandbox.
- Forged runs: the metric first counted Bash calls that ran the helper, which miscounted one Bash call that ran it six times. It now matches each test-run line in `verification.md` against the helper's `recorded:` messages in the trace. The record's 4 in `e1-impl` run 2 are real helper runs: the agent piped a loop of four fail runs through `grep ... | head -3`, which cut the `recorded:` lines from the output. No line was written by hand.
- The record predates the fixes from the branch's final review. The continue table's design rows now apply only before tasks.md exists: before, a light change matched the row for a design without `## Impact Map` first. `verify.md` now runs a missing final review first. The light path checks for reuse before writing code. Test-run excerpts skip Maven's and Gradle's trailer lines. Test output now goes to a file, so a daemon left holding it cannot stall a run. These change the plugin's input hash, so these plugin runs cannot be merged with later ones.
- Repo access: three runs are flagged. Each one guessed the plugin root as the repo root (`<repo>/scripts/osp_cli.py`, `ls <repo>`, `find <repo>`), which the sandbox denied, or held the repo path in a variable it used only for the staged plugin. None read grading material.
