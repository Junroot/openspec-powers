import json
import os
import shutil
import subprocess
import tempfile
import unittest
from datetime import datetime, timezone
from pathlib import Path
from unittest import mock

from osp.package import (
    FINAL_FILE, MAX_NEW_FILE_BYTES, PACKAGE_FILE, FinalReviewDone, build_package, record_start, start_final_review,
)
from osp import package
from osp.state import reviews_path

NOW = datetime(2026, 12, 14, 10, 0, 0, tzinfo=timezone.utc)
_ENV = dict(GIT_CONFIG_NOSYSTEM="1", GIT_CONFIG_GLOBAL="/dev/null", PATH=os.environ["PATH"])


class PackageTest(unittest.TestCase):
    def setUp(self):
        self._tmp = tempfile.TemporaryDirectory()
        self.root = Path(self._tmp.name).resolve()
        (self.root / "src").mkdir()
        (self.root / "src" / "A.java").write_text("class A {}\n", encoding="utf-8")
        (self.root / "src" / "Old.java").write_text("class Old {}\n", encoding="utf-8")
        (self.root / "openspec" / "changes" / "c").mkdir(parents=True)
        (self.root / "openspec" / "changes" / "c" / "tasks.md").write_text("# Tasks\n", encoding="utf-8")

    def tearDown(self):
        self._tmp.cleanup()

    def git(self, *args):
        subprocess.run(["git", "-c", "user.name=t", "-c", "user.email=t@example.invalid"] + list(args),
                       cwd=str(self.root), env=_ENV, check=True, capture_output=True)

    def init(self):
        self.git("init", "-q")
        self.git("add", "-A")
        self.git("commit", "-q", "-m", "init")

    def test_package_holds_only_changes_since_the_start(self):
        self.init()
        (self.root / "src" / "Old.java").write_text("class Old { int userEdit; }\n", encoding="utf-8")
        (self.root / "notes.txt").write_text("user notes\n", encoding="utf-8")
        record_start(self.root, "c", NOW)
        (self.root / "src" / "A.java").write_text("class A { int added; }\n", encoding="utf-8")
        (self.root / "src" / "New.java").write_text("class New {}\n", encoding="utf-8")
        (self.root / "openspec" / "changes" / "c" / "verification.md").write_text("# Verification\n", encoding="utf-8")
        self.git("add", "src/A.java")
        self.git("commit", "-q", "-m", "user commits part of the work")
        package = build_package(self.root, "c")
        diff = package.split("## Diff", 1)[1].split("## New files", 1)[0]
        self.assertIn("A.java", diff)
        self.assertIn("int added", diff)
        self.assertNotIn("Old.java", diff)
        new = package.split("## New files", 1)[1]
        self.assertIn("### src/New.java", new)
        self.assertIn("class New {}", new)
        self.assertNotIn("notes.txt", new)
        self.assertNotIn("openspec", new)

    def test_large_or_binary_new_file_is_listed_by_name(self):
        self.init()
        record_start(self.root, "c", NOW)
        (self.root / "big.txt").write_text("x" * (MAX_NEW_FILE_BYTES + 1), encoding="utf-8")
        (self.root / "blob.bin").write_bytes(b"\xff\xfe\x00\x01")
        new = build_package(self.root, "c").split("## New files", 1)[1]
        self.assertIn("big.txt", new)
        self.assertIn("blob.bin", new)
        self.assertNotIn("x" * 100, new)

    def test_package_without_git_says_so(self):
        record_start(self.root, "c", NOW)
        package = build_package(self.root, "c")
        self.assertIn("git failed", package)
        self.assertEqual(len(package.strip().split("\n")), 1)

    def test_git_falls_back_to_the_developer_dir_when_the_shim_fails(self):
        # macOS's /usr/bin/git is an xcrun shim. In an OS sandbox it can fail to locate git at all ("couldn't create
        # cache file", "Failed to locate 'git'"); the real binary under the developer directory still works.
        self.init()
        real = shutil.which("git")
        shim = self.root / "shim"
        shim.mkdir()
        (shim / "git").write_text("#!/bin/sh\necho \"git: error: couldn't create cache file '/x/xcrun_db-1'\" >&2\n"
                                  "echo \"git: error: Failed to locate 'git'.\" >&2\nexit 1\n", encoding="utf-8")
        os.chmod(str(shim / "git"), 0o755)
        missing = str(self.root / "no-such-dir" / "git")
        with mock.patch.dict(os.environ, {"PATH": "%s%s%s" % (shim, os.pathsep, os.environ["PATH"])}), \
                mock.patch.object(package, "_GIT_CANDIDATES", (missing, real)), \
                mock.patch.object(package, "_git_bin", "git"):
            start = json.loads(record_start(self.root, "c", NOW).read_text(encoding="utf-8"))
            self.assertEqual(package._git_bin, real)
        self.assertTrue(start["base"], start)
        self.assertNotIn("git_error", start)

    def test_git_error_is_kept_and_shown(self):
        # A git that fails inside a sandbox or a broken repository must say why, not just "no git".
        (self.root / ".git").write_text("gitdir: %s\n" % (self.root / "nowhere"), encoding="utf-8")
        start = json.loads(record_start(self.root, "c", NOW).read_text(encoding="utf-8"))
        self.assertIsNone(start["base"])
        self.assertIn("not a git repository", start["git_error"])
        package = build_package(self.root, "c")
        self.assertIn("git failed: fatal: not a git repository", package)
        self.assertEqual(len(package.strip().split("\n")), 1)

    def test_final_review_starts_once(self):
        self.init()
        record_start(self.root, "c", NOW)
        final, package = start_final_review(self.root, "c", NOW)
        self.assertEqual(final, reviews_path(self.root, "c") / FINAL_FILE)
        self.assertEqual(package, reviews_path(self.root, "c") / PACKAGE_FILE)
        self.assertEqual(final.read_text(encoding="utf-8"),
                         "# Final review: c\n\nStarted: 2026-12-14T10:00:00Z\nPackage: final.package.md\n\n## Findings\n")
        self.assertTrue(package.is_file())
        start_final_review(self.root, "c", NOW)
        with open(final, "a", encoding="utf-8") as f:
            f.write("\nVerdict: pass\n")
        with self.assertRaises(FinalReviewDone):
            start_final_review(self.root, "c", NOW)


if __name__ == "__main__":
    unittest.main()
