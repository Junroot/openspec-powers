"""The tool directory: a JDK 21 and a warmed Maven repository, both outside $HOME, /Users and /tmp."""

import os
import re
import shutil
import subprocess
import tempfile
from pathlib import Path

from osp_eval.grade import place_hidden_test

DEFAULT_TOOL_DIR = Path("/opt/homebrew/var/osp-eval")
CACHE_STARTER = (
    "    <dependency>\n"
    "      <groupId>org.springframework.boot</groupId>\n"
    "      <artifactId>spring-boot-starter-cache</artifactId>\n"
    "    </dependency>\n"
)
_IGNORED = shutil.ignore_patterns("target", ".m2", ".git")


def jdk_major(jdk_home: Path) -> int:
    """Return the JDK's major version, read from the `release` file."""
    text = (jdk_home / "release").read_text(encoding="utf-8")
    found = re.search(r'^JAVA_VERSION="?([^"\n]+)"?', text, re.MULTILINE)
    if not found:
        raise ValueError("no JAVA_VERSION in %s" % (jdk_home / "release"))
    parts = found.group(1).split(".")
    if parts[0] == "1" and len(parts) > 1:
        return int(parts[1])
    return int(re.match(r"\d+", parts[0]).group(0))


def _inside(path: Path, parent: Path) -> bool:
    path, parent = path.resolve(), parent.resolve()
    return path == parent or parent in path.parents


def _home() -> Path:
    return Path(os.path.expanduser("~"))


def _forbidden_roots():
    """Places the run sandbox cannot read: the home directory, /Users and the temp directories."""
    return [_home(), Path("/Users"), Path("/tmp"), Path("/private/tmp")]


def _check(done, what: str) -> None:
    if done.returncode != 0:
        tail = ((done.stdout or "") + (done.stderr or ""))[-1500:]
        raise RuntimeError("%s failed (exit %s):\n%s" % (what, done.returncode, tail))


def _install_jdk(tool_dir: Path, jdk_home: Path) -> None:
    target = tool_dir / "jdk"
    if target.is_symlink() or target.is_file():
        target.unlink()
    elif target.exists():
        shutil.rmtree(str(target))
    if _inside(jdk_home, _home()):
        shutil.copytree(str(jdk_home.resolve()), str(target), symlinks=True)
    else:
        target.symlink_to(jdk_home.resolve())


def _warm(tool_dir: Path, repo: Path, run) -> None:
    env = dict(os.environ, JAVA_HOME=str(tool_dir / "jdk"))
    env["PATH"] = str(tool_dir / "jdk" / "bin") + os.pathsep + env.get("PATH", "")
    base = repo / "evaluation"
    jobs = []  # (fixture, patch or None, hidden test file or None)
    # A fixture is a Maven project; other folders here (the filler generator) are tools, not fixtures.
    for fixture in sorted(p for p in (base / "fixtures").iterdir() if (p / "pom.xml").is_file()):
        jobs.append((fixture, None, None))
        for patch in sorted((base / "hidden-tests" / fixture.name).glob("*/solution.patch")):
            tests = sorted(p for p in patch.parent.iterdir() if p.suffix in (".java", ".kt"))
            jobs.append((fixture, patch, tests[0] if tests else None))
    for fixture, patch, test in jobs:
        with tempfile.TemporaryDirectory() as tmp:
            work = Path(tmp) / "work"
            shutil.copytree(str(fixture), str(work), ignore=_IGNORED)
            if patch is not None:
                _check(run(["git", "apply", str(patch)], cwd=str(work), capture_output=True, text=True), "git apply")
            if test is not None:
                place_hidden_test(work, test)
            if fixture.name == "catalog-java":
                _add_cache_starter(work / "pom.xml")
            done = run(
                ["mvn", "-B", "-q", "-Dmaven.repo.local=%s" % (tool_dir / "m2"), "test"],
                cwd=str(work), env=env, capture_output=True, text=True,
            )
            _check(done, "mvn warm-up of %s" % fixture.name)


def _add_cache_starter(pom: Path) -> None:
    """Agents often add the cache starter out of habit; resolve it so offline builds accept it."""
    text = pom.read_text(encoding="utf-8")
    if "spring-boot-starter-cache" in text:
        return
    pom.write_text(text.replace("<dependencies>\n", "<dependencies>\n" + CACHE_STARTER, 1), encoding="utf-8")


def prepare(tool_dir: Path, jdk_home: Path, repo: Path, run=subprocess.run) -> None:
    """Make tool_dir/jdk and warm tool_dir/m2; reject a tool dir in $HOME, /Users or /tmp or a JDK other than 21."""
    for root in _forbidden_roots():
        if _inside(tool_dir, root):
            raise ValueError("tool dir %s is inside %s, which the run sandbox cannot read" % (tool_dir, root))
    major = jdk_major(jdk_home)
    if major != 21:
        raise ValueError("JDK 21 required, %s is JDK %d" % (jdk_home, major))
    tool_dir.mkdir(parents=True, exist_ok=True)
    _install_jdk(tool_dir, jdk_home)
    (tool_dir / "m2").mkdir(exist_ok=True)
    _warm(tool_dir, repo, run)
