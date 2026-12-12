# Evaluation

English | [한국어](README.ko.md)

This directory measures openspec-powers against OpenSpec alone, on Spring Boot fixtures with planted
traps (a write path a design can miss, a utility that should be reused, a spec delta that should not
exist). Hidden JUnit tests and code-change checks grade what each agent produced.

## What is measured

Two arms run the same seven cases (`e1-design`, `e1-impl`, `e2-impl-java`, `e2-impl-kotlin`,
`e3-design`, `e3-impl`, `e4-design`):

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
- E1 fidelity: on `e1-impl`, the plugin arm's catch rate is at least 0.8 and not below the baseline's.
- Token caps: plugin mean tokens divided by baseline mean tokens is at most 3.0 for `full` cases and
  at most 1.5 for `light` cases.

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
python3 evaluation/run.py run --arm baseline --max-cost-usd 20
python3 evaluation/run.py run --arm plugin --max-cost-usd 20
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
- `--case` limits the run to cases matching a name glob
- `--smoke` runs only the `smoke-tools` case
- `--tool-dir` (default `/opt/homebrew/var/osp-eval`; `preflight` must have prepared it)

A quick smoke for one arm, about $0.04 to $0.11 per arm with Haiku:

```
python3 evaluation/run.py run --arm baseline --smoke --runs 1 --model haiku --max-cost-usd 1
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

To compare a recorded baseline with a fresh plugin run, pass the record dir and the plugin run dir:

```
python3 evaluation/run.py report evaluation/records/2026-12-12-baseline-v3 evaluation/out/runs/<plugin-run> --out evaluation/out/report
```

`report` takes one run dir or record dir per arm and writes `summary.md`, `summary.ko.md`, `<arm>.runs.jsonl`
and `<arm>.meta.json` to `--out`. A record dir is one written by an earlier `report`; a directory with no
`meta.json` or `<arm>.meta.json` (such as the 2026-12-12 record) is refused. It rejects two sources of the
same arm. Arms that differ in model, judge model, Claude Code version or runs per case get no pass or fail
verdict; the summary says so. It writes nothing if an output would contain a home
path, `/Users/`, `/home/`, `/private/`, `/tmp/`, `/var/folders/` or an email-like string.

The cases aim at a baseline catch rate of 0.2 to 0.6 on the discriminating cases (`e1-design`,
`e2-impl-java`, `e2-impl-kotlin`, `e3-design`). The traps, how to find them and the pilot log are in
[answer-key.md](answer-key.md).

## Repo access

Every tool call in a run's trace is checked. One that reaches the repository outside the staged plugin, or
names grading material (`answer-key`, `hidden-tests`, `solution.patch`, `evaluation/cases`), is listed in the
record's `repo_access` field, and `run` prints `WARNING: <case> run <index> touched the repo outside its
sandbox: ...` to stderr. When it fires, inspect that run's trace and workspace, then discard the run and
rerun the case before recording. In Plan 2b, 0 of 66 runs were flagged. `report` adds a line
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

The baseline Plan 3 compares against is `evaluation/records/2026-12-12-baseline-v3`. A record's date is the
UTC start date of the run. `-v2` marks the eval-cases-v2 fixtures and `-v3` the Plan 2c traps (the first record,
`2026-12-12-baseline`, measured the earliest fixtures). The v3 `e3-design` results were graded before the
statement graders were corrected; the answer key gives the corrected rate. Before the arms are compared on `e3-design`,
record a separate `e3-design` baseline (`run --arm baseline --case e3-design`) and pass that run dir to `report` with an `e3-design` plugin run, or re-record the whole baseline, because `report` takes one source per arm. Any change to the fixtures, approved changes, hidden tests, cases or grading
requires re-recording the baseline before the arms are compared, because `report` cannot detect such a
change.
