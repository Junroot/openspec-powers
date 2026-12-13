---
name: change
description: Use when the user asks to propose, plan, make, continue, implement or verify a change with OpenSpec in this project - a new feature, a behavior change, a bug fix or a small fix - including requests like "Use OpenSpec to propose a change ...", "Use OpenSpec to make this fix ...", "Use OpenSpec to continue the change ...", "Use OpenSpec to implement the change ..." or "Implement the OpenSpec change ...". Use it in place of openspec-propose, openspec-new-change, openspec-ff-change, openspec-continue-change, openspec-apply-change, openspec-verify-change or the general openspec skill whenever a change is being created, designed, implemented or verified, unless the user names one of those skills.
---

# openspec-powers: change

Creates or continues an OpenSpec change and takes it through the design stage on one of two
paths, and through implementation and verification when asked to implement. The full path is for
changes whose effects reach beyond one place; the light path is for small, contained fixes.

Design always stops at tasks.md, so the user reads the design and the tasks before any code.
A request to propose and implement stops at tasks.md: report, and say that implementing is a separate request.
Implementation starts only on a request to implement a change whose tasks.md exists.

## Find the helper

When this skill loads, Claude Code prints its base directory (`.../skills/change`). The plugin root
is two directories above it. The helper runs as:

```
python3 "<plugin root>/scripts/osp_cli.py" <command>
```

Templates live in `<plugin root>/templates/`. Run everything from the project root (the directory
that holds `openspec/`). If `python3` is not available, check the headings by hand against the
template instead and say in the change that the helper could not run.

## Continue a change

When the request names a change that already exists under `openspec/changes/`, do not create it
again. In one Bash call, read its files and run `python3 "<plugin root>/scripts/osp_cli.py" current`
and `python3 "<plugin root>/scripts/osp_cli.py" approval-status <change dir>`, then start at the first
row of this table that matches:

| The change has | Start at |
|---|---|
| no tasks.md and no design.md | Choose the path below, keeping the proposal and specs that exist |
| no tasks.md, and a design.md without `## Impact Map` | Choose the path. Full: `full-path.md` step 3, keeping what the design says |
| no tasks.md, `## Impact Map`, approval `missing` or `stale` | `full-path.md` step 4, then steps 5 and 6 |
| no tasks.md, approval `fresh` | `full-path.md` step 7 |
| `check-verification` passes | Report the change's state and stop: archiving is OpenSpec's step |
| every task checked and a `verification.md` | `verify.md` |
| tasks.md, a request to implement, and `current` prints `<name> light` | `implement-light.md` |
| tasks.md, and a request to implement | `implement.md` step 1 |
| tasks.md, and any other request | Report the change's state and stop: implementing is a separate request |

As soon as the path is known, run
`python3 "<plugin root>/scripts/osp_cli.py" set-current <name> --path full|light`.

## Choose the path

Read the request, then the code it points at, enough to answer three questions. Write the answers
as three lines in your reply, then the path:

```
State touched: <tables, entities, caches, messages, files the change writes or changes the meaning of - or none>
Entry points affected: <how many endpoints, listeners, jobs or tools change behavior, and which>
External contract change: <no | yes: what changes for whom>
Path: full | light
```

Take the **full path** when any of these holds:
- the change adds or changes stored state, or a cache or computed value over it;
- it changes the behavior of more than one of the entry points;
- it is an external contract change.

Otherwise take the **light path**. Reach decides, not size: one line that puts a cache in front of
shared data is full; a long fix inside one function behind one endpoint can be light.

An **external contract** is behavior other systems or users already rely on: a response shape, a
file or message format, a status code, a documented rule. A bug fix that makes behavior match what
was expected all along restores the contract; it does not change it. A log line is a contract only
when a spec in `openspec/specs/` defines it.

The user can switch paths with one word ("full" or "light"). Follow it and say so.

## When no answers will come

If the request says questions will not be answered, do not ask. Pick the most reasonable option,
and record the choice and its reason in the change: in design.md's decisions on the full path, in
the design's fix section on the light path. This holds on both paths and at every step.

## Follow the path

- Full path: read `full-path.md` in this skill's directory and follow it step by step.
- Light path: read `light-path.md` in this skill's directory and follow it step by step.
- A request to implement: read `implement-light.md` (light path) or `implement.md` in this skill's
  directory, as the table above says, and follow it.

Both files name the OpenSpec CLI commands to run, so this skill replaces OpenSpec's propose flow
for the change; do not load another skill to write the artifacts.

When tasks.md is written, or the design review stops, report: the path and its three reasons, the
change directory, the number of design reviews and the approval state (full path), and every
choice you recorded for a question that had no answer. When implementation ends, report from
`verification.md`: any `Open` final-review finding first, then the path, the tasks checked, the
last full test run and its result, the final review's verdict and handling (full path), the
decisions made for the user, and the deferred items.
