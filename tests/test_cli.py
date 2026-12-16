import io
import json
import os
import shutil
import subprocess
import sys
import tempfile
import unittest
from contextlib import redirect_stderr, redirect_stdout
from pathlib import Path

from osp.cli import main
from osp.state import approval_path, read_current, research_path
from tests.helpers import write_research_note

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
        write_research_note(self.change)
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
        write_research_note(self.change)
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
        write_research_note(self.change)
        self.review("Verdict: pass", new=True)
        with open(self.change / "design.md", "a", encoding="utf-8") as f:
            f.write("\nEdited after the review.\n")
        code, _, err = call_err("approve", self.change)
        self.assertEqual(code, 1)
        self.assertIn("design.md or specs changed after review round 1; review again", err)
        self.assertFalse(approval_path(self.root, "add-cache").exists())

    def test_research_start_prints_path_then_exists(self):
        code, out = call("research-start", self.change)
        self.assertEqual((code, out.strip()), (0, str(research_path(self.root, "add-cache"))))
        code, out = call("research-start", self.change)
        self.assertEqual((code, out.split("\n")[1]), (0, "exists"))
        code, out = call("research-start", self.change, "--new")
        self.assertEqual((code, len(out.strip().split("\n"))), (0, 1))

    def test_research_start_outside_changes_dir_exits_2(self):
        self.assertEqual(call("research-start", self.root)[0], 2)

    def test_research_summary_exit_codes(self):
        code, _, err = call_err("research-summary", self.change)
        self.assertEqual(code, 1)
        self.assertIn("no research summary for add-cache; run research-start and the research step first", err)
        write_research_note(self.change)
        self.assertEqual(call("research-summary", self.change), (0, "None found: test.\n"))

    def test_approve_needs_a_research_summary(self):
        shutil.copy(VALID_DESIGN, self.change / "design.md")
        self.review("Verdict: pass", new=True)
        code, _, err = call_err("approve", self.change)
        self.assertEqual(code, 1)
        self.assertIn("no prior-art research summary for add-cache; run research-start and the research step "
                      "(full-path.md step 3) first", err)
        write_research_note(self.change)
        self.assertEqual(call("approve", self.change)[0], 0)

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

    def _tasks(self, done=" "):
        (self.change / "tasks.md").write_text(
            "# Tasks\n\n## Global Constraints\n\n- Java 21.\n\n## 1. Work\n\n- [%s] 1.1 Do it (implements: none)\n" % done,
            encoding="utf-8")

    def _git(self):
        env = dict(GIT_CONFIG_NOSYSTEM="1", GIT_CONFIG_GLOBAL="/dev/null", PATH=os.environ["PATH"])
        for args in (["init", "-q"], ["add", "-A"],
                     ["-c", "user.name=t", "-c", "user.email=t@example.invalid", "commit", "-q", "-m", "init"]):
            subprocess.run(["git"] + args, cwd=str(self.root), env=env, check=True, capture_output=True)

    def test_cli_current_prints_the_record(self):
        self.assertEqual(call("current", "--root", self.root), (1, "none\n"))
        call("set-current", "add-cache", "--path", "full", "--root", self.root)
        self.assertEqual(call("current", "--root", self.root), (0, "add-cache full\n"))

    def test_verification_start_needs_the_current_change(self):
        self._tasks()
        code, _, err = call_err("verification-start", self.change)
        self.assertEqual(code, 2)
        self.assertIn("run set-current add-cache --path full|light first", err)

    def test_verification_start_keeps_existing_file_and_start_point(self):
        from osp.package import start_path
        self._tasks()
        self._git()
        call("set-current", "add-cache", "--path", "light", "--root", self.root)
        code, out = call("verification-start", self.change)
        self.assertEqual(code, 0)
        verification = Path(out.strip())
        self.assertEqual(verification, self.change / "verification.md")
        self.assertIn("## Callers Evidence", verification.read_text(encoding="utf-8"))
        first = json.loads(start_path(self.root, "add-cache").read_text(encoding="utf-8"))
        self.assertTrue(first["base"])
        with open(verification, "a", encoding="utf-8") as f:
            f.write("\nkept by the agent\n")
        self.assertEqual(call("verification-start", self.change)[0], 0)
        self.assertIn("kept by the agent", verification.read_text(encoding="utf-8"))
        self.assertEqual(json.loads(start_path(self.root, "add-cache").read_text(encoding="utf-8")), first)

    def test_cli_test_exit_codes(self):
        self._tasks()
        call("set-current", "add-cache", "--path", "light", "--root", self.root)
        call("verification-start", self.change)
        py = sys.executable
        self.assertEqual(call("test", self.change, "1.1", "--expect", "fail", "--", py, "-c", "import sys; sys.exit(1)")[0], 0)
        code, out = call("test", self.change, "1.1", "--expect", "fail", "--", py, "-c", "pass")
        self.assertEqual(code, 1)
        self.assertIn("does not pin", out)
        self.assertEqual(call("test", self.change, "full", "--expect", "fail", "--", py, "-c", "pass")[0], 2)
        self.assertEqual(call("test", self.change, "9.9", "--expect", "pass", "--", py, "-c", "pass")[0], 2)
        self.assertEqual(call("test", self.change, "1.1", "--expect", "pass")[0], 2)

    def test_cli_test_prints_only_the_tail(self):
        self._tasks()
        call("set-current", "add-cache", "--path", "light", "--root", self.root)
        call("verification-start", self.change)
        code, out = call("test", self.change, "1.1", "--expect", "pass", "--", sys.executable, "-c",
                         "for i in range(100): print('row %d' % i)")
        self.assertEqual(code, 0)
        self.assertIn("row 99", out)
        self.assertNotIn("row 10\n", out)

    def test_cli_check_verification_reports_problems(self):
        self._tasks()
        call("set-current", "add-cache", "--path", "light", "--root", self.root)
        call("verification-start", self.change)
        code, out = call("check-verification", self.change)
        self.assertEqual(code, 1)
        self.assertIn("task-unchecked", out)

    def test_cli_final_review_start_prints_two_paths(self):
        self._tasks()
        self._git()
        call("set-current", "add-cache", "--path", "full", "--root", self.root)
        call("verification-start", self.change)
        code, out = call("final-review-start", self.change)
        self.assertEqual(code, 0)
        final, package = [Path(p) for p in out.strip().split("\n")]
        self.assertTrue(final.as_posix().endswith(".openspec-powers/reviews/add-cache/final.md"))
        self.assertTrue(package.as_posix().endswith(".openspec-powers/reviews/add-cache/final.package.md"))
        with open(final, "a", encoding="utf-8") as f:
            f.write("Verdict: pass\n")
        code, out, err = call_err("final-review-start", self.change)
        self.assertEqual((code, out), (1, ""))
        self.assertIn("the final review already ran; handle its findings", err)

    def test_osp_cli_script_runs(self):
        result = subprocess.run(
            ["python3", str(REPO_ROOT / "scripts" / "osp_cli.py"), "approval-status", str(self.change)],
            capture_output=True, text=True,
        )
        self.assertEqual((result.returncode, result.stdout.strip()), (1, "missing"))


if __name__ == "__main__":
    unittest.main()
