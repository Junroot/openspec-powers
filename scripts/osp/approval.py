"""Hash-stamped design approval: written after the design review passes, stale once the design changes.

The record lives outside the change folder (see osp.state.approval_path) so the shared repo never sees it.
"""

import hashlib
import re
from datetime import datetime, timezone
from pathlib import Path
from typing import Dict, List, NamedTuple, Optional

from osp.md import read_text

_VERDICT = re.compile(r"^-\s*verdict:\s*(\S+)\s*$", re.M)
_HASH = re.compile(r"^-\s+(.+?)\s+sha256:([0-9a-f]{64})\s*$", re.M)


class ApprovalStatus(NamedTuple):
    state: str  # "missing" | "fresh" | "stale"
    changed: List[str]


def hashed_files(change_dir: Path) -> List[str]:
    files = []
    if (change_dir / "design.md").is_file():
        files.append("design.md")
    specs = change_dir / "specs"
    if specs.is_dir():
        files.extend(p.relative_to(change_dir).as_posix() for p in specs.rglob("*.md") if p.is_file())
    return sorted(files)


def _digest(path: Path) -> str:
    return hashlib.sha256(path.read_bytes()).hexdigest()


def current_hashes(change_dir: Path) -> Dict[str, str]:
    return {rel: _digest(change_dir / rel) for rel in hashed_files(change_dir)}


def write_approval(change_dir: Path, approval_file: Path, review_rounds: int, now: datetime) -> Path:
    if now.tzinfo is not None:
        now = now.astimezone(timezone.utc)
    lines = [
        "# Design Approval",
        "",
        "- verdict: PASS",
        "- approved_at: %s" % now.strftime("%Y-%m-%dT%H:%M:%SZ"),
        "- review_rounds: %d" % review_rounds,
        "",
        "## Hashes",
        "",
    ]
    lines.extend("- %s sha256:%s" % (rel, digest) for rel, digest in sorted(current_hashes(change_dir).items()))
    approval_file.parent.mkdir(parents=True, exist_ok=True)
    approval_file.write_text("\n".join(lines) + "\n", encoding="utf-8")
    return approval_file


def _recorded(approval_file: Path) -> Optional[Dict[str, str]]:
    try:
        text = read_text(approval_file)
    except (OSError, UnicodeDecodeError):
        return None
    verdict = _VERDICT.search(text)
    if not verdict or verdict.group(1) != "PASS":
        return None
    hashes = {m.group(1): m.group(2) for m in _HASH.finditer(text)}
    return hashes or None


def approval_status(change_dir: Path, approval_file: Path) -> ApprovalStatus:
    recorded = _recorded(approval_file)
    if recorded is None:
        return ApprovalStatus("missing", [])
    current = current_hashes(change_dir)
    changed = sorted(p for p in set(recorded) | set(current) if recorded.get(p) != current.get(p))
    return ApprovalStatus("stale" if changed else "fresh", changed)
