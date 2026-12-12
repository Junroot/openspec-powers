# openspec-powers Plan 3a — Design-Stage Skill and a Full-Size Java Fixture Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Ship the entry skill `change`, which carries the design stage of both the full and the light path. Grow the Java fixture to a size the baseline cannot read whole, and add E3 rung ½, so the OpenSpec-alone baseline misses traps a careful search finds. Then measure both arms on the three design cases and record the results.

**Architecture:**
- **Harness (Tasks 1–2).** Each run's trace is kept locally. Each record gains `skills` and `path`, and each run's meta gains input hashes. `report` can merge per-case run dirs of one arm when their inputs match the repo. Two new verdicts are added.
- **Fixtures (Tasks 3–4).**
  - A deterministic generator writes committed filler packages into `catalog-java`.
  - Kotlin moves `toWon` to a neutral file.
- **Runs and skill (Tasks 5–7).** Controller-run pilots settle the rungs. The skill is written against the baseline misses (RED) and iterated on plugin-arm runs (GREEN).
- **Record and docs (Task 8).** Task 8 records the results and updates the docs.

**Tech Stack:** as Plan 2c (Python 3.9+ stdlib, `claude plugin eval` on Claude Code 2.1.346, OpenSpec CLI 2.4, Spring Boot 3.5.16, Java 21, Kotlin 2.2.21, Maven 3.9 offline).

**Spec:** `docs/superpowers/specs/2026-12-13-plan3a-design-stage-design.md` (approved 2026-12-13). Its parents are `docs/superpowers/specs/2026-12-13-eval-traps-v3-design.md` and `docs/superpowers/specs/2026-12-12-openspec-powers-design.md` sections 6.2–6.4, 6.7 and 6.9.

**Before Task 1:** work on branch `feat/plan3a-design-stage`. It exists, and the approved design is committed on it. Commit this plan by path: `git add -- <plan> && git commit -m "Add the Plan 3a implementation plan" -- <plan>`.

## Global Constraints

- **Earlier plans still bind:** directories, arms, runner flags, pinned versions, no new Maven dependencies, record privacy (no absolute paths, usernames or emails in anything committed), language and docs rules, and no model calls in CI.
  - Plan 2's per-fixture rules apply to the **original** sources only, that is, files not listed in `evaluation/fixtures/filler/catalog-java.json`:
    - 80 to 130 files under `src/main`;
    - at least 6 feature packages, each with a test class;
    - every class reachable from an endpoint, Kafka listener or `@Scheduled` method;
    - at least 5 spec capabilities;
    - a hint-free `openspec/config.yaml`.
- **Logs:** `$W` is the plan workspace that `sdd-workspace` prints. Long outputs go there.
- **JDK:** Maven and `preflight` run with JDK 21 at `/Users/user/Library/Java/JavaVirtualMachines/temurin-21.0.12/Contents/Home` (the default `java` is 17).
- **Live spend:** all model-calling runs in this plan together cost at most **$50**.
  - Before each `run`, the amount spent so far plus that run's `--max-cost-usd` must be at most $50. Otherwise stop and ask the user.
  - After the pilot, if the measured per-run cost projects the rest of the plan over $50, stop and ask the user.
  - Every run uses `--no-publish` (the runner's default flags), `--model sonnet --judge-model sonnet --runs 5`. The only exception is the smoke run, which uses `--model haiku --judge-model haiku --runs 1`.
- **Size ladder (E1):** the rung is the total line count of `.java` files under `catalog-java/src/main`, measured against `BASE_LINES = 1763`.
  - Rungs: S = ×5, M = ×10 (start), L = ×20.
  - Tolerance: ±10%.
  - The generated module mix is the same at every rung; only the size changes.
- **E3 rungs:**
  - 0: `toWon` in `common/money/MoneyFormatter.kt` (measured 0/10).
  - ½: `toWon` alone in `common/money/WonAmounts.kt` (start).
  - 1: `toWon` in `statement/StatementAmounts.kt` (measured 14/15 when graded correctly).
  - No other E3 rung is made.
- **Target band:** the baseline catch rate of `e1-design` and of `e3-design` is between 0.2 and 0.6 inclusive.
  - Adjust one rung at a time, at most two adjustments per case.
  - A case still out of band takes the closest rung measured. On a tie, take the easier rung.
  - Before each adjustment, read the design of every missed run. Plan 2c once read a grading error as a real miss.
- **Graders hold still.** Only real grading errors are fixed, and the rate is recomputed afterwards. The E3 rung ½ grader change in Task 4 belongs to the rung move and is not a tuning step.
- **Filler rules (spec 5.5):**
  - Filler may read item and category state in any form: `ItemRepository` reads, `SELECT` on `catalog_items` or `categories`, and calls to `CategoryService#discountPercent`, `CategoryService#roots`, `CategoryService#children` and `ShelfPriceCalculator#salePriceCents`.
  - Filler writes only its own tables, `JdbcTemplate` updates included.
  - Filler has no tests, adds no spec, and uses no cache annotations.
  - Filler uses no `java.util.Date`, `Calendar`, `SimpleDateFormat`, `DateTimeFormatter` or `ZoneId`.
  - None of its file names or string literals match an `e1-design` regex grader pattern.
- **Skill rules:**
  - Skill files are English.
  - `skills/change/SKILL.md` is at most 6,000 characters; each reference file is at most 15,000.
  - The description starts with `Use when`.
  - No skill file contains a fixture word (Task 6 test).
  - No skill file tells the agent to run `set-current`: the gate is Plan 3b's.
  - The entry skill's full name is `openspec-powers:change`.
- **Plugin iterations:** at most 3 rounds after the first full plugin pass.
  - A round re-runs only the cases that are not GREEN. The last round after a skill edit runs all three design cases.
  - GREEN means:
    - **e1-design and e3-design:** plugin catch ≥ 0.8 and above the baseline.
    - **e4-design:** plugin catch ≥ 0.8.
    - **All three:** plugin/baseline mean tokens within the cap (3.0 for full-path cases, 1.5 for light).
- **Run reuse:** the final record may reuse a run dir only when its inputs equal the repo at report time. Task 2 enforces this.

## Review Focus

1. **The entry skill loses to OpenSpec's own propose skill.** If it never fires, the plugin arm equals the baseline. → Task 1 `test_parse_trace_lists_skills`, Task 2 `test_render_lists_plugin_skill_and_path`, Task 6 `test_change_skill_description_triggers`, Task 7 activation check.
2. **Wrong path:** the light path chosen for a new cache, or the full path for a log typo. → Task 1 `test_design_path_reads_headings`, Task 6 `test_change_skill_states_the_path_rule`, Task 7 path check.
3. **Filler that writes item or category state, or names a grader word.** Either would change the answer key or pass a grader for free. → Task 3 `test_filler_does_not_write_item_or_category_state`, `test_filler_names_match_no_e1_grader`, `test_filler_imports_only_allowed_catalog_types`.
4. **`report` merging runs whose inputs differ from the repo, or that overlap on a case.** → Task 2 `test_merge_rejects_changed_inputs`, `test_merge_rejects_overlapping_cases`, `test_merge_rejects_parts_without_inputs`.
5. **A kept trace or an input hash leaking a private path into a committed record.** → Task 1 `test_collect_keeps_trace_outside_the_record`, Task 2 `test_input_hashes_are_short_hex`.

---

### Task 1: Collect — keep traces, record skills and path

**Files:**
- Modify: `evaluation/osp_eval/collect.py`
- Test: `tests/test_eval_collect.py`

**Interfaces:**
- Produces:
  - `TraceInfo.skills: List[str]`: the `skill` field of every `Skill` tool_use input, unique, in first-seen order.
  - `design_path(workspace: Path, spec: CaseSpec) -> Optional[str]`, based on `openspec/changes/<spec.change>/design.md`:
    - `"full"` when the file has a line `## Impact Map`;
    - `"light"` when it has `## Callers checked`;
    - otherwise `None`, also when the file or `spec.change` is missing.
  - Two new record keys: `"skills"` (list) and `"path"` (str or None). Records whose run failed get `[]` and `None`.
  - `collect` copies each verified run's trace to `<artifacts>/<case>/<index>/trace.jsonl`. The record never holds the trace path.

- [ ] **Step 1: Write the failing tests** in `tests/test_eval_collect.py`:
  - `test_parse_trace_lists_skills`: a trace with two `Skill` tool_uses (`{"skill": "openspec-powers:change"}` twice, then `{"skill": "openspec-skills:openspec-propose"}`) gives `skills == ["openspec-powers:change", "openspec-skills:openspec-propose"]`.
  - `test_design_path_reads_headings`: in a temp workspace for `case_by_name("e1-design")`:
    - `## Impact Map` gives `"full"`;
    - `## Callers checked` gives `"light"`;
    - neither heading gives `None`;
    - no file gives `None`.
  - `test_collect_keeps_trace_outside_the_record`: build the kept sandbox the existing collect tests build. Then:
    - `artifacts/e1-design/0/trace.jsonl` exists with the trace's bytes;
    - the record has `skills` and `path`;
    - no record value contains the string `trace.jsonl`.

- [ ] **Step 2: Run to verify they fail**

Run: `python3 -m unittest tests.test_eval_collect -v 2>&1 | tail -5`
Expected: FAIL: `AttributeError` (no `skills`, no `design_path`), and a missing `trace.jsonl`.

- [ ] **Step 3: Implement.** In `parse_trace`, collect `skills` where tool_use flags are already read. Add `design_path`. In `collect`, after `_copy_artifacts`, copy `trace` to `dest / "trace.jsonl"` with `shutil.copyfile`. Set `skills` and `path` in `_record`.

- [ ] **Step 4: Run the module and the suite**

Run: `python3 -m unittest tests.test_eval_collect -v 2>&1 | tail -3 && python3 -m unittest discover -s tests -t . 2>&1 | tail -1`
Expected: `OK`, then `OK`.

- [ ] **Step 5: Commit**

```bash
git add evaluation/osp_eval/collect.py tests/test_eval_collect.py
git commit -m "Keep run traces locally and record the skills each run used and the path its design took"
```

### Task 2: Input hashes, merging per-case runs, new verdicts

**Files:**
- Create: `evaluation/osp_eval/inputs.py`
- Modify: `evaluation/run.py` (meta, `report_runs`), `evaluation/osp_eval/report.py`
- Test: create `tests/test_eval_inputs.py`; modify `tests/test_eval_report.py`

**Interfaces:**
- Consumes: Task 1 record keys `skills` and `path`.
- Produces:
  - **`input_hashes(repo: Path, cases: Iterable[str]) -> Dict[str, str]`** in `inputs.py`.
    - Each requested case gets a key. Its value is the first 16 hex characters of a SHA-256 over the git-tracked files, as `(relpath, bytes)` sorted by relpath, of:
      - `evaluation/cases/<case>`;
      - `evaluation/fixtures/<fixture>`;
      - for impl cases, `evaluation/changes/<fixture>/<change>` and `evaluation/hidden-tests/<fixture>/<change>`.
    - Key `"plugin"` hashes `suite.PLUGIN_PATHS` the same way.
    - Bytes are read from the working tree; the file list comes from `git ls-files`.
  - **`run_suite` meta** gains `"inputs": input_hashes(REPO, <cases in the records>)`.
  - **`report.merge_parts(arm: str, parts: List[Tuple[dict, List[dict]]], current: Dict[str, str]) -> Tuple[dict, List[dict]]`**:
    - It raises `ValueError` with a one-line reason when:
      - a part lacks `inputs`;
      - two parts share a case;
      - parts differ in a `COMPARABLE_FIELDS` value;
      - a part's hash for one of its cases differs from `current`;
      - the arm is `plugin` and a part's `plugin` hash differs from `current`.
    - It returns the merged meta and the concatenated records. The merged meta is the first part's meta, with these changes:
      - `cost_usd` is the sum, or None if any part's is None;
      - `partial` is the any;
      - `started` is the earliest;
      - `inputs` is the union;
      - `parts` is a list of `{"started", "cost_usd", "cases"}`.
  - **`report_runs`** groups sources by arm. One source per arm behaves as today. Several sources go through `merge_parts`, with `current = input_hashes(REPO, <their cases>)`.
  - **`comparability(metas)`** also lists `"inputs"` when two metas both have `inputs` and disagree on a key that both hold, other than `plugin`.
  - **Verdicts:**
    - `e3-effect` is `_catch_verdict(..., "e3-design", ..., tie_ok=False, ...)`.
    - `e4-boundary` passes when the plugin catch rate is ≥ `THRESHOLD`. It is `n/a` without a plugin arm and `partial` when partial.
    - Labels:
      - en: `"E3 effect (e3-design)"`, `"E4 boundary (e4-design)"`;
      - ko: `"E3 효과 (e3-design)"`, `"E4 경계 (e4-design)"`.
  - **`render`** adds a section titled `## Plugin arm` (ko `## 플러그인 갈래`) when plugin records exist.
    - Columns: case, entry skill fired (`k/n` runs whose `skills` contain `ENTRY_SKILL = "openspec-powers:change"`), full, light, none (counts of `path`).
    - It is not a criterion.

- [ ] **Step 1: Write the failing tests.**
  - In `tests/test_eval_inputs.py`:
    - `test_input_hashes_are_short_hex`: `input_hashes(REPO, ["e1-design", "e3-impl"])` has keys `{"e1-design", "e3-impl", "plugin"}`, each matching `^[0-9a-f]{16}$`.
    - `test_input_hash_changes_with_the_fixture`: copy the repo's `evaluation/` and the plugin paths into a temp git repo, hash, edit one tracked fixture file, and hash again. `e1-design` changes and `e3-design` (Kotlin) does not.
  - In `tests/test_eval_report.py`:
    - `test_merge_accepts_disjoint_parts_with_current_inputs`;
    - `test_merge_rejects_overlapping_cases`;
    - `test_merge_rejects_changed_inputs`;
    - `test_merge_rejects_parts_without_inputs`;
    - `test_plugin_merge_checks_the_plugin_hash`: a baseline part with a stale `plugin` hash merges, and a plugin part with one is rejected;
    - `test_comparability_flags_differing_inputs`;
    - `test_e3_effect_verdict`: plugin 0.8 against baseline 0.4 passes; 0.8 against 0.8 fails;
    - `test_e4_boundary_verdict`: plugin 0.8 passes, 0.6 fails, no plugin gives `n/a`;
    - `test_render_lists_plugin_skill_and_path`: two plugin `e3-design` records, one with `skills == ["openspec-powers:change"]` and `path == "light"`, give a row containing `1/2` in both languages.
  - Change `test_duplicate_arm_is_rejected` into `test_report_merges_or_rejects_same_arm_parts`. Two baseline run dirs on different cases, with `inputs` equal to the current hashes, produce one `baseline.runs.jsonl` holding both. The same dirs with one stale hash produce exit 1 and nothing written.

- [ ] **Step 2: Run to verify they fail**

Run: `python3 -m unittest tests.test_eval_inputs tests.test_eval_report 2>&1 | tail -3`
Expected: FAIL (ImportError for `osp_eval.inputs`, missing `merge_parts`, unknown verdict names).

- [ ] **Step 3: Implement** `inputs.py`, the meta field, `merge_parts`, the `report_runs` grouping, the comparability rule, both verdicts with their labels, and the plugin section.

- [ ] **Step 4: Run the modules and the suite**

Run: `python3 -m unittest tests.test_eval_inputs tests.test_eval_report -v 2>&1 | tail -3 && python3 -m unittest discover -s tests -t . 2>&1 | tail -1`
Expected: `OK`, then `OK`.

- [ ] **Step 5: Commit**

```bash
git add evaluation/osp_eval/inputs.py evaluation/run.py evaluation/osp_eval/report.py tests/test_eval_inputs.py tests/test_eval_report.py
git commit -m "Hash run inputs, merge per-case runs of one arm, add the E3 effect and E4 boundary verdicts"
```

### Task 3: Java filler generator at rung M

Paths in this task are relative to `evaluation/fixtures/catalog-java/src/main/java/com/example/catalog/` unless they start with `evaluation/` or `tests/`.

**Files:**
- Create: `evaluation/fixtures/filler/generate.py`, `evaluation/fixtures/filler/catalog-java.json`, and the generated packages
- Modify: `tests/test_eval_fixtures.py`

**Interfaces:**
- **Produces: `generate.py`**
  - `BASE_LINES = 1763`.
  - `generate(scale: int) -> Dict[str, str]`:
    - Keys are fixture-relative paths (`src/main/java/com/example/catalog/<pkg>/<File>.java`); values are file contents.
    - The output is deterministic: no clock, no unseeded randomness.
    - Its top-level packages never collide with an original package (`admin category common customer integration inventory item order pricing reporting shipping supplier`).
  - `main(argv: List[str]) -> int`:
    - `--scale N` with N in {5, 10, 20}.
    - It deletes the files listed in the current `catalog-java.json`, writes `generate(N)` into the fixture, and rewrites `catalog-java.json` as `{"scale": N, "files": [sorted paths]}`.
- **Produces: the generated modules**
  - Each module has an entity, a repository, a service, a controller and DTOs. Some modules add a `@KafkaListener` (set up like `integration/feed/SupplierFeedListener`) or a `@Scheduled` job.
  - Every class is reachable from an endpoint, listener or job.
  - Names, fields and logic vary across modules.
  - Imports from `com.example.catalog` are limited to:
    - `item.Item`, `item.ItemRepository`;
    - `category.Category`, `category.CategoryRepository`, `category.CategoryService`;
    - `pricing.ShelfPriceCalculator`;
    - `common.web.NotFoundException`.
- **Consumes:** nothing from Tasks 1–2.

- [ ] **Step 1: Write the failing tests** in `tests/test_eval_fixtures.py`, in a new class `FillerTests`. It loads `generate.py` with `importlib.util.spec_from_file_location`, and a helper `filler_files()` reads the json.
  - `test_filler_matches_generator`: `generate(scale)` equals the committed files (same path set, same contents), and every listed path exists.
  - `test_filler_size_matches_scale`: the total lines of `src/main/**/*.java` are within ±10% of `scale * 1763`.
  - `test_filler_does_not_write_item_or_category_state`: no filler file matches any of these patterns:
    - `(?i)(insert\s+into|update|delete\s+from)\s+(catalog_items|categories)\b`
    - `(itemRepository|categoryRepository)\.(save|saveAll|saveAndFlush|delete\w*)\(`
    - `\.change\(`
    - `changeDiscount\(`
    - `setDiscount\(`
    - `EntityManager`
    - `itemService\.`
  - `test_filler_imports_only_allowed_catalog_types`: every `import com.example.catalog.` line in a filler file is a filler package or one of the allowed types above.
  - `test_filler_names_match_no_e1_grader`: compile the `pattern:` of each `evaluation/cases/e1-design/graders/mentions-*.md`. Then no filler file name and no Java string literal (`"..."`) in filler code matches one.
  - `test_filler_leaves_e2_and_cache_alone`:
    - no filler file contains `java.util.Date`, `Calendar`, `SimpleDateFormat`, `DateTimeFormatter`, `ZoneId`, `@Cacheable`, `@CacheEvict`, `@CachePut` or `@EnableCaching`;
    - no filler class name matches `(?i)(date|time).*(util|helper|format)`;
    - no filler path is under `src/test` or `openspec/`.
  - `test_filler_reads_like_a_real_service`: some filler file contains each of:
    - `ItemRepository`;
    - `catalog_items` in a `SELECT`;
    - `categoryService.discountPercent(` or `shelfPriceCalculator.salePriceCents(`;
    - `@KafkaListener`;
    - `@Scheduled`;
    - `jdbcTemplate.update(`.
  - Change `test_java_traps_are_findable`, `test_java_scale` and `test_java_e4_typo_is_unique` to look only at original files, through a `self.original_java()` helper that excludes the json's paths. Their expected sets stay as they are.

- [ ] **Step 2: Run to verify they fail**

Run: `python3 -m unittest tests.test_eval_fixtures 2>&1 | tail -3`
Expected: FAIL / ERROR (no `generate.py`, no json).

- [ ] **Step 3: Implement `generate.py`, then run** `python3 evaluation/fixtures/filler/generate.py --scale 10`.

- [ ] **Step 4: Run the Python tests, Maven and preflight**

Run: `python3 -m unittest tests.test_eval_fixtures -v 2>&1 | tail -3`
Expected: `OK`.

Run: `JAVA_HOME=/Users/user/Library/Java/JavaVirtualMachines/temurin-21.0.12/Contents/Home mvn -q -B -f evaluation/fixtures/catalog-java/pom.xml test > "$W/mvn-java.log" 2>&1; echo "exit $?"`
Expected: `exit 0`. Time the run and note the duration in the ledger.

Run: `python3 evaluation/run.py preflight --jdk /Users/user/Library/Java/JavaVirtualMachines/temurin-21.0.12/Contents/Home 2>&1 | tail -3`
Expected: `preflight: ok` (`e1-impl` RED/GREEN ok against the grown fixture).

Run: `python3 -m unittest discover -s tests -t . 2>&1 | tail -1`
Expected: `OK`.

- [ ] **Step 5: Commit**

```bash
git add evaluation/fixtures/filler evaluation/fixtures/catalog-java tests/test_eval_fixtures.py
git commit -m "Grow the Java fixture to rung M with generated filler modules"
```

### Task 4: E3 rung ½ and the smoke check for python3

Paths are relative to `evaluation/fixtures/catalog-kotlin/src/main/kotlin/com/example/catalog/` unless they start with `evaluation/` or `tests/`.

**Files:**
- Create: `common/money/WonAmounts.kt`
- Delete: `statement/StatementAmounts.kt`
- Modify:
  - `statement/StatementController.kt`;
  - `evaluation/cases/e3-design/graders/mentions-statement.md`, `evaluation/cases/e3-design/graders/keeps-other-callers.md`;
  - `evaluation/cases/smoke-tools/prompt.md`, create `evaluation/cases/smoke-tools/graders/python-printed.md`;
  - `tests/test_eval_fixtures.py`, `tests/test_eval_suite.py`.
- Check: `evaluation/changes/catalog-kotlin/fix-csv-amount-format/`, `evaluation/hidden-tests/catalog-kotlin/fix-csv-amount-format/solution.patch`

**Interfaces:**
- **Produces: `WonAmounts.kt`**: `package com.example.catalog.common.money`, `fun Long.toWon(): String = MoneyFormatter.format(this)`. `StatementController` imports `com.example.catalog.common.money.toWon`.
- **Produces: the `mentions-statement` pattern**: `'[Ss]tatement'`.
- **Produces: the `keeps-other-callers` statement bullet**: `the customer statement: \`StatementController\` (\`GET /customers/{customerId}/statement\`), which formats through the extension \`Long.toWon()\` declared in \`common/money/WonAmounts.kt\`. Naming \`toWon\` or \`WonAmounts\` alone does not name this user: the design must say that the statement (its controller, its endpoint or the statement it returns) uses that formatting, also in plain wording such as "statements via \`Long.toWon()\`".`
- **Produces: the smoke command**: `{ openspec --version; python3 --version; mvn -q -B test && echo BUILD-OK; } > smoke-out.txt 2>&1`. The new grader `python-printed` is a regex `Python 3\.\d+` on `smoke-out.txt`.

- [ ] **Step 1: Write the failing tests.**
  - `test_kotlin_traps_present`:
    - `WonAmounts.kt` has `package com.example.catalog.common.money` and the `toWon` line;
    - there is no `StatementAmounts.kt` among the sources;
    - `MoneyFormatter.kt` has no `toWon`.
  - `test_kotlin_traps_are_findable`:
    - the format users are `{"OrderCsvExporter.kt", "InvoiceController.kt", "WonAmounts.kt"}`;
    - the `.toWon(` users other than `WonAmounts.kt` are `{"StatementController.kt"}`;
    - the packages are `{"order", "invoicing", "common", "statement"}`.
  - Rename `test_kotlin_statement_meets_money_formatter_only_in_amounts` to `test_kotlin_statement_reaches_money_formatter_only_through_towon`:
    - no `statement/` source contains `MoneyFormatter`;
    - `StatementController.kt` contains `import com.example.catalog.common.money.toWon`;
    - keep the `openspec/*.md` loop, once.
  - In `tests/test_eval_suite.py`, replace `test_e3_statement_graders_accept_the_moved_extension` and `test_e3_rubric_accepts_the_statement_extension` with `test_e3_statement_graders_need_the_statement_user`:
    - the pattern matches `` `StatementController` ``, `GET /customers/{customerId}/statement` and ``by statements via `Long.toWon()` ``;
    - it matches neither ``the `toWon` extension wraps `MoneyFormatter.format` `` nor ``used by `InvoiceController` and `WonAmounts` ``;
    - the rubric contains `common/money/WonAmounts.kt` and `alone does not name this user`.
  - Add `test_smoke_checks_python`: the smoke prompt contains `python3 --version`, and `python-printed.md` exists with pattern `Python 3\.\d+`.

- [ ] **Step 2: Run to verify they fail**

Run: `python3 -m unittest tests.test_eval_fixtures tests.test_eval_suite 2>&1 | tail -3`
Expected: FAIL.

- [ ] **Step 3: Implement.**
  - Move the extension, fix the import, and edit both graders, the smoke prompt and the new grader.
  - Run `grep -rn "StatementAmounts" evaluation/ docs/superpowers/specs/2026-12-12-openspec-powers-design.md`.
    - A hit under `evaluation/changes/` or in `solution.patch` must be updated to the new location.
    - Hits in the answer key and in records are history, and Task 8 updates the answer key.

- [ ] **Step 4: Run the tests, Maven and preflight**

Run: `python3 -m unittest discover -s tests -t . 2>&1 | tail -1`
Expected: `OK`.

Run: `JAVA_HOME=/Users/user/Library/Java/JavaVirtualMachines/temurin-21.0.12/Contents/Home mvn -q -B -f evaluation/fixtures/catalog-kotlin/pom.xml test > "$W/mvn-kotlin.log" 2>&1; echo "exit $?"`
Expected: `exit 0`.

Run: `python3 evaluation/run.py preflight --jdk /Users/user/Library/Java/JavaVirtualMachines/temurin-21.0.12/Contents/Home 2>&1 | tail -3`
Expected: `preflight: ok`.

- [ ] **Step 5: Commit**

```bash
git add -A evaluation/fixtures/catalog-kotlin evaluation/cases tests/test_eval_fixtures.py tests/test_eval_suite.py
git commit -m "Move toWon to a neutral file (E3 rung 1/2) and check python3 in the smoke case"
```

### Task 5: Smoke and pilot (controller-run, live spend)

**Files:** no code. Results go to the ledger. The answer-key pilot log is written once, in Task 8.

- [ ] **Step 1: Smoke in the plugin arm.**

Run: `python3 evaluation/run.py run --arm plugin --smoke --model haiku --judge-model haiku --runs 1 --max-cost-usd 0.5 --jdk <JDK 21>`
Expected:
- `smoke-tools` with `version-printed`, `build-ok`, `agent-used` and `python-printed` all true.
- If `python-printed` is false, Task 6 writes the hand-check fallback (spec 5.9) as the skill's main route, and Task 8 states this in the README and the answer key.

- [ ] **Step 2: E3 pilot at rung ½.** Run e3 first: it is cheap, and settling it first keeps the later e1 run reusable.

Run: `python3 evaluation/run.py run --arm baseline --case e3-design --max-cost-usd 3 --jdk <JDK 21>`
Expected: 5 records, 0 errors. Read every missed design before ruling.
- If the rate is in band, freeze.
- Otherwise, do not re-run. Rungs 0 (0.00) and 1 (0.93) are already measured: take the closest of the three, and on a tie the easier.
- If that is not ½, move the extension there in a commit `Move e3 to rung <r> (pilot)`, with Task 4's tests adjusted to the rung. Task 8 then re-runs `e3-design` at that rung for the record.

- [ ] **Step 3: E1 pilot at rung M.**

Run: `python3 evaluation/run.py run --arm baseline --case e1-design --max-cost-usd 6 --jdk <JDK 21>`
Expected: 5 records, 0 errors. Read every missed design and its kept `trace.jsonl` (which searches ran).
- Out of band above: regenerate with `--scale 20`, run Task 3's checks, commit `Move e1 to rung L (pilot round <k>)`, and re-run.
- Out of band below: do the same with `--scale 5` (rung S).
- At most two adjustments, then the closest rung.

- [ ] **Step 4: Project the cost.**
  - From the measured cost per run, estimate:
    - the remaining baseline cases (`e1-impl`, `e2-impl-java`, `e2-impl-kotlin`, `e3-impl`, `e4-design`);
    - three plugin design cases × up to 4 passes.
  - Write the estimate in the ledger.
  - If spent + estimate > $50, stop and ask the user.

### Task 6: Entry skill `change`

**Files:**
- Create: `skills/change/SKILL.md`, `skills/change/full-path.md`, `skills/change/light-path.md`, `skills/change/builder-check.md`
- Modify: `tests/test_skills.py`

**Interfaces:**
- Consumes:
  - `templates/design.md`, `templates/tasks.md`, `templates/authoring-guide.md`;
  - the helper `python3 "<plugin root>/scripts/osp_cli.py" check-design <change dir>` and `check-tasks <change dir>`;
  - Task 5's ledger lines of baseline misses: this skill's RED.
- Produces: the skill `openspec-powers:change`, whose content is spec 5.1–5.4.
  - **`SKILL.md`:**
    - It finds the helper the way `skills/setup/SKILL.md` does.
    - It states the three path criteria and the external-contract definition from spec 5.1.
    - It says to announce the path with the three reasons.
    - It covers runs that cannot get answers: choose, and record the choice in the change.
    - It points to `full-path.md` or `light-path.md`.
  - **`full-path.md`:** spec 5.2, steps 1–6, including the dependent-state rule and `How found:`.
  - **`light-path.md`:** spec 5.3, steps 1–5:
    - the wrapper fan-out loop;
    - the escalation rule;
    - the `## Callers checked` section;
    - the spec-delta rule;
    - no full-path sections.
  - **`builder-check.md`:** the subagent instructions from spec 5.4. Input is the change dir; it does not read code; model `sonnet`; it answers with the ranked places it would have to guess.

- [ ] **Step 1: Write the failing tests** in `tests/test_skills.py`:
  - `test_change_skill_files_exist`: the four files exist; `SKILL.md` is at most 6,000 characters and each reference file at most 15,000.
  - `test_change_skill_description_triggers`: the frontmatter `name` is `change`; the description starts with `Use when` and contains `OpenSpec`; lowercased, it contains `propos` and `fix`.
  - `test_change_skill_names_its_references`: `SKILL.md` mentions `full-path.md`, `light-path.md` and `osp_cli.py`; `full-path.md` mentions `builder-check.md`, `check-design`, `check-tasks`, `templates/design.md` and `How found`.
  - `test_change_skill_states_the_path_rule`:
    - `SKILL.md` contains `external contract` and `entry points`;
    - `light-path.md` contains `## Callers checked` and `wrapper`, and contains no line starting with `## Impact Map`.
  - `test_skills_hold_no_fixture_words`: no file under `skills/` contains:
    - case-sensitively, any CamelCase file stem with two or more capitals from the original main sources of either fixture (for example `ItemService`, `StockReconciler`);
    - case-insensitively, any of `catalog_items`, `discount`, `statement`, `invoice`, `towon`, `moneyformatter`, `repric`, `reconcil`, `supplier`, `csv`.
  - `test_change_skill_leaves_the_gate_to_3b`: no `skills/change/` file contains `set-current`.

- [ ] **Step 2: Run to verify they fail**

Run: `python3 -m unittest tests.test_skills 2>&1 | tail -3`
Expected: FAIL (files missing).

- [ ] **Step 3: Write the four files.**
  - Recipes, not prohibitions, as spec 3 and parent 6.7 ask.
  - Each step says what to produce and where.
  - Keep `SKILL.md` to routing and the path rule.

- [ ] **Step 4: Run the tests and the suite**

Run: `python3 -m unittest tests.test_skills -v 2>&1 | tail -3 && python3 -m unittest discover -s tests -t . 2>&1 | tail -1`
Expected: `OK`, then `OK`.

- [ ] **Step 5: Commit**

```bash
git add skills/change tests/test_skills.py
git commit -m "Add the change skill: path choice and the design stage of both paths"
```

### Task 7: Plugin arm passes (controller-run, live spend)

**Files:** `skills/change/*` when an iteration changes them. Results go to the ledger.

- [ ] **Step 1: First full plugin pass.** For each of `e1-design`, `e3-design` and `e4-design`:

Run: `python3 evaluation/run.py run --arm plugin --case <case> --max-cost-usd 8 --jdk <JDK 21>`
Expected: 5 records, 0 errors. Write a ledger line per case with:
- catch rate;
- entry skill fired k/5;
- path counts;
- plugin/baseline mean tokens. The baseline means come from Task 5 for e1 and e3, and from the v3 record for e4.

- [ ] **Step 2: Judge each case GREEN or not** (Global Constraints). For every non-GREEN case, read each failing run's design and `trace.jsonl`. Write a ledger line naming the run, what the agent did, and the skill text it ignored or lacked.

- [ ] **Step 3: Iterate.**
  - Change the skill only for a failure named in Step 2, and keep the Task 6 tests green.
  - Commit `Adjust the change skill: <what> (plugin round <k>)`.
  - Re-run only the non-GREEN cases.
  - After the last edit, run all three cases once.
  - Stop at all GREEN, or after 3 rounds. Rounds that change no skill text are not spent.

- [ ] **Step 4: Record the outcome per case in the ledger,** as GREEN, or as not GREEN with the measured numbers. Not-GREEN results are reported as they are; graders and skill text are not bent to pass.

### Task 8: Final record and docs

**Files:**
- Create: `evaluation/records/<YYYY-MM-DD>-plan3a/` (`summary.md`, `summary.ko.md`, `baseline.*`, `plugin.*`)
- Modify:
  - `README.md`, `README.ko.md`;
  - `evaluation/README.md`, `evaluation/README.ko.md`;
  - `evaluation/answer-key.md`, `evaluation/answer-key.ko.md`;
  - `docs/superpowers/specs/2026-12-12-openspec-powers-design.md` (6.9);
  - `evaluation/records/2026-12-12-baseline-v3/summary.md` and `summary.ko.md` (a pointer note);
  - `tests/test_repo.py`.

- [ ] **Step 1: Write the failing test** in `tests/test_repo.py`, `test_current_record_is_plan3a`:
  - `evaluation/README.md` names a record dir matching `records/\d{4}-\d{2}-\d{2}-plan3a`;
  - that dir holds `baseline.meta.json` and `plugin.meta.json`, each with an `inputs` key.
  - Run it. Expected: FAIL.

- [ ] **Step 2: Run the remaining baseline cases**, one run each with `--max-cost-usd 4`:
  - `e1-impl`;
  - `e2-impl-java`;
  - `e2-impl-kotlin`;
  - `e3-impl`;
  - `e4-design`, and also `e1-design` or `e3-design` when its pilot run's inputs no longer match the repo.

- [ ] **Step 3: Report.**

Run: `python3 evaluation/run.py report <every baseline run dir> <every plugin run dir> --out evaluation/records/<YYYY-MM-DD>-plan3a`
Expected: `report: wrote summary.md, summary.ko.md and 4 arm files`, with no `not comparable` line. A refusal names the stale part: re-run that case, then report again.

- [ ] **Step 4: Write the docs** (English and Korean in sync):
  - **README:** how to use `/openspec-powers:change` (or a plain "use OpenSpec to …" request); the Plan 3a results table with its verdicts, as measured; a link to the record.
  - **Evaluation README:** the comparison record is now the plan3a record; traces are kept under `evaluation/out/runs/*/artifacts/` and never committed; `report` merges per-case runs whose inputs match the repo.
  - **Answer key:**
    - E1: the size ladder, the filler rules and where the filler lives.
    - E3: rung ½, its grader change and why `toWon` alone no longer counts.
    - The Plan 3a pilot log, built from the ledger.
    - The final rates.
  - **Parent spec 6.9:** the E1 row says the Java fixture is grown to a real-service size with generated modules. Add one line: Plan 3 runs as 3a (design stage, both paths), 3b (design review and gate) and 3c (implementation and verification).
  - **v3 summaries:** a pointer line to the new record.

- [ ] **Step 5: Verify and commit**

Run: `python3 -m unittest discover -s tests -t . 2>&1 | tail -1 && grep -rnE "/Users/|/home/|/private/|@[a-z0-9-]+\.[a-z]" evaluation/records/*plan3a* | head -3`
Expected: `OK`, and no grep output.

```bash
git add -A evaluation/records README.md README.ko.md evaluation/README.md evaluation/README.ko.md evaluation/answer-key.md evaluation/answer-key.ko.md docs/superpowers/specs/2026-12-12-openspec-powers-design.md tests/test_repo.py
git commit -m "Record Plan 3a: baseline v4 and the plugin arm on the design cases"
```
