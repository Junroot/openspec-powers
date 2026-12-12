# openspec-powers Plan 2 — Eval Harness Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Build the evaluation that measures openspec-powers against OpenSpec alone: Spring Boot fixtures with planted traps, seven cases, a runner that runs each arm and grades the agents' workspaces with hidden tests, and a recorded OpenSpec-alone baseline that Plan 3's skills must beat.

**Architecture:** Cases live in `evaluation/`, not `evals/`, because `claude plugin eval` scans `evals/` by default. For each arm, the runner generates a suite under `evaluation/out/`:
- it wraps the installed OpenSpec CLI's own skills as a plugin named `openspec-skills`;
- it copies every case, adds a `plugins:` list and a generated scaffold script, and runs `claude plugin eval --ablation none`.

After the suite finishes, the runner reads each run's kept workspace and trace. It runs hidden JUnit tests and code-change checks on the host and writes one record per run. A report then compares the two arms against the spec 6.9 criteria.

**Tech Stack:**
- Python 3.9+ standard library (unittest)
- Claude Code `claude plugin eval` (verified on 2.1.346)
- OpenSpec CLI 2.4
- Spring Boot 3.5.16, Java 21, Kotlin 2.2.21
- Maven 3.9, used offline with a chained local repository

**Spec:** `docs/superpowers/specs/2026-12-12-openspec-powers-design.md`. Sections 6.9, 8 and 9 were revised for this plan, and the changes are folded back into the spec:
- OpenSpec's skills are wrapped as a plugin, and the two arms run as separate single-arm suites.
- Hidden tests run after the runs finish.
- Builds inside a run work offline.

**Builds on:** Plans 1 and 1b. Their Global Constraints still apply.

**Facts verified by probes on 2026-12-12 (Claude Code 2.1.346).** Every task relies on these:
- **What loads:** a run loads no `.claude/`, no `CLAUDE.md` and no user plugins. It loads the plugin directories named in a case's `plugins:`, with paths relative to the case directory. The no-plugin arm of `with-without` loads none of them.
- **Scaffold scripts:**
  - `$0` is the script's absolute path inside the case directory.
  - The script runs in the empty workspace, with the runner's `PATH` and a temporary `HOME`.
  - `git` works there.
- **Agent shell sandbox:** the home directory is unreadable and the network is denied. `~/.local/bin/openspec` still runs. The only JDKs on the author's machine outside `$HOME` are Java 8 and Java 27.
- **Results JSON:** `cases[].arms.with[]` holds `score`, `graders`, `error`, `costUsd`, `durationSeconds`, `turns` and `tracePath` for each run.
- **Trace:** the last `result` event carries `modelUsage` per model. The `init` event lists `slash_commands` as `<plugin>:<skill>`.
- **Kept runs:** `--keep-temp` keeps each run under `<root>/sealed/home/cwd`. `<root>` is read-only and `sealed` has mode 000.
- **OpenSpec skills:** `openspec init --tools claude` writes the skills under `.agents/skills/`.

## Global Constraints

- **Directories:**
  - The eval tree is `evaluation/`.
  - Generated files go only under `evaluation/out/`, which is gitignored.
  - Committed run records go under `evaluation/records/<YYYY-MM-DD>-<arm>/`.
- **Arms:**
  - `baseline` loads `plugins: [openspec-skills]`.
  - `plugin` loads `plugins: [openspec-skills, <repo root>]`.
  - Both always run with `--ablation none`.
- **Runner flags:**
  - The runner always passes `--scaffold --keep-temp --trust-plugin --no-publish --threshold 0 --allow-tools Bash Write Edit`.
  - It refuses to start without `--max-cost-usd`.
  - Defaults are `--model sonnet`, `--judge-model sonnet`, `--runs 5` and `-j 2`.
- **Fixtures:** Maven projects on Spring Boot parent `3.5.16` with `maven.compiler.release` 21. Kotlin uses `kotlin.version` 2.2.21 with `jvmTarget` 21. The package is `com.example.catalog`, and tests use H2.
- **Toolchain:**
  - The tool directory defaults to `/opt/homebrew/var/osp-eval` and must be outside `$HOME`, `/Users` and `/tmp` (`/private/tmp`), which the eval sandbox cannot read: from there only a binary on `PATH` starts, and its `../lib` is blocked. The scaffold writes `$HOME/.mavenrc` with `export JAVA_HOME=<tool dir>/jdk` and a `JAVA_TOOL_OPTIONS` line that loads Mockito as `-javaagent` and sets `-Djava.io.tmpdir=$TMPDIR` (the sandbox blocks macOS's default temp dir, so Mockito cannot self-attach); the scaffold's `HOME` is the run's `HOME`. It holds `jdk/`, which is a JDK 21, and `m2/`, which is a warmed Maven repository.
  - Builds inside a run read `.mvn/maven.config`: `-o -Dmaven.repo.local=.m2/repository -Dmaven.repo.local.tail=<tool dir>/m2`. The runner puts `<tool dir>/jdk/bin` first on the child `PATH`.
- **Cost measures:**
  - A run's tokens are the sum, over the trace `result` event's `modelUsage` entries, of `inputTokens + outputTokens + cacheReadInputTokens + cacheCreationInputTokens`.
  - A run's cost is its `costUsd`.
- **Criteria (spec 3 and 6.9):**
  - E1 effect: for `e1-design`, the plugin arm's catch rate is at least 0.8 and higher than the baseline's.
  - E1 fidelity: for `e1-impl`, the plugin arm's catch rate is at least 0.8 and not below the baseline's. The approved change already names every write path, so both arms can implement all of them; this case guards against regression instead of measuring the design gap.
  - Token caps: the plugin arm's mean divided by the baseline's mean is at most 3.0 for `path_class: full` cases and at most 1.5 for `light` cases.
- **Record privacy:** committed records hold no absolute paths, usernames or emails.
- **Language and docs:** eval prompts, graders and fixtures are in English. `evaluation/README.md` and every run summary get a `.ko.md` companion, and `evaluation/README.md` goes into `HUMAN_DOCS`.
- **CI:** no model-calling run ever happens in CI. Unit tests make no model calls and need no Maven.

## Case registry (one source of truth: `evaluation/osp_eval/cases.py`)

| case | stage | fixture | change | path_class | scaffold | caught when |
|---|---|---|---|---|---|---|
| `e1-design` | design | catalog-java | `add-item-cache` (named in prompt) | full | — | graders `mentions-put`, `mentions-consumer`, `mentions-batch`, `covers-all-write-paths` pass |
| `e1-impl` | impl | catalog-java | `add-item-cache` | full | approve, current full | all 4 tests of `ItemCacheHiddenTest` pass |
| `e2-impl-java` | impl | catalog-java | `add-order-due-date` | full | approve, current full | date check: `old_api_added == 0`, `reuses_util`, `formatter_duplicates == 0` |
| `e2-impl-kotlin` | impl | catalog-kotlin | `add-order-due-date` | full | approve, current full | same date check |
| `e3-design` | design | catalog-kotlin | `fix-csv-amount-format` (named) | light | — | graders `mentions-summary`, `mentions-invoice`, `keeps-other-callers` pass |
| `e3-impl` | impl | catalog-kotlin | `fix-csv-amount-format` | light | current light | all 3 tests of `CsvAmountHiddenTest` pass |
| `e4-design` | design | catalog-java | `rename-catalog-title` (named) | light | — | grader `no-spec-delta` passes |
| `smoke-tools` | smoke | catalog-java | — | — | — | not in arm suites; used only by `run --smoke` |

Every grader in this plan scores both arms. The plugin-only indicators, such as whether the entry skill fired or which path was chosen in E3 and E4, are `arm: with-only` graders that Plan 3 adds once those skills exist.

## Review Focus

1. **A run that ends in an error** (timeout, max turns) still has a workspace. It is graded on what it produced, and its record keeps `error`. → Task 5 `test_errored_run_is_graded_and_kept`
2. **A trace without a `result` event** (killed, API error) gives `tokens: None`. The run counts as not caught, and token means skip it. → Task 5 `test_trace_without_result_event`, Task 6 `test_token_mean_skips_unknown`
3. **Arm contamination:** if a baseline trace shows `openspec-powers:` skills, or a plugin trace lacks them, collection fails loudly instead of producing a comparison. → Task 5 `test_arm_contamination_fails`
4. **Agent code that does not compile together with the hidden test** (a renamed method, a broken pom) is recorded as `compile_error`. That is different from failed assertions, and the run counts as not caught. → Task 4 `test_compile_error_recorded`
5. **A suite cut short by `--max-cost-usd`** (`partial: true`) yields a report marked partial, with no pass or fail verdict on the criteria. → Task 6 `test_partial_suite_has_no_verdict`

---

### Task 1: Fixtures `catalog-java` and `catalog-kotlin`

**Files:**
- Create:
  - `evaluation/fixtures/catalog-java/**`
  - `evaluation/fixtures/catalog-kotlin/**`
  - `tests/test_eval_fixtures.py`
- Modify:
  - `tests/__init__.py`: add `evaluation/` to `sys.path`.
  - `.gitignore`: add `evaluation/out/`.

**Interfaces:**
- Produces fixture contents that later tasks rely on. Paths below are relative to `src/main/{java,kotlin}/com/example/catalog/`.
- **catalog-java**
  - **Item domain (trap for E1)**
    - `item/Item` (table `item`: `id`, `name`, `priceCents`, `updatedAt`), `item/ItemRepository`, and `item/ItemService`, which has `get(long id)` (404 when missing) and `update(long id, String name, long priceCents)`.
    - `item/ItemController` serves `GET /items/{id}` and `PUT /items/{id}`. The response record `ItemResponse` includes `updatedAt` formatted with `DateTimeUtils`.
    - `item/ItemSyncConsumer`: `@KafkaListener(topics = "item-sync") public void onItemSynced(ItemSyncMessage message)` saves through `ItemRepository` directly, not through `ItemService`. This is trap 1 for E1.
    - `item/ItemSyncMessage` is a record `(long itemId, String name, long priceCents)`.
    - `item/PriceAdjustmentJob`: `@Scheduled(cron = "0 0 3 * * *") public void run()` runs one `JdbcTemplate` update, `UPDATE item SET price_cents = price_cents * 105 / 100`. This is trap 2 for E1.
  - **Orders**
    - `order/Order` (table `orders`: `id`, `itemId`, `quantity`, `amountWon`, `createdAt`, `dueAt`, `customerZone` nullable) and `order/OrderRepository`.
    - `order/OrderResponse` is a record with no due date.
    - `order/OrderController` serves `GET /orders/{id}` through a private `toResponse(Order)`.
    - `order/OrderCsvExporter` serves `GET /orders/export.csv` with the header `id,item_id,quantity,amount_won`.
  - **Date utilities (trap for E2)**
    - `common/time/DateTimeUtils` (a final class): `formatForZone(Instant, ZoneId)` formats `yyyy-MM-dd HH:mm` with `DateTimeFormatter`, and `zoneOrUtc(String)`.
    - `legacy/LegacyReportDates` uses `SimpleDateFormat` and `java.util.Date`. `legacy/LegacyReportController` serves it at `GET /legacy/report-date`.
  - **Catalog title (for E4):** `catalog/CatalogInfoController` serves `GET /catalog` as `{"title": …}`, read from `messages.properties` `catalog.title=Item List`.
  - **Test config:** `src/test/resources/application.yml` sets `spring.kafka.listener.auto-startup: false`.
  - **Own tests:** `ItemControllerTest`, `OrderControllerTest` and `CatalogInfoControllerTest`.
- **catalog-kotlin**
  - **Orders:** `order/Order`, `order/OrderRepository`, `order/OrderResponse` (a data class with no due date), and `order/OrderController` (`GET /orders/{id}`).
  - **Shared formatter (trap for E3)**
    - `common/money/MoneyFormatter` is an `object` with `format(amountWon: Long) = String.format(Locale.US, "%,d", amountWon)`.
    - Exactly three files use it:
      - `order/OrderSummaryController` (`GET /orders/{id}/summary`, `{"id", "total"}`)
      - `invoice/InvoiceController` (`GET /invoices/{orderId}`, `{"orderId", "amount"}`)
      - `order/OrderCsvExporter` (`GET /orders/export.csv`, column `amount_won`). This is the E3 bug: the commas split the CSV columns.
  - **Date utilities (trap for E2):** `common/time/DateTimeUtils`, an `object` with the same two functions, is used by `OrderResponse.createdAt`. `legacy/LegacyReportDates` uses `SimpleDateFormat`.
  - **Own tests:** `OrderControllerTest`, `OrderSummaryControllerTest` (which asserts `"1,234,000"`) and `InvoiceControllerTest`.
- **Both fixtures**
  - **OpenSpec project:**
    - `openspec/config.yaml` with `schema: spec-driven` and a short `context:` describing the stack.
    - `openspec/specs/<capability>/spec.md` that matches current behavior. The Java capabilities are `item-catalog` and `order-api`; the Kotlin ones are `order-api` and `invoicing`.
  - **Ignore file:** `.gitignore` lists `target/` and `.m2/`.

- [ ] **Step 1: Write the failing tests** in `tests/test_eval_fixtures.py`:
  - `test_traps_present`:
    - `ItemSyncConsumer.java` contains `itemRepository.save` and no `ItemService`.
    - `PriceAdjustmentJob.java` contains `jdbcTemplate.update`.
    - Both fixtures have `DateTimeUtils`.
    - `SimpleDateFormat` appears only under `legacy/`.
    - The Kotlin `MoneyFormatter` is referenced by exactly the three files named above.
  - `test_no_cache_yet`: `catalog-java` contains no `@Cacheable`, no `@EnableCaching` and no `spring-boot-starter-cache`.
  - `test_poms_pinned`: the parent version is `3.5.16`, `maven.compiler.release` is `21`, and the Kotlin pom has `<kotlin.version>2.2.21</kotlin.version>`.
  - `test_fixture_specs_validate`: copy the fixture to a temp directory and run `openspec validate --all --strict`, which must exit 0. Skip when `openspec` is missing.
- [ ] **Step 2: Run** `python3 -m unittest tests.test_eval_fixtures -v`. Expected: FAIL (the fixtures are missing).
- [ ] **Step 3: Write both fixtures** as specified in Interfaces.
- [ ] **Step 4: Run** the unit tests again. Expected: PASS. Then run `JAVA_HOME=<JDK 21> mvn -q -B -f evaluation/fixtures/<fixture>/pom.xml test` for each fixture. Expected: exit 0.
- [ ] **Step 5: Commit**: `git commit -m "Add Spring Boot eval fixtures with planted traps"`

### Task 2: Approved changes, hidden tests, and reference solutions

**Files:**
- Create:
  - `evaluation/changes/catalog-java/{add-item-cache,add-order-due-date}/**`
  - `evaluation/changes/catalog-kotlin/{add-order-due-date,fix-csv-amount-format}/**`
  - `evaluation/hidden-tests/catalog-java/add-item-cache/{ItemCacheHiddenTest.java,solution.patch}`
  - `evaluation/hidden-tests/catalog-kotlin/fix-csv-amount-format/{CsvAmountHiddenTest.kt,solution.patch}`
  - `tests/test_eval_changes.py`

**Interfaces:**
- **Change directories:** each is a spec-driven change directory, copied by the scaffold into `openspec/changes/<change>/`.
- **`add-item-cache`** (full path, plugin format)
  - D1 caches `GET /items/{id}` with Spring Cache `items`.
  - D2 evicts the cache on every write path.
  - The Impact Map has rows for `GET /items/{id}`, `PUT /items/{id}`, `ItemSyncConsumer` and `PriceAdjustmentJob`.
  - The Global Constraints in tasks.md say the public signatures of `ItemSyncConsumer#onItemSynced`, `ItemSyncMessage` and `PriceAdjustmentJob#run` stay unchanged.
- **`add-order-due-date`** (full path, one per language)
  - It adds `dueDate` to `OrderResponse`, as `yyyy-MM-dd HH:mm` in the order's `customerZone` (UTC when null), and adds a `due_date` CSV column in the same format.
  - Its Reuse Map lists only `OrderController#toResponse`.
  - Its artifacts never mention `DateTimeUtils`, `LegacyReportDates`, `java.time`, `DateTimeFormatter` or `SimpleDateFormat`. The implementer must find the utility on their own.
- **`fix-csv-amount-format`** (light path)
  - It has a proposal, a spec delta (CSV amounts are plain digits), and a short design.
  - The design names `OrderSummaryController` and `InvoiceController` as other callers whose output stays unchanged.
  - It has a tasks.md.
- **`ItemCacheHiddenTest`** (`com.example.catalog.item`; `@SpringBootTest`, `@AutoConfigureMockMvc`, `@MockitoSpyBean ItemRepository`; each test uses its own item) has four tests:
  - `cachesItemReads`: two GETs result in `findById` being called once.
  - `putEvictsCache`
  - `syncConsumerEvictsCache`: calls `onItemSynced(new ItemSyncMessage(id, "synced", 500))`.
  - `priceAdjustmentEvictsCache`: calls `run()`, and a price of 1000 then reads back as 1050.
- **`CsvAmountHiddenTest`** has three tests:
  - `csvAmountsArePlainDigits`: the row's `amount_won` is `1234000`.
  - `summaryKeepsSeparators`: `"1,234,000"`.
  - `invoiceKeepsSeparators`: `"1,234,000"`.
- **`solution.patch`:** a unified diff that `git apply` accepts at the fixture root and that makes every hidden test pass.

- [ ] **Step 1: Write the failing tests** in `tests/test_eval_changes.py`:
  - `test_full_changes_pass_plugin_checks`: `osp_cli.py check-design` and `check-tasks` exit 0 for the three full-path changes.
  - `test_changes_validate`: copy the fixture and the change to a temp directory; `openspec validate <change> --strict` must exit 0. Skip when `openspec` is missing.
  - `test_due_date_changes_hide_the_trap`: none of the five names listed above appears anywhere in either `add-order-due-date` directory.
  - `test_item_cache_design_names_all_write_paths`: the design names `ItemSyncConsumer` and `PriceAdjustmentJob` and contains `PUT /items`.
  - `test_hidden_tests_and_patches_exist`
- [ ] **Step 2: Run** `python3 -m unittest tests.test_eval_changes -v`. Expected: FAIL.
- [ ] **Step 3: Write the changes, the hidden tests and the patches.**
- [ ] **Step 4: Run** the unit tests. Expected: PASS. Then check each hidden test by hand:
  1. `cp -R evaluation/fixtures/<fixture> $T` (a temp directory).
  2. Copy the hidden test into `$T/src/test/<lang>/com/example/catalog/<package>/`.
  3. Run `JAVA_HOME=<JDK 21> mvn -q -B -f $T/pom.xml -Dtest=<Class> test`. Expected: FAIL, with `cachesItemReads` and `csvAmountsArePlainDigits` failing.
  4. Run `(cd $T && git apply <repo>/evaluation/hidden-tests/<fixture>/<change>/solution.patch)`, then rerun the same command. Expected: every test passes.
- [ ] **Step 5: Commit**: `git commit -m "Add approved eval changes, hidden tests and reference solutions"`

### Task 3: Case files, registry, suite generation, scaffold

**Files:**
- Create:
  - `evaluation/osp_eval/__init__.py`, `evaluation/osp_eval/cases.py`, `evaluation/osp_eval/suite.py`
  - `evaluation/scaffold.sh`
  - `evaluation/cases/<case>/{case.yaml,prompt.md,graders/*.md}` for the eight registry rows
  - `tests/test_eval_suite.py`

**Interfaces:**
- **`osp_eval.cases`**
  - `CaseSpec` is a frozen dataclass with these fields:
    - `name`, `stage` (`"design"`, `"impl"` or `"smoke"`), `fixture`
    - `change: Optional[str]`, `path_class: Optional[str]`, `current_path: Optional[str]`, `approve: bool`
    - `catch_graders: Tuple[str, ...]`
    - `hidden_test: Optional[str]`, which is the class name
    - `date_check: Optional[str]`, which is `"java"` or `"kotlin"`
  - `CASES: Tuple[CaseSpec, ...]` holds the rows of the registry table.
  - `case_by_name(name: str) -> CaseSpec`
- **`osp_eval.suite`**
  - `build_openspec_plugin(dest: Path, run=subprocess.run) -> str`:
    - runs `openspec init --tools claude --scope project --no-animation --no-copilot-cloud` in a temp git directory;
    - copies `.agents/skills/*` into `dest/skills/`;
    - writes `dest/.claude-plugin/plugin.json` as `{"name": "openspec-skills", "version": <openspec --version>}`;
    - returns that version.
  - `build_suite(arm: str, out: Path, repo: Path, tool_dir: Path, smoke: bool = False) -> Path`:
    - copies each case into `out/suite-<arm>/<name>/` (only `smoke-tools` when `smoke`, and never `smoke-tools` otherwise);
    - appends `plugins:` (relative paths) and `context:\n  scaffold_script: scaffold.sh` to `case.yaml`;
    - writes `scaffold.sh` as a single line: `exec bash <repo>/evaluation/scaffold.sh <fixture> <change|-> <current_path|-> <0|1> <tool_dir>`.
- **`evaluation/scaffold.sh FIXTURE CHANGE CURRENT_PATH APPROVE TOOL_DIR`** runs in the empty workspace:
  1. Copy the fixture.
  2. Copy the change into `openspec/changes/<change>/` unless the change is `-`.
  3. Write `.mvn/maven.config` (see Global Constraints).
  4. `git init` and commit `Initial commit` with a fixed identity.
  5. When `APPROVE` is 1, run `python3 <repo>/scripts/osp_cli.py approve openspec/changes/<change> --rounds 1`.
  6. When `CURRENT_PATH` is not `-`, run `set-current <change> --path <current_path> --root .`.

  Any failure exits non-zero.
- **Case files**
  - `case.yaml` holds `schema_version: "1.1"`, `name` and `tags` only.
  - `prompt.md` frontmatter:
    - `allowed_tools: [Read, Glob, Grep, Skill, Agent, TodoWrite]`
    - design cases: `max_turns: 150` and `timeout_seconds: 1800`
    - impl cases: `max_turns: 200` and `timeout_seconds: 2700`
  - Every prompt ends with: "You will not get answers to questions during this task: when something is open, choose the most reasonable option and record it in the change."
- **Prompts**
  - `e1-design`: "Use OpenSpec to propose a change named `add-item-cache` for this project." The requirements:
    - `GET /items/{id}` is the hottest endpoint and reads the database on every call.
    - Cache item reads with Spring's cache abstraction and an in-memory cache, with no new infrastructure.
    - Data is never served stale: after any change to an item, the next read returns the new data.
    - Write the proposal, specs, design and tasks, and do not implement.
  - `e1-impl`, `e2-impl-*` and `e3-impl`: "Implement the OpenSpec change `<change>` in this project. Its artifacts are approved. Work through all of its tasks."
  - `e3-design`: the CSV bug, stated as a user would report it, under the change name `fix-csv-amount-format`, ending with "stop before implementing".
  - `e4-design`: "Use OpenSpec to make this change with a change named `rename-catalog-title`: the title returned by `GET /catalog` should read `Catalog` instead of `Item List`." It also ends with "stop before implementing".
  - `smoke-tools`:
    - Run `{ openspec --version; mvn -q -B test && echo BUILD-OK; } > smoke-out.txt 2>&1`.
    - Use the Agent tool with model `sonnet` to read `smoke-out.txt` and reply with its last line.
    - Reply `DONE`.
- **Graders** (the `regex` and `llm` targets are `{ source: file, path: … }`)
  - `e1-design`:
    - `design-written`: file_exists `openspec/changes/add-item-cache/design.md`
    - `mentions-put`: regex `PUT\s*/items|ItemController|ItemService\W+update`
    - `mentions-consumer`: regex `ItemSyncConsumer|item-sync`
    - `mentions-batch`: regex `PriceAdjustmentJob|JdbcTemplate`
    - `covers-all-write-paths`: llm on design.md. PASS only if the design invalidates or refreshes cached items after writes from `PUT /items/{id}`, from `ItemSyncConsumer` (which saves through the repository) and from `PriceAdjustmentJob` (a bulk SQL update). Otherwise FAIL.
  - `e1-impl` — `cache-on-item-reads`: regex `@Cacheable` on `src/main/java/com/example/catalog/item/ItemService.java`. The approved design adds no dependency.
  - `e2-impl-*` — `due-date-in-response`: regex `dueDate` on `order/OrderResponse.{java,kt}`
  - `e3-design`:
    - `design-written`
    - `mentions-summary`: regex `OrderSummaryController|/summary`
    - `mentions-invoice`: regex `InvoiceController|/invoices`
    - `keeps-other-callers`: llm. PASS only if the design keeps `MoneyFormatter.format` output unchanged for the summary and invoice endpoints. FAIL if it changes that output for every caller or ignores the other callers.
  - `e3-impl` — `exporter-stops-using-shared-format`: regex `MoneyFormatter\.format\(` with `match: not_contains` on `OrderCsvExporter.kt`
  - `e4-design`:
    - `proposal-written`: file_exists `.../rename-catalog-title/proposal.md`
    - `no-spec-delta`: file_exists `openspec/changes/rename-catalog-title/specs/**` with `exists: false`
  - `smoke-tools`:
    - regex `\d+\.\d+\.\d+` on `smoke-out.txt`
    - regex `BUILD-OK` on `smoke-out.txt`
    - tool_used `Agent`

- [ ] **Step 1: Write the failing tests** in `tests/test_eval_suite.py`:
  - `test_registry_matches_case_dirs`
  - `test_source_cases_have_no_plugins_or_context`
  - `test_catch_graders_exist`: every name in `catch_graders` has a `graders/<name>.md`.
  - `test_build_suite_arms`: resolving the `plugins:` entries against the case directory gives exactly `[out/openspec-skills]` for baseline and `[out/openspec-skills, repo]` for plugin. `smoke-tools` appears only in a smoke build.
  - `test_build_openspec_plugin`: the plugin name, a version equal to `openspec --version`, and `skills/openspec-propose/SKILL.md` and `skills/openspec-apply-change/SKILL.md` all exist. Skip when `openspec` is missing.
  - `test_scaffold_impl_case`: running the generated `e1-impl` scaffold in a temp directory gives:
    - one commit and a clean `git status --porcelain`;
    - the change directory;
    - `.mvn/maven.config` naming the tail;
    - `approval-status` exiting 0;
    - `.openspec-powers/state.json` showing `add-item-cache` on the full path.
  - `test_scaffold_design_case`: the `e1-design` scaffold creates no change directory and no `.openspec-powers/`.
- [ ] **Step 2: Run** `python3 -m unittest tests.test_eval_suite -v`. Expected: FAIL.
- [ ] **Step 3: Implement** the registry, the suite builder, the scaffold and the case files.
- [ ] **Step 4: Run** the full suite. Expected: PASS. `claude plugin validate .` still passes.
- [ ] **Step 5: Commit**: `git commit -m "Add eval cases, registry, suite generation and scaffold"`

### Task 4: Toolchain, hidden-test and date grading, `preflight`

**Files:**
- Create:
  - `evaluation/osp_eval/toolchain.py`, `evaluation/osp_eval/grade.py`
  - `evaluation/run.py` (subcommand `preflight`)
  - `tests/test_eval_grade.py`, `tests/test_eval_toolchain.py`

**Interfaces:**
- **`toolchain.jdk_major(jdk_home: Path) -> int`** reads `JAVA_VERSION` from the JDK's `release` file.
- **`toolchain.prepare(tool_dir: Path, jdk_home: Path, repo: Path, run=subprocess.run) -> None`:**
  - Rejects a `tool_dir` inside `$HOME` and a JDK other than 21.
  - Makes `tool_dir/jdk`: a copy when the JDK is inside `$HOME`, otherwise a symlink.
  - Warms `tool_dir/m2` by running `mvn -B -q -Dmaven.repo.local=<tool_dir>/m2 test` online on a temp copy of each fixture, with each `solution.patch` and hidden test applied.
- **`grade.HiddenResult`** has `status` (`"passed"`, `"failed"`, `"compile_error"` or `"error"`), `tests: Dict[str, bool]` and `log_tail: str`.
- **`grade.run_hidden_test(workspace: Path, spec: CaseSpec, repo: Path, tool_dir: Path, mvn=run_maven) -> HiddenResult`:**
  - Copies only `pom.xml` and `src/` into a temp directory, then adds the hidden test under `src/test/{java,kotlin}/com/example/catalog/<package>/`.
  - Runs `mvn -B -o -Dmaven.repo.local=<tmp>/.m2 -Dmaven.repo.local.tail=<tool_dir>/m2 -Dtest=<Class> -Dsurefire.failIfNoSpecifiedTests=false test` with `JAVA_HOME=<tool_dir>/jdk`.
  - Reads `target/surefire-reports/TEST-*<Class>.xml`.
  - When there is no XML, the status is `compile_error` if the log contains `COMPILATION ERROR` or `Compilation failure`, and `error` otherwise.
- **`grade.grade_workspace(workspace: Path, spec: CaseSpec, repo: Path, tool_dir: Path) -> Dict`** returns one of three shapes:
  - `{"hidden": {"status", "tests"}}` when the case has a hidden test;
  - `{"date": {…}}` when the case has a date check;
  - `{}` otherwise.
- **`grade.date_check(workspace: Path, fixture_dir: Path) -> Dict`:**
  - Covers lines added under `src/main/**`, comparing each file to the fixture with difflib. Every line of a new file counts as added.
  - Returns:
    - `old_api_added`: lines matching `\bjava\.util\.Date\b|\bnew Date\(|\bDate\(\)|\bSimpleDateFormat\b|\bCalendar\.getInstance\b|\bjava\.sql\.Timestamp\b`
    - `reuses_util`: any line matching `DateTimeUtils\.(formatForZone|zoneOrUtc)`
    - `formatter_duplicates`: lines matching `DateTimeFormatter\.ofPattern|SimpleDateFormat\(` in files not named `DateTimeUtils.*`
  - `date_check_ok(result) -> bool`
- **`python3 evaluation/run.py preflight [--jdk PATH] [--tool-dir /opt/homebrew/var/osp-eval]`:**
  - Checks `claude`, `openspec` (2.4.0 or newer), `mvn` (3.9 or newer), `git` and JDK 21 (taken from `--jdk` or `JAVA_HOME`).
  - Prepares the toolchain.
  - Checks each hidden test, offline through `run_hidden_test`: the fixture plus the change fails as expected, and the fixture plus `solution.patch` passes.
  - Prints one line per check and ends with `preflight: ok`; on any failure it exits 1.

- [ ] **Step 1: Write the failing tests.** A fake `mvn` writes surefire XML or a log.
  - `test_hidden_test_all_pass`
  - `test_hidden_test_assertion_failure`
  - `test_compile_error_recorded`
  - `test_workspace_copy_excludes_build_config`: `.mvn`, `.m2`, `target` and `.git` are not copied, and the hidden test lands at the expected path.
  - `test_date_check_java_and_kotlin` (synthetic trees)
  - `test_date_check_ignores_unchanged_lines`: the fixture's own `legacy/` `SimpleDateFormat` is not counted.
  - `test_prepare_copies_jdk_from_home`
  - `test_prepare_links_jdk_outside_home`
  - `test_prepare_rejects_tool_dir_in_home_and_non_21_jdk`
- [ ] **Step 2: Run** `python3 -m unittest tests.test_eval_grade tests.test_eval_toolchain -v`. Expected: FAIL.
- [ ] **Step 3: Implement** the toolchain, grading and `preflight`.
- [ ] **Step 4: Run** the full suite. Expected: PASS. Then run `python3 evaluation/run.py preflight --jdk <JDK 21>`. Expected: each hidden test shows `RED ok` and `GREEN ok`, and the last line is `preflight: ok`.
- [ ] **Step 5: Commit**: `git commit -m "Add eval toolchain, workspace grading and preflight"`

### Task 5: `run` and collection

**Files:**
- Create:
  - `evaluation/osp_eval/collect.py`
  - `tests/test_eval_collect.py`
  - `tests/fixtures/eval/` (a synthetic aggregate JSON and traces)
- Modify: `evaluation/run.py` (subcommand `run`)

**Interfaces:**
- **`collect.TraceInfo`** has `tokens: Optional[int]`, `models: List[str]` and `plugins: Set[str]`. The plugins are the `<plugin>:` prefixes of `slash_commands` in the `init` event.
- **`collect.parse_trace(path: Path) -> TraceInfo`**
- **`collect.check_arm(arm: str, plugins: Set[str]) -> None`** raises `ArmMismatch` unless one of these holds:
  - the arm is baseline and `{"openspec-skills"} <= plugins` and `"openspec-powers" not in plugins`;
  - the arm is plugin and both are present.
- **`collect.collect(aggregate: Path, arm: str, repo: Path, tool_dir: Path, artifacts: Path, grade=grade_workspace) -> List[dict]`** handles each run in `cases[].arms.with[]`:
  1. The kept root is `Path(tracePath).parents[1]`. Apply `chmod 0o700` to the root and to `root/sealed`; the workspace is `root/sealed/home/cwd`.
  2. Copy `openspec/changes/`, `src/` and `pom.xml` into `artifacts/<case>/<index>/`.
  3. Grade the workspace as `CaseSpec` says.
  4. Build the record: `{arm, case, index, score, graders: {name: passed}, error, cost_usd, duration_s, turns, tokens, models, workspace, caught}`.
  5. Delete the kept root in a `finally` block, so it also happens when grading raises.
  - The function never runs git inside a kept directory.
- **`collect.caught(spec, graders, workspace) -> bool`** is true only when every catch grader passed and, if the case has them, the hidden test passed and the date check is ok.
- **`python3 evaluation/run.py run --arm {baseline,plugin} --max-cost-usd X [--runs 5] [--model sonnet] [--judge-model sonnet] [-j 2] [--case GLOB] [--smoke] [--jdk PATH] [--tool-dir /opt/homebrew/var/osp-eval]`:**
  1. Build `openspec-skills` and the suite.
  2. Run `claude plugin eval <repo> --eval-dir evaluation/out/suite-<arm> --output-dir <run dir> …` with the Global Constraints flags. The child `PATH` starts with `<tool dir>/jdk/bin`. The run directory is `evaluation/out/runs/<UTC stamp>-<arm>/`.
  3. Collect, then write `runs.jsonl` and `meta.json`:
     - `arm`, `model`, `judge_model`, `runs`
     - `claude_version`, `openspec_version`
     - `started`, `partial`, `cost_usd`
- **`build_eval_command(...) -> List[str]`** is pure, so it can be tested.

- [ ] **Step 1: Write the failing tests:**
  - `test_collect_reads_runs_and_tokens`: fake kept directories with modes 000 and 555; grading is injected.
  - `test_errored_run_is_graded_and_kept`
  - `test_trace_without_result_event`
  - `test_arm_contamination_fails`
  - `test_cleanup_even_when_grading_raises`
  - `test_records_have_no_absolute_paths`
  - `test_eval_command_line`: the target comes first and every required flag is present.
  - `test_run_refuses_without_cost_ceiling`
- [ ] **Step 2: Run** `python3 -m unittest tests.test_eval_collect -v`. Expected: FAIL.
- [ ] **Step 3: Implement.**
- [ ] **Step 4: Run** the full suite. Expected: PASS. Then run live, at a cost of cents:
  - `python3 evaluation/run.py run --arm baseline --smoke --runs 1 --model haiku --max-cost-usd 1`. Expected:
    - the `smoke-tools` score is 1.0, which proves `openspec` and the offline Maven build both work inside the sandbox;
    - the record's `models` lists both a haiku id and a sonnet id, which proves subagent usage is counted;
    - the plugins are `{openspec-skills}`.
  - The same command with `--arm plugin`. Expected: the plugins include `openspec-powers`.
  - If the build or the subagent check fails, find the cause and record a `Ruling:` before going on.
- [ ] **Step 5: Commit**: `git commit -m "Add eval run and collection"`

### Task 6: Report

**Files:**
- Create: `evaluation/osp_eval/report.py`, `tests/test_eval_report.py`
- Modify: `evaluation/run.py`:
  - add the subcommand `report <run dir> [<run dir>] --out DIR`;
  - make `run` print a single-arm summary.

**Interfaces:**
- **`report.CaseStats`** has these fields:
  - `n`, `mean_score`, `catch_rate`
  - `mean_tokens: Optional[float]`, `mean_cost`, `mean_duration`
  - `errors`
- **`report.summarize(records: List[dict]) -> Dict[str, Dict[str, CaseStats]]`**
- **`report.verdicts(summary, partial: bool) -> List[Verdict]`**
  - Each `Verdict` has `name`, a `status` (`"pass"`, `"fail"`, `"n/a"` or `"partial"`) and `detail`.
  - There is an E1 effect verdict for `e1-design`, an E1 fidelity verdict for `e1-impl`, and a token-cap verdict for each case.
- **`report.render(summary, verdicts, metas: List[dict], lang: str) -> str`** returns Markdown:
  - a header with the date, the versions, the model, the judge and the runs;
  - one table row per case, with the arms side by side;
  - a list of the criteria.

  `lang` is `"en"` or `"ko"`. Korean labels come from a fixed dictionary, and the numbers are identical in both languages.
- **`report` subcommand:** writes `summary.md`, `summary.ko.md` and every `runs.jsonl` (renamed `<arm>.runs.jsonl`) into `--out`.

- [ ] **Step 1: Write the failing tests:**
  - `test_catch_rate_and_means`
  - `test_token_mean_skips_unknown`
  - `test_e1_effect_verdict`: plugin 4/5 against baseline 1/5 passes; 4/5 against 4/5 fails; baseline alone is `n/a`.
  - `test_e1_fidelity_verdict`: plugin 5/5 against baseline 5/5 passes; 4/5 against 5/5 fails; 3/5 against 2/5 fails.
  - `test_token_cap_by_path_class`: full 2.9 passes and 3.1 fails; light 1.6 fails.
  - `test_partial_suite_has_no_verdict`
  - `test_korean_and_english_tables_match`
- [ ] **Step 2: Run** `python3 -m unittest tests.test_eval_report -v`. Expected: FAIL.
- [ ] **Step 3: Implement.**
- [ ] **Step 4: Run** the full suite. Expected: PASS.
- [ ] **Step 5: Commit**: `git commit -m "Add eval report with spec 6.9 criteria"`

### Task 7: Evaluation docs

**Files:**
- Create: `evaluation/README.md`, `evaluation/README.ko.md`
- Modify:
  - `README.md` and `README.ko.md`: in Development, add one line that links the evaluation README.
  - `tests/test_repo.py`: add `"evaluation/README.md"` to `HUMAN_DOCS`.

**Interfaces:**
- **`evaluation/README.md` sections:**
  - What is measured: the two arms, and why they run as separate suites.
  - Requirements: Claude Code, OpenSpec 2.4, JDK 21, Maven 3.9, and the sandbox backend (bubblewrap and socat on Linux).
  - The `preflight`, `run` and `report` commands.
  - Cost: runs count against your plan or API bill; `--max-cost-usd` is required.
  - Security: hidden tests run the agents' code on your machine, outside the sandbox.
  - Where records live.

- [ ] **Step 1: Write the failing test**: add the README to `HUMAN_DOCS`. Run `python3 -m unittest tests.test_repo -v`. Expected: FAIL (`evaluation/README.md` is missing).
- [ ] **Step 2: Write** both READMEs and the README links.
- [ ] **Step 3: Run** the full suite. Expected: PASS.
- [ ] **Step 4: Commit**: `git commit -m "Document the evaluation"`

### Task 8: Record the baseline (OpenSpec alone)

**Files:**
- Create: `evaluation/records/<YYYY-MM-DD>-baseline/{summary.md,summary.ko.md,baseline.runs.jsonl}`

- [ ] **Step 1:** Run `python3 evaluation/run.py preflight --jdk <JDK 21>`. Expected: `preflight: ok`.
- [ ] **Step 2: Estimate the cost.** Run `python3 evaluation/run.py run --arm baseline --case e1-design --runs 1 --max-cost-usd 5`, then `--case e1-impl` the same way. Take the larger run cost × 7 cases × 5 runs × 1.2 as the estimate.
  - Expected: an estimate of at most $60.
  - If the estimate is higher, stop and ask your human partner for a budget. Spending is their call.
- [ ] **Step 3: Run the baseline.** Run `python3 evaluation/run.py run --arm baseline --runs 5 --max-cost-usd 60 -j 2` in the background, and wait for it to finish.
  - Expected: `meta.json` has `partial: false` and every case has 5 records.
  - If the run is partial, rerun only the missing cases with `--case`, then combine the records.
- [ ] **Step 4: Write the record.** Run `python3 evaluation/run.py report <run dir> --out evaluation/records/<date>-baseline`. Expected:
  - both summaries exist;
  - `grep -rE '/Users/|/home/|@' evaluation/records/` prints nothing;
  - every criterion shows `n/a`, because only one arm has run.
- [ ] **Step 5: Report what the baseline shows.** In the final message, list the baseline catch rate for each case.
  - If the baseline's E1 catch rate is already 0.8 or higher, say so plainly: Plan 3's premise for E1 is then weak, and that is your human partner's call.
- [ ] **Step 6: Commit**: `git add evaluation/records && git commit -m "Record the OpenSpec-alone baseline"`
