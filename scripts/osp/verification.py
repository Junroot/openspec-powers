"""The change's verification.md: test-run records written by the helper, evidence tables written by the agent,
and the completeness check that `check-verification` runs (parent spec 6.6, Plan 3c spec 5.4)."""

import re
from pathlib import Path
from typing import Dict, List, NamedTuple, Optional, Tuple

from osp.design_check import decision_ids
from osp.md import parse_table, read_text, sections, strip_comments
from osp.report import Problem
from osp.tasks_check import parse_task_lines

VERIFICATION_FILE = "verification.md"
RUNS = "Test Runs"
NO_RED = "No RED"
REUSE = "Reuse Check"
SCENARIOS = "Scenarios"
IMPACT = "Impact Map Evidence"
CALLERS = "Callers Evidence"
DECISIONS = "Decisions"
FINAL = "Final Review"
FOR_YOU = "Decisions Made For You"
DEFERRED = "Deferred"
FULL_ONLY = (IMPACT, DECISIONS, FINAL)
LIGHT_ONLY = (CALLERS,)
REQUIRED_TEXT = (REUSE, FOR_YOU, DEFERRED)

_RUN = re.compile(r"^- (\d+(?:\.\d+)*|full) (fail|pass): `(.*)` → exit (-?\d+) at (\S+)\s*$")
_NO_RED = re.compile(r"^\s*[-*]\s+(\d+(?:\.\d+)*)\s*:\s*\S")
_SCENARIO = re.compile(r"^####\s+Scenario:\s*(.+?)\s*$", re.M)
_HEADING2 = re.compile(r"^#{1,2}\s")
_BULLET = re.compile(r"^\s*[-*]\s+(.*\S)\s*$")
_BACKTICKED = re.compile(r"`([^`]+)`")
_VERDICT = re.compile(r"^[*_\s]*verdict\s*:?[*_\s]*:?\s*(pass|blocked)(?![a-z])(?:\s*\(\s*(\d+)\s+findings?\s*\))?", re.I)
_EMPTY = {"", "-", "—", "–"}
_OPEN = re.compile(r"\bopen\s*:", re.I)


class TestRun(NamedTuple):
    task: str  # a task number such as "1.1", or "full"
    expect: str  # "fail" or "pass"
    command: str
    exit_code: int
    at: str  # UTC, YYYY-MM-DDTHH:MM:SSZ


def render_template(template_text: str, path: str) -> str:
    """The template with only the sections of `path` ("full" or "light")."""
    drop = LIGHT_ONLY if path == "full" else FULL_ONLY
    out: List[str] = []
    keep = True
    for line in template_text.split("\n"):
        if line.startswith("## "):
            keep = line[3:].strip() not in drop
        elif line.startswith("# "):
            keep = True
        if keep:
            out.append(line)
    return "\n".join(out)


def _format(run: TestRun, excerpt: List[str]) -> List[str]:
    lines = ["- %s %s: `%s` → exit %d at %s" % (run.task, run.expect, run.command, run.exit_code, run.at)]
    lines += ["  > " + line.replace("<!--", "<! --") for line in excerpt]
    return lines


def append_run(verification: Path, run: TestRun, excerpt: List[str]) -> None:
    """Add the run line (and its excerpt) at the end of the `## Test Runs` section."""
    lines = read_text(verification).split("\n")
    start = next((i for i, line in enumerate(lines) if line.strip() == "## " + RUNS), None)
    if start is None:
        raise ValueError("%s has no '## %s' section" % (verification, RUNS))
    end = next((i for i in range(start + 1, len(lines)) if _HEADING2.match(lines[i])), len(lines))
    last = end - 1
    while last > start and not lines[last].strip():
        last -= 1
    new = lines[:last + 1] + [""] if last == start else lines[:last + 1]
    new += _format(run, excerpt)
    new += [""] + lines[end:] if end < len(lines) else [""]
    verification.write_text("\n".join(new), encoding="utf-8")


def parse_runs(text: str) -> List[TestRun]:
    body = sections(strip_comments(text), 2).get(RUNS, "")
    runs = []
    for line in body.split("\n"):
        m = _RUN.match(line)
        if m:
            runs.append(TestRun(m.group(1), m.group(2), m.group(3), int(m.group(4)), m.group(5)))
    return runs


def final_verdict(path: Path) -> Optional[Tuple[str, int]]:
    """("pass", 0) or ("blocked", n) from the file's last non-blank line; None when unreadable or absent."""
    try:
        lines = [line for line in read_text(path).split("\n") if line.strip()]
    except (OSError, UnicodeDecodeError):
        return None
    m = _VERDICT.match(lines[-1].strip()) if lines else None
    if not m:
        return None
    if m.group(1).lower() == "pass":
        return ("pass", 0)
    return ("blocked", int(m.group(2)) if m.group(2) else 1)


def _norm(cell: str) -> str:
    return re.sub(r"\s+", " ", cell.replace("`", "").strip().lower())


def _filled(cell: str) -> bool:
    return cell.strip() not in _EMPTY


def _rows(secs: Dict[str, str], section: str) -> List[List[str]]:
    _header, rows = parse_table(secs.get(section, ""))
    return [r for r in rows if r and _filled(r[0])]


def _red_ok(runs: List[TestRun], task: str) -> bool:
    for i, run in enumerate(runs):
        if run.task == task and run.expect == "fail":
            if any(r.task == task and r.expect == "pass" and r.command == run.command for r in runs[i + 1:]):
                return True
    return False


def red_tasks(text: str) -> int:
    runs = parse_runs(text)
    tasks = sorted({r.task for r in runs if r.task != "full"})
    return sum(1 for task in tasks if _red_ok(runs, task))


def count_items(text: str, section: str) -> int:
    body = sections(strip_comments(text), 2).get(section, "")
    items = [m.group(1) for m in map(_BULLET.match, body.split("\n")) if m]
    return sum(1 for item in items if item.strip().rstrip(".").lower() != "none")


def open_findings(text: str) -> int:
    rows = _rows(sections(strip_comments(text), 2), FINAL)
    return sum(1 for r in rows if len(r) > 1 and _OPEN.search(r[1]))


def _scenarios(change_dir: Path) -> List[str]:
    names: List[str] = []
    specs = change_dir / "specs"
    for spec in sorted(specs.rglob("spec.md")) if specs.is_dir() else []:
        names += [n for n in _SCENARIO.findall(strip_comments(read_text(spec))) if n not in names]
    return names


def _evidence(rows: List[List[str]], key: str, column: int = 1) -> bool:
    return any(_norm(r[0]) == _norm(key) and len(r) > column and _filled(r[column]) for r in rows)


def _check_runs(tasks, runs: List[TestRun], no_red: set) -> List[Problem]:
    problems: List[Problem] = []
    last_pass = -1
    for task in tasks:
        if not task.number:
            problems.append(Problem("task-number", "task '%s' has no number, so no test run can name it" % task.text[:40]))
            continue
        if not task.done:
            problems.append(Problem("task-unchecked", "task %s is not checked in tasks.md" % task.number))
            continue
        passes = [i for i, r in enumerate(runs) if r.task == task.number and r.expect == "pass"]
        if not passes:
            problems.append(Problem("no-green", "task %s has no passing test run recorded by the helper" % task.number))
            continue
        last_pass = max(last_pass, max(passes))
        if not _red_ok(runs, task.number) and task.number not in no_red:
            problems.append(Problem(
                "no-red", "task %s has no failing run followed by a passing run of the same command, and no "
                          "'## %s' line" % (task.number, NO_RED)))
    if not any(r.task == "full" and r.expect == "pass" for r in runs[last_pass + 1:]):
        problems.append(Problem("no-full-run", "no passing full test run is recorded after the last task's passing run"))
    return problems


def _check_full(change_dir: Path, secs: Dict[str, str], final_review: Optional[Path]) -> List[Problem]:
    problems: List[Problem] = []
    design_path = change_dir / "design.md"
    design = read_text(design_path) if design_path.is_file() else ""
    _header, impact_rows = parse_table(sections(strip_comments(design), 2).get("Impact Map", ""))
    evidence = _rows(secs, IMPACT)
    for row in impact_rows:
        if row and _filled(row[0]) and not _evidence(evidence, row[0]):
            problems.append(Problem("impact-evidence", "Impact Map entry point '%s' has no evidence in '## %s'"
                                    % (row[0], IMPACT)))
    rows = _rows(secs, DECISIONS)
    for d in decision_ids(design):
        match = [r for r in rows if _norm(r[0]) == d.lower()]
        if not any(len(r) > 2 and _filled(r[1]) and _filled(r[2]) for r in match):
            problems.append(Problem("decision-evidence", "decision %s needs a row in '## %s' with its tasks and tests"
                                    % (d, DECISIONS)))
    verdict = final_verdict(final_review) if final_review is not None else None
    if verdict is None:
        problems.append(Problem("final-review-missing", "the final review has not run, or its file has no verdict line"))
    else:
        handled = [r for r in _rows(secs, FINAL) if len(r) > 1 and _filled(r[1])]
        if len(handled) < verdict[1]:
            problems.append(Problem("final-review-handling", "the final review has %d findings but '## %s' handles %d"
                                    % (verdict[1], FINAL, len(handled))))
    return problems


def _check_light(change_dir: Path, secs: Dict[str, str]) -> List[Problem]:
    design_path = change_dir / "design.md"
    design = strip_comments(read_text(design_path)) if design_path.is_file() else ""
    callers = []
    for line in sections(design, 2).get("Callers checked", "").split("\n"):
        m = _BULLET.match(line)
        name = _BACKTICKED.search(m.group(1)) if m else None
        if name:
            callers.append(name.group(1))
    rows = [r for r in _rows(secs, CALLERS) if len(r) > 1 and _filled(r[1])]
    if not callers:
        return [] if rows else [Problem("callers-evidence", "'## %s' has no caller with evidence" % CALLERS)]
    return [Problem("callers-evidence", "caller '%s' has no evidence in '## %s'" % (c, CALLERS))
            for c in callers if not any(_norm(c) in _norm(r[0]) for r in rows)]


def path_for(change_dir: Path, recorded: Optional[str]) -> str:
    """The path the current-change record gives, else "full" when design.md has an Impact Map, else "light"."""
    if recorded in ("full", "light"):
        return recorded
    design = Path(change_dir) / "design.md"
    text = strip_comments(read_text(design)) if design.is_file() else ""
    return "full" if "Impact Map" in sections(text, 2) else "light"


def check_verification(change_dir: Path, path: str, final_review: Optional[Path]) -> List[Problem]:
    change_dir = Path(change_dir)
    verification = change_dir / VERIFICATION_FILE
    if not verification.is_file():
        return [Problem("missing-file", "%s does not exist; run verification-start" % verification)]
    text = read_text(verification)
    secs = sections(strip_comments(text), 2)
    tasks_path = change_dir / "tasks.md"
    if not tasks_path.is_file():
        return [Problem("missing-file", "%s does not exist" % tasks_path)]
    tasks = parse_task_lines(strip_comments(read_text(tasks_path)))
    no_red = {m.group(1) for m in map(_NO_RED.match, secs.get(NO_RED, "").split("\n")) if m}

    problems = _check_runs(tasks, parse_runs(text), no_red)
    scenario_rows = _rows(secs, SCENARIOS)
    for name in _scenarios(change_dir):
        if not _evidence(scenario_rows, name):
            problems.append(Problem("scenario-missing", "scenario '%s' has no test in '## %s'" % (name, SCENARIOS)))
    problems += _check_full(change_dir, secs, final_review) if path == "full" else _check_light(change_dir, secs)
    for section in REQUIRED_TEXT:
        if not secs.get(section, "").strip():
            problems.append(Problem("empty-section", "'## %s' is empty; write its items or 'None'" % section))
    return problems
