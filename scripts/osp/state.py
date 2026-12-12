"""The current change pointer: <project root>/.openspec-powers/state.json."""

import json
from datetime import datetime, timezone
from pathlib import Path
from typing import NamedTuple, Optional

STATE_DIR = ".openspec-powers"
STATE_FILE = "state.json"
PATHS = ("full", "light")


class CurrentChange(NamedTuple):
    change: str
    path: str


def find_project_root(start: Path) -> Optional[Path]:
    """Nearest ancestor of `start` (inclusive) that contains an `openspec/` directory."""
    current = Path(start).resolve()
    for candidate in (current, *current.parents):
        if (candidate / "openspec").is_dir():
            return candidate
    return None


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
