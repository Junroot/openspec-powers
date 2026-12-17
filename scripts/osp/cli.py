"""`osp` command line: artifact checks, design review rounds and approval, current-change state, test-run records,
verification, doctor."""

import argparse
import json
import os
import sys
from datetime import datetime, timezone
from pathlib import Path
from typing import List, Optional

from osp.approval import approval_status, write_approval
from osp.design_check import check_design
from osp.doctor import doctor
from osp.report import Problem, emit
from osp.research import research_summary, start_research
from osp.settings import allow_web
from osp.review import ReviewLimit, latest_review, review_covers, start_review
from osp.state import (
    approval_path, clear_current, ensure_git_exclude, find_project_root, locate_change, read_current, research_path, reviews_path,
    write_current,
)
from osp.tasks_check import check_tasks
from osp.package import FinalReviewDone, record_start, start_final_review
from osp.testrun import DEFAULT_TIMEOUT, record_test, run_command
from osp.verification import VERIFICATION_FILE, check_verification, path_for, render_template

PLUGIN_ROOT = Path(__file__).resolve().parents[2]
TAIL_LINES = 20


def _error(message: str, code: int = 2) -> int:
    print("error: %s" % message, file=sys.stderr)
    return code


def _root(arg: Optional[str]) -> Optional[Path]:
    return Path(arg).resolve() if arg else find_project_root(Path.cwd())


def _exclude(root: Path) -> None:
    if ensure_git_exclude(root) == "failed":
        print(
            "warning: could not update the git exclude file; .openspec-powers/ and verification.md may show up in git status",
            file=sys.stderr,
        )


def _missing(path: Path) -> List[Problem]:
    return [Problem("missing-file", "%s does not exist" % path)]


def cmd_check_design(args) -> int:
    design = Path(args.change_dir) / "design.md"
    return emit(check_design(design) if design.is_file() else _missing(design))


def cmd_check_tasks(args) -> int:
    change = Path(args.change_dir)
    tasks = change / "tasks.md"
    if not tasks.is_file():
        return emit(_missing(tasks))
    design = change / "design.md"
    return emit(check_tasks(tasks, design if design.is_file() else None))


def _locate(change_dir: str):
    located = locate_change(Path(change_dir))
    if located is None:
        _error("%s is not a change directory (expected <project>/openspec/changes/<name>)" % change_dir)
    return located


def cmd_approve(args) -> int:
    located = _locate(args.change_dir)
    if located is None:
        return 2
    root, name = located
    change = Path(args.change_dir)
    design = change / "design.md"
    problems = check_design(design) if design.is_file() else _missing(design)
    if problems:
        emit(problems)
        return 1
    if research_summary(research_path(root, name)) is None:
        return _error("no prior-art research summary for %s; run research-start and the research step "
                      "(full-path.md step 3) first" % name, 1)
    latest = latest_review(reviews_path(root, name))
    if latest is None:
        return _error("no design review found; run review-start and the review first", 1)
    if latest.verdict != "pass":
        return _error("the latest review (round %d) did not pass" % latest.round, 1)
    if not review_covers(change, latest):
        return _error("design.md or specs changed after review round %d; review again" % latest.round, 1)
    _exclude(root)
    print(write_approval(change, approval_path(root, name), latest.round, datetime.now(timezone.utc)))
    return 0


def cmd_review_start(args) -> int:
    located = _locate(args.change_dir)
    if located is None:
        return 2
    root, name = located
    _exclude(root)
    try:
        path = start_review(Path(args.change_dir), reviews_path(root, name), new=args.new)
    except ReviewLimit as e:
        print(str(e), file=sys.stderr)
        return 1
    print(path)
    return 0


def cmd_research_start(args) -> int:
    located = _locate(args.change_dir)
    if located is None:
        return 2
    root, name = located
    _exclude(root)
    note = research_path(root, name)
    created = start_research(Path(args.change_dir), note, new=args.new)
    print(note)
    if not created:
        print("exists")
    return 0


def cmd_research_summary(args) -> int:
    located = _locate(args.change_dir)
    if located is None:
        return 2
    root, name = located
    summary = research_summary(research_path(root, name))
    if summary is None:
        return _error("no research summary for %s; run research-start and the research step first" % name, 1)
    print(summary)
    return 0


def cmd_approval_status(args) -> int:
    located = _locate(args.change_dir)
    if located is None:
        return 2
    root, name = located
    status = approval_status(Path(args.change_dir), approval_path(root, name))
    print(status.state)
    for path in status.changed:
        print("changed: %s" % path)
    return 0 if status.state == "fresh" else 1


def cmd_set_current(args) -> int:
    root = _root(args.root)
    if root is None:
        return _error("no openspec/ directory found from %s; pass --root" % Path.cwd())
    if not (root / "openspec" / "changes" / args.change).is_dir():
        return _error("change '%s' not found under %s" % (args.change, root / "openspec" / "changes"))
    try:
        _exclude(root)
        write_current(root, args.change, args.path)
    except ValueError as e:
        return _error(str(e))
    print("current change: %s (%s path)" % (args.change, args.path))
    return 0


def cmd_clear_current(args) -> int:
    root = _root(args.root)
    if root is None:
        return _error("no openspec/ directory found from %s; pass --root" % Path.cwd())
    clear_current(root)
    print("current change cleared")
    return 0


def cmd_exclude_state(args) -> int:
    root = _root(args.root)
    if root is None:
        return _error("no openspec/ directory found from %s; pass --root" % Path.cwd())
    print(ensure_git_exclude(root))
    return 0


def cmd_current(args) -> int:
    root = _root(args.root)
    current = read_current(root) if root is not None else None
    if current is None:
        print("none")
        return 1
    print("%s %s" % (current.change, current.path))
    return 0


def _recorded_path(root: Path, name: str) -> Optional[str]:
    current = read_current(root)
    return current.path if current is not None and current.change == name else None


def cmd_verification_start(args) -> int:
    located = _locate(args.change_dir)
    if located is None:
        return 2
    root, name = located
    path = _recorded_path(root, name)
    if path is None:
        return _error("run set-current %s --path full|light first" % name)
    change = Path(args.change_dir)
    verification = change / VERIFICATION_FILE
    if not verification.is_file():
        template = (PLUGIN_ROOT / "templates" / "verification.md").read_text(encoding="utf-8")
        verification.write_text(render_template(template, path), encoding="utf-8")
    _exclude(root)
    record_start(root, name, datetime.now(timezone.utc))
    print(verification.resolve())
    return 0


def cmd_test(args) -> int:
    if _locate(args.change_dir) is None:
        return 2
    try:
        recorded, message = record_test(Path(args.change_dir), args.task, args.expect, args.test_command,
                                        timeout=args.timeout, runner=_tail_runner)
    except ValueError as e:
        return _error(str(e))
    print(message)
    return 0 if recorded else 1


def _tail_runner(argv, cwd, timeout):
    """Run the test command and show the agent its last lines, never the whole output."""
    result = run_command(argv, cwd, timeout)
    lines = result.output.rstrip("\n").split("\n")
    print("\n".join(lines[-TAIL_LINES:]))
    return result


def cmd_final_review_start(args) -> int:
    located = _locate(args.change_dir)
    if located is None:
        return 2
    root, name = located
    _exclude(root)
    try:
        final, package = start_final_review(root, name, datetime.now(timezone.utc))
    except FinalReviewDone as e:
        print(str(e), file=sys.stderr)
        return 1
    print(final)
    print(package)
    return 0


def cmd_check_verification(args) -> int:
    located = _locate(args.change_dir)
    if located is None:
        return 2
    root, name = located
    change = Path(args.change_dir)
    path = path_for(change, _recorded_path(root, name))
    return emit(check_verification(change, path, reviews_path(root, name) / "final.md"))


def cmd_doctor(args) -> int:
    report = doctor(_root(args.root), os.environ)
    print(json.dumps(report, indent=2))
    return 0 if report["openspec_ok"] else 1


def cmd_allow_web(args) -> int:
    root = _root(args.root) or Path.cwd()
    result = allow_web(root)
    print(result)
    return 1 if result == "invalid" else 0


def build_parser() -> argparse.ArgumentParser:
    parser = argparse.ArgumentParser(prog="osp", description="openspec-powers helper")
    sub = parser.add_subparsers(dest="command", required=True)

    p = sub.add_parser("check-design", help="check design.md against the artifact contract")
    p.add_argument("change_dir")
    p.set_defaults(func=cmd_check_design)

    p = sub.add_parser("check-tasks", help="check tasks.md against the artifact contract")
    p.add_argument("change_dir")
    p.set_defaults(func=cmd_check_tasks)

    p = sub.add_parser("review-start", help="create the next design review round file and print its path")
    p.add_argument("change_dir")
    p.add_argument("--new", action="store_true", help="start a new review loop: delete earlier round files")
    p.set_defaults(func=cmd_review_start)

    p = sub.add_parser("research-start", help="create the prior-art research note and print its path")
    p.add_argument("change_dir")
    p.add_argument("--new", action="store_true", help="start over: delete the existing note")
    p.set_defaults(func=cmd_research_start)

    p = sub.add_parser("research-summary", help="print the research note's summary, or fail when it has none")
    p.add_argument("change_dir")
    p.set_defaults(func=cmd_research_summary)

    p = sub.add_parser("approve", help="record the design approval after a passing review of the current files")
    p.add_argument("change_dir")
    p.set_defaults(func=cmd_approve)

    p = sub.add_parser("approval-status", help="print missing, fresh, or stale")
    p.add_argument("change_dir")
    p.set_defaults(func=cmd_approval_status)

    p = sub.add_parser("set-current", help="record the change being worked on")
    p.add_argument("change")
    p.add_argument("--path", choices=["full", "light"], required=True)
    p.add_argument("--root")
    p.set_defaults(func=cmd_set_current)

    p = sub.add_parser("clear-current", help="forget the current change")
    p.add_argument("--root")
    p.set_defaults(func=cmd_clear_current)

    p = sub.add_parser("exclude-state", help="exclude .openspec-powers/ and verification.md through .git/info/exclude")
    p.add_argument("--root")
    p.set_defaults(func=cmd_exclude_state)

    p = sub.add_parser("current", help="print the current change and its path, or none")
    p.add_argument("--root")
    p.set_defaults(func=cmd_current)

    p = sub.add_parser("verification-start", help="create verification.md and record where implementation started")
    p.add_argument("change_dir")
    p.set_defaults(func=cmd_verification_start)

    p = sub.add_parser("test", help="run a task's test command after --; record it when it fails or passes as expected")
    p.add_argument("change_dir")
    p.add_argument("task", help="a task number from tasks.md, or 'full' for the whole suite")
    p.add_argument("--expect", choices=["fail", "pass"], required=True)
    p.add_argument("--timeout", type=int, default=DEFAULT_TIMEOUT, help="seconds (default %d)" % DEFAULT_TIMEOUT)
    p.set_defaults(func=cmd_test)

    p = sub.add_parser("final-review-start", help="write the final review file and the change package; print both paths")
    p.add_argument("change_dir")
    p.set_defaults(func=cmd_final_review_start)

    p = sub.add_parser("check-verification", help="check verification.md for missing runs and evidence")
    p.add_argument("change_dir")
    p.set_defaults(func=cmd_check_verification)

    p = sub.add_parser("doctor", help="report OpenSpec, schema, and Superpowers status as JSON")
    p.add_argument("--root")
    p.set_defaults(func=cmd_doctor)

    p = sub.add_parser("allow-web", help="allow WebSearch and WebFetch in .claude/settings.local.json")
    p.add_argument("--root")
    p.set_defaults(func=cmd_allow_web)
    return parser


def main(argv: List[str]) -> int:
    argv = list(argv)
    command: List[str] = []
    if argv and argv[0] == "test" and "--" in argv:
        split = argv.index("--")
        argv, command = argv[:split], argv[split + 1:]
    args = build_parser().parse_args(argv)
    args.test_command = command
    return args.func(args)
