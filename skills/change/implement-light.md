# Implement a light-path change

Read this when the user asks to implement a change that `current` names with path `light`. Run
everything from the project root. `<change dir>` is `openspec/changes/<name>`, and `$P` stands for
`python3 "<plugin root>/scripts/osp_cli.py"`. Run independent commands in one Bash call.

Do not commit; the user commits. Leave every uncommitted file as it is: do not run `git clean`,
`git stash`, `git checkout -- <file>` or `git restore`. Start no subagents.

## 1. Start

In one Bash call, run `$P verification-start <change dir>`, `cat <change dir>/verification.md`,
`openspec instructions apply --change <name> --json`, and the reads of the code the tasks name.
From the apply output:
- `state` is `blocked`: show its message and stop. `lifecycleError` is set: report it and stop.
- Follow `context` (the project's rules) throughout.
- `lifecycle.before` is set: handle it as `lifecycle.handling` says, before any edit. Keep
  `lifecycle.completed` for the end.

When design.md has no `## Callers checked`, find who else uses the code you will change: search for
every caller of it, and for every caller of each wrapper that calls it in its place (a helper, an
extension function, a delegating method, an alias), until a round finds no new wrapper. Note each
caller's entry point for `Callers Evidence`. If the fix turns out to change several entry points,
an external contract or stored state, say that the change moves to the full path, and stop.

When the fix adds general-purpose work (formatting, parsing, dates and times, money, validation,
string handling), search the main source by content, with the library calls the new code would use,
for code that already does that job, and call it. Note what you searched and found for `Reuse Check`.

## 2. Each task, in tasks.md order

1. Write or change the test the task names.
2. Run only that test: `$P test <change dir> <task> --expect fail -- <narrowest command>`. When it
   passes, nothing is recorded: the test does not pin the bug yet, so change the test.
3. Fix the code.
4. Run the same command, word for word, with `--expect pass`, and check the task's box.

A task that adds no test (running the existing tests) gets only an `--expect pass` run, and a line
under `## No RED`: `- <task>: <why it has no failing run>`. Only the helper writes `## Test Runs`.

When a choice only the user can make comes up and no answers will come, pick the most reasonable
option and write it, with its reason, under `Decisions Made For You`; never in design.md.

## 3. Verify and report

In one Bash call:
1. fill verification.md: `Scenarios` (each `#### Scenario:` in the change's specs, with the test
   that checks it), `Callers Evidence` (each caller with the test or check that shows its output is
   as intended), `Reuse Check` (what you searched for, found and used, or `None` when the fix adds no such work),
   `Decisions Made For You` and `Deferred` (the items, or `None`);
2. run the whole suite: `$P test <change dir> full --expect pass -- <the project's full test command>`;
3. run `$P check-verification <change dir>`.

Fix what it reports and run steps 2 and 3 again until it passes. Never write a test-run line by
hand. Handle `lifecycle.completed` once. Then report: the path and the change, the tasks checked,
the full run and its result, the callers checked, the decisions made for the user, and the deferred
items.
