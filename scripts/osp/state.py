"""Personal plugin state under <project root>/.openspec-powers/: current change, reviews, approvals, git exclude
(which also keeps each change's verification.md out of git)."""

import json
import subprocess
from datetime import datetime, timezone
from pathlib import Path
from typing import NamedTuple, Optional, Tuple

STATE_DIR = ".openspec-powers"
STATE_FILE = "state.json"
APPROVALS_DIR = "approvals"
REVIEWS_DIR = "reviews"
RESEARCH_DIR = "research"
EXCLUDE_LINE = ".openspec-powers/"
# Personal files that must never reach the shared repository: plugin state, the per-user
# Claude Code settings the setup skill may write (Superpowers opt-out), and each change's
# verification.md (test-run records), in any project folder and after archiving.
VERIFICATION_EXCLUDE_LINE = "**/openspec/changes/**/verification.md"
EXCLUDE_LINES = (EXCLUDE_LINE, ".claude/settings.local.json", VERIFICATION_EXCLUDE_LINE)
PATHS = ("full", "light")


class CurrentChange(NamedTuple):
    change: str
    path: str


def find_project_root(start: Path) -> Optional[Path]:
    """Nearest ancestor of `start` (inclusive) holding an OpenSpec project.

    A project is `openspec/` with a `changes/` directory or a `config.yaml`, so a source package
    that happens to be named `openspec` is not mistaken for one.
    """
    current = Path(start).resolve()
    for candidate in (current, *current.parents):
        openspec = candidate / "openspec"
        if (openspec / "changes").is_dir() or (openspec / "config.yaml").is_file():
            return candidate
    return None


def approval_path(root: Path, change: str) -> Path:
    return root / STATE_DIR / APPROVALS_DIR / ("%s.md" % change)


def reviews_path(root: Path, change: str) -> Path:
    return root / STATE_DIR / REVIEWS_DIR / change


def research_path(root: Path, change: str) -> Path:
    return root / STATE_DIR / RESEARCH_DIR / ("%s.md" % change)


def locate_change(change_dir: Path) -> Optional[Tuple[Path, str]]:
    """(root, name) when change_dir is <root>/openspec/changes/<name>; None otherwise (archive included)."""
    path = Path(change_dir).resolve()
    changes = path.parent
    if changes.name != "changes" or changes.parent.name != "openspec" or not path.is_dir():
        return None
    return changes.parent.parent, path.name


def ensure_git_exclude(root: Path) -> str:
    """Exclude EXCLUDE_LINES through the repository's personal info/exclude file.

    Returns "added", "present", "no-git", or "failed" (the exclude file cannot be read or written).
    """
    try:
        result = subprocess.run(
            ["git", "rev-parse", "--git-path", "info/exclude"],
            cwd=str(root), capture_output=True, text=True, timeout=30,
        )
    except (OSError, subprocess.SubprocessError):
        return "no-git"
    if result.returncode != 0 or not result.stdout.strip():
        return "no-git"
    path = Path(result.stdout.strip())
    if not path.is_absolute():
        path = Path(root) / path
    try:
        text = path.read_text(encoding="utf-8") if path.exists() else ""
        present = {line.strip() for line in text.split("\n")}
        missing = [
            line for line in EXCLUDE_LINES
            if not present & {line, line.rstrip("/"), "/" + line}
        ]
        if not missing:
            return "present"
        if text and not text.endswith("\n"):
            text += "\n"
        path.parent.mkdir(parents=True, exist_ok=True)
        path.write_text(text + "".join(line + "\n" for line in missing), encoding="utf-8")
    except (OSError, UnicodeDecodeError):
        return "failed"
    return "added"


def _state_path(root: Path) -> Path:
    return root / STATE_DIR / STATE_FILE


def write_current(root: Path, change: str, path: str) -> None:
    if path not in PATHS:
        raise ValueError("path must be 'full' or 'light', not %r" % path)
    if not change or "/" in change or "\\" in change or change in (".", ".."):
        raise ValueError("invalid change name %r" % change)
    target = _state_path(root)
    target.parent.mkdir(parents=True, exist_ok=True)
    data = {
        "change": change,
        "path": path,
        "updated_at": datetime.now(timezone.utc).strftime("%Y-%m-%dT%H:%M:%SZ"),
    }
    target.write_text(json.dumps(data, indent=2) + "\n", encoding="utf-8")


def read_current(root: Path) -> Optional[CurrentChange]:
    try:
        data = json.loads(_state_path(root).read_text(encoding="utf-8"))
    except (OSError, ValueError):
        return None
    if not isinstance(data, dict):
        return None
    change, path = data.get("change"), data.get("path")
    if not isinstance(change, str) or not change or path not in PATHS:
        return None
    return CurrentChange(change, path)


def clear_current(root: Path) -> None:
    try:
        _state_path(root).unlink()
    except FileNotFoundError:
        pass
