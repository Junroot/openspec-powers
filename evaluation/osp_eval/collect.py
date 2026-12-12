"""Collect the runs of one finished suite into records, then delete the kept sandboxes."""

import json
import os
import re
import shutil
from dataclasses import dataclass, field
from pathlib import Path
from typing import Dict, List, Optional, Set

from osp_eval.cases import CaseSpec, case_by_name
from osp_eval.grade import _skip_symlinks, date_check_ok, grade_workspace

BASELINE_PLUGIN = "openspec-skills"
OWN_PLUGIN = "openspec-powers"
_TOKEN_KEYS = ("inputTokens", "outputTokens", "cacheReadInputTokens", "cacheCreationInputTokens")
_ABS_PATH = re.compile(r"(?<![\w.:])/(?:[\w.@+~-]+/)+[\w.@+~-]*")


class ArmMismatch(Exception):
    """A run's loaded plugins do not match the arm it claims to belong to."""


@dataclass
class TraceInfo:
    tokens: Optional[int] = None
    models: List[str] = field(default_factory=list)
    plugins: Set[str] = field(default_factory=set)


def parse_trace(path: Path) -> TraceInfo:
    info = TraceInfo()
    usage = None
    try:
        lines = Path(path).read_text(encoding="utf-8", errors="replace").splitlines()
    except OSError:
        return info
    for line in lines:
        try:
            event = json.loads(line)
        except ValueError:
            continue
        if not isinstance(event, dict):
            continue
        if isinstance(event.get("slash_commands"), list):
            for command in event["slash_commands"]:
                if isinstance(command, str) and ":" in command:
                    info.plugins.add(command.split(":", 1)[0])
        if event.get("type") == "result" and isinstance(event.get("modelUsage"), dict):
            usage = event["modelUsage"]
    if usage is not None:
        info.models = sorted(usage)
        info.tokens = sum(int(entry.get(k) or 0) for entry in usage.values() if isinstance(entry, dict) for k in _TOKEN_KEYS)
    return info


def check_arm(arm: str, plugins: Set[str]) -> None:
    if arm == "baseline":
        ok = {BASELINE_PLUGIN} <= plugins and OWN_PLUGIN not in plugins
    elif arm == "plugin":
        ok = {BASELINE_PLUGIN, OWN_PLUGIN} <= plugins
    else:
        raise ValueError("unknown arm %r" % arm)
    if not ok:
        raise ArmMismatch("arm %s ran with plugins %s" % (arm, sorted(plugins) or "none"))


def caught(spec: CaseSpec, graders: Dict[str, bool], graded: Dict) -> bool:
    """True when every catch grader passed, and the hidden test and date check (when the case has them) passed."""
    if not all(graders.get(name) is True for name in spec.catch_graders):
        return False
    if spec.hidden_test and (graded.get("hidden") or {}).get("status") != "passed":
        return False
    if spec.date_check and not (graded.get("date") and date_check_ok(graded["date"])):
        return False
    return True


def _make_writable(path: Path) -> None:
    """chmod the directories under path (not following symlinks) so they can be read and deleted."""
    if path.is_symlink() or not path.exists():
        return
    try:
        os.chmod(str(path), 0o700)
    except OSError:
        return
    for cur, dirs, _files in os.walk(str(path)):
        for name in dirs:
            sub = os.path.join(cur, name)
            if not os.path.islink(sub):
                try:
                    os.chmod(sub, 0o700)
                except OSError:
                    pass


def _remove(root: Path) -> None:
    try:
        _make_writable(root)
        _make_writable(root / "sealed")
        # Depth-first: unlock a directory just before reading it.
        for cur, dirs, _files in os.walk(str(root)):
            for name in dirs:
                sub = os.path.join(cur, name)
                if not os.path.islink(sub):
                    try:
                        os.chmod(sub, 0o700)
                    except OSError:
                        pass
        shutil.rmtree(str(root), ignore_errors=True)
    except OSError:
        pass


def _copy_artifacts(workspace: Path, dest: Path) -> None:
    dest.mkdir(parents=True, exist_ok=True)
    try:
        for name in ("openspec/changes", "src"):
            src = workspace / name
            if src.is_dir() and not src.is_symlink():
                shutil.copytree(str(src), str(dest / name), ignore=_skip_symlinks, dirs_exist_ok=True)
        pom = workspace / "pom.xml"
        if pom.is_file() and not pom.is_symlink():
            shutil.copyfile(str(pom), str(dest / "pom.xml"))
    except (OSError, shutil.Error):
        pass


def _grader_results(raw) -> Dict[str, bool]:
    out = {}  # type: Dict[str, bool]
    items = raw.items() if isinstance(raw, dict) else [(g.get("name") or g.get("id"), g) for g in (raw or []) if isinstance(g, dict)]
    for name, value in items:
        passed = value.get("passed") if isinstance(value, dict) else value
        if name:
            out[str(name)] = bool(passed)
    return out


def _scrub(text: Optional[str]) -> Optional[str]:
    if text is None:
        return None
    text = str(text).replace(str(Path.home()), "<home>")
    return _ABS_PATH.sub("<path>", text)


def collect(aggregate: Path, arm: str, repo: Path, tool_dir: Path, artifacts: Path, grade=grade_workspace) -> List[dict]:
    doc = json.loads(Path(aggregate).read_text(encoding="utf-8"))
    runs = []
    for case in doc.get("cases", []):
        for index, entry in enumerate((case.get("arms") or {}).get("with") or []):
            runs.append((case["name"], index, entry))
    roots = [Path(entry["tracePath"]).parents[1] for _n, _i, entry in runs if entry.get("tracePath")]
    records = []
    try:
        for name, index, entry in runs:
            trace = entry.get("tracePath")
            root = Path(trace).parents[1] if trace else None
            if root is not None:
                _make_writable(root)
                _make_writable(root / "sealed")
            info = parse_trace(Path(trace)) if trace else TraceInfo()
            check_arm(arm, info.plugins)
            spec = case_by_name(name)
            workspace = root / "sealed" / "home" / "cwd" if root is not None else Path("/nonexistent")
            dest = Path(artifacts) / name / str(index)
            _copy_artifacts(workspace, dest)
            graded = grade(workspace, spec, repo, tool_dir)
            graders = _grader_results(entry.get("graders"))
            records.append({
                "arm": arm, "case": name, "index": index, "score": entry.get("score"), "graders": graders,
                "error": _scrub(entry.get("error")), "cost_usd": entry.get("costUsd"),
                "duration_s": entry.get("durationSeconds"), "turns": entry.get("turns"),
                "tokens": info.tokens, "models": info.models,
                "workspace": os.path.relpath(str(dest), str(Path(artifacts).parent)),
                "grade": graded,
                "caught": info.tokens is not None and caught(spec, graders, graded),
            })
    finally:
        for root in roots:
            _remove(root)
    return records
