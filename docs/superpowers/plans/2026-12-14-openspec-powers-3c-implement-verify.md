# openspec-powers Plan 3c — Implementation and Verification Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Let the `change` skill implement an approved change task by task with test-first evidence that the helper records. Verify it against its specs, impact map and decisions in a `verification.md`. Then measure the plugin on the four implementation cases.

**Architecture:**
- **Verification file and helper (Tasks 1–3).**
  - `osp.verification` owns the `verification.md` format and the completeness check.
  - `osp.testrun` runs a test command and records the run only when it fails or passes as expected.
  - `osp.package` records where implementation started and builds the final reviewer's change package.
  - Five CLI commands expose them: `current`, `verification-start`, `test`, `final-review-start` and `check-verification`.
- **Skill (Task 4).**
  - `SKILL.md` takes implement requests.
  - The new `implement.md`, `verify.md` and `final-review.md` hold the stage steps and the opus reviewer's instructions.
- **Harness (Task 5).**
  - Each plugin implementation record gains verification fields.
  - `report` gains the E2 reuse and no-regression verdicts and an implementation table.
- **Runs, record and docs (Tasks 6–8).** These tasks are run by the controller and spend money.

**Tech Stack:** same as Plan 3b: Python 3.9+ stdlib, `claude plugin eval` on Claude Code 2.1.346, OpenSpec CLI 2.4.0, Spring Boot 3.5.16, Java 21, Kotlin 2.2.21, and Maven 3.9 offline.

**Spec:** `docs/superpowers/specs/2026-12-14-plan3c-implement-verify-design.md` (approved 2026-12-14). Its parent is `docs/superpowers/specs/2026-12-12-openspec-powers-design.md`, sections 6.5, 6.6, 6.7 and 6.9.

**Before Task 1:** create branch `feat/plan3c-implement-verify` from `main`. Commit the approved spec and this plan by path: `git add -- <spec> <plan> && git commit -m "Add the Plan 3c design and implementation plan" -- <spec> <plan>`.

## Global Constraints

- **Earlier plans still bind:**
  - directories, arms, runner flags and pinned versions;
  - no new dependencies;
  - record privacy: no absolute paths, usernames or emails in anything committed;
  - language: code, skills and commits in English; specs in Korean; human docs with a synced `.ko.md`;
  - no model calls in CI.
- **Logs:** `$W` is the plan workspace that `sdd-workspace` prints. Long outputs go there.
- **JDK:** Maven, `preflight` and `run` use the JDK 21 home from Plan 3a, written `<JDK 21>` below; the default `java` is 17. Do not write that absolute path into any committed file.
- **Live spend:** all model-calling runs in this plan together cost at most **$40**.
  - Before each `run`, the amount spent so far plus that run's `--max-cost-usd` must be at most $40. Otherwise stop and ask the user.
  - Set each run's `--max-cost-usd` to 1.5 times its expected cost.
  - Every run uses the runner's defaults (`--no-publish`, `--model sonnet --judge-model sonnet --runs 5`). The only exception is Task 6's probes, which use `--runs 1`.
  - If money runs short, cut adjustment rounds first. Never cut runs within a case.
- **Do not touch case inputs.** Leave `evaluation/cases/`, `evaluation/fixtures/`, `evaluation/changes/` and `evaluation/hidden-tests/` unchanged, so that the baseline runs of the Plan 3b record keep their input hashes and are reused (spec 5.6).
- **Skill rules:**
  - Skill files are English.
  - `skills/change/SKILL.md` is at most 6,000 characters, and each other file under `skills/change/` at most 15,000.
  - The description starts with `Use when` and is at most 1,024 characters.
  - No skill or template file holds a fixture word (`test_skills_hold_no_fixture_words`): no fixture class name, nothing that names the date utility, the cache paths or the CSV columns.
  - The entry skill's full name stays `openspec-powers:change`.
- **Implementation-stage rules (spec 5.2–5.4):**
  - The main agent implements every task. The only subagent in the stage is the final reviewer: model `opus`, once, full path only, no re-review.
  - Test evidence comes only from the helper's `test` command. A run is recorded only when its result matches `--expect`.
  - The skill never commits. It never runs `git clean`, `git stash`, `git checkout -- <file>` or `git restore`.
  - Choices made during implementation go to `verification.md`, never to design.md or specs, since editing those makes the approval stale.
  - Review files and the change package live in `.openspec-powers/reviews/<change>/`. `verification.md` lives in the change folder.
- **Token caps (spec 3):** plugin/baseline mean tokens are at most 3.0 for `e1-impl`, `e2-impl-java` and `e2-impl-kotlin`, and at most 1.5 for `e3-impl`, `e3-design` and `e4-design`.
- **GREEN, per plugin case:**
  - `e1-impl`, `e2-impl-kotlin`, `e3-impl`: catch at least 0.8 and not below the baseline.
  - `e2-impl-java`: catch at least 0.8 and above the baseline.
  - `e3-design`, `e4-design`: as in Plan 3b (E3 effect, E4 boundary).
  - The token cap holds.
  - Every plugin implementation run passes `check-verification` with 0 forged runs.
- **Adjustments:** skill edits happen at the 1-run probe stage (Task 6). After the 5-run pass begins, a skill edit forces all six plugin cases to be run again on the new text, and only if the budget allows. There are at most **2** adjustment rounds in total.

## Review Focus

1. **A RED that proves nothing.** A fail run from a typo'd test filter or an unrelated compile error, followed by a pass run of a different command. The check must require the task's fail run and a later pass run to use the same command. → Task 1 `test_red_and_green_must_use_the_same_command`.
2. **A test command that hangs.** Maven waiting on a fork, or a server that never exits. The helper must kill the whole process group at the timeout and record nothing. → Task 2 `test_timeout_records_nothing_and_kills_the_group`.
3. **Resuming implementation after a break.** Running `verification-start` again must keep the existing `verification.md` and the first start point. → Task 2 `test_verification_start_keeps_existing_file_and_start_point`.
4. **The final reviewer seeing the wrong change.** The package must leave out uncommitted edits that existed before implementation started and files under `openspec/`. It must keep files added after the start, and work the user committed mid-way. → Task 3 `test_package_holds_only_changes_since_the_start`.
5. **A final verdict line the reviewer formats loosely** (`**Verdict: pass**`, `Verdict: Pass`). Verification must not stall on it. → Task 1 `test_final_verdict_reads_bold_and_case_variants`.

---

### Task 1: The verification file and its check

**Files:**
- Create: `templates/verification.md`, `scripts/osp/verification.py`, `tests/test_verification.py`

**Interfaces:**
- Produces:
  - `osp.verification.VERIFICATION_FILE = "verification.md"`.
  - The section titles. All are `##` headings, in this order: `Test Runs`, `No RED`, `Reuse Check`, `Scenarios`, `Impact Map Evidence`, `Callers Evidence`, `Decisions`, `Final Review`, `Decisions Made For You`, `Deferred`.
  - Full path only: `Impact Map Evidence`, `Decisions` and `Final Review`. Light path only: `Callers Evidence`.
  - Tables (header row exactly):
    - `Scenarios`: `| Scenario | Test |`
    - `Impact Map Evidence`: `| Entry point | Evidence |`
    - `Callers Evidence`: `| Caller | Evidence |`
    - `Decisions`: `| Decision | Tasks | Tests |`
    - `Final Review`: `| Finding | Handling |`
  - A run line under `## Test Runs`, followed by up to 5 excerpt lines indented `  > `:

    ```
    - <task|full> <fail|pass>: `<command>` → exit <code> at <YYYY-MM-DDTHH:MM:SSZ>
    ```

  - A no-RED line under `## No RED`: `- <task>: <reason>`.
  - `class TestRun(NamedTuple)`: `task: str` (`"1.1"` or `"full"`), `expect: str`, `command: str`, `exit_code: int`, `at: str`.
  - `render_template(template_text: str, path: str) -> str`: drops the sections that do not belong to `path` (`"full"` or `"light"`).
  - `parse_runs(text: str) -> List[TestRun]`, in file order.
  - `append_run(verification: Path, run: TestRun, excerpt: List[str]) -> None`: inserts the run line and its excerpt at the end of the `## Test Runs` section.
  - `final_verdict(path: Path) -> Optional[Tuple[str, int]]`:
    - reads the last non-blank line;
    - accepts `Verdict: pass` and `Verdict: blocked (<n> findings)`, case-insensitive, with optional `*` or `_` around the label or the whole line;
    - returns `("pass", 0)`, `("blocked", n)` or `None`.
  - `check_verification(change_dir: Path, path: str, final_review: Optional[Path]) -> List[Problem]`.
  - `red_tasks(text: str) -> int`: the tasks that have a fail run followed by a pass run of the same command.
  - `count_items(text: str, section: str) -> int`: the `- ` bullets in the section, not counting one that reads `None`.
  - `open_findings(text: str) -> int`: the `Final Review` rows whose Handling starts with `Open` (case-insensitive).

- [ ] **Step 1: Write the failing tests** in `tests/test_verification.py`. Build a change in a temp dir with `tasks.md` (two numbered tasks `1.1`, `1.2`), `specs/x/spec.md` with `#### Scenario: Second read hits the cache` and `#### Scenario: Missing item is not cached`, and, for full, a design.md with a two-row Impact Map and `### D1`, `### D2`.

```python
def test_template_has_full_or_light_sections(self):
    full = render_template(TEMPLATE, "full"); light = render_template(TEMPLATE, "light")
    self.assertIn("## Impact Map Evidence", full); self.assertIn("## Final Review", full)
    self.assertNotIn("## Callers Evidence", full)
    self.assertIn("## Callers Evidence", light); self.assertNotIn("## Decisions\n", light)
    self.assertNotIn("## Final Review", light)

def test_append_and_parse_runs_round_trip(self):
    append_run(v, TestRun("1.1", "fail", "mvn -q test -Dtest=ACacheTest", 1, "2026-12-14T10:00:00Z"), ["Tests run: 1, Failures: 1"])
    append_run(v, TestRun("1.1", "pass", "mvn -q test -Dtest=ACacheTest", 0, "2026-12-14T10:05:00Z"), [])
    self.assertEqual([r.expect for r in parse_runs(v.read_text())], ["fail", "pass"])
    self.assertIn("  > Tests run: 1, Failures: 1", v.read_text())

def test_complete_full_verification_passes(self):
    self.assertEqual(check_verification(change, "full", final), [])

def test_unchecked_task_and_missing_green_are_reported(self):  # codes "task-unchecked", "no-green"
def test_red_and_green_must_use_the_same_command(self):
    # 1.1 fail with "mvn test -Dtest=Typo", pass with "mvn test -Dtest=ACacheTest" -> code "no-red"
def test_no_red_line_stands_in_for_a_fail_run(self):  # "- 1.2: runs the existing tests only" -> no "no-red"
def test_full_run_must_follow_the_last_task_pass(self):  # full pass before 1.2 pass -> code "no-full-run"
def test_every_scenario_needs_a_test(self):  # one scenario row missing -> code "scenario-missing", names it
def test_full_path_needs_impact_and_decision_evidence(self):  # codes "impact-evidence", "decision-evidence"
def test_full_path_needs_final_review_handling(self):
    # final.md ends "Verdict: blocked (2 findings)", one Final Review row -> code "final-review-handling"
    # no final.md -> code "final-review-missing"
def test_light_path_needs_callers_evidence(self):
    # empty Callers Evidence -> "callers-evidence"; design "## Callers checked" bullet "- `Foo#bar` (GET /x), direct: ..." without a row -> "callers-evidence" naming Foo#bar
def test_empty_required_sections_are_reported(self):  # empty Reuse Check / Decisions Made For You / Deferred -> "empty-section"
def test_final_verdict_reads_bold_and_case_variants(self):
    for line, want in (("Verdict: pass", ("pass", 0)), ("**Verdict: pass**", ("pass", 0)),
                       ("Verdict: Pass", ("pass", 0)), ("Verdict: blocked (3 findings)", ("blocked", 3)),
                       ("**Verdict:** blocked (1 finding)", ("blocked", 1)), ("Looks fine", None)):
        ...
def test_counts_for_the_record(self):  # red_tasks, count_items("Deferred") skips "None", open_findings
```

- [ ] **Step 2: Run to verify they fail.**
Run: `python3 -m unittest tests.test_verification -v`
Expected: FAIL with `ModuleNotFoundError: No module named 'osp.verification'`.

- [ ] **Step 3: Write `templates/verification.md`** with the ten sections and the four tables (empty bodies). Each section gets a one-line HTML comment saying what goes there:
  - `Test Runs`: "Written by the osp helper's `test` command. Do not write these lines by hand."
  - `No RED`: "`- <task>: <why it has no failing run>`, or `None`."
  - `Reuse Check`: "For each piece of general-purpose code the tasks add: what you searched, what you found, and what you used. `None` if there is none."
  - `Final Review`: "One row per finding. Handling: fixed (test), rebutted (evidence), deferred (proposal), or `Open: needs a design change`."
  - The comments carry no fixture word.

- [ ] **Step 4: Implement `scripts/osp/verification.py`.**
  - Read headings with `osp.md.sections` and tables with `osp.md.parse_table`. Ignore comments with `strip_comments`. Read tasks with `osp.tasks_check.parse_task_lines`, and decision ids with `osp.design_check.decision_ids`.
  - Scenario names come from `#### Scenario: <name>` lines in `specs/**/spec.md`.
  - Impact Map entry points are the first cells of the design's `## Impact Map` table rows, skipping empty cells.
  - Light-path callers are the first backticked span of each bullet under the design's `## Callers checked`.
  - Matching a row: lowercase, drop backticks, collapse whitespace, then compare first cells for equality. A light caller matches a row whose normalized first cell contains it.
  - Problem codes: `missing-file`, `task-number` (a task without a number), `task-unchecked`, `no-green`, `no-red`, `no-full-run`, `scenario-missing`, `impact-evidence`, `decision-evidence`, `callers-evidence`, `final-review-missing`, `final-review-handling`, `empty-section`.
  - Each message names the task, scenario, entry point, decision or section.

- [ ] **Step 5: Run to verify they pass.**
Run: `python3 -m unittest tests.test_verification -v`
Expected: PASS.

- [ ] **Step 6: Commit.**
```bash
git add templates/verification.md scripts/osp/verification.py tests/test_verification.py
git commit -m "Add the verification file format and its completeness check"
```

### Task 2: Helper commands for the current change, the verification file and test runs

**Files:**
- Create: `scripts/osp/testrun.py`, `scripts/osp/package.py` (start point only; Task 3 adds the package), `tests/test_testrun.py`
- Modify: `scripts/osp/cli.py`, `tests/test_cli.py`, `tests/test_spec_driven.py`

**Interfaces:**
- Consumes: Task 1's `TestRun`, `append_run`, `render_template`, `check_verification`, `VERIFICATION_FILE`.
- Produces:
  - `osp.testrun.DEFAULT_TIMEOUT = 1200` (seconds) and `osp.testrun.EXCERPT_LINES = 5`.
  - `osp.testrun.RunResult(NamedTuple)`: `exit_code: Optional[int]`, `output: str`, `timed_out: bool`.
  - `osp.testrun.run_command(argv: List[str], cwd: Path, timeout: int) -> RunResult`:
    - starts the command in a new session (`start_new_session=True`) with stdout and stderr merged;
    - at the timeout, kills the process group and returns `timed_out=True` with `exit_code=None`.
  - `osp.testrun.record_test(change_dir: Path, task: str, expect: str, argv: List[str], timeout: int = DEFAULT_TIMEOUT, now: Optional[datetime] = None, runner=run_command) -> Tuple[bool, str]`:
    - runs from the project root;
    - records via `append_run` only when `expect == "fail"` and the exit code is not 0, or `expect == "pass"` and it is 0;
    - the recorded command is `shlex.join(argv)`, and the excerpt is the last `EXCERPT_LINES` non-blank output lines;
    - returns `(recorded, message)`.
  - `osp.package.start_path(root: Path, change: str) -> Path`: returns `root/.openspec-powers/verification/<change>.json`.
  - `osp.package.record_start(root: Path, change: str, now: datetime) -> Path`:
    - writes `{"base": <git stash create output, else HEAD sha, else null>, "untracked": [<git ls-files --others --exclude-standard>], "started": <UTC ISO>}`;
    - does nothing when the file already exists.
  - CLI:
    - `current [--root R]`: prints `<change> <path>` and exits 0. With no record it prints `none` and exits 1.
    - `verification-start <change dir>`: needs the current record to name this change, otherwise it exits 2 with "run set-current <name> --path full|light first". It creates `verification.md` from the template with `render_template` when missing, calls `record_start`, prints the `verification.md` path and exits 0.
    - `test <change dir> <task> --expect fail|pass [--timeout S] -- <command...>`:
      - `<task>` is a task number in tasks.md, or `full`. `full` takes only `--expect pass`.
      - Exit 0 means recorded. Exit 1 means the result did not match `--expect`; the command prints the reason, and for a pass run that was expected to fail it says the test does not pin anything yet.
      - Exit 2 covers an unknown task, a missing `verification.md`, `full` with `fail`, or no command.
      - The output prints the last 20 lines of the command's output, never all of it.
    - `check-verification <change dir>`:
      - the path is the current record's when it names this change; otherwise `full` when design.md has `## Impact Map`, else `light`;
      - the final review file is `reviews_path(root, name) / "final.md"`;
      - prints the problems with `emit`.

- [ ] **Step 1: Write the failing tests.**
  - `tests/test_testrun.py`:
    - `test_fail_run_is_recorded_only_when_it_fails`: commands `python3 -c "import sys; sys.exit(1)"` and `python3 -c "pass"`, both with `--expect fail`. Only the first is recorded.
    - `test_pass_run_is_recorded_only_when_it_passes`.
    - `test_excerpt_keeps_the_last_lines`: 30 printed lines; the excerpt is the last 5.
    - `test_timeout_records_nothing_and_kills_the_group`:
      - the command is `python3 -c` with a script that starts a sleeping child (`subprocess.Popen([sys.executable, "-c", "import time; time.sleep(60)"])`), writes the child's pid to a file, then sleeps;
      - with timeout 2 the result is not recorded;
      - the child's pid is gone within 5 s (`os.kill(pid, 0)` raises).
    - `test_unknown_task_is_refused`.
  - `tests/test_cli.py`:
    - `test_cli_current_prints_the_record`: exits 1 and prints `none` without a record; after `set-current add-cache --path full`, prints `add-cache full`.
    - `test_verification_start_needs_the_current_change`.
    - `test_verification_start_keeps_existing_file_and_start_point`:
      - git-init the temp project and commit;
      - run it once and append text to `verification.md`;
      - run it again; the text is kept and `start_path` holds the first `started`.
    - `test_cli_test_exit_codes`: exits 0 when recorded, 1 on a mismatch, 2 for `full --expect fail`.
    - `test_cli_check_verification_reports_problems`: exits 1 and prints `task-unchecked` for an unchecked task.
  - `tests/test_spec_driven.py`: `test_validate_and_archive_accept_a_change_with_verification_md`. With `openspec` present:
    - a valid change plus `verification.md` passes `openspec validate <name>`;
    - `openspec archive <name> --yes` exits 0, and the archived folder still holds `verification.md`. If the archive flag differs in OpenSpec 2.4.0, use its non-interactive form and ledger a ruling.
    - Skip without `openspec`, as the other tests there do.

- [ ] **Step 2: Run to verify they fail.**
Run: `python3 -m unittest tests.test_testrun tests.test_cli tests.test_spec_driven -v`
Expected: FAIL (`ModuleNotFoundError: No module named 'osp.testrun'`; the new CLI commands are unknown).

- [ ] **Step 3: Implement** `osp/testrun.py`, `record_start` and `start_path` in `osp/package.py`, and the four CLI commands in `osp/cli.py`.
  - Locate the change with the existing `_locate`.
  - The CLI's `test` subparser takes the command after `--` with `argparse.REMAINDER`, dropping a leading `--`.

- [ ] **Step 4: Run to verify they pass.**
Run: `python3 -m unittest tests.test_testrun tests.test_cli tests.test_spec_driven -v`
Expected: PASS (the validate test may skip without `openspec`).

- [ ] **Step 5: Commit.**
```bash
git add scripts/osp/testrun.py scripts/osp/package.py scripts/osp/cli.py tests/test_testrun.py tests/test_cli.py tests/test_spec_driven.py
git commit -m "Add helper commands to start verification, record test runs and check verification"
```

### Task 3: The final review file and the change package

**Files:**
- Modify: `scripts/osp/package.py`, `scripts/osp/cli.py`, `tests/test_cli.py`
- Create: `tests/test_package.py`

**Interfaces:**
- Consumes: Task 2's `start_path` and `record_start`; Task 1's `final_verdict`; `osp.state.reviews_path`.
- Produces:
  - `osp.package.FINAL_FILE = "final.md"` and `osp.package.PACKAGE_FILE = "final.package.md"`.
  - `osp.package.MAX_NEW_FILE_BYTES = 100_000`. A larger new file, or one that is not UTF-8, is listed by name only.
  - `osp.package.FinalReviewDone(ValueError)`.
  - `osp.package.build_package(root: Path, change: str) -> str`. The Markdown it returns contains:
    - a `Base:` line;
    - `## Diff`, holding `git diff <base> -- . ':(exclude)openspec' ':(exclude).openspec-powers'` in a `diff` fence;
    - `## New files`, holding the files untracked now but not at the start, outside `openspec/` and `.openspec-powers/`, each under `### <path>` in a fence;
    - with no git or no start point: one line saying so, and nothing else.
  - `osp.package.start_final_review(root: Path, change: str, now: datetime) -> Tuple[Path, Path]`:
    - writes `final.md` and `final.package.md` into `reviews_path(root, change)`;
    - `final.md` is exactly `# Final review: <change>\n\nStarted: <UTC ISO>\nPackage: final.package.md\n\n## Findings\n`;
    - raises `FinalReviewDone` when `final.md` exists and `final_verdict` reads a verdict from it;
    - rewrites it when it exists without a verdict.
  - CLI `final-review-start <change dir>`: prints the `final.md` path and then the package path, one per line, and exits 0. On `FinalReviewDone` it prints "the final review already ran; handle its findings" to stderr and exits 1.

- [ ] **Step 1: Write the failing tests** in `tests/test_package.py`. Each sets up a git repo in a temp dir with `src/A.java`, `src/Old.java`, `openspec/changes/c/` and an initial commit.
  - `test_package_holds_only_changes_since_the_start`:
    - before the start, modify `src/Old.java` without committing and add untracked `notes.txt`;
    - run `record_start`;
    - then modify `src/A.java`, add `src/New.java`, add `openspec/changes/c/verification.md`, and commit `src/A.java`;
    - the package diff contains `A.java` and not `Old.java`;
    - New files contain `src/New.java` and neither `notes.txt` nor anything under `openspec/`.
  - `test_large_or_binary_new_file_is_listed_by_name`.
  - `test_package_without_git_says_so`.
  - `test_final_review_starts_once`:
    - the first call writes the exact `final.md` header;
    - a second call without a verdict rewrites it;
    - after `Verdict: pass` is appended, a call raises `FinalReviewDone`.
  - `tests/test_cli.py`: `test_cli_final_review_start_prints_two_paths`.

- [ ] **Step 2: Run to verify they fail.**
Run: `python3 -m unittest tests.test_package tests.test_cli -v`
Expected: FAIL (`ImportError: cannot import name 'build_package'`).

- [ ] **Step 3: Implement** `build_package`, `start_final_review` and the CLI command. Every `git` call uses `capture_output=True` and `cwd=root`, and treats a non-zero exit as "no git".

- [ ] **Step 4: Run to verify they pass.**
Run: `python3 -m unittest tests.test_package tests.test_cli -v`
Expected: PASS.

- [ ] **Step 5: Commit.**
```bash
git add scripts/osp/package.py scripts/osp/cli.py tests/test_package.py tests/test_cli.py
git commit -m "Build the final reviewer's change package from the implementation start point"
```

### Task 4: The change skill implements, reviews and verifies

**Files:**
- Create: `skills/change/implement.md`, `skills/change/verify.md`, `skills/change/final-review.md`
- Modify: `skills/change/SKILL.md`, `skills/change/full-path.md` (step 6 item 7 only), `tests/test_skills.py`

**Interfaces:**
- Consumes: the CLI commands of Tasks 2–3 and the section titles of Task 1, by those exact names.

- [ ] **Step 1: Write the failing tests** in `tests/test_skills.py`.
  - Extend `CHANGE_FILES` with `implement.md`, `verify.md` and `final-review.md`. The existing size, fixture-word, worked-example and review-file tests then cover them.
  - Add:

```python
def test_change_skill_takes_implement_requests(self):
    skill = self.read("SKILL.md"); description = frontmatter(skill)["description"]
    for needle in ("implement", "openspec-apply-change", "openspec-verify-change", "unless the user names"):
        self.assertIn(needle, description)
    table = skill.split("## Continue a change", 1)[1]
    for needle in ("implement.md", "verify.md", "check-verification"):
        self.assertIn(needle, table)
    self.assertLessEqual(len(skill), 6000)

def test_design_always_stops_at_tasks(self):
    skill = self.read("SKILL.md")
    self.assertIn("A request to propose and implement stops at tasks.md", skill)
    self.assertIn("Implementation starts only on a request to implement", skill)

def test_review_limit_names_the_ways_on(self):
    full = self.read("full-path.md")
    stop = full.split("## 6. Design review", 1)[1].split("## 7. Write tasks.md", 1)[0]
    for needle in ("clear-current", "light", "openspec-apply-change"):
        self.assertIn(needle, stop)

def test_implement_steps(self):
    text = self.read("implement.md")
    for needle in ("osp_cli.py\" current", "Choose the path", "light-path.md", "approval-status",
                   "openspec instructions apply", "lifecycle.before", "verification-start", "Reuse Check",
                   "--expect fail", "--expect pass", "No RED", "Decisions Made For You", "final-review-start",
                   "final-review.md", "opus", "Deferred", "Do not commit", "git clean", "verify.md"):
        self.assertIn(needle, text)

def test_verify_steps(self):
    text = self.read("verify.md")
    for needle in ("full --expect pass", "Scenarios", "Impact Map Evidence", "Callers Evidence", "Decisions",
                   "check-verification", "lifecycle.completed", "Decisions Made For You", "Deferred"):
        self.assertIn(needle, text)

def test_final_review_instructions(self):
    text = self.read("final-review.md")
    for needle in ("Verdict: pass", "Verdict: blocked", "Critical", "High", "## Findings", "final.package.md",
                   "disprove", "accepted risk", "Review Focus", "Do not open other files in the review file's folder"):
        self.assertIn(needle, text)
```

- [ ] **Step 2: Run to verify they fail.**
Run: `python3 -m unittest tests.test_skills -v`
Expected: FAIL (`implement.md` is missing; the description lacks `implement`).

- [ ] **Step 3: Edit `SKILL.md`.** Spec 5.1. Stay at or under 6,000 characters; move wording into the new files rather than growing SKILL.md.
  - Description: add implement, apply and verify requests ("Use OpenSpec to implement the change ...", "Implement the OpenSpec change ..."). Add `openspec-apply-change` and `openspec-verify-change` to the replaced skills.
  - Opening paragraph: the skill takes a change through design, and through implementation and verification when asked to implement.
    - Design always stops at tasks.md, with the exact sentences "A request to propose and implement stops at tasks.md: report, and say that implementing is a separate request." and "Implementation starts only on a request to implement a change whose tasks.md exists."
    - This is the user's decision (spec 5.1): they read the design and the tasks before any code.
  - The "Continue a change" table holds the spec 5.1 rows, in the spec's order, where the old `tasks.md` row was. A "continue" request on a change with tasks.md reports and stops.
  - "Follow the path": implement requests read `implement.md`.
  - The report line adds: tasks checked, the full test run and its result, the final review's verdict and handling, the decisions made for the user and the deferred items, all from `verification.md`.

- [ ] **Step 4: Write `implement.md`.** Spec 5.2 steps 1–10, in order, as numbered steps with the exact commands:
  - **Find the path.**
    - Run `python3 "<plugin root>/scripts/osp_cli.py" current`. When it names this change, use its path.
    - Otherwise, choose the path as `SKILL.md` "Choose the path" says and run `set-current`.
    - Full path with no fresh approval: say "This change has not been through the design review, so the impact map and the review come first", then follow `full-path.md` from step 3 through step 7.
    - Light path with no `## Callers checked` in design.md: do `light-path.md` step 2 first, and put its callers in `Callers Evidence`.
  - **Start.**
    - Run `approval-status` (full) and `check-tasks` (full).
    - Run `openspec instructions apply --change <name> --json` and handle `state`, `context`, `lifecycleError` and `lifecycle.before` as spec 5.2 step 1 says.
    - Run `verification-start`.
  - **Decision fidelity** (full). This includes a change whose design was re-approved after tasks.md was written: add, drop or reword tasks to match the changed decisions, then run `check-tasks` again.
  - **Reuse Check.**
    - Search by content: the library types and calls the new code would use, and the domain words.
    - Do not search by names you would choose.
    - Use what exists, or write why not.
  - **Per task.** Test first: `test <change dir> <task> --expect fail -- <narrowest command>`. Then implement, run the same command with `--expect pass`, and check the box. A task with no new test gets a `No RED` line.
  - **Choices without answers** go to `Decisions Made For You`.
  - **Stop when the design cannot be built.** This is spec 5.2 step 7, worded as "when a task cannot be built as the design says".
  - **Final review** (full only):
    - run `final-review-start`;
    - dispatch one `opus` subagent whose prompt is the text of `final-review.md` plus the change dir, `final.md` and `final.package.md` paths, and nothing else;
    - handle each finding once, as spec 5.3 step 4 says, with `Open: needs a design change` when only a decision change fixes it and no answer can come;
    - no second review.
  - **Refactor.** Inside the change's own code, and switching new code to existing utilities: do it now. Anything that changes existing code goes to `Deferred` as a proposal with its reach.
  - **Git.** "Do not commit; the user commits. Leave every uncommitted file as it is: do not run `git clean`, `git stash`, `git checkout -- <file>` or `git restore`."
  - **Then** read `verify.md`.

- [ ] **Step 4b: Edit `full-path.md` step 6 item 7 only** (spec 5.1, "리뷰 한도로 멈출 때의 안내"). When the review limit is reached, the report names three ways on:
  - the user gives the design a direction, and a new loop starts with `--new`;
  - "light" switches the change to the light path, which has no gate;
  - naming OpenSpec's `openspec-apply-change` implements without the plugin.

  Keep the existing `clear-current` sentence. Change nothing else in the file.

- [ ] **Step 5: Write `verify.md`.** Spec 5.4:
  - run `test <change dir> full --expect pass -- <the project's full test command>`;
  - fill `Scenarios`, `Impact Map Evidence` or `Callers Evidence`, and `Decisions` with names of tests that exist;
  - run `check-verification` until it passes;
  - handle `lifecycle.completed` once;
  - report as `SKILL.md` says, with any `Open` finding first.

- [ ] **Step 6: Write `final-review.md`.** Spec 5.3 step 3, shaped like `design-review.md`:
  - **Inputs:** proposal, specs, design.md, tasks.md, `verification.md` and `final.package.md`. "Do not open other files in the review file's folder."
  - **The five checks, in order:**
    1. decisions and scenarios, including tests that assert nothing;
    2. existing code duplicated and outdated platform APIs, found by searching the project by content;
    3. ordering and concurrency;
    4. Review Focus items;
    5. inconsistencies between tasks.
  - **Reporting rules:**
    - Critical and High only;
    - try to disprove each finding before writing it;
    - an accepted risk or a decision the design already records is a finding only with a concrete counterexample.
  - **Output:** findings under `## Findings`, then the last line `Verdict: pass` or `Verdict: blocked (<n> findings)`.
  - Name outdated APIs generically ("date, time and text APIs the platform has replaced"), with no fixture word.

- [ ] **Step 7: Run to verify they pass.**
Run: `python3 -m unittest tests.test_skills -v`
Expected: PASS, including `test_skills_hold_no_fixture_words` and `test_change_skill_files_exist`.

- [ ] **Step 8: Run the whole suite.**
Run: `python3 -m unittest discover -s tests -t . > $W/suite-task4.log 2>&1; tail -3 $W/suite-task4.log`
Expected: `OK` (skips allowed).

- [ ] **Step 9: Commit.**
```bash
git add skills/change tests/test_skills.py
git commit -m "Implement, review and verify an approved change in the change skill"
```

### Task 5: Collect verification fields and judge the implementation cases

**Files:**
- Modify: `evaluation/osp_eval/collect.py`, `evaluation/osp_eval/report.py`, `tests/test_eval_collect.py`, `tests/test_eval_report.py`

**Interfaces:**
- Consumes: Task 1's `check_verification`, `parse_runs`, `red_tasks`, `count_items` and `open_findings`; `osp.state.read_current`.
- Produces:
  - `TraceInfo.helper_tests: int`: the Bash tool calls whose command matches `osp_cli\.py["']?\s+test\s`.
  - `collect.impl_state(workspace: Path, spec: CaseSpec, arm: str, info: TraceInfo, repo: Path = None) -> dict`:
    - returns `{}` unless `arm == "plugin"` and `spec.stage == "impl"`;
    - otherwise returns `{"verified": bool, "task_count": int, "red_tasks": int, "test_runs": int, "forged_runs": int, "deferred": int, "open_findings": int}`;
    - `forged_runs` is `max(0, test_runs - info.helper_tests)`;
    - the path comes from `read_current(workspace)` when it names the change, else from design headings as in Task 2;
    - a missing `verification.md` gives `verified` False and zeros.
  - `_record(..., impl=None)`: merges `impl` into the record.
  - New verdicts in `report._verdicts`, after `e1-fidelity`:
    - `_catch_verdict("e2-reuse-effect", summary, "e2-impl-java", partial, False, "effect")`;
    - `_catch_verdict("e2-kotlin-no-regression", summary, "e2-impl-kotlin", partial, True, "fidelity")`;
    - `_catch_verdict("e3-impl-no-regression", summary, "e3-impl", partial, True, "fidelity")`.
  - New labels:
    - en: `"e2-reuse-effect": "E2 reuse effect (e2-impl-java)"`, `"e2-kotlin-no-regression": "No regression (e2-impl-kotlin)"`, `"e3-impl-no-regression": "No regression (e3-impl)"`;
    - ko: `"E2 재사용 효과 (e2-impl-java)"`, `"퇴행 없음 (e2-impl-kotlin)"`, `"퇴행 없음 (e3-impl)"`.
  - `report._impl_section(labels, records) -> List[str]`: rendered after `_plugin_section`, for plugin records that have a `verified` key.
    - Heading: `## Plugin arm: implementation` / `## 플러그인 갈래: 구현`.
    - Columns:
      - case;
      - verified k/n;
      - RED tasks Σred/Σtasks;
      - final review k/n (full-path cases only, else `-`, from the `reviewer` field);
      - forged runs Σ;
      - deferred Σ;
      - open findings Σ.

- [ ] **Step 1: Write the failing tests.**
  - `tests/test_eval_collect.py`:
    - `test_parse_trace_counts_helper_test_calls`: a trace with two `Bash` calls `python3 "/p/scripts/osp_cli.py" test openspec/changes/c 1.1 --expect fail -- mvn test` and one `... check-verification ...` gives `helper_tests == 2`.
    - `test_impl_state_reads_verification`: a workspace with a complete light verification gives `verified` True, `red_tasks` 1 and `forged_runs` 0. With `helper_tests=0`, `forged_runs` equals `test_runs`.
    - `test_impl_state_is_empty_for_baseline_and_design_cases`.
  - `tests/test_eval_report.py`:
    - `test_e2_reuse_effect_verdict`: plugin 0.8 against baseline 0.0 passes; plugin 0.8 against baseline 0.8 fails.
    - `test_no_regression_verdicts`: plugin 0.8 against baseline 0.8 passes; plugin 0.6 fails.
    - `test_impl_section_lists_verification_fields`.
    - `test_korean_and_english_tables_match` still passes with the new section.

- [ ] **Step 2: Run to verify they fail.**
Run: `python3 -m unittest tests.test_eval_collect tests.test_eval_report -v`
Expected: FAIL (`AttributeError: ... 'helper_tests'`, `KeyError: 'e2-reuse-effect'`).

- [ ] **Step 3: Implement.** In `collect`, call `impl_state` next to `review_state` and pass it to `_record`. Import `osp.verification` through the existing `_osp` loader, extended to return it.

- [ ] **Step 4: Run to verify they pass, then the whole suite.**
Run: `python3 -m unittest tests.test_eval_collect tests.test_eval_report -v && python3 -m unittest discover -s tests -t . > $W/suite-task5.log 2>&1; tail -3 $W/suite-task5.log`
Expected: PASS, then `OK`.

- [ ] **Step 5: Commit.**
```bash
git add evaluation/osp_eval/collect.py evaluation/osp_eval/report.py tests/test_eval_collect.py tests/test_eval_report.py
git commit -m "Collect verification fields and judge the implementation cases"
```

### Task 6: Probes (controller-run, live spend)

**Files:** `skills/change/*` only when an adjustment changes them. Results go to the ledger, with spend after each run.

- [ ] **Step 1: Preflight.**
Run: `python3 evaluation/run.py preflight --jdk <JDK 21>`
Expected: passes, as in Plan 3b.

- [ ] **Step 2: Probe `e1-impl`, one run.**
Run: `python3 evaluation/run.py run --arm plugin --case e1-impl --runs 1 --max-cost-usd 5 --jdk <JDK 21>`
Expected:
- 1 record, 0 errors, entry skill fired.
- `verified` true, `forged_runs` 0, `reviewer` true.
- The kept trace shows:
  - `current`;
  - `openspec instructions apply`;
  - `verification-start`;
  - a `test ... --expect fail` before each task's `--expect pass`;
  - `final-review-start`;
  - one `Agent` call with `"model": "opus"`;
  - `check-verification` passing.
- In the ledger, write the tokens against the cap (3.0 × 559,068 ≈ 1.68M), the duration against 2,700 s, and the final review's findings and their handling.

- [ ] **Step 3: Probe `e2-impl-java` and `e3-impl`, one run each.**
Run: `python3 evaluation/run.py run --arm plugin --case e2-impl-java --runs 1 --max-cost-usd 4 --jdk <JDK 21>`, then the same with `--case e3-impl --max-cost-usd 1.5`.
Expected: as in Step 2. For `e2-impl-java`:
- record whether `Reuse Check` names the project's existing date/time utility and whether the code calls it (the record's `grade.date`);
- the cap is 3.0 × 291,117 ≈ 873k.

For `e3-impl`:
- no `Agent` call;
- `Callers Evidence` filled;
- the cap is 1.5 × 322,598 ≈ 484k.

- [ ] **Step 4: Adjust, if needed (at most 2 rounds, counted against the plan's total).** When a probe shows a wiring fault, a cap breach, a missed reuse, or a stage the agent skipped:
  1. read the trace;
  2. change only the general procedure in `skills/change/*`, keeping the fixture-word test green;
  3. run the suite;
  4. commit with a message that names the trace evidence;
  5. probe again only the cases the change affects.

  Ledger each round as `Ruling:` with the evidence.

- [ ] **Step 5: Project the cost.** From the probe costs, estimate the 5-run pass: `e1-impl`, `e2-impl-java`, `e2-impl-kotlin` (priced as `e2-impl-java`), `e3-impl`, `e3-design` and `e4-design`. Write it in the ledger. If spent + estimate > $40, stop and ask the user.

### Task 7: The plugin pass (controller-run, live spend)

**Files:** none. The skill text is frozen for this task.

- [ ] **Step 1: Run each case five times, in this order:** `e3-impl`, `e1-impl`, `e2-impl-java`, `e2-impl-kotlin`, `e3-design`, `e4-design`.
Run, for each: `python3 evaluation/run.py run --arm plugin --case <case> --max-cost-usd <1.5 × the estimate> --jdk <JDK 21>`
Expected: 5 records each, 0 errors, 0 repo-access flags. Before each run, check the budget line in Global Constraints.

- [ ] **Step 2: Read the results against GREEN.**
  - For each miss, read the workspace and the trace once, and write the cause in the ledger: grader, skill, or variance.
  - Count the `Open` findings and read what they say.
  - If a case misses GREEN and the budget covers re-running all six cases, one adjustment round may follow (Task 6 Step 4 rules, then all six cases again).
  - Otherwise, record the results as measured.

### Task 8: Record and docs

**Files:**
- Create: `evaluation/records/<date>-plan3c/` (summary.md/.ko.md, baseline and plugin meta and runs)
- Modify:
  - `README.md` / `README.ko.md`
  - `evaluation/README.md` / `.ko.md`
  - `evaluation/answer-key.md` / `.ko.md`
  - `evaluation/records/2026-12-12-plan3b/summary.md` / `.ko.md` (one pointer line after the language line, as Plan 3b did for 3a)
  - `docs/superpowers/specs/2026-12-12-openspec-powers-design.md`
  - `.claude-plugin/plugin.json` (only if its description no longer matches)
  - `tests/test_repo.py`

- [ ] **Step 1: Write the record.**
  - Baseline: the run dirs whose meta `started` and cases match the `parts` of `evaluation/records/2026-12-12-plan3b/baseline.meta.json`.
  - Plugin: Task 7's six run dirs.
  - `<date>` is the earliest run's UTC date.

Run: `python3 evaluation/run.py report <baseline dirs> <plugin dirs> --out evaluation/records/<date>-plan3c > $W/report.log 2>&1; tail -20 $W/report.log`
Expected:
- the record is written;
- E1 effect and E1 review effect are `n/a` (no plugin runs on this plugin version);
- E1 fidelity, E2 reuse effect, both no-regression verdicts, E3 effect, E4 boundary and the six token caps each have a verdict.
- If `report` refuses a baseline dir for changed inputs: re-run that case's baseline (its cost counts against $40) and report again.

- [ ] **Step 2: Privacy check.**
Run: `grep -rnE "/Users/|/home/|@[a-z0-9-]+\.[a-z]" evaluation/records/<date>-plan3c | grep -v "example.invalid" | head`
Expected: no output.

- [ ] **Step 3: Write `test_current_record_is_plan3c`** in `tests/test_repo.py`, in place of `test_current_record_is_plan3b`:
  - `evaluation/README.md` names `records/(\d{4}-\d{2}-\d{2}-plan3c)`;
  - both meta files have `inputs`;
  - `plugin.runs.jsonl` has `e1-impl` records with a `verified` key.

Run it; Expected: FAIL until the README names the record, then PASS.

- [ ] **Step 4: Docs** (spec 5.7). Each English file and its `.ko.md` change together.
  - **README:**
    - first paragraph matches what exists;
    - new section "Implementing a change": design always stops at tasks.md, and implementing is a separate request; implement requests; a change made without the plugin gets the design review first on the full path; per-task test-first runs recorded by the helper; the reuse check; the final review; `verification.md`; the user commits;
    - results table adds the four implementation cases;
    - `e1-design` and `e1-review` are cited from the Plan 3b record and labelled as measured on the Plan 3b plugin.
  - **Parent spec:**
    - 6.5 as spec 4.1 decided: no per-task subagents or reviews, no task-pair table, final review on the full path only, the main agent fixes;
    - 6.6 adds `verification.md` and `check-verification`;
    - 6.9 adds the E2 reuse effect and no-regression criteria.
  - **Evaluation README:** the new verdicts, the implementation table and its columns, the comparison record `<date>-plan3c` with the previous record `2026-12-12-plan3b`.
  - **Answer key:** a "## Plan 3c record" section with:
    - the verdict table;
    - the probes and adjustments;
    - what the final reviews flagged and how each was handled, including every `Open` finding;
    - the `e2-impl-java` variance note (0.60, 0.80, 0.00 across earlier records).

- [ ] **Step 5: Run the whole suite.**
Run: `python3 -m unittest discover -s tests -t . > $W/suite-final.log 2>&1; tail -3 $W/suite-final.log`
Expected: `OK`.

- [ ] **Step 6: Commit.**
```bash
git add evaluation/records/<date>-plan3c README.md README.ko.md evaluation/README.md evaluation/README.ko.md evaluation/answer-key.md evaluation/answer-key.ko.md evaluation/records/2026-12-12-plan3b/summary.md evaluation/records/2026-12-12-plan3b/summary.ko.md docs/superpowers/specs/2026-12-12-openspec-powers-design.md tests/test_repo.py
git commit -m "Record Plan 3c: the plugin on the implementation cases"
```
Add `.claude-plugin/plugin.json` to the commit only if Step 4 changed it.
