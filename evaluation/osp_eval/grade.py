"""Grade an agent workspace: hidden JUnit tests and the date-API check."""

import difflib
import os
import re
import shutil
import subprocess
import tempfile
import xml.etree.ElementTree as ET
from dataclasses import dataclass, field
from pathlib import Path
from typing import Dict

from osp_eval.cases import CaseSpec

OLD_API = re.compile(
    r"\bjava\.util\.Date\b|\bnew Date\(|\bDate\(\)|\bSimpleDateFormat\b|\bCalendar\.getInstance\b|\bjava\.sql\.Timestamp\b"
)
REUSE = re.compile(r"DateTimeUtils\.formatForZone")
FORMATTER = re.compile(r"DateTimeFormatter\.ofPattern|SimpleDateFormat\(")
MVN_TIMEOUT = 900


@dataclass
class HiddenResult:
    status: str  # "passed", "failed", "compile_error" or "error"
    tests: Dict[str, bool] = field(default_factory=dict)
    log_tail: str = ""


def run_maven(args, cwd: Path, env: dict) -> str:
    """Run mvn and return its combined output; a timeout or a missing mvn yields a note instead."""
    try:
        done = subprocess.run(
            ["mvn"] + list(args), cwd=str(cwd), env=env, capture_output=True, text=True,
            stdin=subprocess.DEVNULL, timeout=MVN_TIMEOUT,
        )
    except (subprocess.TimeoutExpired, OSError) as exc:
        return "mvn did not finish: %s" % exc
    return (done.stdout or "") + (done.stderr or "")


def place_hidden_test(workspace: Path, test_file: Path) -> Path:
    """Copy a hidden test into src/test/{java,kotlin}/<its package path>/."""
    text = test_file.read_text(encoding="utf-8")
    found = re.search(r"^\s*package\s+([\w.]+)", text, re.MULTILINE)
    if not found:
        raise ValueError("no package line in %s" % test_file)
    lang = "kotlin" if test_file.suffix == ".kt" else "java"
    target = workspace / "src" / "test" / lang / Path(*found.group(1).split("."))
    target.mkdir(parents=True, exist_ok=True)
    dest = target / test_file.name
    shutil.copyfile(str(test_file), str(dest))
    return dest


def _find_hidden_test(repo: Path, spec: CaseSpec) -> Path:
    folder = repo / "evaluation" / "hidden-tests" / spec.fixture / spec.change
    for ext in (".java", ".kt"):
        candidate = folder / (spec.hidden_test + ext)
        if candidate.exists():
            return candidate
    raise FileNotFoundError("hidden test %s not found in %s" % (spec.hidden_test, folder))


def _read_reports(work: Path, klass: str) -> Dict[str, bool]:
    tests = {}  # type: Dict[str, bool]
    for report in sorted((work / "target" / "surefire-reports").glob("TEST-*%s.xml" % klass)):
        for case in ET.parse(str(report)).getroot().iter("testcase"):
            bad = any(case.find(tag) is not None for tag in ("failure", "error", "skipped"))
            tests[case.get("name")] = not bad
    return tests


def _skip_symlinks(directory, names):
    return [n for n in names if os.path.islink(os.path.join(directory, n))]


def _copy_workspace(workspace: Path, work: Path) -> None:
    """Copy pom.xml and src/, skipping every symlink so nothing outside the workspace is read."""
    pom, src = workspace / "pom.xml", workspace / "src"
    if pom.is_file() and not pom.is_symlink():
        shutil.copyfile(str(pom), str(work / "pom.xml"))
    if src.is_dir() and not src.is_symlink():
        shutil.copytree(str(src), str(work / "src"), ignore=_skip_symlinks)


def run_hidden_test(workspace: Path, spec: CaseSpec, repo: Path, tool_dir: Path, mvn=run_maven) -> HiddenResult:
    """Build a copy of the workspace's pom.xml and src/ with the hidden test added, and run that test."""
    test_file = _find_hidden_test(repo, spec)
    with tempfile.TemporaryDirectory() as tmp:
        work = Path(tmp) / "work"
        work.mkdir()
        try:
            _copy_workspace(workspace, work)
            place_hidden_test(work, test_file)
        except (OSError, shutil.Error) as exc:
            return HiddenResult("error", {}, "could not copy the workspace: %s" % exc)
        env = dict(os.environ, JAVA_HOME=str(tool_dir / "jdk"))
        env["PATH"] = str(tool_dir / "jdk" / "bin") + os.pathsep + env.get("PATH", "")
        args = [
            "-B", "-o", "-Dmaven.repo.local=%s" % (work / ".m2"),
            "-Dmaven.repo.local.tail=%s" % (tool_dir / "m2"),
            "-Dtest=%s" % spec.hidden_test, "-Dsurefire.failIfNoSpecifiedTests=false", "test",
        ]
        log = mvn(args, work, env) or ""
        tail = log[-3000:]
        tests = _read_reports(work, spec.hidden_test)
    if tests:
        return HiddenResult("passed" if all(tests.values()) else "failed", tests, tail)
    if "COMPILATION ERROR" in log or "Compilation failure" in log:
        return HiddenResult("compile_error", {}, tail)
    return HiddenResult("error", {}, tail)


def _added_lines(old: str, new: str):
    old_lines, new_lines = old.splitlines(), new.splitlines()
    matcher = difflib.SequenceMatcher(None, old_lines, new_lines, autojunk=False)
    for tag, _i1, _i2, j1, j2 in matcher.get_opcodes():
        if tag in ("insert", "replace"):
            yield from new_lines[j1:j2]


def _util_uses(root: Path) -> int:
    """How many `DateTimeUtils.formatForZone` uses the files under root/src/main hold, the util's own file aside."""
    main = root / "src" / "main"
    total = 0
    for path in sorted(main.rglob("*")) if main.is_dir() else []:
        if path.is_symlink() or not path.is_file() or path.name.startswith("DateTimeUtils."):
            continue
        try:
            total += len(REUSE.findall(path.read_text(encoding="utf-8", errors="replace")))
        except OSError:
            continue
    return total


def date_check(workspace: Path, fixture_dir: Path) -> Dict:
    """Inspect lines added under src/main/ relative to the fixture."""
    old_api = duplicates = 0
    main = workspace / "src" / "main"
    for path in sorted(main.rglob("*")) if main.is_dir() else []:
        if path.is_symlink() or not path.is_file():
            continue
        rel = path.relative_to(workspace)
        original = fixture_dir / rel
        try:
            old = original.read_text(encoding="utf-8", errors="replace") if original.is_file() else ""
            new = path.read_text(encoding="utf-8", errors="replace")
        except OSError:
            continue
        for line in _added_lines(old, new):
            old_api += 1 if OLD_API.search(line) else 0
            if FORMATTER.search(line) and not path.name.startswith("DateTimeUtils."):
                duplicates += 1
    # Editing the closing parens of the line that already calls the util is not reuse: the count must rise.
    reuses = _util_uses(workspace) > _util_uses(fixture_dir)
    return {"old_api_added": old_api, "reuses_util": reuses, "formatter_duplicates": duplicates}


def date_check_ok(result: Dict) -> bool:
    return result["old_api_added"] == 0 and bool(result["reuses_util"]) and result["formatter_duplicates"] == 0


def grade_workspace(workspace: Path, spec: CaseSpec, repo: Path, tool_dir: Path) -> Dict:
    if spec.hidden_test:
        result = run_hidden_test(workspace, spec, repo, tool_dir)
        return {"hidden": {"status": result.status, "tests": result.tests}}
    if spec.date_check:
        return {"date": date_check(workspace, repo / "evaluation" / "fixtures" / spec.fixture)}
    return {}
