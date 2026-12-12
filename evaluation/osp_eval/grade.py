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


def _code_only(text: str, kotlin: bool) -> str:
    """Blank comments and string contents (keeping newlines); Kotlin `${...}` templates stay as code."""
    out, n = list(text), len(text)

    def blank(a, b):
        for k in range(a, min(b, n)):
            if out[k] != "\n":
                out[k] = " "

    def code(i, in_template):
        depth = 0
        while i < n:
            c = text[i]
            if text.startswith("//", i):
                j = text.find("\n", i)
                j = n if j < 0 else j
                blank(i, j)
                i = j
            elif text.startswith("/*", i):
                j = text.find("*/", i + 2)
                j = n if j < 0 else j + 2
                blank(i, j)
                i = j
            elif c == '"':
                i = string(i, '"""' if text.startswith('"""', i) else '"')
            elif c == "'":
                j = i + 1
                while j < n and text[j] not in "'\n":
                    j += 2 if text[j] == "\\" else 1
                blank(i, j + 1)
                i = j + 1
            elif in_template and c == "{":
                depth += 1
                i += 1
            elif in_template and c == "}":
                if depth == 0:
                    return i
                depth -= 1
                i += 1
            else:
                i += 1
        return n

    def string(i, quote):
        blank(i, i + len(quote))
        i += len(quote)
        while i < n:
            if text.startswith(quote, i):
                blank(i, i + len(quote))
                return i + len(quote)
            if quote == '"' and text[i] == "\n":
                return i
            if kotlin and text.startswith("${", i):
                blank(i, i + 2)
                i = code(i + 2, True)
                blank(i, i + 1)
                i += 1
            elif quote == '"' and text[i] == "\\":
                blank(i, i + 2)
                i += 2
            else:
                blank(i, i + 1)
                i += 1
        return n

    code(0, False)
    return "".join(out)


UTIL = "DateTimeUtils"
_JAVA_STATIC = re.compile(r"\bstatic\b[^;=(){}]*?\b(\w+)\s*\(")
_KOTLIN_FUN = re.compile(r"\bfun\s+(?:<[^>]*>\s*)?(?:[\w.?<>]+\.)?(\w+)\s*\(")
_KOTLIN_OBJECT = re.compile(r"\bobject\s+%s\b[^{]*\{" % UTIL)
_PACKAGE = re.compile(r"^\s*package\s+([\w.]+)", re.M)
_IMPORT = re.compile(r"^\s*import\s+(?:static\s+)?([\w.]*\w(?:\.\*)?)", re.M)  # the path ends in a name or `.*`


def _sources(root: Path):
    main = root / "src" / "main"
    for path in sorted(main.rglob("*")) if main.is_dir() else []:
        if not path.is_symlink() and path.is_file() and path.suffix in (".java", ".kt"):
            try:
                yield path, _code_only(path.read_text(encoding="utf-8", errors="replace"), path.suffix == ".kt")
            except OSError:
                continue


def _util_api(root: Path):
    """The util's callable functions under root: (class-qualified members, Kotlin top-level functions, package)."""
    members, top, package = set(), set(), ""
    for path, code in _sources(root):
        if not path.name.startswith(UTIL + "."):
            continue
        found = _PACKAGE.search(code)
        package = found.group(1) if found else package
        if path.suffix == ".java":
            members.update(m.group(1) for m in _JAVA_STATIC.finditer(code))
            continue
        body = _KOTLIN_OBJECT.search(code)
        start, end, depth = (body.end(), len(code), 0) if body else (len(code), len(code), 0)
        if body:
            depth = code[:start].count("{") - code[:start].count("}")
            level = depth
            for k in range(start, len(code)):
                level += {"{": 1, "}": -1}.get(code[k], 0)
                if level < depth:
                    end = k
                    break
        for m in _KOTLIN_FUN.finditer(code):
            at = code[:m.start()].count("{") - code[:m.start()].count("}")
            if start <= m.start() < end and at == depth:
                members.add(m.group(1))
            elif at == 0:
                top.add(m.group(1))
    return members, top, package


def _util_calls(root: Path) -> int:
    """How many calls into the util the code under root/src/main makes, the util's own file aside.

    A call is `DateTimeUtils.<fn>(` for a function the util declares, or a bare `<fn>(` (or `x.<fn>(`)
    where the file imports that function or, for a Kotlin top-level function, shares the util's
    package. Comments and string contents do not count; an import alone does not count.
    """
    members, top, package = _util_api(root)
    owner = (package + "." if package else "") + UTIL
    total = 0
    for path, code in _sources(root):
        if path.name.startswith(UTIL + "."):
            continue
        if members:
            total += len(re.findall(r"\b%s\s*\.\s*(?:%s)\s*\(" % (UTIL, "|".join(sorted(members))), code))
        bare = set()
        for imported in _IMPORT.findall(code):
            head, _, name = imported.rpartition(".")
            if head == owner:
                bare |= members if name == "*" else members & {name}
            elif head == package and package:
                bare |= top if name == "*" else top & {name}
        found = _PACKAGE.search(code)
        if package and found and found.group(1) == package:
            bare |= top
        if not bare:
            continue
        for m in re.finditer(r"(?<![\w$])(?:%s)\s*\(" % "|".join(sorted(bare)), code):
            before = code[max(0, m.start() - 120):m.start()]
            if re.search(r"\b%s\s*\.\s*$" % UTIL, before) or re.search(r"\bfun\s+(?:<[^>]*>\s*)?(?:[\w.?<>]+\.)?$", before):
                continue
            total += 1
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
    # Reuse means more calls into the util than the fixture makes, each tree read with its own util:
    # editing the line that already calls it is not reuse, a new util function called from outside is.
    reuses = _util_calls(workspace) > _util_calls(fixture_dir)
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
