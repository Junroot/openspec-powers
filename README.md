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
- **Your plugin state stays local.** The current change, design reviews and design approvals live
  in `.openspec-powers/`, which git ignores through your personal exclude file.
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
  subagent reads only the documents and lists where it would have to guess. Then a design review:
  a fresh reviewer subagent on opus checks the design against the code, above all for entry points
  the impact map lacks, and reports only Critical and High findings. The main agent checks each
  finding in the code and fixes the design or writes a rebuttal into it, and a new reviewer looks
  again, at most three times. A passing review of the current design.md and specs records the
  approval; tasks.md comes last.
- **Light path**, for small, contained fixes: it searches every caller of the code it changes,
  follows wrappers (helpers, extension functions, delegating methods) until no new one appears, and
  writes a short design with a `## Callers checked` section. It writes a spec delta only when an
  existing spec no longer holds or the fix creates behavior others will rely on; otherwise it marks
  the change `skip_specs: true` so OpenSpec still validates it.

Once a full-path change is created, the plugin's hook blocks its tasks.md and source edits until
the design is approved, and an approval goes stale when design.md or the specs change. If three
reviews do not pass, the skill stops and reports the open findings; redirect the design, or run
`clear-current` to go on without the gate. The skill stops when tasks.md is written; implementation
steps are not part of it yet.

## Continue a change

Ask "Use OpenSpec to continue the change `<name>` ...". The skill reads the change and its approval
state, then starts where the change stands: choosing the path when there is no full-path design
yet, the format check and the review when the design has not passed one, tasks.md when the
approval is fresh. It stops and reports when tasks.md already exists.

## Results

[Plan 3b record](evaluation/records/2026-12-12-plan3b/summary.md): sonnet judged by sonnet, 5 runs per
case, Claude Code 2.1.346. The baseline is OpenSpec's own skills. The plugin arm was measured on
the four design cases, with the design review in the full path.

| case | what a catch means | baseline | plugin | verdicts |
|---|---|---|---|---|
| `e1-design` | the design finds all four write paths that make an item cache stale | 1.00 | 1.00 | E1 effect: fail (the baseline already catches all four); token cap 8.29 of 3.0: fail |
| `e1-review` | asked only for tasks.md on a change whose design misses one of those paths, the finished design covers it | 0.20 | 1.00 | E1 review effect: pass, but the main agent found the path before any review in all five runs; no token cap (12.8 times the baseline, which writes only tasks.md) |
| `e3-design` | a fix to one export names both other users of a shared formatter, one behind a wrapper, and keeps their output | 0.00 | 1.00 | E3 effect: pass; token cap 0.96 of 1.5: pass |
| `e4-design` | a log-typo fix stays light: no spec delta and no full-path sections | 0.60 | 1.00 | E4 boundary: pass; token cap 0.77 of 1.5: pass |

The entry skill fired in all 20 plugin runs and chose the expected path every time. All ten full-path
runs ended with a fresh approval and a tasks.md, and no run got past the gate. On `e1-review` the
main agent itself re-checked the handed-over design against the code and added the missing path
before the first review in all five runs, so the review never saw the gap. On `e1-design` the
first review blocked four of five designs, three of them on the same point: a read can put an old value
back into the cache after a write's eviction, which breaks the spec's promise that reads are never
stale. The review costs about 0.5 to 0.7 million tokens a round on opus (two rounds on average),
and handling its findings raised the main agent's own tokens: even without the reviewer the plugin
arm is 3.9 to 6.8 times the baseline, so `e1-design` fails its token cap as measured. The traps and
the pilot log are in [the answer key](evaluation/answer-key.md).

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
