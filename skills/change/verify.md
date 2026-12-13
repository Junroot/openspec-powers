# Verify a change

Read this from `implement.md` step 10, or when every task is checked and `verification.md` exists.
Run everything from the project root; `<change dir>` is `openspec/changes/<name>`.

1. Run the project's whole test suite afresh, through the helper:
   `python3 "<plugin root>/scripts/osp_cli.py" test <change dir> full --expect pass -- <the project's full test command>`.
   It must come after the last task's passing run; a run of the changed tests alone does not count.
   If it fails, find the cause, fix it, rerun the affected task's test with `--expect pass`, and
   run the whole suite again.
2. Fill the tables in verification.md, naming tests that exist (`<test class or file>#<test>`):
   - `Scenarios`: one row per `#### Scenario:` in the change's specs, with the test that checks it.
   - Full path: `Impact Map Evidence`, one row per entry point in design.md's `## Impact Map`,
     with the test or code location that shows its action is done; and `Decisions`, one row per
     decision id, with its tasks and tests.
   - Light path: `Callers Evidence`, one row per caller in design.md's `## Callers checked`, or
     found in `light-path.md` step 2, with the test or check that shows its output is as intended.
   - `Decisions Made For You` and `Deferred`: the items, or `None`.
3. Run `python3 "<plugin root>/scripts/osp_cli.py" check-verification <change dir>`. Fix what each
   line reports and run it again until it passes. Never write a test-run line by hand: a missing
   run is fixed by running the test through the helper.
4. If `openspec instructions apply` gave a `lifecycle.completed`, handle it once now, as its
   `lifecycle.handling` says.
5. Report as `SKILL.md` says, with any `Open` final-review finding first.
