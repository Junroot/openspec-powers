#!/usr/bin/env python3
"""Eval harness entry point. Subcommands: preflight."""

import argparse
import os
import re
import shutil
import subprocess
import sys
import tempfile
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent))

from osp_eval import toolchain  # noqa: E402
from osp_eval.cases import CASES  # noqa: E402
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


def main(argv=None) -> int:
    parser = argparse.ArgumentParser(prog="run.py")
    sub = parser.add_subparsers(dest="command", required=True)
    pre = sub.add_parser("preflight", help="check tools, toolchain, hidden tests and suites")
    pre.add_argument("--jdk", help="JDK 21 home (default: $JAVA_HOME)")
    pre.add_argument("--tool-dir", default=str(toolchain.DEFAULT_TOOL_DIR))
    args = parser.parse_args(argv)
    return preflight(args)


if __name__ == "__main__":
    sys.exit(main())
