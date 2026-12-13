"""Where implementation started, and the change package the final reviewer reads (Plan 3c spec 5.3).

The start point lives in <project root>/.openspec-powers/verification/<change>.json: a snapshot commit of the
working tree (`git stash create`, which leaves the tree untouched; HEAD when nothing is modified) and the
untracked files that existed then.
"""

import json
import subprocess
from datetime import datetime
from pathlib import Path
from typing import List, Optional

from osp.state import STATE_DIR

START_DIR = "verification"


def start_path(root: Path, change: str) -> Path:
    return Path(root) / STATE_DIR / START_DIR / ("%s.json" % change)


def _git(root: Path, args: List[str]) -> Optional[str]:
    """stdout of a git command run in root, or None when git is missing or the command fails."""
    try:
        done = subprocess.run(["git"] + args, cwd=str(root), capture_output=True, timeout=60)
    except (OSError, subprocess.SubprocessError):
        return None
    if done.returncode != 0:
        return None
    return done.stdout.decode("utf-8", errors="replace")


def _untracked(root: Path) -> Optional[List[str]]:
    out = _git(root, ["ls-files", "--others", "--exclude-standard", "-z"])
    return None if out is None else sorted(p for p in out.split("\0") if p)


def record_start(root: Path, change: str, now: datetime) -> Path:
    """Write the start point once; a later call (a resumed implementation) keeps the first one."""
    path = start_path(root, change)
    if path.is_file():
        return path
    snapshot = _git(root, ["stash", "create"])
    base = snapshot.strip() if snapshot and snapshot.strip() else None
    if base is None:
        head = _git(root, ["rev-parse", "HEAD"])
        base = head.strip() if head and head.strip() else None
    data = {"base": base, "untracked": _untracked(root) or [], "started": now.strftime("%Y-%m-%dT%H:%M:%SZ")}
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps(data, indent=2) + "\n", encoding="utf-8")
    return path
