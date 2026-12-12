"""Shared test helpers. Tests that need the openspec binary skip when OPENSPEC is None."""

import os
import shutil
import subprocess
from pathlib import Path
from typing import List, Optional

REPO_ROOT = Path(__file__).resolve().parents[1]
OPENSPEC: Optional[str] = shutil.which("openspec")

_ENV = dict(os.environ, OPENSPEC_TELEMETRY="0", DO_NOT_TRACK="1", NO_COLOR="1")


def run(args: List[str], cwd: Path, check: bool = True) -> subprocess.CompletedProcess:
    return subprocess.run(args, cwd=str(cwd), env=_ENV, capture_output=True, text=True, check=check)


def make_openspec_project(tmp: Path) -> Path:
    run(["git", "init", "-q"], tmp)
    run(
        [OPENSPEC or "openspec", "init", "--tools", "none", "--scope", "project",
         "--no-animation", "--no-copilot-cloud"],
        tmp,
    )
    return tmp


def copy_schemas(project: Path) -> None:
    target = project / "openspec" / "schemas"
    target.mkdir(parents=True, exist_ok=True)
    for src in sorted((REPO_ROOT / "schemas").iterdir()):
        if src.is_dir():
            shutil.copytree(src, target / src.name, dirs_exist_ok=True)
