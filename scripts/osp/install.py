"""Copy the shipped schemas into a project's openspec/schemas/ directory."""

import shutil
from pathlib import Path
from typing import Dict, List, NamedTuple

from osp import VERSION

SCHEMA_NAMES = ("openspec-powers", "openspec-powers-light")
VERSION_FILE = ".osp-version"
GITIGNORE_LINE = ".openspec-powers/"


class InstallResult(NamedTuple):
    installed: List[str]
    conflicts: List[str]


def _files(root: Path) -> Dict[str, bytes]:
    return {
        p.relative_to(root).as_posix(): p.read_bytes()
        for p in root.rglob("*")
        if p.is_file() and p.name != VERSION_FILE
    }


def install_schemas(plugin_root: Path, project_root: Path, force: bool) -> InstallResult:
    openspec_dir = project_root / "openspec"
    if not openspec_dir.is_dir():
        raise FileNotFoundError("%s has no openspec/ directory; run `openspec init` first" % project_root)
    installed: List[str] = []
    conflicts: List[str] = []
    for name in SCHEMA_NAMES:
        src = plugin_root / "schemas" / name
        dst = openspec_dir / "schemas" / name
        if dst.exists() and _files(dst) != _files(src):
            if not force:
                conflicts.append(name)
                continue
            shutil.rmtree(dst)
        if not dst.exists():
            shutil.copytree(src, dst)
        (dst / VERSION_FILE).write_text(VERSION + "\n", encoding="utf-8")
        installed.append(name)
    return InstallResult(installed, conflicts)


def ensure_gitignore(project_root: Path) -> bool:
    path = project_root / ".gitignore"
    text = path.read_text(encoding="utf-8") if path.exists() else ""
    if any(line.strip() in (GITIGNORE_LINE, GITIGNORE_LINE.rstrip("/")) for line in text.split("\n")):
        return False
    if text and not text.endswith("\n"):
        text += "\n"
    path.write_text(text + GITIGNORE_LINE + "\n", encoding="utf-8")
    return True
