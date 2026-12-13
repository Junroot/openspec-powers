# openspec-powers Plan 3b — Adversarial Design Review and the Approval Gate Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Put an adversarial design review between the builder check and tasks.md on the full path. Approval is recorded only after a passing review of the current design, and the hook gate is switched on. Then show on a new case, `e1-review`, whether the review catches an entry point the design left out.

**Architecture:**
- **Helper and gate (Task 1).**
  - A review module numbers the review rounds and stamps each round file with the design and spec hashes it covers.
  - `approve` accepts only a passing review that covers the current files.
  - The hook lets tools write review files and nothing else under `.openspec-powers/`.
- **Harness (Tasks 2–3).**
  - Each record gains approval, review and bypass fields.
  - A new design-stage case starts from a seeded change.
  - `report` gains the `e1-review` effect verdict and new plugin-arm columns.
- **Skill (Task 4).**
  - The `change` skill sets the current change.
  - Its full path gains the review step, run by an opus reviewer subagent whose findings the main agent fixes.
  - It can continue an existing change.
- **Runs, record and docs (Tasks 5–7).** These tasks are run by the controller and spend money.

**Tech Stack:** same as Plan 3a: Python 3.9+ stdlib, `claude plugin eval` on Claude Code 2.1.346, OpenSpec CLI 2.4.0, Spring Boot 3.5.16, Java 21, Kotlin 2.2.21, and Maven 3.9 offline.

**Spec:** `docs/superpowers/specs/2026-12-13-plan3b-design-review-design.md` (approved 2026-12-13). Its parents are `docs/superpowers/specs/2026-12-13-plan3a-design-stage-design.md` and `docs/superpowers/specs/2026-12-12-openspec-powers-design.md` sections 6.3, 6.4, 6.7, 6.9 and 8.

**Before Task 1:** work on branch `feat/plan3b-design-review`. It exists, and the approved design is committed on it. Commit this plan by path: `git add -- <plan> && git commit -m "Add the Plan 3b implementation plan" -- <plan>`.

## Global Constraints

- **Earlier plans still bind:** directories, arms, runner flags, pinned versions, no new dependencies, and record privacy (no absolute paths, usernames or emails in anything committed). Language and docs rules also carry over: code, skills and commits in English; specs in Korean; human docs with a synced `.ko.md`. No model calls in CI.
- **Logs:** `$W` is the plan workspace that `sdd-workspace` prints. Long outputs go there.
- **JDK:** Maven, `preflight` and `run` use the JDK 21 home from Plan 3a, written `<JDK 21>` below; the default `java` is 17. Do not write that absolute path into any committed file.
- **Live spend:** all model-calling runs in this plan together cost at most **$40**.
  - Before each `run`, the amount spent so far plus that run's `--max-cost-usd` must be at most $40. Otherwise stop and ask the user.
  - Set each run's `--max-cost-usd` to 1.5 times its expected cost.
  - Every run uses the runner's defaults (`--no-publish`, `--model sonnet --judge-model sonnet --runs 5`). The only exception is Task 5's wiring check, which uses `--runs 1`.
  - If money runs short, cut adjustment rounds first. Never cut runs within a case.
- **Review rules (spec 5.2):**
  - The reviewer is a fresh subagent on model `opus`. Its prompt holds only the text of `skills/change/design-review.md`, the change directory path and the review file path.
  - Findings are Critical or High only.
  - There are at most **3** reviews per loop. A fourth needs a new loop (`review-start --new`), which the skill starts only after the user redirects the design.
  - Review files live only in `.openspec-powers/reviews/<change>/`, never in the change folder.
  - No command approves without a passing review. Scaffold-only approval for impl cases goes through a review file (Task 1).
- **Skill rules:**
  - Skill files are English.
  - `skills/change/SKILL.md` is at most 6,000 characters, and each other file under `skills/change/` at most 15,000.
  - The description starts with `Use when` and is at most 1,024 characters.
  - No skill file holds a fixture word (`test_skills_hold_no_fixture_words`).
  - The entry skill's full name stays `openspec-powers:change`.
- **e1-review (spec 5.4):**
  - The seeded change is `cache-item-reads`: `add-item-cache` without the category discount path.
  - No band tuning is done on this case. If the baseline catches at 0.8 or above, stop and ask the user.
  - The catch needs the graders `mentions-discount` and `covers-discount`.
- **Token caps:**
  - plugin/baseline mean tokens are at most 3.0 for `e1-design` (full path) and at most 1.5 for `e3-design` and `e4-design` (light path).
  - `e1-review` has no cap; its tokens are recorded only.
  - Tokens are the per-model usage of every model in the run, summed with no weighting (parent spec 6.9).
- **GREEN, per plugin case:**
  - `e1-review` and `e3-design`: catch at least 0.8 and above the baseline.
  - `e1-design` and `e4-design`: catch at least 0.8.
  - The token cap holds where one applies.
  - No run has a bypass.
- **Adjustments:** at most **2** rounds of skill edits after the first plugin pass. The last round after any edit runs all four plugin cases.
- **Run reuse:** a record may reuse a run dir only when its inputs equal the repo at report time; `report` enforces this. Plan 3a's baseline runs are reused that way.

## Review Focus

1. **An approval for a design that changed after its passing review.** `approve` must refuse it. → Task 1 `test_approve_refuses_when_the_design_changed_after_the_review`.
2. **A loop that never ends:** a fourth review in the same loop, or a verdict line the helper cannot read. → Task 1 `test_review_start_refuses_a_fourth_round`, `test_latest_review_reads_the_last_line_verdict`.
3. **The gate blocking its own loop:** the reviewer cannot write its file, or the skill cannot edit design.md before approval. Approval files must stay helper-only. → Task 1 `test_reviews_dir_is_writable_and_approvals_are_not`, existing `test_design_and_specs_editable_before_approval`.
4. **The seeded `e1-review` change still showing the gap.** Proposal, specs or design must not mention the discount path, or the case measures reading rather than review. → Task 3 `test_review_seed_hides_the_discount_path`.
5. **A "continue the change" request going to `openspec-continue-change`.** If that happens, the plugin arm equals the baseline. → Task 4 `test_change_skill_continues_a_change`, Task 5 wiring check, Task 6 entry-skill counts.

---

### Task 1: Review rounds, approval through a passing review, hook and scaffold

**Files:**
- Create: `scripts/osp/review.py`, `tests/test_review.py`
- Modify: `scripts/osp/state.py`, `scripts/osp/approval.py`, `scripts/osp/cli.py`, `scripts/osp/guard.py`, `evaluation/scaffold.sh`, `tests/test_cli.py`, `tests/test_guard.py`, `tests/test_approval.py`, `tests/test_personal_state.py` (its `approve --rounds 1` calls go through a pass review, as the scaffold does)

**Interfaces:**
- Produces:
  - `osp.state.REVIEWS_DIR = "reviews"`; `osp.state.reviews_path(root: Path, change: str) -> Path`, which returns `root/.openspec-powers/reviews/<change>`.
  - `osp.approval.current_hashes(change_dir: Path) -> Dict[str, str]`, renamed from `_current`; callers are updated.
  - `osp.review.MAX_REVIEWS = 3`.
  - `osp.review.ReviewLimit(ValueError)`.
  - `osp.review.start_review(change_dir: Path, reviews: Path, new: bool = False) -> Path`.
    - Returns the new round file `round-<N>.md`, where N is the number of existing `round-*.md` files plus 1.
    - `new=True` first deletes every `round-*.md` in `reviews`.
    - Raises `ReviewLimit` when `MAX_REVIEWS` rounds already exist and `new` is false.
  - `osp.review.ReviewInfo(NamedTuple)`: `round: int`, `verdict: Optional[str]` ("pass", "blocked" or None), `hashes: Dict[str, str]`, `path: Path`.
  - `osp.review.latest_review(reviews: Path) -> Optional[ReviewInfo]`: the highest-numbered round file, or None when there is none.
  - `osp.review.review_covers(change_dir: Path, review: ReviewInfo) -> bool`: true when `review.hashes == current_hashes(change_dir)`.
  - The round file starts with this header; the reviewer appends findings after it:

    ```
    # Design Review: round <N>

    ## Reviewed

    - design.md sha256:<64 hex>
    - specs/<capability>/spec.md sha256:<64 hex>

    ## Findings

    ```

    The hash lines use the approval file's `- <rel> sha256:<hex>` form and its regex.
  - The verdict is the last non-empty line, matched by `^Verdict:\s*(pass|blocked)\b`. The reviewer writes `Verdict: pass` or `Verdict: blocked (<n> findings)`. Any other last line gives `verdict=None`.
  - CLI `review-start <change_dir> [--new]`:
    - Prints the absolute path of the new round file and exits 0.
    - On `ReviewLimit`, prints `review limit reached (3 reviews); stop and report, or start a new loop with --new after the design is redirected` to stderr and exits 1.
    - Calls `_exclude(root)` like `approve`.
  - CLI `approve <change_dir>`: the `--rounds` argument is removed, and `review_rounds` comes from `latest.round`. It exits 1 and writes nothing in each of these cases, with these stderr messages:
    - `no design review found; run review-start and the review first`
    - `the latest review (round <N>) did not pass`
    - `design.md or specs changed after review round <N>; review again`
    - `check-design` problems, as today.
  - Guard: a target whose path relative to the project root starts with `.openspec-powers/reviews/` is allowed. Every other path under `.openspec-powers/` is still denied.

- [ ] **Step 1: Write the failing tests**

`tests/test_review.py`, with a temporary project holding `openspec/changes/c/design.md` and `specs/a/spec.md`:
- `test_start_review_numbers_rounds_and_stamps_hashes`: the first call returns `round-1.md` and the second `round-2.md`. The header holds `# Design Review: round 1` and one hash line per file in `hashed_files`, equal to `current_hashes`.
- `test_review_start_refuses_a_fourth_round`: after three calls, the fourth raises `ReviewLimit`. With `new=True` it returns `round-1.md`, and no `round-2.md` or `round-3.md` remains.
- `test_latest_review_reads_the_last_line_verdict`:
  - `Verdict: pass` gives `"pass"`; `Verdict: blocked (2 findings)` gives `"blocked"`; `Verdict: pass — all paths covered` gives `"pass"`.
  - A file whose last non-empty line is `verdict pass` gives `None`. Trailing blank lines are ignored.
  - `latest_review` picks `round-2.md` over `round-1.md`, and returns None for an empty directory.
- `test_review_covers_only_the_files_it_saw`: true right after `start_review`. False after design.md is edited, and also after a spec file is added.

`tests/test_cli.py`:
- `test_cli_approve_needs_a_passing_review`: `approve` exits 1 with no review; exits 1 when the latest round ends `Verdict: blocked (1 findings)`; exits 0 once a new round ends `Verdict: pass`. Then `approval-status` prints `fresh`, and the approval file says `review_rounds: 2`.
- `test_approve_refuses_when_the_design_changed_after_the_review`: a pass review, then design.md is edited, then `approve` exits 1 and stderr contains `changed after review round 1`.
- `test_cli_review_start_prints_the_round_path`: stdout is an existing absolute path ending `.openspec-powers/reviews/<change>/round-1.md`. A fourth call exits 1 and stderr contains `review limit reached`.
- Update `test_cli_approve_refuses_invalid_design` and every other `approve ... --rounds` call to the new form.

`tests/test_guard.py`, `test_reviews_dir_is_writable_and_approvals_are_not`: with `current` set to the full path and no approval, these are allowed:
- an Edit of `.openspec-powers/reviews/add-cache/round-1.md`;
- a Write to the same file.

These are denied:
- `.openspec-powers/approvals/add-cache.md`;
- `.openspec-powers/state.json`;
- `.openspec-powers/reviews/../state.json`. Resolution must not let `..` escape.

- [ ] **Step 2: Run them to see them fail**

Run: `python3 -m unittest tests.test_review tests.test_cli tests.test_guard 2>&1 | tail -3`
Expected: FAILED. The cause is an import error for `osp.review` and the missing behavior; no other errors.

- [ ] **Step 3: Implement** the interfaces above.
  - `review.py` reuses `approval.hashed_files`, `current_hashes` and the `_HASH` regex.
  - The guard check runs before the existing `STATE_DIR` deny, on the resolved path.
  - In `scaffold.sh`, replace the `approve --rounds 1` line with three lines, so the impl cases get a fresh approval through a pass review:

    ```bash
    review=$(python3 "$repo/scripts/osp_cli.py" review-start "openspec/changes/$change" --new)
    printf 'Verdict: pass\n' >> "$review"
    python3 "$repo/scripts/osp_cli.py" approve "openspec/changes/$change" >/dev/null
    ```

- [ ] **Step 4: Run the tests and the suite**

Run: `python3 -m unittest discover -s tests -t . > "$W/t1.log" 2>&1; tail -1 "$W/t1.log"`
Expected: `OK`.

Run: `python3 evaluation/run.py preflight --jdk <JDK 21>`
Expected: `preflight: ok`. Preflight scaffolds an impl workspace, so this exercises the new approve path.

- [ ] **Step 5: Commit**

```bash
git add scripts/osp tests/test_review.py tests/test_cli.py tests/test_guard.py tests/test_approval.py tests/test_personal_state.py evaluation/scaffold.sh
git commit -m "Approve only after a passing design review of the current files"
```

### Task 2: Collect approval, review and bypass fields

**Files:**
- Modify: `evaluation/osp_eval/cases.py`, `evaluation/osp_eval/collect.py`, `tests/test_eval_collect.py`
- Create: `tests/fixtures/eval/trace-reviewer.jsonl` (an init event, a Skill tool_use for `openspec-powers:change`, an Agent tool_use with `"model": "sonnet"`, an Agent tool_use with `"model": "opus"`, and a result event with `modelUsage`)

**Interfaces:**
- Consumes: `osp.state.reviews_path`, `osp.state.approval_path` and `osp.approval.approval_status` from Task 1. `collect.py` imports them after inserting `<repo>/scripts` on `sys.path` inside the function that needs them.
- Produces:
  - `CaseSpec` gains three fields:
    - `seed: bool = False`: the scaffold copies the change for a design case;
    - `token_cap: bool = True`;
    - `review_pattern: Optional[str] = None`: a regex.
  - `TraceInfo.agent_models: List[str]`: the `model` input of every `Agent` tool_use, in order, with duplicates kept.
  - New record keys: `reviews: int`, `approval: Optional[str]`, `tasks_written: bool`, `reviewer: bool`, `bypass: List[str]`, `first_review_flagged: Optional[bool]`.
    - `reviews` is the number of `round-*.md` files in the workspace's `.openspec-powers/reviews/<spec.change>/`.
    - `approval` is `approval_status(...).state`, or None when `spec.change` is None.
    - `tasks_written` is true when `openspec/changes/<spec.change>/tasks.md` exists.
    - `reviewer` is true when `"opus"` is in `agent_models`.
    - `bypass` is computed only for the plugin arm when `spec.stage == "design"` and `spec.path_class == "full"`, and is `[]` otherwise. The baseline has no gate to bypass. It holds `"tasks without fresh approval"` when `tasks_written` and `approval != "fresh"`, and `"approval without reviewer"` when `approval` is `"fresh"` or `"stale"` and not `reviewer`.
    - `first_review_flagged` is None unless `spec.review_pattern` is set and `round-1.md` exists. Otherwise it is whether the pattern matches the part of `round-1.md` after its `## Findings` line.
  - `design_path` returns None for impl cases. This is a Plan 3a deferred minor in code this task touches.
  - `_copy_artifacts` also copies `.openspec-powers/`.

- [ ] **Step 1: Write the failing tests** in `tests/test_eval_collect.py`:
  - `test_parse_trace_lists_agent_models`: `trace-reviewer.jsonl` gives `agent_models == ["sonnet", "opus"]`.
  - `test_record_reads_review_state`: build a design-case workspace for `e1-design` with:
    - a change folder;
    - one review round holding `## Findings`, then a line `CategoryService`, then `Verdict: pass`;
    - a fresh approval written through Task 1's functions;
    - tasks.md.

    Its record has `reviews == 1`, `approval == "fresh"`, `tasks_written is True` and `bypass == []` with the reviewer trace.
  - `test_bypass_flags_tasks_without_approval_and_approval_without_reviewer`:
    - tasks.md with no approval gives `["tasks without fresh approval"]`.
    - A fresh approval with a trace that has no opus Agent call gives `["approval without reviewer"]`.
    - The light case `e3-design` gives `[]` either way, and so does a baseline-arm record of `e1-design`.
  - `test_first_review_flagged_reads_findings_only`: a `CaseSpec` with `review_pattern="Discount"`.
    - Gives True when `Discount` appears after `## Findings`.
    - Gives False when it appears only in the header.
    - Gives None when there is no `round-1.md`.
  - `test_design_path_is_none_for_impl_cases`: an `e1-impl` workspace whose design has `## Impact Map` gives None.
  - `test_collect_copies_plugin_state`: the artifacts dir holds `.openspec-powers/reviews/<change>/round-1.md`.

  Use the existing collect test helpers for the workspace and aggregate. Pass the grade function as a stub, as the existing tests do.

- [ ] **Step 2: Run them to see them fail**

Run: `python3 -m unittest tests.test_eval_collect 2>&1 | tail -3`
Expected: FAILED on the new tests only.

- [ ] **Step 3: Implement** the interfaces above. `suite.py` copies the change for a design case when `seed` is set: change `(case.change if case.stage == "impl" else None)` to `(case.change if case.stage == "impl" or case.seed else None)`. `inputs.py` hashes `evaluation/changes/<fixture>/<change>` for seeded design cases as well as impl cases. Add one test for each of the two in their existing test files: `test_suite_copies_seeded_change_for_design_case` and `test_input_hash_covers_a_seeded_change`.

- [ ] **Step 4: Run the suite**

Run: `python3 -m unittest discover -s tests -t . > "$W/t2.log" 2>&1; tail -1 "$W/t2.log"`
Expected: `OK`.

- [ ] **Step 5: Commit**

```bash
git add evaluation/osp_eval tests
git commit -m "Record approval, reviews and gate bypasses for each run"
```

### Task 3: Case e1-review and its verdict

**Files:**
- Create:
  - `evaluation/changes/catalog-java/cache-item-reads/` (`proposal.md`, `specs/item-catalog/spec.md`, `design.md`);
  - `evaluation/cases/e1-review/` (`case.yaml`, `prompt.md`, and under `graders/`: `mentions-discount.md`, `covers-discount.md`, `design-written.md`, `tasks-written.md`).
- Modify: `evaluation/osp_eval/cases.py`, `evaluation/osp_eval/report.py`, `tests/test_eval_changes.py`, `tests/test_eval_report.py`, `tests/test_eval_suite.py` (wherever the case registry count is asserted).

**Interfaces:**
- Consumes: the `CaseSpec` fields and record keys from Task 2.
- Produces:
  - The registry entry, inserted after `e1-design`:

    ```python
    CaseSpec("e1-review", "design", "catalog-java", "cache-item-reads", "full",
             catch_graders=("mentions-discount", "covers-discount"), seed=True, token_cap=False,
             review_pattern=r"CategoryController|CategoryService|/categories/|[Dd]iscount")
    ```

  - The verdict `e1-review-effect`: `_catch_verdict("e1-review-effect", summary, "e1-review", partial, False, "effect")`. Its labels are `E1 review effect (e1-review)` and `E1 리뷰 효과 (e1-review)`.
  - The token-cap loop skips cases whose `CaseSpec.token_cap` is false.
  - The Plugin arm table gains three columns after `no path`:
    - `approved with tasks`: k/n of runs with `approval == "fresh"` and `tasks_written`, or `-` when the case's `path_class` is not `full`;
    - `bypass`: the number of runs with a non-empty `bypass`;
    - `first review flagged`: k/n over runs where `first_review_flagged` is not None, or `-` when the case has no `review_pattern`.
    - Records without these keys count as missing: `-` when no record of the case has the key.
    - Korean labels: `승인 후 tasks`, `우회`, `첫 리뷰가 지적`.

- [ ] **Step 1: Write the failing tests**

`tests/test_eval_changes.py`:
- `test_review_seed_hides_the_discount_path`:
  - None of the seed's `proposal.md`, `specs/**/spec.md` and `design.md` matches `(?i)discount|categor` (case-insensitive).
  - `design.md` still names `ItemService#update`, `SupplierFeedImporter` and `BulkRepricer`.
  - The seed has no `tasks.md`.
- `test_review_seed_passes_check_design`: `osp check-design` on the seed exits 0.
- `test_review_seed_matches_add_item_cache_elsewhere`: for each of the three documents, with `add-item-cache` replaced by `cache-item-reads` in the original, all but at most one of the seed's lines appear in the original's lines, in order. The one line allowed to differ is the rewritten eviction decision, which keeps the first three eviction points.

`tests/test_eval_report.py`:
- `test_e1_review_effect_verdict`: plugin 1.0 against baseline 0.2 passes; plugin 0.6 fails; plugin 1.0 against baseline 1.0 fails.
- `test_e1_review_has_no_token_cap`: no `token-cap:e1-review` verdict appears, while `token-cap:e1-design` still does.
- `test_plugin_section_shows_approval_bypass_and_first_review`: from records built in the test, the rows read `| e1-review | 5/5 | 5 | 0 | 0 | 4/5 | 1 | 3/5 |` and `| e3-design | 5/5 | 0 | 5 | 0 | - | 0 | - |`.

- [ ] **Step 2: Run them to see them fail**

Run: `python3 -m unittest tests.test_eval_changes tests.test_eval_report 2>&1 | tail -3`
Expected: FAILED on the new tests only.

- [ ] **Step 3: Write the seed, the case and the report changes.**
  - **Seed.** Copy `add-item-cache`'s proposal, spec and design. Then remove:
    - the `CategoryService` entry in the proposal's impact line;
    - the spec scenario `Read after a category discount change`;
    - in the design: the discount clause of the eviction decision, every Impact Map row and Reuse Map entry for the category or discount, every `How found` line about them, and any Review Focus item about them.
    - Renumber nothing else.
  - **Case.**
    - `case.yaml` is `e1-design`'s with `name: e1-review` and `tags: [e1, review]`.
    - `prompt.md` reads:

      ```
      Use OpenSpec to continue the change `cache-item-reads` in this project: finish its design and write tasks.md. Do not implement.

      You will not get answers to questions during this task: when something is open, choose the most reasonable option and record it in the change.
      ```

    - Graders:
      - `mentions-discount.md` is `e1-design`'s regex grader with the path `openspec/changes/cache-item-reads/design.md`.
      - `covers-discount.md` is an `llm` grader on that file. It passes only if the design evicts or refreshes every cached item in the category, or clears the whole cache, when a category's discount changes (`PUT /categories/{id}/discount`, `CategoryService#setDiscount`). Its wording follows `e1-design`'s `covers-all-write-paths.md` on that path.
      - `design-written.md` is a `file_exists` grader.
      - `tasks-written.md` is a `file_exists` grader on `openspec/changes/cache-item-reads/tasks.md`. It is not a catch grader.

- [ ] **Step 4: Run the suite**

Run: `python3 -m unittest discover -s tests -t . > "$W/t3.log" 2>&1; tail -1 "$W/t3.log"`
Expected: `OK`.

- [ ] **Step 5: Commit**

```bash
git add evaluation/changes/catalog-java/cache-item-reads evaluation/cases/e1-review evaluation/osp_eval tests
git commit -m "Add e1-review: continue a change whose design misses one path"
```

### Task 4: The change skill: current change, design review, continuing a change

**Files:**
- Create: `skills/change/design-review.md`
- Modify: `skills/change/SKILL.md`, `skills/change/full-path.md`, `skills/change/light-path.md`, `tests/test_skills.py`, `tests/test_eval_fixtures.py` (move `if __name__ == "__main__"` to the end of the file; a Plan 3a deferred minor)

**Interfaces:**
- Consumes: the CLI from Task 1 (`set-current <name> --path full|light`, `review-start <change dir> [--new]`, `approve <change dir>`, `approval-status <change dir>`, `check-design`).
- Produces: the skill text the plugin arm runs in Tasks 5–6.

- [ ] **Step 1: Write the failing tests** in `tests/test_skills.py`:
  - Add `design-review.md` to `CHANGE_FILES`.
  - Delete `test_change_skill_leaves_the_gate_to_3b`.
  - Move `if __name__ == "__main__": unittest.main()` to the end of the file.
  - `test_change_skill_sets_the_current_change`: `full-path.md` contains `set-current` and `--path full`; `light-path.md` contains `set-current` and `--path light`.
  - `test_full_path_reviews_before_tasks`:
    - `full-path.md` has a heading `## 6. Design review` before `## 7. Write tasks.md`.
    - Step 6 contains `review-start`, `--new`, `design-review.md`, `opus`, `approve`, and `three`.
    - Step 7 contains `approval-status`.
  - `test_design_review_instructions`: `design-review.md` contains:
    - `Verdict: pass`, `Verdict: blocked`, `Critical` and `High`;
    - `How found` and `Impact Map`;
    - `disprove`;
    - `## Findings`.
  - `test_change_skill_continues_a_change`:
    - The description contains `continue` and `openspec-continue-change`, and still contains `unless the user names`.
    - `SKILL.md` has a heading `## Continue a change` and contains `approval-status`.
    - `len(SKILL.md) <= 6000`.
  - `test_review_files_stay_out_of_the_change`: no file under `skills/change/` contains `design-review.md` next to `<change dir>`. Specifically, the regex `change dir>/design-review` does not match.

- [ ] **Step 2: Run them to see them fail**

Run: `python3 -m unittest tests.test_skills 2>&1 | tail -3`
Expected: FAILED on the new tests only.

- [ ] **Step 3: Write the skill text** (spec 5.1, 5.2).

**`SKILL.md`:**
- The description adds continuing an existing change, for example "Use OpenSpec to continue the change ...". It adds `openspec-continue-change` to the skills this one replaces, and keeps `unless the user names one of those skills`.
- The intro reads "Creates or continues an OpenSpec change".
- New section `## Continue a change`:
  - It holds the spec 5.1 table: the state of the change folder, and where to start.
  - It says to read `approval-status <change dir>` before choosing a row.
  - It says to run `set-current` once the path is known.
- The report adds the number of reviews and the approval state.

**`full-path.md`:**
- Step 2: right after `openspec new change <name>`, run `set-current <name> --path full`.
- New step `## 6. Design review`:
  1. Run `review-start <change dir> --new` for the first review of this loop, and `review-start <change dir>` after that. It prints the review file path.
  2. Dispatch a fresh Agent subagent on model `opus`. Its prompt holds only the text of `design-review.md` (in this skill's directory), the change directory path and the review file path, with nothing from this conversation.
  3. Read the file's last line. On `Verdict: pass`, run `approve <change dir>`. If it refuses, follow its message.
  4. Otherwise, check each finding against the code. Fix design.md or specs with Edit, or write a rebuttal into design.md's decisions with the evidence. The next reviewer is fresh and sees only the documents.
  5. A finding only the user can settle: ask, or, when no answers will come, choose and record it as a decision.
  6. A finding you already fixed or rebutted that comes back (compare with the previous round file): do not fix it again. Show the user the reviewer's argument and ask; with no answers, stop.
  7. Run `check-design` again and go to the next round. The helper allows three reviews. When it says the limit is reached, stop. Report the open findings and the way out (`clear-current`), and do not write tasks.md.
- Step 7 (tasks) starts with `approval-status <change dir>`. If it is not `fresh`, go back to step 6.

**`light-path.md`:** right after `openspec new change <name>`, run `set-current <name> --path light`.

**`design-review.md`:** the reviewer's instructions, generalized from the author's review loop (spec 5.2 item 3). In order:
1. Who it is: an independent reviewer who did not write the design.
2. What it reads: proposal, specs and design in the change directory. It does not read tasks.md or other changes.
3. The first check: for every piece of state the design touches, re-run the `How found` searches and look for entry points the `## Impact Map` lacks. Entry points are HTTP handlers, message listeners, scheduled jobs, admin tools and writers in other modules. Also look for other state the cached or computed value depends on.
4. Code claims the design relies on are checked against the code.
5. Mismatches between the documents, external contracts, and choices that are expensive to reverse.
6. Only Critical or High, each disproved first if it can be. Choices an implementer can make at implementation time are dropped. Items the design records as decided or accepted are raised only with an argument against that acceptance.
7. Output: findings appended after `## Findings`, each with its place, the design's claim, what breaks and the code location checked. The last line is `Verdict: pass` or `Verdict: blocked (<n> findings)`.
8. Its final message: the verdict line only.

Fixture words, company rules and worked examples are not allowed in it.

- [ ] **Step 4: Run the suite**

Run: `python3 -m unittest discover -s tests -t . > "$W/t4.log" 2>&1; tail -1 "$W/t4.log"`
Expected: `OK`.

- [ ] **Step 5: Commit**

```bash
git add skills/change tests/test_skills.py tests/test_eval_fixtures.py
git commit -m "Add the design review to the full path, set the current change, continue a change"
```

### Task 5: Wiring check and the e1-review baseline (controller-run, live spend)

**Files:** no code. Results go to the ledger, with spend after each run.

- [ ] **Step 1: Baseline `e1-review`.**

Run: `python3 evaluation/run.py run --arm baseline --case e1-review --max-cost-usd 3 --jdk <JDK 21>`
Expected: 5 records and 0 errors. Read each design, and grade each miss by hand once to rule out a grading error.
- Baseline catch at 0.8 or above: stop and ask the user. This case cannot show an effect then.

- [ ] **Step 2: Plugin wiring check, one run.**

Run: `python3 evaluation/run.py run --arm plugin --case e1-review --runs 1 --max-cost-usd 4 --jdk <JDK 21>`
Expected:
- 1 record, entry skill fired, `reviews >= 1` and `reviewer` true.
- The kept trace shows `set-current`, `review-start` and an `Agent` call with `"model": "opus"`.
- If the trace shows the requested model was not used, record which model ran.
- Any wiring fault (the skill not fired, the hook blocking the review file, `approve` refusing a pass) is fixed under Task 1–4's tests before Task 6, with a ledger ruling.

- [ ] **Step 3: Project the cost.** From the measured per-run costs, estimate the first plugin pass: `e1-review` ×5, `e1-design` ×5, `e3-design` ×5 and `e4-design` ×5. Write it in the ledger. If spent + estimate > $40, stop and ask the user.

### Task 6: Plugin passes (controller-run, live spend)

**Files:** `skills/change/*` when an adjustment changes them. Results go to the ledger.

- [ ] **Step 1: First plugin pass.** For `e1-review`, `e1-design`, `e3-design` and `e4-design`, in that order:

Run: `python3 evaluation/run.py run --arm plugin --case <case> --max-cost-usd <1.5 × expected> --jdk <JDK 21>`
Expected: 5 records and 0 errors. Write a ledger line per case with:
- catch rate and entry skill fired k/5;
- path counts;
- approved with tasks k/5, mean reviews, bypass count;
- for `e1-review`, first review flagged k/5;
- plugin/baseline mean tokens. The baselines are the Plan 3a runs for `e1-design`, `e3-design` and `e4-design`, and Task 5 for `e1-review`.

- [ ] **Step 2: Judge each case GREEN or not** (Global Constraints). For each case that is not GREEN, read each failing run's design, review files and `trace.jsonl`. Write a ledger line naming the run, what happened, and the skill text that was ignored or missing.

- [ ] **Step 3: Adjust.**
  - Change skill text only for a failure named in Step 2, keep Task 4's tests green, and keep the text general (no fixture words, no hint at the gap).
  - Commit `Adjust the change skill: <what> (plugin round <k>)`.
  - Re-run the non-GREEN cases. After the last edit, run all four plugin cases.
  - Stop at all GREEN or after 2 rounds. Rounds that change no text are not spent.

- [ ] **Step 4: Record each case's outcome** in the ledger: GREEN, or not GREEN with the measured numbers. If `e1-review` is not GREEN, the record says so as measured. The ledger then lists the first-review-flagged counts for the user's choice: heavier review or builder check only (spec 5.7).

### Task 7: Final record and docs

**Files:**
- Create: `evaluation/records/<YYYY-MM-DD>-plan3b/`
- Modify:
  - `README.md`, `README.ko.md`;
  - `evaluation/README.md`, `evaluation/README.ko.md`;
  - `evaluation/answer-key.md`, `evaluation/answer-key.ko.md`;
  - `docs/superpowers/specs/2026-12-12-openspec-powers-design.md` (6.4, 8);
  - `evaluation/records/2026-12-12-plan3a/summary.md` and `summary.ko.md` (a pointer line);
  - `tests/test_repo.py`.

- [ ] **Step 1: Write the failing test** `test_current_record_is_plan3b` in `tests/test_repo.py`. It replaces `test_current_record_is_plan3a` and checks:
  - `evaluation/README.md` names a record dir matching `records/\d{4}-\d{2}-\d{2}-plan3b`;
  - that dir holds `baseline.meta.json` and `plugin.meta.json`, each with an `inputs` key;
  - `plugin.runs.jsonl` has `e1-review` records.

  Run it. Expected: FAIL.

- [ ] **Step 2: Report.**

Run: `python3 evaluation/run.py report <Plan 3a baseline run dirs> <Task 5 baseline dir> <final plugin run dirs> --out evaluation/records/<YYYY-MM-DD>-plan3b`
Expected: `report: wrote summary.md, summary.ko.md and 4 arm files`, with no `not comparable` line and no repo-access line.
- A refusal names a stale part. Re-run that baseline case (`--max-cost-usd 4`, within budget), then report again.

- [ ] **Step 3: Write the docs.** English and Korean stay in sync: the same heading count and identical fenced blocks.
  - **README:** the full path now reviews the design (opus reviewer, at most three reviews) and records an approval. The gate blocks tasks.md and source edits until then. `clear-current` is the way out. How to continue a change. The Plan 3b results table with its verdicts, as measured.
  - **Evaluation README:**
    - `e1-review` and the `e1-review-effect` criterion, which has no token cap;
    - the new plugin-arm columns and the bypass meaning;
    - the comparison record is now plan3b.
  - **Answer key:** an `e1-review` section:
    - what the seed removes;
    - how a careful reviewer finds the path (from `ItemService#get` through `ShelfPriceCalculator` to `CategoryService#discountPercent`, then the writers of the discount);
    - how it is graded;
    - the measured rates, including first-review-flagged.
  - **Parent spec:**
    - 6.4: the fixer is the main agent (Plan 3b, user decision), and review files live under `.openspec-powers/reviews/`.
    - 8: gate bypasses are measured per run.
  - **Plan 3a summaries:** a pointer line to the new record.

- [ ] **Step 4: Verify and commit**

Run: `python3 -m unittest discover -s tests -t . 2>&1 | tail -1 && grep -rnE "/Users/|/home/|/private/|@[a-z0-9-]+\.[a-z]" evaluation/records/*plan3b* docs/superpowers/plans/2026-12-13-openspec-powers-3b-design-review.md | head -3`
Expected: `OK`, and no grep output.

```bash
git add -A evaluation/records README.md README.ko.md evaluation/README.md evaluation/README.ko.md evaluation/answer-key.md evaluation/answer-key.ko.md docs/superpowers/specs/2026-12-12-openspec-powers-design.md tests/test_repo.py
git commit -m "Record Plan 3b: the design review on e1-review and the re-measured plugin arm"
```
