import io
import os
import shutil
import subprocess
import tempfile
import unittest
from contextlib import contextmanager, redirect_stderr, redirect_stdout
from pathlib import Path

from osp.cli import main
from osp.state import approval_path, ensure_git_exclude
from tests.helpers import OPENSPEC, make_openspec_project, write_plugin_change, write_research_note

VALID_DESIGN = Path(__file__).parent / "fixtures" / "design" / "valid.md"


def call(*argv):
    out = io.StringIO()
    with redirect_stdout(out), redirect_stderr(io.StringIO()):
        code = main([str(a) for a in argv])
    return code, out.getvalue()


def approve(change):
    """Approve the way the eval scaffold does: through a passing review round."""
    write_research_note(change)
    code, out = call("review-start", change, "--new")
    if code != 0:
        return code
    with open(out.strip(), "a", encoding="utf-8") as f:
        f.write("Verdict: pass\n")
    return call("approve", change)[0]


@contextmanager
def chdir(path):
    old = os.getcwd()
    os.chdir(str(path))
    try:
        yield
    finally:
        os.chdir(old)


def git(cwd, *args):
    return subprocess.run(["git", "-c", "user.name=t", "-c", "user.email=t@example.invalid", *args],
                          cwd=str(cwd), capture_output=True, text=True)


def porcelain(cwd):
    return {line[3:] for line in git(cwd, "status", "--porcelain", "-uall").stdout.split("\n") if line}


class PersonalStateTest(unittest.TestCase):
    def setUp(self):
        self._tmp = tempfile.TemporaryDirectory()
        self.tmp = Path(self._tmp.name).resolve()

    def tearDown(self):
        self._tmp.cleanup()

    def plain_change(self, root, name="add-cache"):
        change = root / "openspec" / "changes" / name
        change.mkdir(parents=True)
        shutil.copy(VALID_DESIGN, change / "design.md")
        return change

    @unittest.skipIf(OPENSPEC is None, "openspec binary not on PATH")
    def test_plugin_state_leaves_no_trace(self):
        project = make_openspec_project(self.tmp)
        before = porcelain(project)
        change = write_plugin_change(project, "add-cache")
        self.assertEqual(call("set-current", "add-cache", "--path", "full", "--root", project)[0], 0)
        self.assertEqual(approve(change), 0)
        self.assertTrue(approval_path(project, "add-cache").is_file())
        new = porcelain(project) - before
        self.assertTrue(new)
        for path in new:
            self.assertTrue(path.startswith("openspec/changes/add-cache/"), path)
        self.assertFalse((project / ".gitignore").exists())

    def test_exclude_in_worktree(self):
        repo = self.tmp / "repo"
        repo.mkdir()
        git(repo, "init", "-q")
        (repo / "README.md").write_text("x\n", encoding="utf-8")
        git(repo, "add", "README.md")
        git(repo, "commit", "-qm", "init")
        wt = self.tmp / "wt"
        self.assertEqual(git(repo, "worktree", "add", "-q", str(wt), "-b", "wt").returncode, 0)
        self.assertTrue((wt / ".git").is_file())
        self.assertEqual(ensure_git_exclude(wt), "added")
        self.assertEqual(ensure_git_exclude(wt), "present")
        self.assertEqual(git(wt, "check-ignore", "-q", ".openspec-powers/state.json").returncode, 0)

    def test_no_git_repository(self):
        root = self.tmp / "plain"
        change = self.plain_change(root)
        env_ceiling = os.environ.get("GIT_CEILING_DIRECTORIES")
        os.environ["GIT_CEILING_DIRECTORIES"] = str(self.tmp)
        try:
            self.assertEqual(call("exclude-state", "--root", root), (0, "no-git\n"))
            self.assertEqual(call("set-current", "add-cache", "--path", "full", "--root", root)[0], 0)
            self.assertEqual(approve(change), 0)
        finally:
            if env_ceiling is None:
                del os.environ["GIT_CEILING_DIRECTORIES"]
            else:
                os.environ["GIT_CEILING_DIRECTORIES"] = env_ceiling

    def test_change_dir_forms_map_to_same_approval(self):
        root = self.tmp / "app"
        change = self.plain_change(root)
        self.assertEqual(approve(change), 0)
        with chdir(root):
            code, out = call("approval-status", "openspec/changes/add-cache/")
        self.assertEqual((code, out.split("\n")[0]), (0, "fresh"))
        self.assertFalse((change / "design-approved.md").exists())

    def git_project(self):
        root = self.tmp / "app"
        change = self.plain_change(root)
        git(root, "init", "-q")
        return root, change

    def test_unwritable_exclude_does_not_block_state_or_approval(self):
        root, change = self.git_project()
        # A directory where the exclude file should be: unreadable and unwritable even for root,
        # unlike chmod, which root (CI containers) ignores.
        exclude = root / ".git" / "info" / "exclude"
        if exclude.exists():
            exclude.unlink()
        exclude.mkdir(parents=True)
        self.assertEqual(ensure_git_exclude(root), "failed")
        self.assertEqual(call("set-current", "add-cache", "--path", "full", "--root", root)[0], 0)
        self.assertEqual(approve(change), 0)
        self.assertTrue(approval_path(root, "add-cache").is_file())
        self.assertEqual(call("exclude-state", "--root", root), (0, "failed\n"))

    def test_settings_local_json_excluded(self):
        root, _ = self.git_project()
        self.assertEqual(ensure_git_exclude(root), "added")
        # core.excludesFile=/dev/null: ignore the machine's global gitignore, test only info/exclude
        for path in (".claude/settings.local.json", ".openspec-powers/approvals/a.md"):
            result = git(root, "-c", "core.excludesFile=/dev/null", "check-ignore", "-q", path)
            self.assertEqual(result.returncode, 0, path)

    def test_verification_md_excluded(self):
        root, _ = self.git_project()
        self.assertEqual(ensure_git_exclude(root), "added")
        for path in (
            "openspec/changes/add-cache/verification.md",
            "openspec/changes/archive/2026-12-17-add-cache/verification.md",
            "services/api/openspec/changes/add-cache/verification.md",
        ):
            result = git(root, "-c", "core.excludesFile=/dev/null", "check-ignore", "-q", path)
            self.assertEqual(result.returncode, 0, path)
        # Only the change's verification.md: the other change files stay shared.
        for path in ("openspec/changes/add-cache/design.md", "docs/verification.md"):
            result = git(root, "-c", "core.excludesFile=/dev/null", "check-ignore", "-q", path)
            self.assertEqual(result.returncode, 1, path)

    def test_approve_outside_changes_dir_exits_2(self):
        loose = self.tmp / "app" / "notes"
        loose.mkdir(parents=True)
        (self.tmp / "app" / "openspec").mkdir()
        shutil.copy(VALID_DESIGN, loose / "design.md")
        self.assertEqual(call("approve", loose)[0], 2)
        self.assertEqual(call("review-start", loose)[0], 2)


if __name__ == "__main__":
    unittest.main()
