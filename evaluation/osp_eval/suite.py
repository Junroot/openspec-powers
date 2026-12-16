"""Generate a runnable `claude plugin eval` suite for one arm."""

import json
import os
import shutil
import subprocess
import tempfile
from pathlib import Path

from osp_eval.cases import CASES

OPENSPEC_PLUGIN = "openspec-skills"
OWN_PLUGIN = "openspec-powers"
# Everything the plugin needs at run time; docs/, evaluation/ and tests/ hold the answer keys and stay out.
PLUGIN_PATHS = (".claude-plugin", "agents", "hooks", "scripts", "skills", "templates", "LICENSE", "NOTICE.md")
_ENV = {"OPENSPEC_TELEMETRY": "0"}


def build_openspec_plugin(dest: Path, run=subprocess.run) -> str:
    """Wrap the installed OpenSpec CLI's own skills as a plugin at `dest`; return the CLI version."""
    env = dict(os.environ, **_ENV)
    version = run(["openspec", "--version"], capture_output=True, text=True, check=True, env=env).stdout.strip()
    with tempfile.TemporaryDirectory() as tmp:
        work = Path(tmp)
        run(["git", "init", "-q"], cwd=str(work), check=True, capture_output=True)
        run(
            ["openspec", "init", "--tools", "claude", "--scope", "project", "--no-animation", "--no-copilot-cloud"],
            cwd=str(work), check=True, capture_output=True, text=True, env=env,
        )
        skills = work / ".agents" / "skills"
        if dest.exists():
            shutil.rmtree(str(dest))
        (dest / ".claude-plugin").mkdir(parents=True)
        shutil.copytree(str(skills), str(dest / "skills"))
    manifest = {"name": OPENSPEC_PLUGIN, "version": version}
    (dest / ".claude-plugin" / "plugin.json").write_text(json.dumps(manifest, indent=2) + "\n", encoding="utf-8")
    return version


def stage_plugin(repo: Path, dest: Path) -> Path:
    """Copy only the runtime files of this repo's plugin to `dest`, fresh each time."""
    if dest.exists():
        shutil.rmtree(str(dest))
    dest.mkdir(parents=True)
    for name in PLUGIN_PATHS:
        src = repo / name
        if src.is_dir():
            shutil.copytree(str(src), str(dest / name), symlinks=True,
                            ignore=shutil.ignore_patterns("__pycache__", "*.pyc", ".DS_Store"))
        elif src.is_file():
            shutil.copyfile(str(src), str(dest / name))
        else:
            raise FileNotFoundError("plugin path %s is missing from %s" % (name, repo))
    return dest


def build_suite(arm: str, out: Path, repo: Path, tool_dir: Path, smoke: bool = False) -> Path:
    """Copy the cases into out/suite-<arm>/, adding plugins and the scaffold script."""
    if arm not in ("baseline", "plugin"):
        raise ValueError("arm must be 'baseline' or 'plugin', not %r" % arm)
    suite = out / ("suite-" + arm)
    if suite.exists():
        shutil.rmtree(str(suite))
    suite.mkdir(parents=True)
    plugins = [out / OPENSPEC_PLUGIN] + ([stage_plugin(repo, out / OWN_PLUGIN)] if arm == "plugin" else [])
    for case in CASES:
        if (case.stage == "smoke") != smoke:
            continue
        dest = suite / case.name
        shutil.copytree(str(repo / "evaluation" / "cases" / case.name), str(dest))
        extra = "plugins:\n" + "".join("  - %s\n" % os.path.relpath(str(p), str(dest)) for p in plugins)
        extra += "context:\n  scaffold_script: scaffold.sh\n"
        yaml = dest / "case.yaml"
        text = yaml.read_text(encoding="utf-8")
        yaml.write_text(text + ("" if text.endswith("\n") else "\n") + extra, encoding="utf-8")
        line = "exec bash %s/evaluation/scaffold.sh %s %s %s %d %s\n" % (
            repo, case.fixture, (case.change if case.stage == "impl" or case.seed else None) or "-", case.current_path or "-", 1 if case.approve else 0, tool_dir,
        )
        (dest / "scaffold.sh").write_text(line, encoding="utf-8")
    return suite
