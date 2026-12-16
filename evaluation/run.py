#!/usr/bin/env python3
"""Eval harness entry point. Subcommands: preflight, run, report."""

import argparse
import fnmatch
import json
import os
import re
import shutil
import subprocess
import sys
import tempfile
from datetime import datetime, timezone
from pathlib import Path
from typing import List, Tuple

sys.path.insert(0, str(Path(__file__).resolve().parent))

from osp_eval import collect as collect_mod, inputs as inputs_mod, report as report_mod, toolchain  # noqa: E402
from osp_eval.cases import CASES, allowed_tools  # noqa: E402
from osp_eval.grade import run_hidden_test  # noqa: E402
from osp_eval.suite import build_openspec_plugin, build_suite  # noqa: E402

REPO = Path(__file__).resolve().parents[1]
NO_MATCH_CASE = "__osp_preflight_no_match__"


def _version(text: str):
    found = re.search(r"(\d+)\.(\d+)(?:\.(\d+))?", text)
    return tuple(int(p or 0) for p in found.groups()) if found else None


def check_tool(name: str, cmd, minimum, run) -> str:
    """Return an error message, or "" when the tool runs and is new enough."""
    try:
        done = run(cmd, capture_output=True, text=True, stdin=subprocess.DEVNULL)
    except (OSError, subprocess.SubprocessError) as exc:
        return "%s not runnable: %s" % (name, exc)
    out = (done.stdout or "") + (done.stderr or "")
    if done.returncode != 0:
        return "%s exited %s" % (name, done.returncode)
    if minimum is not None:
        got = _version(out)
        if got is None or got < minimum:
            return "%s %s is older than %s" % (name, ".".join(map(str, got or ())) or "?", ".".join(map(str, minimum)))
    return ""


def check_suite_loads(suite: Path, repo: Path, run) -> str:
    """Load a suite in the eval tool at zero cost; "" when every case file parses."""
    cmd = [
        "claude", "plugin", "eval", str(repo), "--eval-dir", os.path.relpath(str(suite), str(repo)), "--ablation", "none",
        "--case", NO_MATCH_CASE, "--no-publish", "--trust-plugin", "--max-cost-usd", "0.01",
    ]
    try:
        done = run(cmd, capture_output=True, text=True, stdin=subprocess.DEVNULL, timeout=120)
    except (OSError, subprocess.SubprocessError) as exc:
        return "eval tool did not run: %s" % exc
    out = (done.stdout or "") + (done.stderr or "")
    if "Couldn't load" in out:
        return "eval tool could not load %s:\n%s" % (suite.name, out[-1500:])
    if "No eval cases found" not in out:
        return "eval tool gave no sign of loading %s:\n%s" % (suite.name, out[-1500:])
    return ""


def _fixture_copy(spec, repo: Path, tmp: Path, patch: bool) -> Path:
    work = tmp / ("green" if patch else "red")
    shutil.copytree(str(repo / "evaluation" / "fixtures" / spec.fixture), str(work),
                    ignore=shutil.ignore_patterns("target", ".m2", ".git"))
    if patch:
        solution = repo / "evaluation" / "hidden-tests" / spec.fixture / spec.change / "solution.patch"
        done = subprocess.run(["git", "apply", str(solution)], cwd=str(work), capture_output=True, text=True)
        if done.returncode != 0:
            raise RuntimeError("git apply failed: " + done.stderr)
    return work


def check_hidden_test(spec, repo: Path, tool_dir: Path, mvn=None):
    """Return (red_status, green_status): the bare fixture must not pass, the solved one must."""
    extra = {} if mvn is None else {"mvn": mvn}
    with tempfile.TemporaryDirectory() as tmp:
        red = run_hidden_test(_fixture_copy(spec, repo, Path(tmp), False), spec, repo, tool_dir, **extra)
        green = run_hidden_test(_fixture_copy(spec, repo, Path(tmp), True), spec, repo, tool_dir, **extra)
    return red, green


def preflight(args, run=subprocess.run, out=print) -> int:
    failures = []

    def report(label: str, error: str, ok_note: str = "") -> None:
        out("%-24s %s" % (label, ("FAIL: " + error) if error else "ok" + (" " + ok_note if ok_note else "")))
        if error:
            failures.append(label)

    jdk_arg = args.jdk or os.environ.get("JAVA_HOME")
    report("claude", check_tool("claude", ["claude", "--version"], None, run))
    report("openspec", check_tool("openspec", ["openspec", "--version"], (2, 4, 0), run))
    report("mvn", check_tool("mvn", ["mvn", "-v"], (3, 9, 0), run))
    report("git", check_tool("git", ["git", "--version"], None, run))
    jdk = Path(jdk_arg) if jdk_arg else None
    try:
        if jdk is None:
            raise ValueError("pass --jdk or set JAVA_HOME to a JDK 21")
        major = toolchain.jdk_major(jdk)
        report("jdk 21", "" if major == 21 else "JDK %d at %s" % (major, jdk))
    except (OSError, ValueError) as exc:
        report("jdk 21", str(exc))
    if failures:
        out("preflight: failed")
        return 1
    tool_dir = Path(args.tool_dir)
    if not tool_dir.parent.is_dir():
        report("toolchain", "%s does not exist; pass --tool-dir with a directory outside home, /Users and /tmp" % tool_dir.parent)
        out("preflight: failed")
        return 1
    try:
        toolchain.prepare(tool_dir, jdk, REPO, run)
        report("toolchain", "", str(tool_dir))
    except Exception as exc:
        report("toolchain", str(exc))
        out("preflight: failed")
        return 1
    for spec in (c for c in CASES if c.hidden_test):
        try:
            red, green = check_hidden_test(spec, REPO, tool_dir)
        except Exception as exc:  # any failure is one FAIL line, never a traceback
            report(spec.name, "%s: %s" % (type(exc).__name__, exc))
            continue
        report("%s RED" % spec.name, "" if red.status in ("failed", "compile_error") else
               "fixture alone gave %s\n%s" % (red.status, red.log_tail), "(%s)" % red.status)
        report("%s GREEN" % spec.name, "" if green.status == "passed" else
               "fixture + solution gave %s\n%s" % (green.status, green.log_tail))
    out_dir = REPO / "evaluation" / "out"
    try:
        out_dir.mkdir(parents=True, exist_ok=True)
        version = build_openspec_plugin(out_dir / "openspec-skills")
        report("openspec plugin", "", version)
    except Exception as exc:
        report("openspec plugin", "%s: %s" % (type(exc).__name__, exc))
    for arm in ("baseline", "plugin"):
        try:
            report("suite " + arm, check_suite_loads(build_suite(arm, out_dir, REPO, tool_dir), REPO, run))
        except Exception as exc:
            report("suite " + arm, "%s: %s" % (type(exc).__name__, exc))
    if failures:
        out("preflight: failed (%s)" % ", ".join(failures))
        return 1
    out("preflight: ok")
    return 0


def build_eval_command(repo: Path, eval_dir: str, output_dir: Path, runs: int, model: str, judge_model: str,
                       concurrency: int, max_cost_usd: float, case_glob=None, extra_tools=()):
    """The `claude plugin eval` command line; the target comes first and --allow-tools last."""
    cmd = [
        "claude", "plugin", "eval", str(repo), "--eval-dir", eval_dir, "--output-dir", str(output_dir),
        "--ablation", "none", "--runs", str(runs), "--model", model, "--judge-model", judge_model,
        "-j", str(concurrency), "--max-cost-usd", str(max_cost_usd),
        "--scaffold", "--keep-temp", "--trust-plugin", "--no-publish", "--threshold", "0",
    ]
    if case_glob:
        cmd += ["--case", case_glob]
    return cmd + ["--allow-tools", "Bash", "Write", "Edit", *extra_tools]


WEB_TOOLS = ("WebSearch", "WebFetch")


def web_tools_grant(args, out):
    """The web tools to grant: only when every selected case declares both; None when the selection is mixed."""
    selected = [c.name for c in CASES if (c.stage == "smoke") == bool(args.smoke)
                and (not args.case or fnmatch.fnmatchcase(c.name, args.case))]
    declaring = [n for n in selected if set(WEB_TOOLS) <= set(allowed_tools(REPO, n))]
    if declaring and len(declaring) < len(selected):
        others = [n for n in selected if n not in declaring]
        out("run: cases %s declare WebSearch and WebFetch and cases %s do not; run them separately with --case"
            % (", ".join(sorted(declaring)), ", ".join(sorted(others))))
        return None
    return WEB_TOOLS if declaring else ()


def run_suite(args, run=subprocess.run, out=print, collect_fn=collect_mod.collect, now=None, out_dir=None,
              build_plugin=build_openspec_plugin, make_suite=build_suite, warn=None,
              hash_inputs=inputs_mod.input_hashes) -> int:
    warn = warn or (lambda line: print(line, file=sys.stderr))
    if not (args.max_cost_usd and args.max_cost_usd > 0):
        out("run: refusing to start without --max-cost-usd > 0")
        return 2
    extra_tools = web_tools_grant(args, out)
    if extra_tools is None:
        return 2
    tool_dir = Path(args.tool_dir)
    out_dir = Path(out_dir) if out_dir else REPO / "evaluation" / "out"
    stamp = (now or datetime.now(timezone.utc)).strftime("%Y%m%dT%H%M%SZ")
    run_dir = out_dir / "runs" / ("%s-%s" % (stamp, args.arm))
    run_dir.mkdir(parents=True, exist_ok=True)
    openspec_version = build_plugin(out_dir / "openspec-skills")
    suite = make_suite(args.arm, out_dir, REPO, tool_dir, smoke=args.smoke)
    # Hash the inputs before the run starts, so an edit made while it runs is not credited to it.
    snapshot = hash_inputs(REPO, [c.name for c in CASES])
    cmd = build_eval_command(REPO, os.path.relpath(str(suite), str(REPO)), run_dir, args.runs, args.model,
                             args.judge_model, args.concurrency, args.max_cost_usd, args.case,
                             extra_tools)
    env = dict(os.environ)
    env["PATH"] = str(tool_dir / "jdk" / "bin") + os.pathsep + env.get("PATH", "")
    env["JAVA_HOME"] = str(tool_dir / "jdk")
    run(cmd, env=env, stdin=subprocess.DEVNULL)
    aggregate = run_dir / "aggregate-result.json"
    if not aggregate.is_file():
        out("run: no aggregate-result.json in %s" % os.path.relpath(str(run_dir), str(REPO)))
        return 1
    try:
        doc = collect_mod.load_aggregate(aggregate)  # rejects an unknown result format before anything is collected
    except collect_mod.AggregateFormatError as exc:
        out("run: %s; refusing to collect (kept sandboxes are left in place)" % exc)
        return 1
    records = collect_fn(aggregate, args.arm, REPO, tool_dir, run_dir / "artifacts")
    for r in records:
        if r.get("repo_access"):
            warn("WARNING: %s run %s touched the repo outside its sandbox: %s" % (r.get("case"), r.get("index"), "; ".join(r["repo_access"])))
    (run_dir / "runs.jsonl").write_text("".join(json.dumps(r) + "\n" for r in records), encoding="utf-8")
    meta = {
        "arm": args.arm, "model": args.model, "judge_model": args.judge_model, "runs": args.runs,
        "claude_version": doc.get("claudeVersion"), "openspec_version": openspec_version,
        "started": doc.get("startedAt"), "partial": bool(doc["partial"]), "cost_usd": doc.get("costUsd"),
        "inputs": {k: snapshot[k] for k in sorted({r["case"] for r in records}) + ["plugin"] if k in snapshot},
    }
    (run_dir / "meta.json").write_text(json.dumps(meta, indent=2) + "\n", encoding="utf-8")
    out("run: %d records in %s (cost %s, partial=%s)" % (
        len(records), os.path.relpath(str(run_dir), str(REPO)), meta["cost_usd"], meta["partial"]))
    summary = report_mod.summarize(records)
    out(report_mod.render(summary, report_mod.verdicts(summary, meta["partial"]), [meta], "en", records=records))
    return 0


def _private_patterns():
    items = [("<home dir>", re.escape(str(Path.home())))]
    items += [(p, re.escape(p)) for p in ("/Users/", "/home/", "/private/", "/tmp/", "/var/folders/")]
    items.append(("<email>", r"[\w.+-]+@[\w-]+\.[\w.]+"))
    return [(label, re.compile(pat)) for label, pat in items]


def read_run_dir(path: Path) -> List[Tuple[dict, str]]:
    """Read a run dir (meta.json, runs.jsonl) or a record dir (<arm>.meta.json, <arm>.runs.jsonl) as (meta, runs text) pairs."""
    path = Path(path)
    if (path / "meta.json").is_file():
        meta = json.loads((path / "meta.json").read_text(encoding="utf-8"))
        return [(meta, (path / "runs.jsonl").read_text(encoding="utf-8"))]
    pairs = []
    for meta_file in sorted(path.glob("*.meta.json")) if path.is_dir() else []:
        arm = meta_file.name[:-len(".meta.json")]
        runs_file = path / ("%s.runs.jsonl" % arm)
        if not runs_file.is_file():
            raise ValueError("%s has no %s" % (meta_file.name, runs_file.name))
        meta = json.loads(meta_file.read_text(encoding="utf-8"))
        if meta.get("arm") != arm:
            raise ValueError("%s names arm %r" % (meta_file.name, meta.get("arm")))
        pairs.append((meta, runs_file.read_text(encoding="utf-8")))
    if not pairs:
        raise ValueError("no meta.json or <arm>.meta.json in %s" % path.name)
    return pairs


def report_runs(args, out=print) -> int:
    """Merge run dirs and record dirs into summary.md, summary.ko.md, <arm>.runs.jsonl and <arm>.meta.json under --out.

    Several sources of one arm are merged case by case (report_mod.merge_parts): only when their cases do not
    overlap and their input hashes match the repo now."""
    by_arm = {}  # type: dict
    for name in args.run_dirs:
        src = Path(name)
        try:
            pairs = read_run_dir(src)
            parsed = [[json.loads(line) for line in text.splitlines() if line.strip()] for _, text in pairs]
        except (OSError, ValueError) as exc:
            out("report: cannot read %s: %s" % (src.name, exc))
            return 1
        for (meta, _text), recs in zip(pairs, parsed):
            by_arm.setdefault(meta.get("arm"), []).append((meta, recs, src.name))
    records, metas, copies = [], [], []
    for arm, parts in by_arm.items():
        if len(parts) == 1:
            meta, recs, _ = parts[0]
        else:
            cases = sorted({r.get("case") for _, rs, _ in parts for r in rs})
            try:
                meta, recs = report_mod.merge_parts(arm, [(m, rs) for m, rs, _ in parts],
                                                    inputs_mod.input_hashes(REPO, cases),
                                                    allow_mixed_claude=getattr(args, "allow_mixed_claude", False))
            except ValueError as exc:
                out("report: cannot merge arm %s from %s: %s" % (arm, ", ".join(n for _, _, n in parts), exc))
                return 1
        records += recs
        metas.append(meta)
        copies.append(("%s.runs.jsonl" % arm, "".join(json.dumps(r) + "\n" for r in recs)))
        copies.append(("%s.meta.json" % arm, json.dumps(meta, indent=2) + "\n"))
    summary = report_mod.summarize(records)
    incomparable = report_mod.comparability(metas)
    if getattr(args, "allow_mixed_claude", False):
        incomparable = [f for f in incomparable if f != "claude_version"]
    verdict_list = report_mod.verdicts(summary, any(m.get("partial") for m in metas), incomparable)
    outputs = [("summary.md", report_mod.render(summary, verdict_list, metas, "en", incomparable, records)),
               ("summary.ko.md", report_mod.render(summary, verdict_list, metas, "ko", incomparable, records))] + copies
    for fname, text in outputs:
        for label, pattern in _private_patterns():
            if pattern.search(text):
                out("report: refusing to write: %s matches the private pattern %s (upstream bug; nothing written)" % (fname, label))
                return 1
    dest = Path(args.out)
    dest.mkdir(parents=True, exist_ok=True)
    for fname, text in outputs:
        (dest / fname).write_text(text, encoding="utf-8")
    out("report: wrote summary.md, summary.ko.md and %d arm files to %s" % (len(copies), dest.name))
    return 0


def main(argv=None, run=subprocess.run, out=print) -> int:
    parser = argparse.ArgumentParser(prog="run.py")
    sub = parser.add_subparsers(dest="command", required=True)
    pre = sub.add_parser("preflight", help="check tools, toolchain, hidden tests and suites")
    pre.add_argument("--jdk", help="JDK 21 home (default: $JAVA_HOME)")
    pre.add_argument("--tool-dir", default=str(toolchain.DEFAULT_TOOL_DIR))
    go = sub.add_parser("run", help="run one arm's suite and collect records")
    go.add_argument("--arm", required=True, choices=("baseline", "plugin"))
    go.add_argument("--max-cost-usd", type=float, default=None, help="required cost ceiling")
    go.add_argument("--runs", type=int, default=5)
    go.add_argument("--model", default="sonnet")
    go.add_argument("--judge-model", default="sonnet")
    go.add_argument("-j", "--concurrency", type=int, default=2)
    go.add_argument("--case", help="case name glob")
    go.add_argument("--smoke", action="store_true", help="run only the smoke case")
    go.add_argument("--jdk", help="JDK 21 home (the toolchain must already be prepared)")
    go.add_argument("--tool-dir", default=str(toolchain.DEFAULT_TOOL_DIR))
    rep = sub.add_parser("report", help="summarize run dirs against the spec 6.9 criteria")
    rep.add_argument("run_dirs", nargs="+", metavar="run_dir")
    rep.add_argument("--out", required=True, help="output directory, e.g. evaluation/records/<date>-<arm>")
    rep.add_argument("--allow-mixed-claude", action="store_true",
                     help="compare runs made on different Claude Code versions; the summary names every version")
    args = parser.parse_args(argv)
    if args.command == "report":
        return report_runs(args, out=out)
    if args.command == "run":
        return run_suite(args, run=run, out=out)
    return preflight(args, run=run, out=out)


if __name__ == "__main__":
    sys.exit(main())
