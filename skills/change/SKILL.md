---
name: change
description: Use when the user asks to propose, plan or make a change with OpenSpec in this project - a new feature, a behavior change, a bug fix or a small fix - including requests like "Use OpenSpec to propose a change ...", "Use OpenSpec to make this fix ..." or "Use OpenSpec to make this change ...". Use it in place of openspec-propose, openspec-new-change, openspec-ff-change or the general openspec skill whenever a new change is being created, unless the user names one of those skills.
---

# openspec-powers: change

Creates an OpenSpec change and takes it through the design stage on one of two paths. The full
path is for changes whose effects reach beyond one place; the light path is for small, contained
fixes. This skill ends when tasks.md is written; implementing is a separate step.

## Find the helper

When this skill loads, Claude Code prints its base directory (`.../skills/change`). The plugin root
is two directories above it. The helper runs as:

```
python3 "<plugin root>/scripts/osp_cli.py" <command>
```

Templates live in `<plugin root>/templates/`. Run everything from the project root (the directory
that holds `openspec/`). If `python3` is not available, check the headings by hand against the
template instead and say in the change that the helper could not run.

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

When tasks.md is written, report: the path and its three reasons, the change directory, and every
choice you recorded for a question that had no answer.
