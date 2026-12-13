"""Where implementation started, and the change package the final reviewer reads (Plan 3c spec 5.3).

The start point lives in <project root>/.openspec-powers/verification/<change>.json: a snapshot commit of the
working tree (`git stash create`, which leaves the tree untouched; HEAD when nothing is modified) and the
untracked files that existed then.
"""

import json
import os
import subprocess
from datetime import datetime
from pathlib import Path
from typing import List, Optional, Tuple

from osp.state import STATE_DIR, reviews_path
from osp.verification import final_verdict

START_DIR = "verification"
FINAL_FILE = "final.md"
PACKAGE_FILE = "final.package.md"
MAX_NEW_FILE_BYTES = 100_000
_EXCLUDED = ("openspec/", STATE_DIR + "/")
_FENCE = "````"


class FinalReviewDone(ValueError):
    """The final review file already holds a verdict: the review runs once."""


def start_path(root: Path, change: str) -> Path:
    return Path(root) / STATE_DIR / START_DIR / ("%s.json" % change)


# macOS's /usr/bin/git is an xcrun shim. Inside an OS sandbox it can fail to find git at all ("couldn't create
# cache file", "Failed to locate 'git'") while the real binary under a developer directory runs fine. After such
# a failure the helper uses the first of those binaries that exists, for the rest of the process.
_SHIM_ERRORS = ("couldn't create cache file", "Failed to locate 'git'", "xcrun: error", "xcode-select")
_GIT_CANDIDATES = ("/Library/Developer/CommandLineTools/usr/bin/git",
                   "/Applications/Xcode.app/Contents/Developer/usr/bin/git")
_git_bin = "git"


def _git_once(git: str, root: Path, args: List[str]):
    return subprocess.run([git] + args, cwd=str(root), capture_output=True, timeout=60)


def _developer_gits() -> List[str]:
    developer_dir = os.environ.get("DEVELOPER_DIR")
    found = [os.path.join(developer_dir, "usr", "bin", "git")] if developer_dir else []
    return [g for g in found + list(_GIT_CANDIDATES) if os.path.isfile(g) and os.access(g, os.X_OK)]


def _git_run(root: Path, args: List[str]) -> Tuple[Optional[str], str]:
    """(stdout, "") of a git command run in root, or (None, why) when git is missing or the command fails."""
    global _git_bin
    try:
        done = _git_once(_git_bin, root, args)
        if done.returncode != 0 and _git_bin == "git" and any(
                e in done.stderr.decode("utf-8", "replace") for e in _SHIM_ERRORS):
            for git in _developer_gits():
                retry = _git_once(git, root, args)
                if not any(e in retry.stderr.decode("utf-8", "replace") for e in _SHIM_ERRORS):
                    _git_bin, done = git, retry
                    break
    except (OSError, subprocess.SubprocessError) as e:
        return None, str(e) or type(e).__name__
    if done.returncode != 0:
        err = done.stderr.decode("utf-8", errors="replace").strip().split("\n")
        return None, err[0].strip() if err and err[0].strip() else "exit %d" % done.returncode
    return done.stdout.decode("utf-8", errors="replace"), ""


def _git(root: Path, args: List[str]) -> Optional[str]:
    return _git_run(root, args)[0]


def _untracked(root: Path) -> Optional[List[str]]:
    out = _git(root, ["ls-files", "--others", "--exclude-standard", "-z"])
    return None if out is None else sorted(p for p in out.split("\0") if p)


def record_start(root: Path, change: str, now: datetime) -> Path:
    """Write the start point once; a later call (a resumed implementation) keeps the first one."""
    path = start_path(root, change)
    if path.is_file():
        return path
    snapshot, error = _git_run(root, ["stash", "create"])
    base = snapshot.strip() if snapshot and snapshot.strip() else None
    if base is None:
        head, head_error = _git_run(root, ["rev-parse", "HEAD"])
        base = head.strip() if head and head.strip() else None
        error = error or head_error
    data = {"base": base, "untracked": _untracked(root) or [], "started": now.strftime("%Y-%m-%dT%H:%M:%SZ")}
    if base is None:
        data["git_error"] = error or "no commit to start from"
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps(data, indent=2) + "\n", encoding="utf-8")
    return path


def _new_file(root: Path, rel: str) -> List[str]:
    path = root / rel
    head = ["### %s" % rel, ""]
    try:
        size = path.stat().st_size
        if size > MAX_NEW_FILE_BYTES:
            return head + ["(%d bytes; listed by name only)" % size, ""]
        text = path.read_bytes().decode("utf-8")
    except UnicodeDecodeError:
        return head + ["(not UTF-8 text; listed by name only)", ""]
    except OSError:
        return head + ["(unreadable; listed by name only)", ""]
    return head + [_FENCE, text.rstrip("\n"), _FENCE, ""]


def build_package(root: Path, change: str) -> str:
    """The changes outside openspec/ since `record_start`: a diff of tracked files from the start snapshot to the
    working tree, and the full text of files that were not there (untracked) at the start."""
    root = Path(root)
    lines = ["# Change package: %s" % change, ""]
    try:
        start = json.loads(start_path(root, change).read_text(encoding="utf-8"))
    except (OSError, ValueError):
        start = None
    git_dir, git_error = _git_run(root, ["rev-parse", "--git-dir"])
    if git_dir is None or not start or not start.get("base"):
        if git_dir is None:
            why = "git failed: %s" % git_error
        elif start and start.get("git_error"):
            why = "git failed at the start: %s" % start["git_error"]
        else:
            why = "no recorded start point"
        return "No package (%s): read the files tasks.md names.\n" % why
    diff = _git(root, ["diff", start["base"], "--", ".", ":(exclude)openspec", ":(exclude)%s" % STATE_DIR]) or ""
    lines += ["Base: %s" % start["base"], "Started: %s" % start.get("started", ""), "", "## Diff", "",
              _FENCE + "diff", diff.rstrip("\n"), _FENCE, "", "## New files", ""]
    before = set(start.get("untracked") or [])
    new = [rel for rel in (_untracked(root) or [])
           if rel not in before and not rel.startswith(_EXCLUDED)]
    for rel in new:
        lines += _new_file(root, rel)
    if not new:
        lines += ["None", ""]
    return "\n".join(lines)


def start_final_review(root: Path, change: str, now: datetime) -> Tuple[Path, Path]:
    """Write the final review file and the change package. Refuse once the review file holds a verdict."""
    reviews = reviews_path(root, change)
    final, package = reviews / FINAL_FILE, reviews / PACKAGE_FILE
    if final.is_file() and final_verdict(final) is not None:
        raise FinalReviewDone("the final review already ran; handle its findings")
    reviews.mkdir(parents=True, exist_ok=True)
    final.write_text("# Final review: %s\n\nStarted: %s\nPackage: %s\n\n## Findings\n"
                     % (change, now.strftime("%Y-%m-%dT%H:%M:%SZ"), PACKAGE_FILE), encoding="utf-8")
    package.write_text(build_package(root, change), encoding="utf-8")
    return final, package
