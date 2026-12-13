---
name: change
description: Use when the user asks to propose, plan, make or continue a change with OpenSpec in this project - a new feature, a behavior change, a bug fix or a small fix - including requests like "Use OpenSpec to propose a change ...", "Use OpenSpec to make this fix ...", "Use OpenSpec to make this change ..." or "Use OpenSpec to continue the change ...". Use it in place of openspec-propose, openspec-new-change, openspec-ff-change, openspec-continue-change or the general openspec skill whenever a change is being created or its design and tasks are being finished, unless the user names one of those skills.
---

# openspec-powers: change

Creates or continues an OpenSpec change and takes it through the design stage on one of two
paths. The full path is for changes whose effects reach beyond one place; the light path is for
small, contained fixes. This skill ends when tasks.md is written; implementing is a separate step.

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
again. Read its files and run `python3 "<plugin root>/scripts/osp_cli.py" approval-status <change dir>`,
then start where this table says:

| The change has | Start at |
|---|---|
| no design.md | Choose the path below, keeping the proposal and specs that exist |
| a design.md without `## Impact Map` | Choose the path. Full: `full-path.md` step 3, keeping what the design says |
| `## Impact Map`, approval `missing` or `stale` | `full-path.md` step 4, then steps 5 and 6 |
| approval `fresh` and no tasks.md | `full-path.md` step 7 |
| tasks.md | Report the change's state and stop: implementing is a separate step |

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

Both files name the OpenSpec CLI commands to run, so this skill replaces OpenSpec's propose flow
for the change; do not load another skill to write the artifacts.

When tasks.md is written, or the design review stops, report: the path and its three reasons, the
change directory, the number of design reviews and the approval state (full path), and every
choice you recorded for a question that had no answer.
