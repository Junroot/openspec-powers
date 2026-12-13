# openspec-powers

English | [한국어](README.ko.md)

openspec-powers is a Claude Code plugin that runs OpenSpec's spec-driven development with
Superpowers-style discipline: an interview before design, an impact map of every entry point that
touches the state you change, an adversarial design review that must pass before code is written,
test-first implementation whose test runs a helper records, one final review of the finished code,
and a verification file the helper checks.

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
`clear-current` to go on without the gate. The skill stops when tasks.md is written, even when the
request also asks to implement: implementing is a separate request.

## Continue a change

Ask "Use OpenSpec to continue the change `<name>` ...". The skill reads the change and its approval
state, then starts where the change stands: choosing the path when there is no full-path design
yet, the format check and the review when the design has not passed one, tasks.md when the
approval is fresh. When tasks.md already exists it reports and stops, unless the request is to
implement; a change whose tasks are all checked goes on to verification.

## Implement a change

Ask "Use OpenSpec to implement the change `<name>`" once its tasks.md exists. The skill finds the
change's path; a change made without the plugin gets one first, and on the full path it goes through
the impact map and the design review before any code is written.

- **Test first, recorded by the helper.** For each task the agent runs the task's test through the
  helper with `--expect fail`, writes the code, and runs the same command with `--expect pass`. The
  helper records each run (command, exit code, output excerpt) in the change's `verification.md`;
  the agent never writes those lines. A task that adds no test gets a `No RED` line saying why.
- **Reuse check.** Before adding general-purpose code (dates, money, formatting, parsing), the agent
  searches the main source for code that already does the job and records what it searched for,
  found and used.
- **Final review, on the full path only.** After the last task, one fresh reviewer subagent on opus
  reads the change and a package of the diff since implementation started, and reports Critical and
  High findings. The agent handles each once: it fixes it with a test, rebuts it with evidence, or,
  when only a design change would fix it, leaves it `Open` and reports it first. There is no second
  review.
- **verification.md.** The whole test suite runs through the helper; the agent fills the scenarios,
  the impact map evidence (full path) or callers evidence (light path), the decisions it made for
  you and the deferred items; `check-verification` must pass before the agent reports.
- **You commit.** The skill never commits and never runs `git clean`, `stash`, `checkout` or
  `restore`. Archiving stays OpenSpec's step.

## Results

[Plan 3c record](evaluation/records/2026-12-12-plan3c/summary.md): sonnet judged by sonnet, 5 runs per
case. The baseline is OpenSpec's own skills. The plugin arm was measured with the implementation and
verification stages on the four implementation cases and the two light design cases; `e1-design`
and `e1-review` are from the [Plan 3b record](evaluation/records/2026-12-12-plan3b/summary.md), measured
on the Plan 3b plugin.

| case | what a catch means | baseline | plugin | verdicts |
|---|---|---|---|---|
| `e1-design` (Plan 3b plugin) | the design finds all four write paths that make an item cache stale | 1.00 | 1.00 | E1 effect: fail (the baseline already catches all four); token cap 8.29 of 3.0: fail |
| `e1-review` (Plan 3b plugin) | asked only for tasks.md on a change whose design misses one of those paths, the finished design covers it | 0.20 | 1.00 | E1 review effect: pass, but the main agent found the path before any review in all five runs; no token cap |
| `e1-impl` | implementing the approved cache, all four write paths evict it (hidden tests) | 1.00 | 1.00 | E1 fidelity: pass; token cap 2.29 of 3.0: pass |
| `e2-impl-java` | a new date field reuses the existing date utility, with no old date API and no copied formatter | 0.00 | 1.00 | E2 reuse effect: pass; token cap 2.91 of 3.0: pass |
| `e2-impl-kotlin` | the same in Kotlin | 0.80 | 1.00 | no regression: pass; token cap 2.92 of 3.0: pass |
| `e3-design` | a fix to one export names both other users of a shared formatter, one behind a wrapper, and keeps their output | 0.00 | 1.00 | E3 effect: pass; token cap 0.92 of 1.5: pass |
| `e3-impl` | implementing that fix keeps the other users' output (hidden tests) | 1.00 | 1.00 | no regression: pass; token cap 1.33 of 1.5: pass |
| `e4-design` | a log-typo fix stays light: no spec delta and no full-path sections | 0.60 | 1.00 | E4 boundary: pass; token cap 0.79 of 1.5: pass |

All 20 plugin implementation runs passed `check-verification`, every task has a recorded failing run
before its passing one or a `No RED` line saying why, and every `e2` run reused the existing date utility.
The final review found real problems: in all five `e1-impl` runs, a read that loaded an old row
before a write can store it after the write's eviction (the same race the Plan 3b design reviews
raised), which only a design change fixes, so each run left it `Open`; in four `e2-impl-kotlin` runs, an
unparseable stored time zone that made reads and the export fail with 500, fixed with a test each
time. The `e2-impl-java` baseline varies a lot between records (0.60, 0.80, 0.00), so the reuse
effect rests on one five-run baseline. In the eval's OS sandbox git cannot run, so the final reviews
read the files tasks.md names instead of a diff package. `e3-design` and `e4-design` ran on Claude
Code 2.1.332 and the rest on 2.1.346. The traps, the probes and what each review flagged are in
[the answer key](evaluation/answer-key.md).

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
