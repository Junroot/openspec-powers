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


PROPOSAL = """# Proposal

## Why

Item reads are slow under load; caching them cuts p99 latency.

## What Changes

- Cache item reads and evict on every write path.

## Capabilities

### New Capabilities
- `item-cache`: cached item reads that never serve a value older than the last write

## Impact

ItemService, ItemController, ItemSyncConsumer.
"""

SPEC = """# Spec Delta

## Purpose

Keeps item reads fast while never serving a value older than the last write.

## ADDED Requirements

### Requirement: Cached item reads
The system SHALL serve repeated reads of the same item from the cache.

#### Scenario: Second read hits the cache
- **WHEN** an item is read twice with no write in between
- **THEN** the second read is served from the cache
"""

TASKS = """# Tasks

## Global Constraints

- Java 21, Spring Boot 3.3: use java.time, never java.util.Date

## 1. Cache

- [ ] 1.1 Add read-through cache in ItemService; ItemCacheTest (implements: D1; pins: RF1)
- [ ] 1.2 Evict in ItemController.put and ItemSyncConsumer; EvictionTest (implements: D2; pins: RF2)
"""


def write_plugin_change(project: Path, name: str) -> Path:
    """Create a full-path-shaped openspec-powers change with the project's default schema."""
    run([OPENSPEC or "openspec", "new", "change", name], project)
    change = project / "openspec" / "changes" / name
    (change / "proposal.md").write_text(PROPOSAL, encoding="utf-8")
    (change / "specs" / "item-cache").mkdir(parents=True, exist_ok=True)
    (change / "specs" / "item-cache" / "spec.md").write_text(SPEC, encoding="utf-8")
    shutil.copy(REPO_ROOT / "tests" / "fixtures" / "design" / "valid.md", change / "design.md")
    (change / "tasks.md").write_text(TASKS, encoding="utf-8")
    return change


def write_research_note(change_dir: Path) -> Path:
    """Write the note with a trivial summary, as the research step leaves it, so `approve` accepts the change."""
    from osp.cli import main
    import contextlib, io
    out = io.StringIO()
    with contextlib.redirect_stdout(out):
        main(["research-start", str(change_dir)])
    note = Path(out.getvalue().splitlines()[0])
    with open(note, "a", encoding="utf-8") as f:
        f.write("## Summary\n\nNone found: test.\n")
    return note
