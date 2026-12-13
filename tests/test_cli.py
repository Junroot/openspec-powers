import io
import shutil
import subprocess
import tempfile
import unittest
from contextlib import redirect_stderr, redirect_stdout
from pathlib import Path

from osp.cli import main
from osp.state import approval_path, read_current

REPO_ROOT = Path(__file__).resolve().parents[1]
VALID_DESIGN = Path(__file__).parent / "fixtures" / "design" / "valid.md"


def call(*argv):
    code, out, _ = call_err(*argv)
    return code, out


def call_err(*argv):
    out, err = io.StringIO(), io.StringIO()
    with redirect_stdout(out), redirect_stderr(err):
        code = main([str(a) for a in argv])
    return code, out.getvalue(), err.getvalue()


class CliTest(unittest.TestCase):
    def setUp(self):
        self._tmp = tempfile.TemporaryDirectory()
        self.root = Path(self._tmp.name).resolve()
        self.change = self.root / "openspec" / "changes" / "add-cache"
        self.change.mkdir(parents=True)

    def tearDown(self):
        self._tmp.cleanup()

    def review(self, verdict, new=False):
        code, out = call("review-start", self.change, *(["--new"] if new else []))
        self.assertEqual(code, 0)
        path = Path(out.strip())
        with open(path, "a", encoding="utf-8") as f:
            f.write(verdict + "\n")
        return path

    def test_cli_approve_refuses_invalid_design(self):
        (self.change / "design.md").write_text("# Design\n\n## Context\n\nTBD\n", encoding="utf-8")
        self.review("Verdict: pass", new=True)
        code, out = call("approve", self.change)
        self.assertEqual(code, 1)
        self.assertIn("missing-section:Impact Map", out)
        self.assertFalse(approval_path(self.root, "add-cache").exists())

    def test_cli_approval_status_exit_codes(self):
        shutil.copy(VALID_DESIGN, self.change / "design.md")
        code, out = call("approval-status", self.change)
        self.assertEqual((code, out.split("\n")[0]), (1, "missing"))
        self.review("Verdict: pass", new=True)
        self.assertEqual(call("approve", self.change)[0], 0)
        code, out = call("approval-status", self.change)
        self.assertEqual((code, out.split("\n")[0]), (0, "fresh"))
        with open(self.change / "design.md", "a", encoding="utf-8") as f:
            f.write("\nEdited after review.\n")
        code, out = call("approval-status", self.change)
        self.assertEqual(code, 1)
        self.assertIn("stale", out)
        self.assertIn("design.md", out)

    def test_cli_approve_needs_a_passing_review(self):
        shutil.copy(VALID_DESIGN, self.change / "design.md")
        code, _, err = call_err("approve", self.change)
        self.assertEqual(code, 1)
        self.assertIn("no design review found; run review-start and the review first", err)
        self.review("Verdict: blocked (1 findings)", new=True)
        code, _, err = call_err("approve", self.change)
        self.assertEqual(code, 1)
        self.assertIn("the latest review (round 1) did not pass", err)
        self.assertFalse(approval_path(self.root, "add-cache").exists())
        self.review("Verdict: pass")
        self.assertEqual(call("approve", self.change)[0], 0)
        self.assertEqual(call("approval-status", self.change), (0, "fresh\n"))
        text = approval_path(self.root, "add-cache").read_text(encoding="utf-8")
        self.assertIn("- review_rounds: 2", text)

    def test_approve_refuses_when_the_design_changed_after_the_review(self):
        shutil.copy(VALID_DESIGN, self.change / "design.md")
        self.review("Verdict: pass", new=True)
        with open(self.change / "design.md", "a", encoding="utf-8") as f:
            f.write("\nEdited after the review.\n")
        code, _, err = call_err("approve", self.change)
        self.assertEqual(code, 1)
        self.assertIn("design.md or specs changed after review round 1; review again", err)
        self.assertFalse(approval_path(self.root, "add-cache").exists())

    def test_cli_review_start_prints_the_round_path(self):
        shutil.copy(VALID_DESIGN, self.change / "design.md")
        code, out = call("review-start", self.change, "--new")
        self.assertEqual(code, 0)
        path = Path(out.strip())
        self.assertTrue(path.is_absolute())
        self.assertTrue(path.is_file())
        self.assertTrue(path.as_posix().endswith(".openspec-powers/reviews/add-cache/round-1.md"), path)
        with open(path, "a", encoding="utf-8") as f:
            f.write("Verdict: blocked (1 findings)\n")
        self.review("Verdict: blocked (1 findings)")
        self.review("Verdict: blocked (1 findings)")
        code, out, err = call_err("review-start", self.change)
        self.assertEqual((code, out), (1, ""))
        self.assertIn("review limit reached (3 reviews); stop and report, or start a new loop with --new "
                      "after the design is redirected", err)
        self.assertEqual(call("review-start", self.change, "--new")[0], 0)

    def test_cli_check_design_and_tasks(self):
        shutil.copy(VALID_DESIGN, self.change / "design.md")
        self.assertEqual(call("check-design", self.change), (0, ""))
        (self.change / "tasks.md").write_text("# Tasks\n\n## 1. Work\n\n- [ ] 1.1 Do it\n", encoding="utf-8")
        code, out = call("check-tasks", self.change)
        self.assertEqual(code, 1)
        self.assertIn("missing-global-constraints", out)
        self.assertIn("task-annotation", out)

    def test_cli_set_and_clear_current(self):
        self.assertEqual(call("set-current", "add-cache", "--path", "full", "--root", self.root)[0], 0)
        self.assertEqual(tuple(read_current(self.root)), ("add-cache", "full"))
        self.assertEqual(call("set-current", "no-such-change", "--path", "full", "--root", self.root)[0], 2)
        self.assertEqual(tuple(read_current(self.root)), ("add-cache", "full"))
        self.assertEqual(call("clear-current", "--root", self.root)[0], 0)
        self.assertIsNone(read_current(self.root))

    def test_osp_cli_script_runs(self):
        result = subprocess.run(
            ["python3", str(REPO_ROOT / "scripts" / "osp_cli.py"), "approval-status", str(self.change)],
            capture_output=True, text=True,
        )
        self.assertEqual((result.returncode, result.stdout.strip()), (1, "missing"))


if __name__ == "__main__":
    unittest.main()
