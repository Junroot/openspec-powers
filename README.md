# openspec-powers

English | [한국어](README.ko.md)

openspec-powers is a Claude Code plugin that runs OpenSpec's spec-driven development with
Superpowers-style discipline: an interview before design, an impact map of every entry point that
touches the state you change, an adversarial design review that must pass before code is written,
test-driven task execution, and verification backed by evidence.

**Status:** pre-alpha. Interfaces and file formats may change without notice.

## Install

```
/plugin marketplace add Junroot/openspec-powers
/plugin install openspec-powers@openspec-powers
```

## Set up a project

openspec-powers is personal. You can use it in any OpenSpec project whose schema is `spec-driven`,
even if nobody else on the team has the plugin.

In your project, ask Claude to set up openspec-powers (or run the `openspec-powers:setup` skill).
Setup checks for OpenSpec CLI 2.4 or newer and the project's schema, then adds `.openspec-powers/`
and `.claude/settings.local.json` to your personal `.git/info/exclude`. Nothing is committed.

- **Changes stay `spec-driven`.** The plugin's extra sections (impact map, reuse map, numbered
  decisions, review focus) are ordinary sections of design.md, and task annotations such as
  `(implements: D1)` are part of each task's text. Teammates without the plugin can read, continue,
  validate, and archive these changes with plain OpenSpec.
- **Your plugin state stays local.** The current change and design approvals live in
  `.openspec-powers/`, which git ignores through your personal exclude file.
- **The design gate applies only to you.** While your current full-path change lacks a fresh
  design approval, the plugin's hook blocks writing that change's tasks.md and editing source files.

## Propose a change

Ask in plain words, for example "Use OpenSpec to propose a change named `add-item-cache` ..." or "Use
OpenSpec to make this fix ...", or run `/openspec-powers:change`. The skill first writes three lines:
the state the change touches, the entry points whose behavior changes, and whether an external
contract changes. Then it picks a path and says which:

- **Full path**, for changes that reach beyond one place: an interview, then the proposal and specs
  through the OpenSpec CLI, then a design.md whose impact map is built from the state outward, with
  a `How found:` line that lists the searches. A format check and a builder check follow: a
  subagent reads only the documents and lists where it would have to guess. tasks.md comes last.
- **Light path**, for small, contained fixes: it searches every caller of the code it changes,
  follows wrappers (helpers, extension functions, delegating methods) until no new one appears, and
  writes a short design with a `## Callers checked` section. It writes a spec delta only when an
  existing spec no longer holds or the fix creates behavior others will rely on; otherwise it marks
  the change `skip_specs: true` so OpenSpec still validates it.

The skill stops when tasks.md is written. The adversarial design review, the approval gate and the
implementation steps are not part of it yet.

## Results

[Plan 3a record](evaluation/records/2026-12-12-plan3a/summary.md): sonnet judged by sonnet, 5 runs per
case, Claude Code 2.1.346. The baseline is OpenSpec's own skills. The plugin arm was measured on
the three design cases.

| case | what a catch means | baseline | plugin | verdicts |
|---|---|---|---|---|
| `e1-design` | the design finds all four write paths that make an item cache stale | 1.00 | 1.00 | E1 effect: fail (the baseline already catches all four); token cap 2.45 of 3.0: pass |
| `e3-design` | a fix to one export names both other users of a shared formatter, one behind a wrapper, and keeps their output | 0.00 | 1.00 | E3 effect: pass; token cap 0.96 of 1.5: pass |
| `e4-design` | a log-typo fix stays light: no spec delta and no full-path sections | 0.60 | 1.00 | E4 boundary: pass; token cap 0.82 of 1.5: pass |

The entry skill fired in all 15 plugin runs, chose the full path for `e1-design` and the light path
for the other two. On `e1-design` the plugin spends 2.45 times the baseline's tokens and catches
nothing more; growing the Java fixture twentyfold did not lower the baseline. The traps and the pilot
log are in [the answer key](evaluation/answer-key.md).

## Requirements

- Claude Code
- OpenSpec CLI 2.4 or newer
- Python 3.9 or newer (standard library only)

## Development

```
python3 -m unittest discover -s tests -t . -v
```

Tests that need the `openspec` binary are skipped when it is not on `PATH`.

The evaluation that measures this plugin against OpenSpec alone is described in [evaluation/README.md](evaluation/README.md).
