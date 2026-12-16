"""The project's personal Claude Code settings: allow the web tools the research agent uses."""

import json
from pathlib import Path
from typing import Optional

WEB_TOOLS = ("WebSearch", "WebFetch")


def _path(root: Path) -> Path:
    return Path(root) / ".claude" / "settings.local.json"


def _load(path: Path) -> Optional[dict]:
    """The parsed top-level object, {} when the file is missing, None when it cannot be used."""
    try:
        text = path.read_text(encoding="utf-8")
    except FileNotFoundError:
        return {}
    except (OSError, ValueError):
        return None
    try:
        data = json.loads(text)
    except ValueError:
        return None
    return data if isinstance(data, dict) else None


def _allow_list(data: dict) -> Optional[list]:
    permissions = data.get("permissions", {})
    if not isinstance(permissions, dict):
        return None
    allow = permissions.get("allow", [])
    return allow if isinstance(allow, list) else None


def web_allowed(root: Path) -> bool:
    data = _load(_path(root))
    if not data:
        return False
    allow = _allow_list(data)
    return allow is not None and all(tool in allow for tool in WEB_TOOLS)


def allow_web(root: Path) -> str:
    path = _path(root)
    data = _load(path)
    if data is None:
        return "invalid"
    allow = _allow_list(data)
    if allow is None:
        return "invalid"
    missing = [tool for tool in WEB_TOOLS if tool not in allow]
    if not missing:
        return "present"
    data.setdefault("permissions", {})["allow"] = allow + missing
    try:
        path.parent.mkdir(parents=True, exist_ok=True)
        path.write_text(json.dumps(data, indent=2) + "\n", encoding="utf-8")
    except OSError:
        return "invalid"
    return "added"
