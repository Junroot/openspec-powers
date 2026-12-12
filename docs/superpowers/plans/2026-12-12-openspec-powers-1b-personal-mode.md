# openspec-powers Plan 1b — Personal Mode on spec-driven Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Rework the Plan 1 foundation so one person can use openspec-powers in a `spec-driven` project without leaving plugin files in the shared repository or blocking teammates.

**Architecture:** Plan 1 shipped two custom OpenSpec schemas, but a change made with a custom schema fails with `Unknown schema` for every teammate who lacks it. This plan removes the schemas. Changes stay `schema: spec-driven`, and the plugin's sections live inside ordinary spec-driven artifacts: the design.md sections and the `(implements: …)` suffix on tasks.md lines. The approval record moves from the change folder to `<root>/.openspec-powers/approvals/<change>.md`, and `.openspec-powers/` is excluded through the personal `.git/info/exclude`. The design gate that the schema's `requires` used to enforce now comes from the PreToolUse guard: it denies the current change's tasks.md and source files until the approval is fresh, and it denies tool edits inside `.openspec-powers/`.

**Tech Stack:** Python 3.9+ standard library (unittest), OpenSpec CLI 2.4 (`spec-driven`), Claude Code plugin hooks.

**Spec:** `docs/superpowers/specs/2026-12-12-openspec-powers-design.md` (sections 6.1, 6.2, 6.3, 6.4 gate items 3–4 were revised for this plan)

**Builds on:** `docs/superpowers/plans/2026-12-12-openspec-powers-1-foundation.md`. That plan's Global Constraints still apply except where this plan replaces them.

## Global Constraints

- Everything in Plan 1's Global Constraints, with these replacements:
  - No OpenSpec schema or preset is shipped. Nothing the plugin writes may appear in `git status` of the user's project, except the change artifacts the user asked for under `openspec/changes/<change>/`.
  - Approval record path exactly `<project root>/.openspec-powers/approvals/<change>.md`, same content format as Plan 1's `design-approved.md`. State file unchanged: `<project root>/.openspec-powers/state.json`.
  - `.openspec-powers/` is excluded through the file `git rev-parse --git-path info/exclude` names. Never edit `.gitignore`.
  - Supported project schema: `spec-driven`. `doctor` reports any other schema; nothing refuses to run.
- Templates the skills use live in `templates/` at the plugin root.

## Review Focus

1. In a git worktree, `.git` is a file, so the exclude file has to come from `git rev-parse --git-path info/exclude`. → Task 2 `test_exclude_in_worktree`
2. A project that is not a git repository: `exclude-state` reports `no-git`, and `set-current` and `approve` still work. → Task 2 `test_no_git_repository`
3. A change dir given as a relative path or with a trailing slash maps to the same approval file. → Task 2 `test_change_dir_forms_map_to_same_approval`
4. The tasks.md of a different change, or of `openspec/changes/archive/...`, is never blocked by the current change's gate. → Task 3 `test_other_tasks_files_not_gated`
5. A relative Write to `.openspec-powers/approvals/x.md` is denied even when no change is current. → Task 3 `test_state_dir_protected_without_current_change`

---

### Task 1: Drop the shipped schemas; keep the templates; prove spec-driven compatibility

**Files:**
- Create: `templates/design.md` (moved from `schemas/openspec-powers/templates/design.md`), `templates/tasks.md` (moved from `schemas/openspec-powers/templates/tasks.md`), `templates/authoring-guide.md`, `tests/test_spec_driven.py`
- Delete: `schemas/`, `presets/`, `scripts/osp/install.py`, `tests/test_schemas.py`
- Modify: `scripts/osp/doctor.py` (drop `schemas`), `scripts/osp/cli.py` (drop `install-schemas`), `tests/test_install.py` → rename `tests/test_doctor.py` (keep only doctor tests), `tests/helpers.py` (drop `copy_schemas`), `tests/test_design_check.py` (`TEMPLATE` path), `NOTICE.md`

**Interfaces:**
- Produces: `templates/authoring-guide.md` holds the `design` and `tasks` instruction text from the deleted full-path schema, the source Plan 3 skills read. `tests.helpers.write_plugin_change(project: Path, name: str) -> Path` creates a full-path-shaped change with `openspec new change <name>` (no `--schema`): proposal, one capability spec, the `tests/fixtures/design/valid.md` design, and a tasks.md with Global Constraints and annotations covering D1, D2, RF1, RF2. Returns the change dir.

- [ ] **Step 1: Write the failing tests** (`tests/test_spec_driven.py`, skipped without `openspec`):
  - `test_plugin_change_is_valid_spec_driven`: `.openspec.yaml` contains `schema: spec-driven`; `openspec validate <name> --strict` exits 0; status shows `proposal`, `specs`, `design`, `tasks` all `done`; `osp check-design` and `check-tasks` on it exit 0.
  - `test_templates_shipped`: `templates/design.md` and `templates/tasks.md` exist and `schemas/` does not.
- [ ] **Step 2: Run** `python3 -m unittest tests.test_spec_driven -v` — Expected: FAIL (`write_plugin_change` missing).
- [ ] **Step 3: Implement**: move the templates, write the authoring guide, delete the schema artifacts and installer, and update doctor, CLI, helpers, and NOTICE.
- [ ] **Step 4: Run** the full suite — Expected: PASS.
- [ ] **Step 5: Commit** — `git commit -m "Drop shipped schemas; plugin changes stay spec-driven"`

### Task 2: Personal state — approvals under `.openspec-powers/`, git exclude

**Files:**
- Modify: `scripts/osp/state.py`, `scripts/osp/approval.py`, `scripts/osp/cli.py`, `tests/test_approval.py`, `tests/test_cli.py`
- Create: `tests/test_personal_state.py`

**Interfaces:**
- Produces:
  - `osp.state.approval_path(root: Path, change: str) -> Path`
  - `osp.state.locate_change(change_dir: Path) -> Optional[tuple]`, returning `(root, name)` when the resolved `change_dir` equals `root/openspec/changes/<name>`, else None
  - `osp.state.ensure_git_exclude(root: Path) -> str`, returning `"added"`, `"present"`, or `"no-git"`
  - `osp.approval.write_approval(change_dir: Path, approval_file: Path, review_rounds: int, now: datetime) -> Path` (creates parent dirs)
  - `osp.approval.approval_status(change_dir: Path, approval_file: Path) -> ApprovalStatus`
  - `APPROVAL_FILE` is removed.
- CLI:
  - `approve` and `approval-status` resolve the record with `locate_change`; a dir that is not `openspec/changes/<name>` exits 2.
  - `set-current` calls `ensure_git_exclude` before writing state.
  - New `exclude-state [--root DIR]` prints the result word and exits 0.

- [ ] **Step 1: Write the failing tests:**
  - `test_plugin_state_leaves_no_trace` (needs `openspec`): in a git project, record `git status --porcelain -uall` before; run `write_plugin_change`, `set-current`, and `approve`. The new status lines are exactly the files under `openspec/changes/<name>/`; nothing under `.openspec-powers/`; `.gitignore` absent or unchanged.
  - `test_exclude_in_worktree`: in a `git worktree add` checkout, `ensure_git_exclude` returns `"added"` and then `"present"`, and `git check-ignore .openspec-powers/state.json` succeeds inside the worktree. (Review Focus 1)
  - `test_no_git_repository`: `exclude-state` prints `no-git`; `set-current` and `approve` exit 0. (Review Focus 2)
  - `test_change_dir_forms_map_to_same_approval`: approve via an absolute path, then `approval-status` via `openspec/changes/<name>/` from the root prints `fresh`. (Review Focus 3)
  - `test_approve_outside_changes_dir_exits_2`
  - Update the existing approval and CLI tests to the new signatures and to the absence of a file in the change dir.
- [ ] **Step 2: Run** `python3 -m unittest tests.test_personal_state tests.test_approval tests.test_cli -v` — Expected: FAIL.
- [ ] **Step 3: Implement.**
- [ ] **Step 4: Run** the full suite — Expected: PASS.
- [ ] **Step 5: Commit** — `git commit -m "Keep approvals and state in an excluded .openspec-powers/"`

### Task 3: Guard — gate tasks.md and protect plugin state

**Files:**
- Modify: `scripts/osp/guard.py`, `tests/test_guard.py`

**Interfaces:**
- Consumes: `osp.state.approval_path`, the new `approval_status(change_dir, approval_file)`.
- `decide(event)` rules, in order, after root lookup from the target (unchanged):
  1. Target under `<root>/.openspec-powers/` → deny with reason `openspec-powers: files under .openspec-powers/ are written only by the osp helper (python3 "<plugin root>/scripts/osp_cli.py").` This applies whether or not a change is current.
  2. No current full-path change, or its change dir is missing → allow.
  3. Target is exactly `<root>/openspec/changes/<current>/tasks.md` and the approval is not fresh → deny with the Plan 1 reason text, worded for tasks: `... design approval is <state>. Finish the design review before writing tasks.md or editing source files, ...`.
  4. Any other target under `<root>/openspec/` → allow.
  5. Any other target with an approval that is not fresh → deny, as in Plan 1.

- [ ] **Step 1: Write the failing tests:**
  - `test_tasks_md_gated_until_fresh` → deny while missing; allow after approve
  - `test_design_and_specs_editable_before_approval` → allow
  - `test_other_tasks_files_not_gated`: another change's tasks.md and `openspec/changes/archive/2026-01-01-x/tasks.md` → allow (Review Focus 4)
  - `test_state_dir_protected_without_current_change`: relative `Write` to `.openspec-powers/approvals/x.md` with no state → deny (Review Focus 5)
  - Update the existing guard tests to write approvals through the new API.
- [ ] **Step 2: Run** `python3 -m unittest tests.test_guard -v` — Expected: FAIL.
- [ ] **Step 3: Implement.**
- [ ] **Step 4: Run** the full suite — Expected: PASS.
- [ ] **Step 5: Commit** — `git commit -m "Gate tasks.md on design approval and protect plugin state"`

### Task 4: Doctor, setup skill, README

**Files:**
- Modify: `scripts/osp/doctor.py`, `tests/test_doctor.py`, `skills/setup/SKILL.md`, `README.md`

**Interfaces:**
- `doctor(project_root, env, run)` adds:
  - `project_schema`: the `schema:` value in `<root>/openspec/config.yaml`, or None
  - `project_schema_ok`: true when the value is `spec-driven`
  - `state_excluded`: true when `git check-ignore -q .openspec-powers/state.json` exits 0 in the root; false when no root
  - `superpowers_plugins` and the other keys are unchanged; `schemas` is gone (Task 1).

- [ ] **Step 1: Write the failing tests** `test_doctor_project_schema` (`spec-driven` → ok; `team-custom` → not ok; no config → None) and `test_doctor_state_excluded` (a real git repo, before and after `ensure_git_exclude`).
- [ ] **Step 2: Run** `python3 -m unittest tests.test_doctor -v` — Expected: FAIL.
- [ ] **Step 3: Implement doctor.** Then rewrite the setup skill as an ordered recipe:
  1. Run doctor.
  2. If the OpenSpec CLI is missing or older than 2.4, stop and show the install commands.
  3. If there is no `openspec/`, tell the user this project does not use OpenSpec. Ask before running `openspec init`, and note that init adds files to the shared repo.
  4. If `project_schema_ok` is false, warn that v1 supports `spec-driven` only.
  5. Run `exclude-state`.
  6. Give the Superpowers note, writing to `settings.local.json`.
  7. Finish with "nothing to commit".

  Update the README to describe personal use (no files committed; changes stay spec-driven; teammates can continue them with plain OpenSpec).
- [ ] **Step 4: Run** the full suite and `claude plugin validate .` — Expected: PASS, exit 0. Then behavior check with `claude -p --plugin-dir <repo>` in a scratch spec-driven git project:
  - after "Set up openspec-powers in this project.", `git status --porcelain` shows nothing new, and `.openspec-powers/` is excluded once state exists
  - an Edit to a source file after `set-current demo --path full` is denied
- [ ] **Step 5: Commit** — `git commit -m "Setup for personal use: doctor reports project schema and exclusion"`
