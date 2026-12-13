# Implement a change

Read this when the user asks to implement a change whose tasks.md exists. It works on both paths.
Run everything from the project root; `<change dir>` is `openspec/changes/<name>`.

Do not commit; the user commits. Leave every uncommitted file as it is: do not run `git clean`,
`git stash`, `git checkout -- <file>` or `git restore`. The only subagent this stage starts is the
final reviewer of step 8.

## 1. Find the path

Run `python3 "<plugin root>/scripts/osp_cli.py" current`.

- When it prints this change's name, use the path it prints.
- Otherwise the change was made without this plugin, or another change is current. Choose the path
  as `SKILL.md` "Choose the path" says, and run
  `python3 "<plugin root>/scripts/osp_cli.py" set-current <name> --path full|light`.
  - Full path, and `approval-status` does not print `fresh`: say "This change has not been through
    the design review, so the impact map and the review come first", then follow `full-path.md`
    from step 3 through step 7, keeping what the proposal, specs and design already say. The user
    can say "light", or run `clear-current`, to go on without the gate.
  - Light path: do not rewrite the design. When design.md has no `## Callers checked`, do
    `light-path.md` step 2 before step 4 below, and put each caller you find in the
    `Callers Evidence` table of verification.md.

## 2. Start

1. Full path: run `python3 "<plugin root>/scripts/osp_cli.py" approval-status <change dir>`; it must
   print `fresh`, or go back to `full-path.md` steps 4 to 6. Then run
   `python3 "<plugin root>/scripts/osp_cli.py" check-tasks <change dir>` until it passes. Light path:
   tasks.md must exist.
2. Run `openspec instructions apply --change <name> --json` once.
   - `state` is `blocked`: show its message and stop.
   - Follow `context` (the project's rules) for the whole implementation.
   - `lifecycleError` is set: report it and stop before any edit.
   - `lifecycle.before` is set: handle it as `lifecycle.handling` says, before any edit.
   - Keep `lifecycle.completed` for `verify.md`. Ignore lifecycle on any later call.
3. Run `python3 "<plugin root>/scripts/osp_cli.py" verification-start <change dir>`. It creates
   `<change dir>/verification.md` from the template, or keeps the one that exists so you continue
   it, and records where implementation started. It refuses until `set-current` names this change.
4. Read proposal.md, the specs, design.md and tasks.md.

## 3. Decision fidelity (full path)

For each task, compare what it says with the decisions in its `implements:`. When a task disagrees
with a decision, fix tasks.md to follow the design (tasks.md is not part of the approval) and note
the fix under `Decisions Made For You`. When the design was changed and approved again after
tasks.md was written, add, drop or reword tasks to match the changed decisions, then run
`check-tasks` again until it passes.

## 4. Reuse Check

List the general-purpose work the tasks will add: formatting, parsing, dates and times, money, unit
conversion, validation, string handling. For each, search the main source by content: the library
types and calls the new code would use, and the domain words of the job. Do not search by the names
you would choose; existing code has other names. When code that does the job exists, call it; when
you do not use it, write why. Write what you searched, what you found and what you used under
`## Reuse Check` in verification.md, or `None` when the tasks add no such work.

## 5. Each task, in tasks.md order

1. Write or change the test the task names.
2. Run only that test, with the narrowest command that runs it:
   `python3 "<plugin root>/scripts/osp_cli.py" test <change dir> <task> --expect fail -- <command>`.
   The helper runs the command from the project root and records it when it fails. When it
   passes, nothing is recorded: the test does not pin the missing behavior yet, so change the test.
3. Implement.
4. Run the same command with `--expect pass`. The `--expect fail` and `--expect pass` runs must use
   the same command, word for word.
5. Check the task's box in tasks.md.

A task that adds no test (running existing tests to show other callers are unchanged) gets only the
`--expect pass` run, and one line under `## No RED`: `- <task>: <why it has no failing run>`. The
whole suite runs once, in `verify.md`. Never write lines under `## Test Runs` yourself; only the
helper writes them.

## 6. Choices without answers

When something only the user can decide comes up, ask. If no answers will come, pick the most
reasonable option inside the design and write it, with its reason, under `Decisions Made For You`
in verification.md. Do not write it into design.md or the specs: changing them makes the approval
stale, and the hook then blocks source edits.

## 7. When a task cannot be built as the design says

Full path: when a task cannot be built as the design says (a decision relies on code that is not
there) and going on would mean changing a decision, stop and report. If the user changes the
design, go through `full-path.md` steps 4 to 6 again. A weakness the final review finds in code
that does build is handled in step 8, not here.

Light path: when the fix turns out to change several entry points, an external contract or stored
state (`light-path.md` step 3), say that the change moves to the full path, and stop.

## 8. Final review (full path only)

1. Run `python3 "<plugin root>/scripts/osp_cli.py" final-review-start <change dir>`. It prints the
   review file's path (`final.md`) and the change package's path (`final.package.md`): the diff and
   the new files since `verification-start`, outside `openspec/`.
2. Dispatch one fresh subagent with the Agent tool on model `opus`. Its prompt is the text of
   `final-review.md` (in this skill's directory), followed by the change directory path, the review
   file path and the package path, and nothing else: no summary of this conversation and no view
   of yours.
3. Read the review file. Check each finding against the code first, then handle it once and write
   a row for it under `## Final Review` in verification.md:
   - Right, and fixable without changing a decision: fix it. For a behavior bug, write the test
     that shows it, run it with `--expect fail`, fix, and run it with `--expect pass`. Handling:
     `fixed: <test>`.
   - Right, but only a changed decision or accepted risk fixes it: ask the user. If they change the
     design, edit design.md and go through `full-path.md` steps 4 to 6 again. If no answers will
     come, leave the design as it is: write `Open: needs a design change` with the reviewer's
     argument, add the finding under `Deferred`, and go on.
   - Wrong: write `rebutted:` with the evidence (the code location and what it shows).
   - Anything else only the user can settle: ask; if no answers will come, choose inside the design
     and write it under `Decisions Made For You`.
   - Fixing it would change existing code outside this change: write it under `Deferred` as in
     step 9.
4. Do not start a second review. The tests prove each fix, and the full run in `verify.md` shows
   nothing else broke.

## 9. Refactor

Clean up inside the code this change added or changed, and switch new code to existing utilities
you found, now; then run the affected tests with `--expect pass` again. A clean-up that changes
existing code goes under `Deferred` as a proposal with what it would touch. Ask the user when
answers can come, and make it only if they approve.

## 10. Verify

Read `verify.md` in this skill's directory and follow it.
