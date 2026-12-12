# openspec-powers Plan 1 — Foundation Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Ship the plugin skeleton, the two OpenSpec schemas, the `osp` check/approval CLI, the source-edit guard hook, and the setup skill — the structural contract every later workflow skill writes against.

**Architecture:** The repo root is both a Claude Code plugin (with a one-plugin marketplace) and an OpenSpec preset-layout repo. Schemas live in `schemas/` and are copied into a user project's `openspec/schemas/` by `osp install-schemas`; a change opts in with `openspec new change <name> --schema openspec-powers`, so the project's default schema stays `spec-driven`. A stdlib-only Python CLI (`scripts/osp_cli.py` over package `scripts/osp/`) checks the required sections of design.md and tasks.md, writes and checks the hash-stamped design approval, records the current change, and backs a PreToolUse hook that blocks source edits while a full-path change's approval is missing or stale.

**Tech Stack:** Python 3.9+ standard library (unittest), OpenSpec CLI 2.4 schemas (YAML + Markdown templates), Claude Code plugin manifest and hooks, GitHub Actions.

**Spec:** `docs/superpowers/specs/2026-12-12-openspec-powers-design.md`

## Roadmap (three plans)

| Plan | Delivers | Testable by |
|---|---|---|
| **1. Foundation (this plan)** | manifest, schemas, `osp` CLI, guard hook, setup skill, CI | unit tests, `openspec schema validate`, `claude plugin validate` |
| 2. Eval harness | Spring Boot fixtures (Java, Kotlin), cases E1–E4 split into design-stage and implementation-stage, graders, a recorded baseline run (spec 6.9) | `claude plugin eval` baseline arm (the RED run for Plan 3) |
| 3. Workflow skills | entry skill and path choice, interview, impact/reuse map, platform baseline and JVM pack, builder check, ported design review loop, tasks and preflight, task implementer and reviewer prompts, final review and refactor, verification, light path | evals from Plan 2 turning GREEN against the spec 6.9 thresholds |

Plan 2 comes before Plan 3 on purpose: skills are written against a failing baseline (spec 6.9, last bullet).

**Deviation from the spec, already folded back into it:** spec 6.1 first said users link an OpenSpec preset. Testing OpenSpec 2.4 showed a linked preset becomes the default schema for every new change in the project, which breaks spec 6.2 (plugin-less teammates must not hit our gates). So the default install copies the schemas into the project; `presets/openspec-powers.yaml` stays as an opt-in for teams that want it as their default.

## Global Constraints

- Python ≥ 3.9, standard library only, no pip dependencies; everything runs on macOS and Linux.
- OpenSpec CLI ≥ 2.4.0.
- Plugin name `openspec-powers`, version `0.1.0`; `.claude-plugin/plugin.json` is the source and `osp.VERSION` must equal it.
- Schema names exactly `openspec-powers` (full path) and `openspec-powers-light` (light path).
- Approval file name exactly `design-approved.md`; state file exactly `<project root>/.openspec-powers/state.json`.
- All public text (skills, templates, README, CLI output) is English.
- Every `skills/**/SKILL.md` is at most 15,000 characters (spec 6.7-4).
- License MIT; `NOTICE.md` credits Superpowers (MIT, Jesse Vincent) and OpenSpec (MIT, Fission AI) for adapted text.
- Text files are read as UTF-8 and CRLF is normalized to LF before parsing; approval hashes use the raw file bytes.
- The hook never blocks when it cannot determine state (no project root, no state file, unreadable files, bad input): it exits 0 with no output.
- Run every test with `python3 -m unittest discover -s tests -t . -v` from the repo root. Tests that need the `openspec` binary skip themselves when it is not on PATH.

## Review Focus

1. design.md or tasks.md with CRLF line endings, trailing spaces, or blank lines around tables must parse exactly like the LF original. → Task 3 `test_crlf_and_trailing_spaces_parse_same`
2. An Impact Map cell holding inline code with an escaped pipe (`` `a \| b` ``) must stay one cell. → Task 3 `test_escaped_pipe_in_cell_not_split`
3. Nested capability specs (`specs/identity/user-auth/spec.md`) are hashed, and a spec added after approval makes the approval stale. → Task 5 `test_fresh_after_write_includes_nested_specs`, `test_stale_when_spec_added_after_approval`
4. A project without OpenSpec, without a state file, or with a corrupt `state.json` must never be blocked. → Task 6 `test_allows_when_no_openspec_root`, `test_allows_when_no_state`, `test_allows_when_state_corrupt`
5. A relative `file_path`, a path under `openspec/`, or a path outside the project is resolved before deciding. → Task 6 `test_path_resolution`

---

## Artifact Contract

Later plans write these files; this plan's checkers enforce them. Headings are level-2 (`## `) and matched exactly, case-sensitively.

**design.md** (full path) must contain:
- `## Decisions` with subsections `### D1: <title>`, `### D2: <title>` … numbered from 1 with no gaps or repeats.
- `## Impact Map` with a Markdown table whose header cells are, in order and case-insensitively, `Entry point | State touched | Relation to this change | Action | Decisions`, at least one data row, and a line starting `How found:` anywhere in the section. A Decisions cell is `—`, `-`, or comma-separated ids that exist under `## Decisions`.
- `## Reuse Map` with either a table whose header is `Existing code | How it is reused` and at least one row, or a line starting `None found:`.
- `## Review Focus` with either lines `- RF1: <text>` … numbered from 1 with no gaps (at most 5), or a line starting `None:`.

**tasks.md** must contain `## Global Constraints` with at least one `- ` bullet, and task lines in OpenSpec form `- [ ] 1.1 <text>` / `- [x] 1.1 <text>`. When the change has a design.md (full path), every task line ends with `(implements: D1, D2)` or `(implements: none)`, optionally followed by `; pins: RF1, RF2` inside the same parentheses; every design D-id is implemented by at least one task and every RF-id pinned by at least one. Without design.md (light path) annotations are not checked.

**design-approved.md**:

```markdown
# Design Approval

- verdict: PASS
- approved_at: 2026-12-12T10:00:00Z
- review_rounds: 2

## Hashes

- design.md sha256:<64 lowercase hex>
- specs/identity/user-auth/spec.md sha256:<64 lowercase hex>
```

The hashed set is `design.md` plus every `specs/**/*.md` under the change directory, as POSIX relative paths, sorted.

**state.json**: `{"change": "<name>", "path": "full" | "light", "updated_at": "<ISO-8601 UTC>"}`.

**Schema `openspec-powers`** artifacts in this order: `proposal` (requires none), `specs` (requires proposal), `design` (requires proposal), `design-approved` (generates `design-approved.md`, requires design and specs), `tasks` (requires design-approved); `apply.requires: [tasks]`, `apply.tracks: tasks.md`.
**Schema `openspec-powers-light`**: `proposal`, `specs` (requires proposal), `tasks` (requires proposal and specs); same `apply` block. A light change with no behavior change sets `skip_specs: true` in `.openspec.yaml`.

---

### Task 1: Plugin manifest and repo scaffold

**Files:**
- Create: `.claude-plugin/plugin.json`, `.claude-plugin/marketplace.json`, `LICENSE`, `NOTICE.md`, `README.md`, `scripts/osp/__init__.py`, `tests/__init__.py`
- Test: `tests/test_manifest.py`

**Interfaces:**
- Produces: `osp.VERSION: str` (`"0.1.0"`). `tests/__init__.py` puts `<repo>/scripts` on `sys.path` so tests can `import osp`.

- [ ] **Step 1: Write the failing test** — `test_plugin_manifest_matches_version`: `plugin.json` has `name == "openspec-powers"`, `version == osp.VERSION`, `license == "MIT"`. `test_marketplace_lists_plugin`: `marketplace.json` `plugins[0]["name"] == "openspec-powers"` and `plugins[0]["source"] == "./"`.
- [ ] **Step 2: Run** `python3 -m unittest tests.test_manifest -v` — Expected: FAIL (`ModuleNotFoundError: osp` or missing file).
- [ ] **Step 3: Create the files.** `plugin.json` fields: name, description (one sentence: OpenSpec workflow with impact maps, adversarial design review, TDD and evidence-based verification), version, author `{"name": "junroot-kim"}`, license, keywords. `marketplace.json`: marketplace `name: "openspec-powers"`, owner, one plugin entry. `README.md`: one-paragraph purpose, "pre-alpha" status, install (`/plugin marketplace add OWNER/openspec-powers`, `/plugin install openspec-powers@openspec-powers`), then "Run the `openspec-powers:setup` skill in your project". `NOTICE.md` per Global Constraints.
- [ ] **Step 4: Run** the test — Expected: PASS. Then `claude plugin validate .` — Expected: exit 0.
- [ ] **Step 5: Commit** — `git add .claude-plugin LICENSE NOTICE.md README.md scripts/osp/__init__.py tests && git commit -m "Add plugin manifest and scaffold"`

### Task 2: The two OpenSpec schemas

**Files:**
- Create: `schemas/openspec-powers/schema.yaml`, `schemas/openspec-powers/templates/{proposal,spec,design,design-approved,tasks}.md`, `schemas/openspec-powers-light/schema.yaml`, `schemas/openspec-powers-light/templates/{proposal,spec,tasks}.md`, `presets/openspec-powers.yaml`, `tests/helpers.py`
- Test: `tests/test_schemas.py`

**Interfaces:**
- Produces: `tests.helpers.OPENSPEC: Optional[str]` (`shutil.which("openspec")`), `tests.helpers.make_openspec_project(tmp: Path) -> Path` (runs `git init` and `openspec init --tools none --scope project --no-animation --no-copilot-cloud` in `tmp`, returns `tmp`), `tests.helpers.copy_schemas(project: Path) -> None` (copies both `schemas/*` dirs into `project/openspec/schemas/`).

- [ ] **Step 1: Write the failing tests** (class skipped when `OPENSPEC` is None):
  - `test_full_schema_validates_and_orders`: after `copy_schemas`, `openspec schema validate openspec-powers` returns 0; `openspec new change demo --schema openspec-powers` then `openspec status --change demo --json` gives artifact ids `["proposal", "specs", "design", "design-approved", "tasks"]`, each `requires` as in the Artifact Contract, and `applyRequires == ["tasks"]`.
  - `test_light_schema_skip_specs`: `openspec new change fix --schema openspec-powers-light`, append `skip_specs: true` to `openspec/changes/fix/.openspec.yaml`; status shows `specs` = `skipped`, `tasks` = `blocked`; after writing any `proposal.md`, `tasks` = `ready`.
  - `test_project_default_untouched`: after `copy_schemas`, `openspec new change other` writes `schema: spec-driven` in its `.openspec.yaml`.
- [ ] **Step 2: Run** `python3 -m unittest tests.test_schemas -v` — Expected: FAIL (schema not found).
- [ ] **Step 3: Write the schemas.** Start from `openspec schema fork spec-driven openspec-powers` in a scratch project and keep OpenSpec's `proposal` and `specs` instructions (credit in NOTICE). The `design` instruction tells the agent to fill every Artifact Contract section and, for the Impact Map, to (1) list touched state (tables, caches, events, search indexes, external systems), (2) find every entry point that reads or writes it across `.java` and `.kt` sources (HTTP endpoints, message listeners, schedulers and batch jobs, admin tools) and record the searches under `How found:`, (3) record the relation and action per entry point (spec 6.4). The `design-approved` instruction: "Written only by `osp approve` after the openspec-powers design review passes. Never create or edit it by hand. If openspec-powers is not running, stop and tell the user this change needs the openspec-powers design review." The `tasks` instruction requires the Global Constraints section and the annotation format. Templates carry the contract headings with short HTML-comment guidance. `presets/openspec-powers.yaml` contains `schema: openspec-powers`.
- [ ] **Step 4: Run** the tests — Expected: PASS.
- [ ] **Step 5: Commit** — `git add schemas presets tests/helpers.py tests/test_schemas.py && git commit -m "Add openspec-powers schemas"`

### Task 3: Markdown helpers and `check_design`

**Files:**
- Create: `scripts/osp/md.py`, `scripts/osp/report.py`, `scripts/osp/design_check.py`, `tests/fixtures/design/valid.md`
- Test: `tests/test_design_check.py`

**Interfaces:**
- Produces:
  - `osp.md.read_text(path: Path) -> str` — UTF-8, CRLF→LF.
  - `osp.md.sections(text: str, level: int) -> dict[str, str]` — heading text (stripped) → body up to the next heading of the same or higher level.
  - `osp.md.parse_table(body: str) -> tuple[list[str], list[list[str]]]` — first table in `body`; header cells stripped; `\|` inside a cell becomes `|` and does not split.
  - `osp.report.Problem(code: str, message: str)` (NamedTuple); `osp.report.emit(problems: list[Problem]) -> int` — prints `code: message` per line, returns 0 when empty, else 1.
  - `osp.design_check.check_design(design_path: Path) -> list[Problem]`
  - `osp.design_check.decision_ids(text: str) -> list[str]`; `osp.design_check.review_focus_ids(text: str) -> list[str]`
- Problem codes: `missing-section:<heading>`, `no-decisions`, `decision-numbering`, `impact-map-columns`, `impact-map-empty`, `impact-map-unknown-decision`, `impact-map-how-found`, `reuse-map-empty`, `review-focus-format`, `review-focus-too-many`.

- [ ] **Step 1: Write the failing tests.** `valid.md` has D1–D2, a three-row Impact Map (one cell `` `a \| b` ``), a `None found:` Reuse Map, RF1–RF2. Invalid variants are produced in-test by editing the text and writing to a temp dir.
  - `test_valid_design_has_no_problems` → `[]`
  - `test_crlf_and_trailing_spaces_parse_same` → `[]` (Review Focus 1)
  - `test_escaped_pipe_in_cell_not_split` → the row has 5 cells and one equals `` `a | b` `` (Review Focus 2)
  - `test_missing_impact_map` → codes include `missing-section:Impact Map`
  - `test_decision_numbering_gap` (D1, D3) → `decision-numbering`
  - `test_impact_map_wrong_columns` → `impact-map-columns`
  - `test_impact_map_unknown_decision` (cell `D9`) → `impact-map-unknown-decision`, message names `D9`
  - `test_impact_map_without_how_found` → `impact-map-how-found`
  - `test_review_focus_more_than_five` → `review-focus-too-many`
  - `test_review_focus_none_accepted` → `[]`
- [ ] **Step 2: Run** `python3 -m unittest tests.test_design_check -v` — Expected: FAIL (module missing).
- [ ] **Step 3: Implement** the three modules with the signatures above.
- [ ] **Step 4: Run** the tests — Expected: PASS.
- [ ] **Step 5: Commit** — `git add scripts/osp tests && git commit -m "Add design.md contract checker"`

### Task 4: `check_tasks`

**Files:**
- Create: `scripts/osp/tasks_check.py`
- Test: `tests/test_tasks_check.py`

**Interfaces:**
- Consumes: `osp.md.read_text`, `osp.md.sections`, `osp.design_check.decision_ids`, `osp.design_check.review_focus_ids`, `osp.report.Problem`.
- Produces: `osp.tasks_check.TaskLine(number: str, text: str, done: bool, implements: Optional[list[str]], pins: list[str])`; `osp.tasks_check.parse_task_lines(text: str) -> list[TaskLine]` (`implements` is `[]` for `none`, `None` when there is no annotation); `osp.tasks_check.check_tasks(tasks_path: Path, design_path: Optional[Path]) -> list[Problem]`.
- Problem codes: `missing-global-constraints`, `task-annotation` (message names the task number), `unknown-decision`, `unimplemented-decision`, `unknown-review-focus`, `unpinned-review-focus`.

- [ ] **Step 1: Write the failing tests:**
  - `test_full_path_valid` → `[]`
  - `test_missing_global_constraints` → `missing-global-constraints`
  - `test_task_without_annotation_full_path` → `task-annotation`, message contains `1.2`
  - `test_unimplemented_decision` (design D1, D2; tasks implement only D1) → `unimplemented-decision`, message contains `D2`
  - `test_unknown_decision` → `unknown-decision`
  - `test_unpinned_review_focus` → `unpinned-review-focus`
  - `test_implements_none_allowed` → `[]`
  - `test_light_path_annotations_optional` (`design_path=None`) → `[]`
  - `test_parse_checked_and_unchecked`: `- [x] 1.1 A (implements: D1; pins: RF1)` → `done=True, implements=["D1"], pins=["RF1"]`
- [ ] **Step 2: Run** `python3 -m unittest tests.test_tasks_check -v` — Expected: FAIL.
- [ ] **Step 3: Implement** `tasks_check.py`.
- [ ] **Step 4: Run** the tests — Expected: PASS.
- [ ] **Step 5: Commit** — `git add scripts/osp/tasks_check.py tests/test_tasks_check.py && git commit -m "Add tasks.md contract checker"`

### Task 5: Hash-stamped design approval

**Files:**
- Create: `scripts/osp/approval.py`
- Test: `tests/test_approval.py`

**Interfaces:**
- Produces: `osp.approval.APPROVAL_FILE = "design-approved.md"`; `hashed_files(change_dir: Path) -> list[str]`; `write_approval(change_dir: Path, review_rounds: int, now: datetime) -> Path`; `ApprovalStatus(state: str, changed: list[str])` with `state` in `{"missing", "fresh", "stale"}`; `approval_status(change_dir: Path) -> ApprovalStatus`. An approval file that does not parse, or whose verdict is not `PASS`, counts as `missing`. `changed` lists added, removed and modified paths, sorted.

- [ ] **Step 1: Write the failing tests:**
  - `test_missing_when_no_file` → state `missing`
  - `test_fresh_after_write_includes_nested_specs` → file lists `specs/identity/user-auth/spec.md`; state `fresh` (Review Focus 3)
  - `test_stale_when_design_edited` → `stale`, `changed == ["design.md"]`
  - `test_stale_when_spec_added_after_approval` → `changed == ["specs/billing/spec.md"]` (Review Focus 3)
  - `test_stale_when_spec_removed`
  - `test_non_pass_verdict_is_missing`
  - `test_written_format`: contains `- verdict: PASS` and `- review_rounds: 2`; every hash line matches `^- \S+ sha256:[0-9a-f]{64}$`
- [ ] **Step 2: Run** `python3 -m unittest tests.test_approval -v` — Expected: FAIL.
- [ ] **Step 3: Implement** `approval.py`.
- [ ] **Step 4: Run** the tests — Expected: PASS.
- [ ] **Step 5: Commit** — `git add scripts/osp/approval.py tests/test_approval.py && git commit -m "Add hash-stamped design approval"`

### Task 6: Current-change state and the edit guard hook

**Files:**
- Create: `scripts/osp/state.py`, `scripts/osp/guard.py`, `hooks/guard_edit.py`, `hooks/hooks.json`
- Test: `tests/test_guard.py`

**Interfaces:**
- Consumes: `osp.approval.approval_status`.
- Produces: `osp.state.STATE_DIR = ".openspec-powers"`; `find_project_root(start: Path) -> Optional[Path]` (nearest ancestor containing an `openspec/` directory); `CurrentChange(change: str, path: str)`; `write_current(root: Path, change: str, path: str) -> None` (`ValueError` unless path is `full` or `light`); `read_current(root: Path) -> Optional[CurrentChange]` (None when missing or corrupt); `clear_current(root: Path) -> None`; `osp.guard.decide(event: dict) -> Optional[dict]`.
- `decide` reads `cwd`, `tool_name`, and `tool_input.file_path` (or `tool_input.notebook_path`). It returns a deny only when all hold: a project root is found from `cwd`; the current change exists with path `full`; `<root>/openspec/changes/<change>/` exists; its approval is not `fresh`; the target (relative paths resolved against `cwd`) is inside the root and not under `openspec/` or `.openspec-powers/`. The deny is exactly:

```json
{"hookSpecificOutput": {"hookEventName": "PreToolUse", "permissionDecision": "deny",
 "permissionDecisionReason": "openspec-powers: change '<change>' is on the full path and its design approval is <missing|stale>. Finish the design review before editing source files, or run `python3 \"<plugin root>/scripts/osp_cli.py\" clear-current` if you are not working on this change."}}
```

`<plugin root>` is filled from the guard module's own location (`Path(__file__).resolve().parents[2]`), so the command in the message works as printed.

- `hooks/hooks.json`: one `PreToolUse` entry, matcher `Edit|Write|MultiEdit|NotebookEdit`, command `python3 "${CLAUDE_PLUGIN_ROOT}/hooks/guard_edit.py"`. `guard_edit.py` reads stdin JSON, prints `json.dumps(decision)` when `decide` returns one, and exits 0 on every path including exceptions.

- [ ] **Step 1: Write the failing tests:**
  - `test_allows_when_no_openspec_root`, `test_allows_when_no_state`, `test_allows_when_state_corrupt` → `None` (Review Focus 4)
  - `test_allows_light_path` → `None`
  - `test_denies_when_approval_missing` → `permissionDecision == "deny"`, reason contains the change name and `missing`
  - `test_denies_when_stale` → reason contains `stale`
  - `test_allows_when_fresh` → `None`
  - `test_path_resolution`: relative `openspec/changes/x/design.md` → `None`; relative `src/main/kotlin/A.kt` → deny; absolute path outside the root → `None` (Review Focus 5)
  - `test_hook_script_end_to_end`: `subprocess.run(["python3", "hooks/guard_edit.py"], input=<event json>)` prints a deny JSON; with input `not json` it exits 0 and prints nothing.
- [ ] **Step 2: Run** `python3 -m unittest tests.test_guard -v` — Expected: FAIL.
- [ ] **Step 3: Implement** the four files.
- [ ] **Step 4: Run** the tests — Expected: PASS. Then `claude plugin validate .` — Expected: exit 0 with the hook listed.
- [ ] **Step 5: Commit** — `git add scripts/osp/state.py scripts/osp/guard.py hooks tests/test_guard.py && git commit -m "Add edit guard hook for unapproved full-path changes"`

### Task 7: Schema installer, doctor, and the `osp` CLI

**Files:**
- Create: `scripts/osp/install.py`, `scripts/osp/doctor.py`, `scripts/osp/cli.py`, `scripts/osp_cli.py`
- Test: `tests/test_install.py`, `tests/test_cli.py`

**Interfaces:**
- Consumes: everything above; `tests.helpers.make_openspec_project`.
- Produces:
  - `osp.install.InstallResult(installed: list[str], conflicts: list[str])`; `install_schemas(plugin_root: Path, project_root: Path, force: bool) -> InstallResult` — copies `schemas/openspec-powers` and `schemas/openspec-powers-light` into `<project>/openspec/schemas/` and writes `.osp-version` (containing `osp.VERSION`) in each. A target whose files differ from the shipped ones is a conflict and is left untouched unless `force`. An identical target counts as installed.
  - `osp.install.ensure_gitignore(project_root: Path) -> bool` — appends `.openspec-powers/` to `.gitignore` when absent; returns whether it changed the file.
  - `osp.doctor.doctor(project_root: Optional[Path], env: Mapping[str, str], run: Callable = subprocess.run) -> dict` with keys `openspec_version` (str or None), `openspec_ok` (version ≥ 2.4.0), `python_version`, `openspec_root` (bool), `schemas` (schema name → installed `.osp-version` or None), `superpowers_installed` (any key starting `superpowers@` in `<CLAUDE_CONFIG_DIR or ~/.claude>/plugins/installed_plugins.json` under `plugins`).
  - `osp.cli.main(argv: list[str]) -> int` with subcommands and exit codes: `check-design <change-dir>` (0/1), `check-tasks <change-dir>` (0/1; uses design.md when present), `approve <change-dir> --rounds N` (runs `check_design` first; 1 and no file on problems), `approval-status <change-dir>` (prints the state and changed files; 0 only when fresh), `set-current <change> --path full|light [--root DIR]`, `clear-current [--root DIR]`, `install-schemas <project-root> [--force]` (0, or 3 on conflicts listing them), `doctor [--root DIR]` (prints JSON; 1 when `openspec_ok` is false). `--root` defaults to `find_project_root(cwd)`.
  - `scripts/osp_cli.py` puts its own directory on `sys.path` and exits with `osp.cli.main(sys.argv[1:])`.

- [ ] **Step 1: Write the failing tests:**
  - `test_install_into_fresh_project` → both installed, `.osp-version` equals `osp.VERSION`
  - `test_install_conflict_without_force` → `conflicts == ["openspec-powers"]` and the edited file is unchanged
  - `test_install_force_overwrites`
  - `test_ensure_gitignore_idempotent` → `True` then `False`, one line present
  - `test_doctor_versions`: fake `run` returning `2.4.0` → `openspec_ok` True; `2.3.1` → False; raising `FileNotFoundError` → version None, ok False
  - `test_doctor_detects_superpowers` with a temp `CLAUDE_CONFIG_DIR`
  - `test_cli_approve_refuses_invalid_design` → exit 1, no approval file
  - `test_cli_approval_status_exit_codes` → 1 missing, 0 fresh, 1 stale
  - `test_cli_end_to_end_with_openspec` (skips without `openspec`): `install-schemas` into a real project, then `openspec schema which openspec-powers` prints `Source: project`
- [ ] **Step 2: Run** `python3 -m unittest tests.test_install tests.test_cli -v` — Expected: FAIL.
- [ ] **Step 3: Implement** the four files.
- [ ] **Step 4: Run** the full suite — Expected: PASS.
- [ ] **Step 5: Commit** — `git add scripts tests && git commit -m "Add osp CLI with schema installer and doctor"`

### Task 8: Setup skill, skill-size guard, and CI

**Files:**
- Create: `skills/setup/SKILL.md`, `.github/workflows/ci.yml`
- Modify: `README.md` (setup section)
- Test: `tests/test_skills.py`

**Interfaces:**
- Consumes: the `osp` CLI subcommands `doctor` and `install-schemas`.

- [ ] **Step 1: Write the failing test** `test_skills_are_small_and_named`: for every `skills/**/SKILL.md`, the file is at most 15,000 characters, has YAML frontmatter with `name` and `description`, and the description is at most 1,024 characters; at least one skill exists.
- [ ] **Step 2: Run** `python3 -m unittest tests.test_skills -v` — Expected: FAIL (no skills).
- [ ] **Step 3: Write `skills/setup/SKILL.md`** (`name: setup`; description: use when setting up openspec-powers in a project, or when another openspec-powers skill reports missing schemas or an old OpenSpec CLI). Body, as an ordered recipe: the plugin root is two directories above this skill's base directory; run `python3 <plugin root>/scripts/osp_cli.py doctor`; if OpenSpec is missing or older than 2.4, stop and show `curl -fsSL https://openspec.dev/cli/install.sh | sh` (or `npm install -g @fission-ai/openspec@latest`, which needs Node 22.20+); if there is no `openspec/` root, ask before running `openspec init --tools claude --scope project`; run `install-schemas`; on exit 3 show `diff -r` between shipped and installed schemas, ask, and rerun with `--force` only on a yes; if Superpowers is installed, explain that its brainstorming may fire alongside openspec-powers and how to disable it for this project; finish by telling the user to commit `openspec/schemas/openspec-powers*` and `.gitignore`.
- [ ] **Step 4: Write `.github/workflows/ci.yml`**: on push and pull_request; matrix Python 3.9 and 3.12; install OpenSpec with `curl -fsSL https://openspec.dev/cli/install.sh | OPENSPEC_VERSION=v2.4.0 sh` and add `~/.local/bin` to `PATH`; run the unit test command from Global Constraints. No model-calling evals in CI (spec 6.9).
- [ ] **Step 5: Run** the full suite and `claude plugin validate .` — Expected: PASS and exit 0. Then manual check: install the plugin from this directory (`/plugin marketplace add <repo path>`), run `openspec-powers:setup` in a scratch project, confirm the schemas land in `openspec/schemas/` and an Edit to a source file is denied after `osp set-current demo --path full` with no approval.
- [ ] **Step 6: Commit** — `git add skills .github README.md tests/test_skills.py && git commit -m "Add setup skill, skill-size guard, and CI"`
