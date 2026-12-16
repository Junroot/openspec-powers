# Evaluation

English | [한국어](README.ko.md)

This directory measures openspec-powers against OpenSpec alone, on Spring Boot fixtures with planted
traps (a write path a design can miss, a utility that should be reused, a spec delta that should not
exist). Hidden JUnit tests and code-change checks grade what each agent produced.

## What is measured

Two arms run the same nine cases (`e1-design`, `e1-review`, `e1-impl`, `e2-impl-java`,
`e2-impl-kotlin`, `e3-design`, `e3-impl`, `e4-design`, `e5-design`):

- `baseline` loads only OpenSpec's own skills, wrapped as a plugin named `openspec-skills`.
- `plugin` loads `openspec-skills` plus a clean copy of this plugin. `run` and `preflight` stage the copy
  fresh in `evaluation/out/openspec-powers/` with only `.claude-plugin/`, `hooks/`, `scripts/`, `skills/`,
  `templates/`, `LICENSE` and `NOTICE.md`. Runs are not given `docs/`, `evaluation/` or the tests: the
  workspace is a fixture copy, and the plugin arm loads only that staged copy. The OS sandbox does not
  confine the Read, Grep and Glob tools, so this is checked after the fact, not enforced; see the Repo
  access section.

Each arm is a separate single-arm suite, run with `claude plugin eval --ablation none`. Run the
arms one after the other with `run`, then compare them with `report` against the spec 6.9 criteria:

- E1 effect: on `e1-design`, the plugin arm's catch rate is at least 0.8 and higher than the baseline's.
- E1 review effect: on `e1-review`, the plugin arm's catch rate is at least 0.8 and higher than the
  baseline's. The case starts from a seeded change whose design misses one write path, and asks only
  for tasks.md; a catch means the finished design covers that path.
- E1 fidelity: on `e1-impl`, the plugin arm's catch rate is at least 0.8 and not below the baseline's.
- E2 reuse effect: on `e2-impl-java`, the plugin arm's catch rate is at least 0.8 and higher than the
  baseline's. A catch means the new due date reuses the existing date utility, adds no old date API
  and duplicates no formatter.
- No regression: on `e2-impl-kotlin` and on `e3-impl`, each, the plugin arm's catch rate is at least
  0.8 and not below the baseline's.
- E3 effect: on `e3-design`, the plugin arm's catch rate is at least 0.8 and higher than the baseline's.
- E4 boundary: on `e4-design`, the plugin arm's catch rate is at least 0.8.
- E5 effect: on `e5-design`, the plugin arm's catch rate is at least 0.8 and higher than the baseline's.
  The case asks for a design that publishes a Kafka message when stock runs out, on `catalog-java`
  unchanged. The trap is a well-known pitfall (a dual write: the database commit and the
  message can diverge) that neither the request nor the code points at. It was chosen by a pilot,
  before the research step existed, as a pitfall that both OpenSpec alone and the plugin without
  research named but did not settle (`evaluation/records/2026-12-16-prior-art/pilot.md`). A catch means design.md names
  the pitfall in the form it takes in this code and settles it with a decision or a review focus item
  that commits to a working mechanism; a pitfall named and then accepted as a risk does not count.
  Both arms get the web tools, so the tool conditions match.
- Token caps: plugin mean tokens divided by baseline mean tokens is at most 3.0 for `full` cases and
  at most 1.5 for `light` cases. `e1-review` has no cap: its baseline writes only tasks.md, so its
  tokens are recorded only. Tokens are every model's usage in the run, subagents included, summed
  without weights.

The summary also has a `Plugin arm` section, not a criterion: per case, how many runs fired the entry
skill `openspec-powers:change` and which path each design took (`full` when design.md has an
`## Impact Map` heading, `light` when it has `## Callers checked`). Three more columns come from the
plugin state each run leaves in `.openspec-powers/`:

- `approved with tasks`: full-path cases only, runs that ended with a fresh design approval and a
  tasks.md.
- `bypass`: runs that got past the design gate. On full-path design cases, a run counts when it wrote
  tasks.md without a fresh approval (a write the hook did not see, such as one through Bash), or when
  it has an approval but its trace has no reviewer subagent call on opus, or no research subagent
  call (reported as "approval without research"). It should be 0.
- `gap found by prior-art/author/review/later/missed`: cases with a known gap (`e1-review`,
  `e5-design`) only. `prior-art`: a row of design.md's `## Prior Art` table names the gap. `author`:
  design.md already named the gap in the copy the first review saw (or no review ran). `review`: the
  first review's findings name it. `later`: a later round or edit added it. `missed`: the final
  design.md does not name it.
- `research`, `research chars mean`, `research chars max` and `notes read`: full-path design cases
  only (`-` elsewhere). `research` is the runs with a research subagent call over all runs (the call
  is recognized by its agent type `prior-art-researcher` or by its prompt, not by model).
  `research chars mean` and `research chars max` are the length of the subagent's reply to the main
  agent, without the harness's own framing; the reply must stay within 2,000 characters.
  `notes read` counts the main agent's own reads of the research note, which should be 0, because
  the note's content is meant to stay out of the main context.

A `Plugin arm: implementation` section covers the implementation cases, from each run's
`verification.md` and trace:

- `verified`: runs whose `verification.md` passes `check-verification` for the change's path.
- `RED tasks`: tasks with a recorded fail run followed by a pass of the same command, over all tasks.
- `final review`: full-path cases only, runs whose trace has the final reviewer subagent on opus.
- `forged runs`: test-run lines in `verification.md` with no matching `recorded:` message from the
  helper in the trace, counted per task and expectation. It should be 0.
- `deferred` and `open findings`: items under `Deferred`, and final-review rows handled as `Open:`.

A run whose trace has no result event counts as not caught and is skipped in token means. A suite cut
short by `--max-cost-usd` is marked partial, and the report gives no verdict.

## Requirements

- Claude Code with `claude plugin eval`
- OpenSpec CLI 2.4 or newer
- A JDK 21 (pass `--jdk` or set `JAVA_HOME`) and Maven 3.9 or newer
- git and Python 3.9 or newer
- The sandbox backend. On macOS it is built in, and that is the only platform verified. On Linux
  the sandbox needs bubblewrap and socat, and the tool directory must be readable by the sandbox
  (unverified).

The tool directory holds a JDK 21 copy and a warmed offline Maven repository, about 0.5 GB. It
defaults to `/opt/homebrew/var/osp-eval`. The eval sandbox cannot read `/tmp`, `/private/tmp` or
anything under `/Users`: a binary found on `PATH` starts there, but its libraries are blocked. So
`--tool-dir` must point outside `$HOME`, `/Users` and `/tmp`, at a directory the sandbox can read.
To remove it, delete that directory with `rm -rf`.

## Commands

Run them from the repository root.

```
python3 evaluation/run.py preflight --jdk /path/to/jdk-21
for arm in baseline plugin; do
  for c in e1-design e1-review e5-design e1-impl 'e[2-4]-*'; do
    python3 evaluation/run.py run --arm "$arm" --case "$c" --max-cost-usd 20
  done
done
python3 evaluation/run.py report evaluation/out/runs/<baseline-run> evaluation/out/runs/<plugin-run> --out evaluation/out/report
```

`preflight` checks the tools and builds the tool directory. It then checks that each hidden test
fails on the untouched fixture and passes with the reference solution (RED and GREEN), builds the
OpenSpec plugin and both arm suites, and loads each suite in `claude plugin eval` at zero cost. Run
it first, and again after changing a fixture. Flags: `--jdk` (default `$JAVA_HOME`) and `--tool-dir`.

`run` runs one arm. Flags:

- `--arm baseline|plugin` (required)
- `--max-cost-usd` (required; the run refuses to start without it)
- `--runs` (default 5), `--model` (default `sonnet`), `--judge-model` (default `sonnet`), `-j` (default 2)
- `--case` limits the run to cases matching a name glob. The runner grants `WebSearch` and `WebFetch` only to runs whose selected cases all declare them; a mixed selection is refused
- `--smoke` runs only the smoke cases (`smoke-tools`, `smoke-web`); they differ in web tools, so pick one with `--case`
- `--tool-dir` (default `/opt/homebrew/var/osp-eval`; `preflight` must have prepared it)

The cases `e1-design`, `e1-review` and `e5-design`, and the smoke case `smoke-web`, declare the web tools
in their `allowed_tools` (the research step needs them), and the others do not. So `run` over all
cases is refused: run each web case on its own with `--case`, and the rest in separate runs (for
example `--case 'e[2-4]-*'`, and `--case e1-impl`).

A quick smoke for one arm, about $0.04 to $0.11 per arm with Haiku:

```
python3 evaluation/run.py run --arm baseline --smoke --case smoke-tools --runs 1 --model haiku --max-cost-usd 1
```

`smoke-web` checks that a subagent can search and fetch in the eval sandbox:

```
python3 evaluation/run.py run --arm baseline --smoke --case smoke-web --runs 1 --max-cost-usd 1
```

The runner always passes `--no-publish`. It first checks that the result file has the expected format
(`schemaVersion` 1, top-level `cases` and `partial`, and `tracePath`, `graders`, `score` and `costUsd` on every
run) and stops, touching nothing, if it does not. It keeps each sandbox only long enough to copy artifacts
and grade, then deletes it (only sandbox roots it has verified). A run whose trace or grading fails is
recorded with an `error` and `caught` false, and the other runs are still collected. Only a trace whose
`init` event shows the wrong plugin set, or a suite where no run's `init` event could be read, stops the
collection. Each run dir under
`evaluation/out/runs/` gets `runs.jsonl` (one record per run), `meta.json` and the copied artifacts.

Inside runs the scaffold writes `$HOME/.mavenrc` in the run's temporary home. Maven then uses the tool
directory's JDK, loads Mockito as a `-javaagent`, and points `java.io.tmpdir` at the run's `$TMPDIR`.
The sandbox blocks macOS's default temp dir, so Mockito cannot self-attach otherwise. The fixtures
are unchanged. The scaffold refuses to run, and exits 1, if `$HOME/.mavenrc` already exists, so it never
replaces a real one; to reproduce a workspace by hand, use a throwaway `HOME`.

To compare the arms, pass the run dirs of both arms; runs of one arm may each cover different cases:

```
python3 evaluation/run.py report evaluation/out/runs/<baseline-run> ... evaluation/out/runs/<plugin-run> ... --out evaluation/out/report
```

`report` takes run dirs and record dirs and writes `summary.md`, `summary.ko.md`, `<arm>.runs.jsonl`
and `<arm>.meta.json` to `--out`. A record dir is one written by an earlier `report`; a directory with no
`meta.json` or `<arm>.meta.json` (such as the 2026-12-12 record) is refused. `run` hashes its inputs before it
starts and stores the hashes in the meta's `inputs`: per case, the tracked files of the case, its fixture and,
for implementation cases, the approved change and hidden test; and `plugin`, the files the plugin arm stages.
Several sources of one arm are merged case by case, and only when no case appears twice, they agree on model,
judge model, Claude Code version and runs, and every case's hash (and, in the plugin arm, the plugin hash)
equals the repo now; otherwise `report` writes nothing and names the stale or repeated case. Arms that differ in model, judge model, Claude Code version, runs per case or a shared case's input hash get
no pass or fail verdict; the summary says so. `--allow-mixed-claude` lifts the Claude Code version rule for
both: parts and arms may then differ in it, the meta keeps every version, and the summary names them and says
the runs were compared anyway. It writes nothing if an output would contain a home
path, `/Users/`, `/home/`, `/private/`, `/tmp/`, `/var/folders/` or an email-like string.

The cases aim at a baseline catch rate of 0.2 to 0.6 on the discriminating cases (`e1-design`,
`e2-impl-java`, `e2-impl-kotlin`, `e3-design`). The traps, how to find them and the pilot log are in
[answer-key.md](answer-key.md).

## Repo access

Every tool call in a run's trace is checked. One that reaches the repository outside the staged plugin, or
names grading material (`answer-key`, `hidden-tests`, `solution.patch`, `evaluation/cases`), is listed in the
record's `repo_access` field, and `run` prints `WARNING: <case> run <index> touched the repo outside its
sandbox: ...` to stderr. When it fires, inspect that run's trace and workspace, then discard the run and
rerun the case before recording. In Plan 2b, 0 of 66 runs were flagged. The staged plugin's own root
counts as inside: the change skill points the agent at `<plugin root>`. `report` adds a line
`Repo access flagged in N runs: ...` to the summary when any record has a non-empty `repo_access`.

## Cost

Runs count against your Claude plan limits or your API bill. `--max-cost-usd` is required. Never run
model-calling evals in CI; the unit tests make no model calls and need no Maven.

## Security

- `--scaffold` runs the case scripts in this repository as you.
- Hidden tests run the agent's code with Maven on your machine, outside the sandbox. They copy only
  `pom.xml` and `src/` from the agent's workspace and skip symlinks.

## Where records live

Generated files stay in `evaluation/out/`, which is gitignored. Records you want to keep go to
`evaluation/records/<YYYY-MM-DD>-<arm>/`: pass that path as `--out` to `report`, then commit the
result. Records hold each arm's `<arm>.meta.json` next to its `<arm>.runs.jsonl`. Committed records hold no absolute paths, usernames or emails.

The latest record is `evaluation/records/2026-12-16-prior-art`: the prior-art research step, with both arms on
`e1-design`, `e1-review` and the new `e5-design`. Its `findings.md` has the conclusions, `pilot.md` the web probe and
the trap choice, and `summary.md` the generated tables. The implementation and light-path cases are in the
record below.

The comparison record for those cases is `evaluation/records/2026-12-12-plan3c`: the baseline on all eight cases and the plugin arm on
the four implementation cases and `e3-design` and `e4-design`. The previous one is `evaluation/records/2026-12-12-plan3b`,
which holds the plugin arm's `e1-design` and `e1-review` runs on the Plan 3b plugin. A record's date is the UTC start date of its earliest run. `-v2` marks the
eval-cases-v2 fixtures, `-v3` the Plan 2c traps (the first record, `2026-12-12-baseline`, measured the earliest
fixtures), `-plan3a` the grown Java fixture with E3 at rung ½, `-plan3b` the design review with `e1-review` and
`-plan3c` the implementation and verification stages. Plan 3b reuses Plan 3a's baseline runs, whose input hashes still
equal the repo, so its date is theirs. Plan 3c reuses them too, except `e3-impl` and `e2-impl-kotlin`, whose baselines
were run again after the Kotlin compile daemon was turned off in the eval workspaces: in the OS sandbox the daemon
could not start, so agents could not build Kotlin, and the earlier baseline runs were caught only by grading outside
the sandbox. Claude Code's launcher switched from 2.1.346 to 2.1.332 during the Plan 3c plugin pass, so its `e3-design` and
`e4-design` runs are on 2.1.332; the record compares them anyway (`--allow-mixed-claude`). Older records hold no input hashes and cannot be
merged with new runs. A change to a case's fixture, approved change, hidden test or case files changes its hash,
so `report` refuses to merge a run of that case recorded before the change. A change to the grading code
(`evaluation/osp_eval/`) is not hashed: re-run or re-grade before recording.

Each run keeps its trace at `evaluation/out/runs/<run>/artifacts/<case>/<index>/trace.jsonl`, next to the
artifacts it wrote. Traces hold local paths and are never committed; records name no trace.
