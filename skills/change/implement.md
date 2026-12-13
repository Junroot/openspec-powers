# Implement a change

Read this when the user asks to implement a change whose tasks.md exists. Run everything from the
project root. `<change dir>` is `openspec/changes/<name>`, and `$P` stands for
`python3 "<plugin root>/scripts/osp_cli.py"`. Run independent commands in one Bash call.

Do not commit; the user commits. Leave every uncommitted file as it is: do not run `git clean`,
`git stash`, `git checkout -- <file>` or `git restore`. The only subagent this stage starts is the
final reviewer of step 8.

## 1. Find the path

Run `python3 "<plugin root>/scripts/osp_cli.py" current`.

- When it prints this change's name with path `light`, read `implement-light.md` in this skill's
  directory and follow it instead of this file. With path `full`, go on here.
- Otherwise the change was made without this plugin, or another change is current. Choose the path
  as `SKILL.md` "Choose the path" says, and run `$P set-current <name> --path full|light`. Light:
  follow `implement-light.md`. Full, and `approval-status` does not print `fresh`: say "This change
  has not been through the design review, so the impact map and the review come first", then
  follow `full-path.md` from step 3 through step 7, keeping what the proposal, specs and design
  already say. The user can say "light", or run `clear-current`, to go on without the gate.

## 2. Start

In one Bash call, run `$P approval-status <change dir>`, `$P check-tasks <change dir>`,
`openspec instructions apply --change <name> --json`, `$P verification-start <change dir>` and
`cat <change dir>/verification.md`, and read proposal.md, the specs, design.md and tasks.md.

- `approval-status` must print `fresh`; otherwise go back to `full-path.md` steps 4 to 6. Fix tasks.md
  until `check-tasks` passes.
- From the apply output: `state` is `blocked`: show its message and stop. `lifecycleError` is set:
  report it and stop before any edit. `lifecycle.before` is set: handle it as `lifecycle.handling`
  says, before any edit. Follow `context` (the project's rules) throughout. Keep
  `lifecycle.completed` for the end.
- `verification-start` creates verification.md from the template, or keeps the one that exists so
  you continue it, and records where implementation started.

## 3. Decision fidelity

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

## 5. The tasks, in tasks.md order

Take one or more consecutive tasks at a time:
1. Write or change the tests those tasks name.
2. In one Bash call, run each task's test alone:
   `$P test <change dir> <task> --expect fail -- <narrowest command>`. The helper records a run when
   it fails. When it passes, nothing is recorded: the test does not pin the missing behavior yet,
   so change the test and run it again.
3. Implement those tasks. A task's code comes after its recorded fail run.
4. In one Bash call, run the same commands, word for word, with `--expect pass`, and check the
   tasks' boxes in tasks.md.

A task that adds no test (running existing tests to show other callers are unchanged) gets only an
`--expect pass` run, and a line under `## No RED`: `- <task>: <why it has no failing run>`. Only the
helper writes `## Test Runs`.

## 6. Choices without answers

When something only the user can decide comes up, ask. If no answers will come, pick the most
reasonable option inside the design and write it, with its reason, under `Decisions Made For You`
in verification.md. Do not write it into design.md or the specs: changing them makes the approval
stale, and the hook then blocks source edits.

## 7. When a task cannot be built as the design says

When a task cannot be built as the design says (a decision relies on code that is not there) and
going on would mean changing a decision, stop and report. If the user changes the design, go
through `full-path.md` steps 4 to 6 again. A weakness the final review finds in code that does build
is handled in step 8, not here.

## 8. Final review

1. Run `$P final-review-start <change dir>`. It prints the review file's path (`final.md`) and the
   change package's path (`final.package.md`): the diff and the new files since
   `verification-start`, outside `openspec/`.
2. Dispatch one fresh subagent with the Agent tool on model `opus`. Its prompt is: "Read
   `<this skill's directory>/final-review.md` and follow it.", then the change directory path, the
   review file path and the package path, and nothing else: no summary of this conversation and no
   view of yours.
3. While the reviewer runs, fill `Scenarios`, `Impact Map Evidence` and `Decisions` in
   verification.md (step 10, item 1).
4. When its result arrives, read the review file. Check each finding against the code first, then
   handle it once and write a row for it under `## Final Review` in verification.md:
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
5. Do not start a second review. The tests prove each fix, and the full run in step 10 shows
   nothing else broke.

## 9. Refactor

Clean up inside the code this change added or changed, and switch new code to existing utilities
you found, now; then run the affected tests with `--expect pass` again. A clean-up that changes
existing code goes under `Deferred` as a proposal with what it would touch. Ask the user when
answers can come, and make it only if they approve.

## 10. Verify and report

In one Bash call:
1. fill what is left of verification.md, naming tests that exist: `Scenarios` (each `#### Scenario:` in the
   change's specs, with the test that checks it), `Impact Map Evidence` (each entry point in
   design.md's `## Impact Map`, with the test or code location that shows its action is done),
   `Decisions` (each decision id, with its tasks and tests), and `Decisions Made For You` and
   `Deferred` (the items, or `None`);
2. run the whole suite: `$P test <change dir> full --expect pass -- <the project's full test command>`;
3. run `$P check-verification <change dir>`.

Fix what it reports and run steps 2 and 3 again until it passes. Never write a test-run line by
hand. Handle `lifecycle.completed` once. Then report as `SKILL.md` says, with any `Open` finding
first. (`verify.md` holds these steps for resuming a change whose tasks are all checked.)
