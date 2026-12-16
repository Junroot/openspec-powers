"""Environment check for the setup skill: OpenSpec version, project schema, and Superpowers coexistence."""

import json
import platform
import re
import subprocess
from pathlib import Path
from typing import Callable, List, Mapping, Optional

from osp.settings import web_allowed

MIN_OPENSPEC = (2, 4, 0)
SUPPORTED_SCHEMA = "spec-driven"
_VERSION = re.compile(r"(\d+)\.(\d+)\.(\d+)")
_SCHEMA = re.compile(r"^schema:\s*['\"]?([^'\"\s#]+)", re.M)


def _openspec_version(run: Callable) -> Optional[str]:
    try:
        result = run(["openspec", "--version"], capture_output=True, text=True, timeout=30)
    except (OSError, subprocess.SubprocessError):
        return None
    if result.returncode != 0:
        return None
    m = _VERSION.search(result.stdout or "")
    return m.group(0) if m else None


def _superpowers_plugins(env: Mapping[str, str]) -> List[str]:
    if env.get("CLAUDE_CONFIG_DIR"):
        config = Path(env["CLAUDE_CONFIG_DIR"])
    elif env.get("HOME"):
        config = Path(env["HOME"]) / ".claude"
    else:
        config = Path.home() / ".claude"
    try:
        data = json.loads((config / "plugins" / "installed_plugins.json").read_text(encoding="utf-8"))
        plugins = data.get("plugins", {})
        return sorted(str(key) for key in plugins if str(key).startswith("superpowers@"))
    except (OSError, ValueError, AttributeError, TypeError):
        return []


def _project_schema(project_root: Optional[Path]) -> Optional[str]:
    if project_root is None:
        return None
    try:
        text = (project_root / "openspec" / "config.yaml").read_text(encoding="utf-8")
    except OSError:
        return None
    m = _SCHEMA.search(text)
    return m.group(1) if m else None


def _state_excluded(project_root: Optional[Path], run: Callable) -> bool:
    if project_root is None:
        return False
    try:
        result = run(
            ["git", "check-ignore", "-q", ".openspec-powers/state.json"],
            cwd=str(project_root), capture_output=True, text=True, timeout=30,
        )
    except (OSError, subprocess.SubprocessError):
        return False
    return result.returncode == 0


def doctor(project_root: Optional[Path], env: Mapping[str, str], run: Callable = subprocess.run) -> dict:
    version = _openspec_version(run)
    superpowers = _superpowers_plugins(env)
    schema = _project_schema(project_root)
    ok = version is not None and tuple(int(p) for p in version.split(".")) >= MIN_OPENSPEC
    return {
        "openspec_version": version,
        "openspec_ok": ok,
        "python_version": platform.python_version(),
        "openspec_root": project_root is not None and (project_root / "openspec").is_dir(),
        "project_schema": schema,
        "project_schema_ok": schema == SUPPORTED_SCHEMA,
        "state_excluded": _state_excluded(project_root, run),
        "superpowers_installed": bool(superpowers),
        "superpowers_plugins": superpowers,
        "web_allowed": project_root is not None and web_allowed(project_root),
    }
