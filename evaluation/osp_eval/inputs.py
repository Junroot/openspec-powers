"""Short hashes of the files each case's runs depend on, so runs can be reused only on identical inputs."""

import hashlib
import subprocess
from pathlib import Path
from typing import Dict, Iterable, List

from osp_eval.cases import case_by_name
from osp_eval.suite import PLUGIN_PATHS


def _tracked(repo: Path, paths: List[str]) -> List[str]:
    """Tracked files plus untracked, not-ignored ones: the scaffold copies both into the workspace."""
    done = subprocess.run(["git", "ls-files", "-z", "--cached", "--others", "--exclude-standard", "--"] + paths,
                          cwd=str(repo), capture_output=True, check=True)
    return sorted({p for p in done.stdout.decode("utf-8").split("\0") if p})


def _digest(repo: Path, paths: List[str]) -> str:
    h = hashlib.sha256()
    for rel in _tracked(repo, paths):
        f = repo / rel
        if not f.is_file():
            continue
        h.update(rel.encode("utf-8") + b"\0")
        h.update(f.read_bytes())
        h.update(b"\0")
    return h.hexdigest()[:16]


def case_paths(name: str) -> List[str]:
    """Repo-relative paths whose tracked files a case's runs read: its case dir, its fixture, the change the scaffold
    copies (impl and seeded design cases) and, for impl cases, the hidden tests."""
    spec = case_by_name(name)
    paths = ["evaluation/cases/" + name, "evaluation/fixtures/" + spec.fixture]
    if (spec.stage == "impl" or spec.seed) and spec.change:
        paths.append("evaluation/changes/%s/%s" % (spec.fixture, spec.change))
    if spec.stage == "impl" and spec.change:
        paths.append("evaluation/hidden-tests/%s/%s" % (spec.fixture, spec.change))
    return paths


def input_hashes(repo: Path, cases: Iterable[str]) -> Dict[str, str]:
    """One 16-hex-digit hash per case, plus `plugin` for the plugin's runtime files (working-tree bytes of tracked and
    untracked, not-ignored files)."""
    repo = Path(repo)
    out = {name: _digest(repo, case_paths(name)) for name in cases}
    out["plugin"] = _digest(repo, list(PLUGIN_PATHS))
    return out
