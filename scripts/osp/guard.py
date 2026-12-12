"""PreToolUse decision: block source edits while a full-path change lacks a fresh design approval."""

from pathlib import Path
from typing import Optional

from osp.approval import approval_status
from osp.state import STATE_DIR, approval_path, find_project_root, read_current

PLUGIN_ROOT = Path(__file__).resolve().parents[2]
_ALLOWED_DIRS = ("openspec", STATE_DIR)


def _target(event: dict, cwd: Path) -> Optional[Path]:
    tool_input = event.get("tool_input")
    if not isinstance(tool_input, dict):
        return None
    raw = tool_input.get("file_path") or tool_input.get("notebook_path")
    if not isinstance(raw, str) or not raw:
        return None
    path = Path(raw)
    if not path.is_absolute():
        path = cwd / path
    return path.resolve()


def _deny(change: str, state: str) -> dict:
    cli = PLUGIN_ROOT / "scripts" / "osp_cli.py"
    reason = (
        "openspec-powers: change '%s' is on the full path and its design approval is %s. "
        "Finish the design review before editing source files, or run "
        "`python3 \"%s\" clear-current` if you are not working on this change." % (change, state, cli)
    )
    return {
        "hookSpecificOutput": {
            "hookEventName": "PreToolUse",
            "permissionDecision": "deny",
            "permissionDecisionReason": reason,
        }
    }


def decide(event: dict) -> Optional[dict]:
    try:
        return _decide(event)
    except Exception:  # never block when state cannot be determined
        return None


def _decide(event: dict) -> Optional[dict]:
    if not isinstance(event, dict) or not isinstance(event.get("cwd"), str):
        return None
    target = _target(event, Path(event["cwd"]))
    if target is None:
        return None
    # The project is the one that owns the edited file; cwd only resolves relative paths.
    root = find_project_root(target.parent)
    if root is None:
        return None
    rel = target.relative_to(root)
    if rel.parts and rel.parts[0] in _ALLOWED_DIRS:
        return None
    current = read_current(root)
    if current is None or current.path != "full":
        return None
    change_dir = root / "openspec" / "changes" / current.change
    if not change_dir.is_dir():
        return None
    status = approval_status(change_dir, approval_path(root, current.change))
    if status.state == "fresh":
        return None
    return _deny(current.change, status.state)
