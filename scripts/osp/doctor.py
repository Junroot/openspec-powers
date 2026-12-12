"""Environment check for the setup skill: OpenSpec version, schemas, and Superpowers coexistence."""

import json
import platform
import re
import subprocess
from pathlib import Path
from typing import Callable, List, Mapping, Optional

from osp.install import SCHEMA_NAMES, VERSION_FILE

MIN_OPENSPEC = (2, 4, 0)
_VERSION = re.compile(r"(\d+)\.(\d+)\.(\d+)")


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


def _installed_version(project_root: Optional[Path], name: str) -> Optional[str]:
    if project_root is None:
        return None
    try:
        return (project_root / "openspec" / "schemas" / name / VERSION_FILE).read_text(encoding="utf-8").strip()
    except OSError:
        return None


def doctor(project_root: Optional[Path], env: Mapping[str, str], run: Callable = subprocess.run) -> dict:
    version = _openspec_version(run)
    superpowers = _superpowers_plugins(env)
    ok = version is not None and tuple(int(p) for p in version.split(".")) >= MIN_OPENSPEC
    return {
        "openspec_version": version,
        "openspec_ok": ok,
        "python_version": platform.python_version(),
        "openspec_root": project_root is not None and (project_root / "openspec").is_dir(),
        "schemas": {name: _installed_version(project_root, name) for name in SCHEMA_NAMES},
        "superpowers_installed": bool(superpowers),
        "superpowers_plugins": superpowers,
    }
